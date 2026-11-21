package com.soy.system.domain.vo

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDateTime

/**
 * 菜单权限视图对象 sys_menu
 */
data class SysMenuVo(
    /**
     * 菜单ID
     */
    var menuId: Long? = null,

    /**
     * 菜单名称
     */
    var menuName: String? = null,

    /**
     * 父菜单ID
     */
    var parentId: Long? = null,

    /**
     * 显示顺序
     */
    var orderNum: Int? = null,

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
    var queryParam: String? = null,

    /**
     * 是否为外链（Y是 N否）
     */
    @field:JsonProperty("isFrame")
    @get:JsonProperty("isFrame")
    var isFrame: String? = null,

    /**
     * 是否缓存（Y缓存 N不缓存）
     */
    @field:JsonProperty("isCache")
    @get:JsonProperty("isCache")
    var isCache: String? = null,

    /**
     * 菜单类型（M目录 C菜单 F按钮）
     */
    var menuType: String? = null,

    /**
     * 显示状态（0显示 1隐藏）
     */
    var visible: String? = null,

    /**
     * 菜单状态（0正常 1停用）
     */
    var status: String? = null,

    /**
     * 权限标识
     */
    var perms: String? = null,

    /**
     * 菜单图标
     */
    var icon: String? = null,

    /**
     * 激活菜单路径
     */
    var activeMenu: String? = null,

    /**
     * 扩展字段
     */
    var ext: String? = null,

    /**
     * 创建部门
     */
    var createDept: Long? = null,

    /**
     * 备注
     */
    var remark: String? = null,

    /**
     * 创建时间
     */
    var createTime: LocalDateTime? = null,

    /**
     * 子菜单
     */
    var children: MutableList<SysMenuVo?> = ArrayList<SysMenuVo?>(),
)
