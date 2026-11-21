//package com.soy.system.service.impl
//
//import cn.dev33.satoken.stp.StpUtil
//import cn.hutool.core.util.ArrayUtil
//import com.soy.common.satoken.utils.LoginHelper
//
///**
// * 脱敏服务
// * 默认管理员不过滤
// * 需自行根据业务重写实现
// */
//class SysSensitiveServiceImpl : SensitiveService {
//    /**
//     * 是否脱敏
//     */
//    override fun isSensitive(roleKey: Array<String?>, perms: Array<String?>): Boolean {
//        if (!LoginHelper.isLogin()) {
//            return true
//        }
//        val roleExist = ArrayUtil.isNotEmpty<String?>(roleKey)
//        val permsExist = ArrayUtil.isNotEmpty<String?>(perms)
//        if (roleExist && permsExist) {
//            if (StpUtil.hasRoleOr(*roleKey) && StpUtil.hasPermissionOr(*perms)) {
//                return false
//            }
//        } else if (roleExist && StpUtil.hasRoleOr(*roleKey)) {
//            return false
//        } else if (permsExist && StpUtil.hasPermissionOr(*perms)) {
//            return false
//        }
//
//        return !LoginHelper.isSuperAdmin()
//    }
//}
