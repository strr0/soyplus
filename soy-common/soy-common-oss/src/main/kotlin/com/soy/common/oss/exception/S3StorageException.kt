package com.soy.common.oss.exception

class S3StorageException(message: String?, cause: Throwable? = null) : RuntimeException(message, cause) {
    companion object {
        @JvmStatic
        fun form(message: String?): S3StorageException = S3StorageException(message)

        @JvmStatic
        fun form(message: String?, cause: Throwable?): S3StorageException = S3StorageException(message, cause)

        @JvmStatic
        fun form(cause: Throwable): S3StorageException = S3StorageException(cause.message, cause)
    }
}
