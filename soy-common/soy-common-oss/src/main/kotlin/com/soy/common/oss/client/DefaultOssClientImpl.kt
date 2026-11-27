package com.soy.common.oss.client

import com.soy.common.oss.config.OssAsyncExecutorConfig
import com.soy.common.oss.config.OssClientConfig
import com.soy.common.oss.exception.S3StorageException
import com.soy.common.oss.io.OutputStreamDownloadSubscriber
import com.soy.common.oss.model.GetObjectResult
import com.soy.common.oss.model.HandleAsyncResult
import com.soy.common.oss.model.Options
import com.soy.common.oss.model.PutObjectResult
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.core.async.AsyncRequestBody
import software.amazon.awssdk.core.async.AsyncResponseTransformer
import software.amazon.awssdk.core.async.ResponsePublisher
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation
import software.amazon.awssdk.http.SdkHttpFullRequest
import software.amazon.awssdk.http.SdkHttpMethod
import software.amazon.awssdk.http.auth.aws.signer.AwsV4FamilyHttpSigner
import software.amazon.awssdk.http.auth.aws.signer.AwsV4HttpSigner
import software.amazon.awssdk.http.auth.spi.signer.HttpSigner
import software.amazon.awssdk.http.auth.spi.signer.SignRequest
import software.amazon.awssdk.identity.spi.AwsCredentialsIdentity
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3AsyncClient
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectResponse
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectResponse
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.transfer.s3.S3TransferManager
import software.amazon.awssdk.transfer.s3.progress.TransferListener
import software.amazon.awssdk.utils.http.SdkHttpUtils
import java.io.InputStream
import java.net.URI
import java.nio.file.Files
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.concurrent.CompletionException
import java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.function.Consumer

open class DefaultOssClientImpl(clientId: String?, config: OssClientConfig) : OssClient(clientId, config) {
    private val initialized = AtomicBoolean(false)
    private lateinit var asyncClient: S3AsyncClient
    private lateinit var transferManager: S3TransferManager
    private lateinit var presigner: S3Presigner
    private lateinit var executor: ExecutorService

    init {
        initialize()
    }

    override fun isInitialized(): Boolean = initialized.get()

    @Synchronized
    override fun initialize() {
        if (initialized.get()) return
        try {
            val credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    config.accessKey?.takeIf { it.isNotBlank() } ?: throw S3StorageException.form("accessKey is not configured."),
                    config.secretKey?.takeIf { it.isNotBlank() } ?: throw S3StorageException.form("secretKey is not configured."),
                )
            )
            executor = if (config.asyncExecutorConfig.enabledVirtualThread) Executors.newVirtualThreadPerTaskExecutor()
            else Executors.newScheduledThreadPool(config.asyncExecutorConfig.corePoolSize)
            asyncClient = S3AsyncClient.builder()
                .credentialsProvider(credentials)
                .region(config.region ?: Region.US_EAST_1)
                .endpointOverride(URI.create(config.getEndpointUrl()))
                .forcePathStyle(config.usePathStyleAccess)
                .serviceConfiguration(S3Configuration.builder().build())
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .httpClientBuilder(software.amazon.awssdk.http.nio.netty.NettyNioAsyncHttpClient.builder()
                    .connectionTimeout(java.time.Duration.ofSeconds(60))
                    .connectionAcquisitionTimeout(java.time.Duration.ofSeconds(30))
                    .maxConcurrency(100)
                    .maxPendingConnectionAcquires(1000))
                .build()
            transferManager = S3TransferManager.builder().s3Client(asyncClient).build()
            presigner = S3Presigner.builder()
                .credentialsProvider(credentials)
                .region(config.region ?: Region.US_EAST_1)
                .endpointOverride(URI.create(config.getDomainUrl()))
                .serviceConfiguration(
                    S3Configuration.builder().pathStyleAccessEnabled(config.usePathStyleAccess).build()
                )
                .build()
            initialized.set(true)
        } catch (e: Exception) {
            runCatching { closeResources() }
            throw storageException(e)
        }
    }

    override fun verifyConfig(action: (OssClientConfig) -> Boolean): Boolean = action(config.copy())

    override fun <T> doCustomUpload(
        body: AsyncRequestBody,
        request: Consumer<PutObjectRequest.Builder>,
        listeners: Collection<TransferListener>?,
        handler: java.util.function.BiFunction<software.amazon.awssdk.transfer.s3.model.CompletedUpload?, Throwable?, T>,
    ): T = try {
        transferManager.upload { builder -> builder.requestBody(body).putObjectRequest(request).transferListeners(listeners) }
            .completionFuture().handle(handler).join()
    } catch (e: Exception) {
        throw storageException(e)
    }

    override fun <T> doCustomDownload(
        request: Consumer<GetObjectRequest.Builder>,
        transformer: AsyncResponseTransformer<GetObjectResponse, T>,
        listeners: Collection<TransferListener>?,
    ): T = try {
        transferManager.download(software.amazon.awssdk.transfer.s3.model.DownloadRequest.builder()
            .responseTransformer(transformer)
            .getObjectRequest(request)
            .transferListeners(listeners)
            .build())
            .completionFuture().join().result()
    } catch (e: Exception) {
        throw storageException(e)
    }

    override fun bucketUpload(bucket: String, key: String, body: AsyncRequestBody, options: Options): PutObjectResult {
        val length = body.contentLength().orElse(options.length)
        val contentType = options.contentType?.takeIf { it.isNotBlank() } ?: body.contentType()
        val result = doCustomUpload(body, Consumer { builder ->
            builder.bucket(bucket).key(key).contentMD5(options.md5Digest).contentType(contentType)
                .contentLength(length).metadata(options.metadata)
        }, options.transferListeners)
        if (result.isFailure()) throw storageException(result.error!!)
        val response = result.result ?: throw S3StorageException.form("response is empty.")
        return PutObjectResult("${config.getBucketUrl(bucket).trimEnd('/')}/$key", key, response.eTag(), response.size() ?: length ?: 0)
    }

    override fun bucketDownload(bucket: String, key: String, subscriber: OutputStreamDownloadSubscriber): GetObjectResult = try {
        val publisher = doCustomDownload<ResponsePublisher<GetObjectResponse>>(
            Consumer { it.bucket(bucket).key(key) }, AsyncResponseTransformer.toPublisher(), null,
        )
        val result = toResult(key, publisher.response())
        publisher.subscribe(subscriber).join()
        result
    } catch (e: Exception) {
        throw storageException(e)
    }

    override fun <T> bucketDownload(bucket: String, key: String, transformer: java.util.function.BiFunction<GetObjectResult, InputStream, T>): T = try {
        doCustomDownload<software.amazon.awssdk.core.ResponseInputStream<GetObjectResponse>>(
            Consumer { it.bucket(bucket).key(key) }, AsyncResponseTransformer.toBlockingInputStream(), null,
        ).use { input -> transformer.apply(toResult(key, input.response()), input) }
    } catch (e: Exception) {
        throw storageException(e)
    }

    private fun toResult(key: String, response: GetObjectResponse) = GetObjectResult(
        key, response.eTag(), response.lastModified()?.atOffset(ZoneOffset.UTC)?.toLocalDateTime(),
        response.contentLength(), response.contentType(), response.contentDisposition(), response.contentRange(),
        response.contentEncoding(), response.contentLanguage(), response.metadata(),
    )

    override fun bucketDelete(bucket: String, key: String): Boolean = try {
        asyncClient.deleteObject { it.bucket(bucket).key(key) }.join()
        true
    } catch (e: Exception) {
        throw storageException(e)
    }

    override fun bucketPresignGetUrl(bucket: String, key: String, expiredTime: Duration): String {
        if (usesBoundDomain(bucket)) return boundDomainPresignUrl(SdkHttpMethod.GET, key, expiredTime, emptyMap())
        return try {
            presigner.presignGetObject { it.signatureDuration(expiredTime).getObjectRequest { req -> req.bucket(bucket).key(key) } }
                .url().toExternalForm()
        } catch (e: Exception) {
            throw storageException(e)
        }
    }

    override fun bucketPresignPutUrl(bucket: String, key: String, expiredTime: Duration, metadata: Map<String, String>?): String {
        if (usesBoundDomain(bucket)) return boundDomainPresignUrl(SdkHttpMethod.PUT, key, expiredTime, metadata ?: emptyMap())
        return try {
            presigner.presignPutObject {
                it.signatureDuration(expiredTime).putObjectRequest { req -> req.bucket(bucket).key(key).metadata(metadata) }
            }.url().toExternalForm()
        } catch (e: Exception) {
            throw storageException(e)
        }
    }

    private fun usesBoundDomain(bucket: String): Boolean = config.hasCustomDomain() && config.bucket == bucket

    private fun boundDomainPresignUrl(method: SdkHttpMethod, key: String, expiredTime: Duration, metadata: Map<String, String>): String = try {
        val domain = URI.create(config.getDomainUrl())
        val basePath = domain.rawPath?.takeIf { it.isNotBlank() && it != "/" }?.trimEnd('/') ?: ""
        val request = SdkHttpFullRequest.builder().method(method).uri(domain)
            .encodedPath("$basePath/${SdkHttpUtils.urlEncodeIgnoreSlashes(key)}")
            .apply { metadata.filterKeys { it.isNotBlank() }.forEach { (k, v) -> putHeader("x-amz-meta-$k", v) } }
            .build()
        val credentials = AwsCredentialsIdentity.create(config.accessKey!!, config.secretKey!!)
        AwsV4HttpSigner.create().sign(
            SignRequest.builder(credentials).request(request)
                .putProperty(AwsV4HttpSigner.REGION_NAME, (config.region ?: Region.US_EAST_1).id())
                .putProperty(AwsV4FamilyHttpSigner.SERVICE_SIGNING_NAME, "s3")
                .putProperty(AwsV4FamilyHttpSigner.AUTH_LOCATION, AwsV4FamilyHttpSigner.AuthLocation.QUERY_STRING)
                .putProperty(AwsV4FamilyHttpSigner.PAYLOAD_SIGNING_ENABLED, false)
                .putProperty(AwsV4FamilyHttpSigner.EXPIRATION_DURATION, expiredTime)
                .putProperty(HttpSigner.SIGNING_CLOCK, Clock.fixed(Instant.now(), ZoneOffset.UTC))
                .putProperty(AwsV4FamilyHttpSigner.DOUBLE_URL_ENCODE, false)
                .putProperty(AwsV4FamilyHttpSigner.NORMALIZE_PATH, false)
                .build()
        ).request().getUri().toString()
    } catch (e: Exception) {
        throw storageException(e)
    }

    private fun storageException(error: Throwable): S3StorageException {
        var cause = error
        while ((cause is CompletionException || cause is ExecutionException) && cause.cause != null) cause = cause.cause!!
        return cause as? S3StorageException ?: S3StorageException.form(cause)
    }

    private fun closeResources() {
        runCatching { if (::transferManager.isInitialized) transferManager.close() }
        runCatching { if (::asyncClient.isInitialized) asyncClient.close() }
        runCatching { if (::presigner.isInitialized) presigner.close() }
        runCatching { if (::executor.isInitialized) executor.close() }
    }

    override fun close() {
        if (initialized.compareAndSet(true, false)) closeResources()
    }
}
