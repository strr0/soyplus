package com.soy.system.domain.bo

import com.fasterxml.jackson.annotation.JsonInclude
import com.fasterxml.jackson.annotation.JsonProperty
import com.soy.common.core.constant.RegexConstants
import com.soy.common.json.validate.JsonPattern
import com.soy.common.json.validate.JsonType
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/**
 * 菜单权限业务对象 sys_menu
 */
@RegisterForReflection
class SysMenuBo(
    /**
     * 菜单ID
     */
    var menuId: Long? = null,

    /**
     * 父菜单ID
     */
    var parentId: Long? = null,

    /**
     * 菜单名称
     */
    @field:NotBlank(message = "菜单名称不能为空")
    @field:Size(min = 0, max = 50, message = "菜单名称长度不能超过{max}个字符")
    var menuName: String? = null,

    /**
     * 显示顺序
     */
    @field:NotNull(message = "显示顺序不能为空")
    var orderNum: Int? = null,

    /**
     * 路由地址
     */
    @field:Size(min = 0, max = 200, message = "路由地址不能超过{max}个字符")
    var path: String? = null,

    /**
     * 组件路径
     */
    @field:Size(min = 0, max = 200, message = "组件路径不能超过{max}个字符")
    var component: String? = null,

    /**
     * 路由参数
     */
    @field:JsonPattern(type = JsonType.OBJECT, message = "路由参数必须符合JSON格式")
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
    @field:NotBlank(message = "菜单类型不能为空")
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
    @field:JsonInclude(JsonInclude.Include.NON_NULL)
    @field:Size(min = 0, max = 100, message = "权限标识长度不能超过{max}个字符")
    @field:Pattern(regexp = RegexConstants.PERMISSION_STRING, message = "权限标识必须符合 tool:build:list 格式")
    var perms: String? = null,

    /**
     * 菜单图标
     */
    var icon: String? = null,

    /**
     * 激活菜单路径
     */
    @field:Size(min = 0, max = 255, message = "激活菜单路径长度不能超过{max}个字符")
    var activeMenu: String? = null,

    /**
     * 扩展字段
     */
    @field:Size(min = 0, max = 2000, message = "扩展字段长度不能超过{max}个字符")
    var ext: String? = null,

    /**
     * 备注
     */
    var remark: String? = null,
)
