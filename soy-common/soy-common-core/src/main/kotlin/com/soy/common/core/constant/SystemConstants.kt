package com.soy.common.core.constant

/**
 * 系统常量信息（对齐 RuoYi SystemConstants）。
 */
object SystemConstants {

    /** 正常状态 */
    const val NORMAL = "0"

    /** 异常状态 */
    const val DISABLE = "1"

    /** 是 */
    const val YES = "Y"

    /** 否 */
    const val NO = "N"

    /** 菜单类型（目录） */
    const val TYPE_DIR = "M"

    /** 菜单类型（菜单） */
    const val TYPE_MENU = "C"

    /** 菜单类型（按钮） */
    const val TYPE_BUTTON = "F"

    /** Layout组件标识 */
    const val LAYOUT = "Layout"

    /** ParentView组件标识 */
    const val PARENT_VIEW = "ParentView"

    /** InnerLink组件标识 */
    const val INNER_LINK = "InnerLink"

    /** 超级管理员用户ID */
    const val SUPER_ADMIN_USER_ID = 1761100000000000001L

    /** 超级管理员角色ID */
    const val SUPER_ADMIN_ROLE_ID = 1761300000000000001L

    /** 超级管理员角色 roleKey */
    const val SUPER_ADMIN_ROLE_KEY = "superadmin"

    /** 根部门祖级列表 */
    const val ROOT_DEPT_ANCESTORS = "0"

    /** 默认部门 ID */
    const val DEFAULT_DEPT_ID = 1761000000000000100L

    /** 排除敏感属性字段 */
    @JvmField
    val EXCLUDE_PROPERTIES = arrayOf("password", "oldPassword", "newPassword", "confirmPassword")
}