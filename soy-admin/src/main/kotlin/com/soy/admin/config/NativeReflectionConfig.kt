package com.soy.admin.config

import com.soy.admin.web.resource.CaptchaResource
import com.soy.system.resource.SysProfileResource
import com.soy.admin.web.domain.vo.LoginVo
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.core.xss.XssValidator
import com.soy.common.log.event.LoginInfoEvent
import com.soy.common.log.event.OperLogEvent
import com.soy.common.mybatis.core.domain.BaseEntity
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.api.domain.PostDTO
import com.soy.system.api.domain.RoleDTO
import com.soy.system.api.model.LoginBody
import com.soy.system.api.model.LoginUser
import com.soy.system.api.model.PasswordLoginBody
import com.soy.system.domain.SysClient
import com.soy.system.domain.SysDictType
import com.soy.system.domain.SysLoginInfo
import com.soy.system.domain.SysMenu
import com.soy.system.domain.SysOperLog
import com.soy.system.domain.SysPost
import com.soy.system.domain.SysRoleMenuPerm
import com.soy.system.domain.bo.SysUserProfileBo
import com.soy.system.domain.vo.MetaVo
import com.soy.system.domain.vo.RouterVo
import com.soy.system.domain.vo.SysRoleVo
import com.soy.system.domain.vo.SysUserVo
import com.soy.system.domain.vo.UserInfoVo
import com.soy.system.domain.vo.ProfileUserVo
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection(
    targets = [
        R::class, PageResult::class, LoginUser::class, RoleDTO::class, PostDTO::class,
        BaseEntity::class, PageQuery::class, SysDictType::class, SysOperLog::class, OperLogEvent::class,
        XssValidator::class, CaptchaResource.CaptchaVo::class,
        LoginVo::class, LoginBody::class, PasswordLoginBody::class, LoginInfoEvent::class,
        SysClient::class, SysPost::class, SysLoginInfo::class, SysRoleMenuPerm::class,
        SysMenu::class, RouterVo::class, MetaVo::class, SysUserVo::class, SysRoleVo::class, UserInfoVo::class,
        ProfileUserVo::class, SysUserProfileBo::class,
        SysProfileResource.ProfileVo::class, SysProfileResource.SysUserPasswordBo::class,
    ]
)
class NativeReflectionConfig