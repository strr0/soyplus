package com.soy.system.domain

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.fasterxml.jackson.annotation.JsonProperty
import com.soy.common.core.constant.Constants
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.utils.StringUtils
import com.soy.common.mybatis.core.domain.BaseEntity
import io.quarkus.runtime.annotations.RegisterForReflection

/**
 * 菜单权限表 sys_menu
 */
@RegisterForReflection
@TableName("sys_menu")
class SysMenu(
    /**
     * 菜单ID
     */
    @TableId(value = "menu_id", type = IdType.ASSIGN_ID)
    var menuId: Long? = null,

    /**
     * 菜单名称
     */
    @TableField("menu_name")
    var menuName: String = "",

    /**
     * 父菜单ID
     */
    @TableField("parent_id")
    var parentId: Long = 0,

    /**
     * 显示顺序
     */
    @TableField("order_num")
    var orderNum: Int = 0,

    /**
     * 路由地址
     */
    var path: String? = null,

    /**
     * 组件路径
     */
    var component: String? = null,

    /**
     * 路由参数
     */
    @TableField("query_param")
    var queryParam: String? = null,

    /**
     * 是否为外链（Y是 N否）
     */
    @TableField("is_frame")
    @field:JsonProperty("isFrame")
    @get:JsonProperty("isFrame")
    var frame: String = "1",

    /**
     * 是否缓存（Y缓存 N不缓存）
     */
    @TableField("is_cache")
    @field:JsonProperty("isCache")
    @get:JsonProperty("isCache")
    var cache: String = "0",

    /**
     * 类型（M目录 C菜单 F按钮）
     */
    @TableField("menu_type")
    var menuType: String = "M",

    /**
     * 显示状态（0显示 1隐藏）
     */
    var visible: String = "0",

    /**
     * 菜单状态（0正常 1停用）
     */
    var status: String = "0",

    /**
     * 权限字符串
     */
    var perms: String? = null,

    /**
     * 菜单图标
     */
    var icon: String? = null,

    /**
     * 激活菜单路径
     */
    @TableField("active_menu")
    var activeMenu: String? = null,

    /**
     * 扩展字段
     */
    var ext: String? = null,

    /**
     * 备注
     */
    var remark: String? = null,

    /**
     * 子菜单
     */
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