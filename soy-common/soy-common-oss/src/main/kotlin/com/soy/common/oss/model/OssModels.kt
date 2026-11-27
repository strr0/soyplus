package com.soy.common.oss.model

import software.amazon.awssdk.transfer.s3.progress.TransferListener
import java.util.function.BiFunction

class Options(
    var length: Long? = null,
    var md5Digest: String? = null,
    var contentType: String? = null,
    var metadata: MutableMap<String, String>? = null,
    var transferListeners: MutableCollection<TransferListener>? = null,
) {
    fun addMetadataItem(key: String, value: String) = apply {
        metadata = (metadata ?: mutableMapOf()).also { it[key] = value }
    }

    fun addTransferListener(listener: TransferListener) = apply {
        transferListeners = (transferListeners ?: mutableListOf()).also { it.add(listener) }
    }

    companion object {
        @JvmStatic
        fun builder(): Options = Options()
    }
}

data class PutObjectResult(val url: String, val key: String, val eTag: String, val size: Long)

data class GetObjectResult(
    val key: String,
    val eTag: String?,
    val lastModified: java.time.LocalDateTime?,
    val size: Long,
    val contentType: String?,
    val contentDisposition: String?,
    val contentRange: String?,
    val contentEncoding: String?,
    val contentLanguage: String?,
    val metadata: Map<String, String>?,
)

data class HandleAsyncResult<T>(val result: T?, val error: Throwable?) {
    fun isSuccess(): Boolean = error == null
    fun isFailure(): Boolean = error != null
}

typealias DownloadTransformer<T> = BiFunction<GetObjectResult, java.io.InputStream, T>
typealias UploadResultHandler<T> = BiFunction<software.amazon.awssdk.transfer.s3.model.CompletedUpload?, Throwable?, T>
