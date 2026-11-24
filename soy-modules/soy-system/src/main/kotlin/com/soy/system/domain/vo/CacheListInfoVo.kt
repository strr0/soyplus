package com.soy.system.domain.vo

import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
data class CacheListInfoVo(
    val info: Map<String, String>,
    val dbSize: Long,
    val commandStats: List<Map<String, String>>,
)
