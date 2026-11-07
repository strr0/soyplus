package com.soy.common.core.enums

/**
 * 用户类型（对齐 RuoYi UserType）。
 */
enum class UserType(val userType: String) {

    /** 后台系统用户 */
    SYS_USER("sys_user"),

    /** 移动客户端用户 */
    APP_USER("app_user");

    companion object {

        /**
         * 根据字符串内容匹配用户类型。
         */
        @JvmStatic
        fun getUserType(str: String?): UserType {
            for (value in entries) {
                if (str != null && str.contains(value.userType)) {
                    return value
                }
            }
            throw RuntimeException("'UserType' not found By $str")
        }
    }
}