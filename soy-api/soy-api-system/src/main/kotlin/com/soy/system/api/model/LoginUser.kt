package com.soy.system.api.model

import com.soy.system.api.domain.PostDTO
import com.soy.system.api.domain.RoleDTO
import java.io.Serializable

/**
 * 登录用户上下文对象，保存当前会话的身份、权限和终端信息（对齐 RuoYi LoginUser）。
 *
 * 保持 open（非 final）：sa-token Redis dao 使用 Jackson DefaultTyping.NON_FINAL，
 * final 类不会携带类型信息，反序列化将退化为 LinkedHashMap。
 */
open class LoginUser(
    var userId: Long? = null,
    var deptId: Long? = null,
    var deptCategory: String? = null,
    var deptName: String? = null,
    /** 用户唯一标识 */
    var token: String? = null,
    var userType: String? = null,
    var loginTime: Long? = null,
    var expireTime: Long? = null,
    var ipaddr: String? = null,
    var loginLocation: String? = null,
    var browser: String? = null,
    var os: String? = null,
    /** 菜单权限 */
    var menuPermission: Set<String>? = null,
    /** 角色权限 */
    var rolePermission: Set<String>? = null,
    var username: String? = null,
    var nickname: String? = null,
    var roles: List<RoleDTO>? = null,
    /** 数据权限角色映射 key 为权限码 value 为可参与数据权限计算的角色ID列表 */
    var dataScopeRoleMap: Map<String, List<Long>>? = null,
    var posts: List<PostDTO>? = null,
    /** 数据权限 当前角色ID */
    var roleId: Long? = null,
    var clientKey: String? = null,
    var deviceType: String? = null,
) : Serializable {

    /**
     * 获取 Sa-Token 使用的登录标识（userType-userId）。
     */
    fun getLoginId(): String {
        val type = userType ?: throw IllegalArgumentException("用户类型不能为空")
        val id = userId ?: throw IllegalArgumentException("用户ID不能为空")
        return type + LOGIN_ID_SEPARATOR + id
    }

    companion object {
        private const val serialVersionUID = 1L

        /**
         * 登录标识分隔符。不使用冒号：Sa-Token 1.46.0 起默认禁止 loginId 包含冒号。
         */
        const val LOGIN_ID_SEPARATOR = "-"
    }
}