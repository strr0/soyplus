package com.soy.common.oss.client

import cn.hutool.core.util.IdUtil
import com.soy.common.oss.config.OssClientConfig
import com.soy.common.oss.io.OutputStreamDownloadSubscriber
import com.soy.common.oss.model.DownloadTransformer
import com.soy.common.oss.model.GetObjectResult
import com.soy.common.oss.model.HandleAsyncResult
import com.soy.common.oss.model.Options
import com.soy.common.oss.model.PutObjectResult
import com.soy.common.oss.model.UploadResultHandler
import software.amazon.awssdk.core.async.AsyncRequestBody
import software.amazon.awssdk.core.async.AsyncResponseTransformer
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectResponse
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectResponse
import software.amazon.awssdk.transfer.s3.model.CompletedUpload
import software.amazon.awssdk.transfer.s3.progress.TransferListener
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.channels.ReadableByteChannel
import java.nio.channels.WritableByteChannel
import java.nio.file.Path
import java.time.Duration
import java.util.function.BiFunction
import java.util.function.Consumer

abstract class OssClient(clientId: String?, protected val config: OssClientConfig) : AutoCloseable {
    protected val clientIdentifier: String = clientId?.takeIf { it.isNotBlank() } ?: cn.hutool.core.util.IdUtil.fastSimpleUUID()
    abstract fun isInitialized(): Boolean
    abstract fun initialize()
    abstract fun verifyConfig(action: (OssClientConfig) -> Boolean): Boolean
    abstract fun <T> doCustomUpload(body: AsyncRequestBody, request: Consumer<PutObjectRequest.Builder>, listeners: Collection<TransferListener>?, handler: BiFunction<CompletedUpload?, Throwable?, T>): T
    abstract fun <T> doCustomDownload(request: Consumer<GetObjectRequest.Builder>, transformer: AsyncResponseTransformer<GetObjectResponse, T>, listeners: Collection<TransferListener>?): T

    fun clientId(): String = clientIdentifier
    fun config(): OssClientConfig = config.copy()
    fun verifyConfig(other: OssClientConfig): Boolean = verifyConfig { it == other }
    fun buildPathKey(fileName: String?): String = buildPathKey(null, fileName)
    fun buildPathKey(businessPrefix: String?, fileName: String?): String {
        val prefix = listOf(config.prefix, businessPrefix).filterNot { it.isNullOrBlank() }
            .joinToString("/") { it!!.trim().trim('/') }
        val suffix = fileName?.substringAfterLast('.', "")?.takeIf { it.isNotEmpty() }?.let { ".$it" } ?: ""
        val date = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy/MM/dd"))
        return listOf(prefix, date, IdUtil.fastSimpleUUID()).filter { it.isNotBlank() }.joinToString("/") + suffix
    }

    private fun defaultBucket(): String = config.bucket?.takeIf { it.isNotBlank() }
        ?: throw com.soy.common.oss.exception.S3StorageException.form("bucket is not configured.")

    fun <T> doCustomUpload(body: AsyncRequestBody, request: Consumer<PutObjectRequest.Builder>, handler: UploadResultHandler<T>): T =
        doCustomUpload(body, request, null, handler)

    fun doCustomUpload(body: AsyncRequestBody, request: Consumer<PutObjectRequest.Builder>, listeners: Collection<TransferListener>?): HandleAsyncResult<PutObjectResponse> =
        doCustomUpload(body, request, listeners) { result, error -> HandleAsyncResult(result?.response(), error) }

    fun doCustomUpload(body: AsyncRequestBody, request: Consumer<PutObjectRequest.Builder>): HandleAsyncResult<PutObjectResponse> =
        doCustomUpload(body, request, null)

    abstract fun bucketUpload(bucket: String, key: String, body: AsyncRequestBody, options: Options): PutObjectResult
    fun bucketUpload(bucket: String, key: String, path: Path, options: Options = Options()) = bucketUpload(bucket, key, AsyncRequestBody.fromFile(path), options)
    fun bucketUpload(bucket: String, key: String, file: File, options: Options = Options()) = bucketUpload(bucket, key, file.toPath(), options)
    fun bucketUpload(bucket: String, key: String, file: RandomAccessFile, options: Options = Options()): PutObjectResult {
        options.length = file.length()
        return bucketUpload(bucket, key, file.channel, file.length(), options)
    }
    fun bucketUpload(bucket: String, key: String, channel: ReadableByteChannel, contentLength: Long, options: Options = Options()): PutObjectResult =
        bucketUpload(bucket, key, java.nio.channels.Channels.newInputStream(channel), contentLength, options)
    fun bucketUpload(bucket: String, key: String, input: InputStream, contentLength: Long, options: Options = Options()): PutObjectResult {
        val temp = java.nio.file.Files.createTempFile("soy-oss-upload-", ".tmp")
        return try {
            input.use { java.nio.file.Files.newOutputStream(temp).use { out -> it.transferTo(out) } }
            bucketUpload(bucket, key, temp, options.apply { length = java.nio.file.Files.size(temp) })
        } finally {
            java.nio.file.Files.deleteIfExists(temp)
        }
    }
    fun bucketUpload(bucket: String, key: String, data: ByteArray, options: Options = Options()): PutObjectResult =
        bucketUpload(bucket, key, AsyncRequestBody.fromBytes(data), options.apply { length = data.size.toLong() })

    abstract fun bucketDownload(bucket: String, key: String, subscriber: OutputStreamDownloadSubscriber): GetObjectResult
    abstract fun <T> bucketDownload(bucket: String, key: String, transformer: DownloadTransformer<T>): T
    fun bucketDownload(bucket: String, key: String, path: Path): GetObjectResult = java.nio.file.Files.newOutputStream(path).use { bucketDownload(bucket, key, it) }
    fun bucketDownload(bucket: String, key: String, file: File): GetObjectResult = bucketDownload(bucket, key, file.toPath())
    fun bucketDownload(bucket: String, key: String, file: RandomAccessFile): GetObjectResult = bucketDownload(bucket, key, file.channel)
    fun bucketDownload(bucket: String, key: String, channel: WritableByteChannel): GetObjectResult = bucketDownload(bucket, key, OutputStreamDownloadSubscriber.create(channel))
    fun bucketDownload(bucket: String, key: String, out: OutputStream): GetObjectResult = bucketDownload(bucket, key, OutputStreamDownloadSubscriber.create(out))

    abstract fun bucketDelete(bucket: String, key: String): Boolean
    abstract fun bucketPresignGetUrl(bucket: String, key: String, expiredTime: Duration): String
    abstract fun bucketPresignPutUrl(bucket: String, key: String, expiredTime: Duration, metadata: Map<String, String>?): String

    fun upload(key: String, path: Path, options: Options = Options()) = bucketUpload(defaultBucket(), key, path, options)
    fun upload(key: String, file: File, options: Options = Options()) = bucketUpload(defaultBucket(), key, file, options)
    fun upload(key: String, file: RandomAccessFile, options: Options = Options()) = bucketUpload(defaultBucket(), key, file, options)
    fun upload(key: String, channel: ReadableByteChannel, contentLength: Long, options: Options = Options()) = bucketUpload(defaultBucket(), key, channel, contentLength, options)
    fun upload(key: String, input: InputStream, contentLength: Long, options: Options = Options()) = bucketUpload(defaultBucket(), key, input, contentLength, options)
    fun upload(key: String, data: ByteArray, options: Options = Options()) = bucketUpload(defaultBucket(), key, data, options)
    fun download(key: String, subscriber: OutputStreamDownloadSubscriber) = bucketDownload(defaultBucket(), key, subscriber)
    fun <T> download(key: String, transformer: DownloadTransformer<T>): T = bucketDownload(defaultBucket(), key, transformer)
    fun download(key: String, path: Path) = bucketDownload(defaultBucket(), key, path)
    fun download(key: String, file: File) = bucketDownload(defaultBucket(), key, file)
    fun download(key: String, file: RandomAccessFile) = bucketDownload(defaultBucket(), key, file)
    fun download(key: String, channel: WritableByteChannel) = bucketDownload(defaultBucket(), key, channel)
    fun download(key: String, out: OutputStream) = bucketDownload(defaultBucket(), key, out)
    fun delete(key: String): Boolean = bucketDelete(defaultBucket(), key)
    fun presignGetUrl(key: String, expiredTime: Duration): String = bucketPresignGetUrl(defaultBucket(), key, expiredTime)
    fun presignPutUrl(key: String, expiredTime: Duration, metadata: Map<String, String>? = null): String = bucketPresignPutUrl(defaultBucket(), key, expiredTime, metadata)
}
