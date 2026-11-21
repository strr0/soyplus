package com.soy.system.domain.bo

import com.soy.common.core.validate.AddGroup
import com.soy.common.core.validate.EditGroup
import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.validation.constraints.NotBlank

/**
 * 授权管理业务对象 sys_client
 */
@RegisterForReflection
class SysClientBo(
    /**
     * id
     */
    @field:NotBlank(message = "id不能为空", groups = [ EditGroup::class ])
    var id: Long? = null,

    /**
     * 客户端id
     */
    var clientId: String? = null,

    /**
     * 客户端key
     */
    @field:NotBlank(message = "客户端key不能为空", groups = [ AddGroup::class, EditGroup::class ])
    var clientKey: String? = null,

    /**
     * 客户端秘钥
     */
    @field:NotBlank(message = "客户端秘钥不能为空", groups = [ AddGroup::class, EditGroup::class ])
    var clientSecret: String? = null,

    /**
     * 授权类型
     */
    @field:NotBlank(message = "授权类型不能为空", groups = [ AddGroup::class, EditGroup::class ])
    var grantTypeList: List<String>? = null,

    /**
     * 授权类型
     */
    var grantType: String? = null,

    /**
     * 设备类型
     */
    var deviceType: String? = null,

    /**
     * 允许访问路径
     */
    var accessPath: String? = null,

    /**
     * 允许访问路径列表
     */
    var accessPathList: List<String>? = null,

    /**
     * IP白名单
     */
    var ipWhitelist: String? = null,

    /**
     * IP白名单列表
     */
    var ipWhitelistList: List<String>? = null,

    /**
     * token活跃超时时间
     */
    var activeTimeout: Long? = null,

    /**
     * token固定超时时间
     */
    var timeout: Long? = null,

    /**
     * 状态（0正常 1停用）
     */
    var status: String? = null,
)
