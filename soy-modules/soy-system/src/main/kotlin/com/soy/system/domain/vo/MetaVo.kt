package com.soy.system.domain.vo

import com.soy.common.core.utils.StringUtils
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 路由显示信息
 */
@RegisterForReflection
data class MetaVo(
    /**
     * 设置该路由在侧边栏和面包屑中展示的名字
     */
    var title: String? = null,

    /**
     * 设置该路由的图标，对应路径src/assets/icons/svg
     */
    var icon: String? = null,

    /**
     * 设置为true，则不会被 <keep-alive>缓存
     */
    var noCache: Boolean? = null,

    /**
     * 内链地址（http(s)://开头）
     */
    var link: String? = null,

    /**
     * 激活菜单
     */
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