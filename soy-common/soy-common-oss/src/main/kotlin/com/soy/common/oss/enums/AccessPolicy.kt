package com.soy.common.oss.enums

import com.soy.common.oss.exception.S3StorageException
import software.amazon.awssdk.services.s3.model.BucketCannedACL
import software.amazon.awssdk.services.s3.model.ObjectCannedACL

enum class AccessPolicy(val type: Int, val bucketAcl: BucketCannedACL, val objectAcl: ObjectCannedACL) {
    PRIVATE(0, BucketCannedACL.PRIVATE, ObjectCannedACL.PRIVATE),
    PUBLIC_READ_WRITE(1, BucketCannedACL.PUBLIC_READ_WRITE, ObjectCannedACL.PUBLIC_READ_WRITE),
    PUBLIC_READ(2, BucketCannedACL.PUBLIC_READ, ObjectCannedACL.PUBLIC_READ);

    companion object {
        @JvmStatic
        fun formType(type: String): AccessPolicy =
            entries.firstOrNull { it.type.toString() == type } ?: throw S3StorageException.form("不支持的访问策略: $type")
    }
}
