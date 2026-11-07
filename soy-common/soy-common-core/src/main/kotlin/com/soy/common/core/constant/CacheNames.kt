package com.soy.common.core.constant

/**
 * 缓存组名称常量（对齐 RuoYi CacheNames）。
 *
 * RuoYi 原 key 格式为 cacheNames#ttl#maxIdleTime#maxSize#local，
 * 实际 Redis key 为 '#' 前的名称 + ':' + 业务 key（如 sys_config:sys.index.sideTheme）。
 * 本项目直接用 RedisUtils 管理缓存，TTL 在写入处显式指定，常量仅保留名称部分以对齐监控页 key 命名。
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

    /** 角色自定义权限 */
    const val SYS_ROLE_CUSTOM = "sys_role_custom"

    /** 部门及以下权限 */
    const val SYS_DEPT_AND_CHILD = "sys_dept_and_child"

    /** 在线用户 */
    const val ONLINE_TOKEN_KEY = "online_tokens:"

    /** 登录账户密码错误次数 redis key */
    const val PWD_ERR_CNT_KEY = "pwd_err_cnt:"
}