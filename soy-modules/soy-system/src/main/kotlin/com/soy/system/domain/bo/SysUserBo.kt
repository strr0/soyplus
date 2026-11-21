package com.soy.system.domain.bo

import cn.hutool.core.lang.RegexPool
import com.soy.common.core.constant.SystemConstants
import com.soy.common.core.xss.Xss
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

/**
 * 用户信息业务对象 sys_user
 */
class SysUserBo(
    /**
     * 用户ID
     */
    var userId: Long? = null,

    /**
     * 部门ID
     */
    var deptId: Long? = null,

    /**
     * 用户账号
     */
    @field:Xss(message = "用户账号不能包含脚本字符")
    @field:NotBlank(message = "用户账号不能为空")
    @field:Size(min = 2, max = 30, message = "用户账号长度必须在{min}到{max}个字符之间")
    var userName: String? = null,

    /**
     * 用户昵称
     */
    @field:Xss(message = "用户昵称不能包含脚本字符")
    @field:NotBlank(message = "用户昵称不能为空")
    @field:Size(min = 0, max = 30, message = "用户昵称长度不能超过{max}个字符")
    var nickName: String? = null,

    /**
     * 用户类型（sys_user系统用户）
     */
    var userType: String? = null,

    /**
     * 用户邮箱
     */
    @field:Email(message = "邮箱格式不正确")
    @field:Size(min = 0, max = 50, message = "邮箱长度不能超过{max}个字符")
    var email: String? = null,

    /**
     * 手机号码
     */
    @field:Pattern(regexp = RegexPool.MOBILE, message = "手机号格式不正确")
    var phoneNumber: String? = null,

    /**
     * 用户性别（0男 1女 2未知）
     */
    var gender: String? = null,

    /**
     * 头像 OSS ID
     */
    var avatar: Long? = null,

    /**
     * 密码
     */
    var password: String? = null,

    /**
     * 账号状态（0正常 1停用）
     */
    var status: String? = null,

    /**
     * 备注
     */
    var remark: String? = null,

    /**
     * 角色组
     */
    @field:Size(min = 1, message = "用户角色不能为空")
    var roleIds: Array<Long>? = null,

    /**
     * 岗位组
     */
    var postIds: Array<Long>? = arrayOf(),

    /**
     * 数据权限 当前角色ID
     */
    var roleId: Long? = null,

    /**
     * 用户ID
     */
    var userIds: String? = null,

    /**
     * 排除不查询的用户(工作流用)
     */
    var excludeUserIds: String? = null,

    /**
     * 创建者
     */
    var createBy: Long? = null,

    /**
     * 更新者
     */
    var updateBy: Long? = null,

    /**
     * 开始时间
     */
    var beginTime: String? = null,

    /**
     * 结束时间
     */
    var endTime: String? = null,
) {
    /**
     * 判断当前用户是否为超级管理员。
     *
     * @return true 是超级管理员 false 不是超级管理员
     */
    val isSuperAdmin: Boolean get() = SystemConstants.SUPER_ADMIN_USER_ID.equals(this.userId)
}
