package com.soy.common.oss.config

import com.soy.common.oss.enums.AccessPolicy
import java.io.Serializable

data class AccessControlPolicyConfig(
    val enabled: Boolean = false,
    val accessPolicy: AccessPolicy? = AccessPolicy.PUBLIC_READ_WRITE,
) : Config<AccessControlPolicyConfig, AccessControlPolicyConfig.Builder>, Serializable {
    fun policy(): AccessPolicy = accessPolicy ?: AccessPolicy.PUBLIC_READ_WRITE

    override fun copy(): AccessControlPolicyConfig = copy(enabled = enabled, accessPolicy = policy())

    override fun toBuilder(): Builder = Builder().enabled(enabled).accessPolicy(policy())

    class Builder {
        private var enabled: Boolean = false
        private var accessPolicy: AccessPolicy = AccessPolicy.PUBLIC_READ_WRITE
        fun enabled(value: Boolean) = apply { enabled = value }
        fun accessPolicy(value: AccessPolicy?) = apply { accessPolicy = value ?: AccessPolicy.PUBLIC_READ_WRITE }
        fun build() = AccessControlPolicyConfig(enabled, accessPolicy)
    }

    companion object {
        val DEFAULT = AccessControlPolicyConfig()

        @JvmStatic
        fun builder(): Builder = Builder()
    }
}
