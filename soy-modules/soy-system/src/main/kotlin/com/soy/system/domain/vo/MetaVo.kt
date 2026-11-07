package com.soy.system.domain.vo

import com.soy.common.core.utils.StringUtils
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 路由显示信息（对齐 RuoYi MetaVo）。
 */
@RegisterForReflection
data class MetaVo(
    var title: String? = null,
    var icon: String? = null,
    var noCache: Boolean? = null,
    var link: String? = null,
    var activeMenu: String? = null,
) {
    companion object {
        /**
         * 构造带缓存配置、内链地址与激活菜单的路由显示信息：
         * link 仅在 http(s) 链接时保留，activeMenu 仅在以 "/" 开头时保留。
         */
        @JvmStatic
        fun of(title: String?, icon: String?, noCache: Boolean?, link: String?, activeMenu: String?): MetaVo =
            MetaVo(
                title = title,
                icon = icon,
                noCache = noCache,
                link = link.takeIf { StringUtils.ishttp(it) },
                activeMenu = activeMenu.takeIf { StringUtils.startWithAnyIgnoreCase(it, "/") },
            )
    }
}