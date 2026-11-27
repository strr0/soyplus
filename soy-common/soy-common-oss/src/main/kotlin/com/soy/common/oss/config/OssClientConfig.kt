package com.soy.common.oss.config

import com.soy.common.core.utils.StringUtils
import com.soy.common.oss.constant.OssConstant
import com.soy.common.oss.enums.AccessPolicy
import com.soy.common.oss.exception.S3StorageException
import com.soy.common.oss.properties.OssProperties
import com.soy.common.oss.util.BucketUrlUtil
import software.amazon.awssdk.regions.Region
import java.io.Serializable

data class OssClientConfig(
    val endpoint: String? = null,
    val domain: String? = null,
    val useHttps: Boolean = false,
    val usePathStyleAccess: Boolean = true,
    val accessKey: String? = null,
    val secretKey: String? = null,
    val bucket: String? = null,
    val region: Region? = Region.US_EAST_1,
    val prefix: String? = null,
    val accessControlPolicyConfig: AccessControlPolicyConfig = AccessControlPolicyConfig.DEFAULT,
    val asyncExecutorConfig: OssAsyncExecutorConfig = OssAsyncExecutorConfig.DEFAULT,
) : Config<OssClientConfig, OssClientConfig.Builder>, Serializable {

    fun getEndpointUrl(): String = BucketUrlUtil.rebuildUrlHeader(useHttps, requiredEndpoint())

    fun getDomainUrl(): String = domain?.takeIf { StringUtils.isNotBlank(it) }
        ?.let { BucketUrlUtil.rebuildUrlHeader(useHttps, it.trim()) } ?: getEndpointUrl()

    fun getBucketUrl(): String = getBucketUrl(requiredBucket())

    fun getBucketUrl(bucket: String): String {
        if (bucket.isBlank()) throw S3StorageException.form("bucket is not configured.")
        if (!usePathStyleAccess && bucket == this.bucket && hasCustomDomain()) return getDomainUrl()
        val base = if (!usePathStyleAccess && hasCustomDomain()) requiredEndpoint() else accessBaseUrl()
        return if (usePathStyleAccess) BucketUrlUtil.getPathStyleBucketUrl(useHttps, base, bucket)
        else BucketUrlUtil.getSiteStyleBucketUrl(useHttps, base, bucket)
    }

    fun hasCustomDomain(): Boolean = domain?.let { StringUtils.isNotBlank(it) } == true

    private fun requiredEndpoint(): String = endpoint?.takeIf { it.isNotBlank() }
        ?: throw S3StorageException.form("endpoint is not configured.")

    private fun requiredBucket(): String = bucket?.takeIf { it.isNotBlank() }
        ?: throw S3StorageException.form("bucket is not configured.")

    private fun accessBaseUrl(): String = domain?.takeIf { StringUtils.isNotBlank(it) }?.trim() ?: requiredEndpoint()

    override fun copy(): OssClientConfig = copy(
        accessControlPolicyConfig = accessControlPolicyConfig.copy(),
        asyncExecutorConfig = asyncExecutorConfig.copy(),
    )

    override fun toBuilder(): Builder = Builder()
        .endpoint(endpoint).domain(domain).useHttps(useHttps).usePathStyleAccess(usePathStyleAccess)
        .accessKey(accessKey).secretKey(secretKey).bucket(bucket).region(region).prefix(prefix)
        .accessControlPolicyConfig(accessControlPolicyConfig).asyncExecutorConfig(asyncExecutorConfig)

    class Builder {
        private var endpoint: String? = null
        private var domain: String? = null
        private var useHttps = false
        private var usePathStyleAccess = true
        private var accessKey: String? = null
        private var secretKey: String? = null
        private var bucket: String? = null
        private var region: Region? = Region.US_EAST_1
        private var prefix: String? = null
        private var acl = AccessControlPolicyConfig.DEFAULT
        private var executor = OssAsyncExecutorConfig.DEFAULT

        fun endpoint(value: String?) = apply { endpoint = value }
        fun domain(value: String?) = apply { domain = value }
        fun useHttps(value: Boolean) = apply { useHttps = value }
        fun usePathStyleAccess(value: Boolean) = apply { usePathStyleAccess = value }
        fun accessKey(value: String?) = apply { accessKey = value }
        fun secretKey(value: String?) = apply { secretKey = value }
        fun bucket(value: String?) = apply { bucket = value }
        fun region(value: Region?) = apply { region = value }
        fun prefix(value: String?) = apply { prefix = value }
        fun accessControlPolicyConfig(value: AccessControlPolicyConfig) = apply { acl = value }
        fun asyncExecutorConfig(value: OssAsyncExecutorConfig) = apply { executor = value }
        fun build() = OssClientConfig(endpoint, domain, useHttps, usePathStyleAccess, accessKey, secretKey, bucket, region, prefix, acl, executor)
    }

    companion object {
        @JvmStatic
        fun builder(): Builder = Builder()

        @JvmStatic
        fun formProperties(properties: OssProperties): OssClientConfig = formPropertiesBuilder(properties).build()

        @JvmStatic
        fun formPropertiesBuilder(properties: OssProperties): Builder {
            val policy = properties.accessPolicy?.takeIf { StringUtils.isNotBlank(it) }
            return Builder()
                .endpoint(properties.endpoint)
                .domain(properties.domainUrl)
                .accessKey(properties.accessKey)
                .secretKey(properties.secretKey)
                .bucket(properties.bucketName)
                .region(properties.region?.takeIf { StringUtils.isNotBlank(it) }?.let(Region::of) ?: Region.US_EAST_1)
                .prefix(properties.prefix)
                .useHttps(properties.isHttps == "Y")
                .usePathStyleAccess(!OssConstant.CLOUD_SERVICE.any { properties.endpoint?.contains(it, true) == true })
                .accessControlPolicyConfig(
                    if (policy == null) AccessControlPolicyConfig.DEFAULT
                    else AccessControlPolicyConfig.builder().enabled(true).accessPolicy(AccessPolicy.formType(policy)).build()
                )
        }
    }
}
