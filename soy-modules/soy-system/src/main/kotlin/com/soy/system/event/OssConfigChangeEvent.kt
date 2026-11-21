package com.soy.system.event

/**
 * OSS 配置变更事件。
 */
@JvmRecord
data class OssConfigChangeEvent(
    val configKey: String,
    val oldConfigKey: String?,
    val configJson: String?,
    val defaultConfig: Boolean
) {
    companion object {
        /**
         * 创建保存 OSS 配置后的变更事件。
         */
        fun save(configKey: String, oldConfigKey: String?, configJson: String?): OssConfigChangeEvent {
            return OssConfigChangeEvent(configKey, oldConfigKey, configJson, false)
        }

        /**
         * 创建删除 OSS 配置后的变更事件。
         */
        fun remove(configKey: String): OssConfigChangeEvent {
            return OssConfigChangeEvent(configKey, null, null, false)
        }

        /**
         * 创建切换默认 OSS 配置后的变更事件。
         */
        fun useDefault(configKey: String): OssConfigChangeEvent {
            return OssConfigChangeEvent(configKey, null, null, true)
        }
    }
}
