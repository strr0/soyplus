package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.soy.common.core.constant.Constants
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection
@TableName("sys_menu")
class SysMenu(
    @TableId(value = "menu_id", type = IdType.ASSIGN_ID)
    var menuId: Long? = null,
    @TableField("menu_name")
    var menuName: String = "",
    @TableField("parent_id")
    var parentId: Long = 0,
    @TableField("order_num")
    var orderNum: Int = 0,
    var path: String? = null,
    var component: String? = null,
    @TableField("query_param")
    var queryParam: String? = null,
    @TableField("is_frame")
    var frame: String = "1",
    @TableField("is_cache")
    var cache: String = "0",
    @TableField("menu_type")
    var menuType: String = "M",
    var visible: String = "0",
    var status: String = "0",
    var perms: String? = null,
    var icon: String? = null,
    @TableField("active_menu")
    var activeMenu: String? = null,
    var ext: String? = null,
    var remark: String? = null,
    @TableField(exist = false)
    var children: List<SysMenu> = emptyList(),
) : BaseEntity() {

    /** 获取路由名称（path 首字母大写；一级菜单框架时为空）。 */
    fun getRouteName(): String {
        if (isMenuFrame()) {
            return ""
        }
        return StringUtils.capitalize(path) ?: ""
    }

    /** 获取路由地址。 */
    fun getRouterPath(): String? {
        var routerPath = path
        // 内链打开外网方式
        if (parentId != Constants.TOP_PARENT_ID && isInnerLink()) {
            routerPath = innerLinkReplaceEach(routerPath)
        }
        // 非外链并且是一级目录（类型为目录）
        if (parentId == Constants.TOP_PARENT_ID && SystemConstants.TYPE_DIR == menuType && SystemConstants.NO == frame) {
            routerPath = "/" + path
        } else if (isMenuFrame()) {
            // 非外链并且是一级菜单（类型为菜单）
            routerPath = "/"
        }
        return routerPath
    }

    /** 获取组件信息。 */
    fun getComponentInfo(): String {
        var component = SystemConstants.LAYOUT
        if (StringUtils.isNotEmpty(this.component) && !isMenuFrame()) {
            component = this.component!!
        } else if (StringUtils.isEmpty(this.component) && parentId != Constants.TOP_PARENT_ID && isInnerLink()) {
            component = SystemConstants.INNER_LINK
        } else if (StringUtils.isEmpty(this.component) && isParentView()) {
            component = SystemConstants.PARENT_VIEW
        }
        return component
    }

    /** 是否为菜单内部跳转（一级菜单且非外链）。 */
    fun isMenuFrame(): Boolean =
        parentId == Constants.TOP_PARENT_ID && SystemConstants.TYPE_MENU == menuType && frame == SystemConstants.NO

    /** 是否为内链组件（非外链且 path 为 http(s) 链接）。 */
    fun isInnerLink(): Boolean = frame == SystemConstants.NO && StringUtils.ishttp(path)

    /** 是否为 parent_view 组件（非一级目录）。 */
    fun isParentView(): Boolean = parentId != Constants.TOP_PARENT_ID && SystemConstants.TYPE_DIR == menuType

    companion object {
        /** 内链域名特殊字符替换。 */
        @JvmStatic
        fun innerLinkReplaceEach(path: String?): String? =
            StringUtils.replaceEach(
                path,
                arrayOf(Constants.HTTP, Constants.HTTPS, Constants.WWW, ".", StringUtils.COLON),
                arrayOf("", "", "", "/", "/"),
            )
    }
}