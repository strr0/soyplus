package com.soy.common.oss.properties

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
class OssProperties {
    var endpoint: String? = null
    var domainUrl: String? = null
    var prefix: String? = null
    var accessKey: String? = null
    var secretKey: String? = null
    var bucketName: String? = null
    var region: String? = null
    var isHttps: String? = null
    var accessPolicy: String? = null
}
