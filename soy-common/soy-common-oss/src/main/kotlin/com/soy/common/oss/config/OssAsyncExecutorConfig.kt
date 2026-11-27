package com.soy.common.oss.config

import java.io.Serializable

data class OssAsyncExecutorConfig(
    val enabledVirtualThread: Boolean = true,
    val corePoolSize: Int = Runtime.getRuntime().availableProcessors(),
) : Config<OssAsyncExecutorConfig, OssAsyncExecutorConfig.Builder>, Serializable {
    override fun copy(): OssAsyncExecutorConfig = copy(enabledVirtualThread, corePoolSize)

    override fun toBuilder(): Builder = Builder().enabledVirtualThread(enabledVirtualThread).corePoolSize(corePoolSize)

    class Builder {
        private var enabledVirtualThread: Boolean = true
        private var corePoolSize: Int = Runtime.getRuntime().availableProcessors()
        fun enabledVirtualThread(value: Boolean) = apply { enabledVirtualThread = value }
        fun corePoolSize(value: Int) = apply { corePoolSize = value }
        fun build() = OssAsyncExecutorConfig(enabledVirtualThread, corePoolSize)
    }

    companion object {
        val DEFAULT = OssAsyncExecutorConfig()

        @JvmStatic
        fun builder(): Builder = Builder()
    }
}
