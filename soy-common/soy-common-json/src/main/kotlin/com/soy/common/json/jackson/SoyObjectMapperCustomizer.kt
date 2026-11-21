package com.soy.common.json.jackson

import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.jackson.ObjectMapperCustomizer
import jakarta.inject.Singleton

@Singleton
open class SoyObjectMapperCustomizer : ObjectMapperCustomizer {

    override fun customize(mapper: ObjectMapper) {
        mapper.registerModule(SoyJacksonModule())
    }

    // Quarkus 生成的模块注册 customizer 优先级为 Integer.MIN_VALUE + 100（最后执行），
    // 其中的 JavaTimeModule 会覆盖本模块的 LocalDateTime 序列化/反序列化器，故须排在其后。
    override fun priority(): Int = Int.MIN_VALUE
}