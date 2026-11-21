package com.soy.common.core.constant

/**
 * 缓存组名称常量，统一约定缓存名和缓存策略配置格式。
 */
object CacheNames {

    /** 系统配置 */
    const val SYS_CONFIG = "sys_config"

    /** 数据字典 */
    const val SYS_DICT = "sys_dict"

    /** 数据字典类型 */
    const val SYS_DICT_TYPE = "sys_dict_type"

    /** 客户端 */
    const val SYS_CLIENT = "sys_client"

    /** 用户账户 */
    const val SYS_USER_NAME = "sys_user_name"

    /** 用户昵称 */
    const val SYS_NICKNAME = "sys_nickname"

    /** 部门 */
    const val SYS_DEPT = "sys_dept"

    /** OSS内容 */
    const val SYS_OSS: String = "sys_oss"

    /** 角色自定义权限 */
    const val SYS_ROLE_CUSTOM = "sys_role_custom"

    /** 部门及以下权限 */
    const val SYS_DEPT_AND_CHILD = "sys_dept_and_child"

    /** OSS配置 */
    const val SYS_OSS_CONFIG: String = "sys_oss_config"

    /** 在线用户 */
    const val ONLINE_TOKEN_KEY = "online_tokens:"

    /** 登录账户密码错误次数 redis key */
    const val PWD_ERR_CNT_KEY = "pwd_err_cnt:"
}