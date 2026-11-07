package com.soy.system.domain.vo

import com.fasterxml.jackson.annotation.JsonInclude
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 路由配置信息（对齐 RuoYi RouterVo，NON_EMPTY 序列化）。
 */
@RegisterForReflection
@JsonInclude(JsonInclude.Include.NON_EMPTY)
data class RouterVo(
    var name: String? = null,
    var path: String? = null,
    var hidden: Boolean? = null,
    var redirect: String? = null,
    var component: String? = null,
    var query: String? = null,
    var ext: String? = null,
    var alwaysShow: Boolean? = null,
    var meta: MetaVo? = null,
    var children: List<RouterVo>? = null,
)