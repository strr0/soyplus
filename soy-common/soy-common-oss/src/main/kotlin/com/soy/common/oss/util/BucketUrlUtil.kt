package com.soy.common.oss.util


object BucketUrlUtil {
    const val HTTP_PROTOCOL_HEADER = "http://"
    const val HTTPS_PROTOCOL_HEADER = "https://"
    const val EMPTY_STRING = ""

    @JvmStatic
    fun rebuildUrlHeader(isHttps: Boolean, base: String): String =
        (if (isHttps) HTTPS_PROTOCOL_HEADER else HTTP_PROTOCOL_HEADER) + removeHttpProtocolHeader(base)

    @JvmStatic
    fun getPathStyleBucketUrl(isHttps: Boolean, base: String, bucketName: String): String =
        "${if (isHttps) HTTPS_PROTOCOL_HEADER else HTTP_PROTOCOL_HEADER}${removeHttpProtocolHeader(base).trimEnd('/')}/$bucketName"

    @JvmStatic
    fun getSiteStyleBucketUrl(isHttps: Boolean, base: String, bucketName: String): String =
        "${if (isHttps) HTTPS_PROTOCOL_HEADER else HTTP_PROTOCOL_HEADER}$bucketName.${removeHttpProtocolHeader(base).trimEnd('/')}"

    @JvmStatic
    fun removeHttpProtocolHeader(url: String): String = when {
        url.startsWith(HTTPS_PROTOCOL_HEADER, true) -> url.substring(HTTPS_PROTOCOL_HEADER.length)
        url.startsWith(HTTP_PROTOCOL_HEADER, true) -> url.substring(HTTP_PROTOCOL_HEADER.length)
        else -> url
    }
}
