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
import com.soy.common.push.dto.PushDTO
import com.soy.system.api.domain.PostDTO
import com.soy.system.api.domain.RoleDTO
import com.soy.system.api.model.LoginBody
import com.soy.system.api.model.LoginUser
import com.soy.system.api.model.PasswordLoginBody
import com.soy.system.api.domain.PushPayloadDTO
import com.soy.system.domain.SysClient
import com.soy.system.domain.SysConfig
import com.soy.system.domain.SysDictData
import com.soy.system.domain.SysDictType
import com.soy.system.domain.SysLoginInfo
import com.soy.system.domain.SysMenu
import com.soy.system.domain.SysNotice
import com.soy.system.domain.SysOperLog
import com.soy.system.domain.SysPost
import com.soy.system.domain.bo.SysConfigBo
import com.soy.system.domain.bo.SysDeptBo
import com.soy.system.domain.bo.SysDictDataBo
import com.soy.system.domain.bo.SysDictTypeBo
import com.soy.system.domain.bo.SysLoginInfoBo
import com.soy.system.domain.bo.SysNoticeBo
import com.soy.system.domain.bo.SysOperLogBo
import com.soy.system.domain.bo.SysPostBo
import com.soy.system.domain.bo.SysUserProfileBo
import com.soy.system.domain.vo.CacheListInfoVo
import com.soy.system.domain.vo.MetaVo
import com.soy.system.domain.vo.RouterVo
import com.soy.system.domain.vo.SysConfigVo
import com.soy.system.domain.vo.SysDeptVo
import com.soy.system.domain.vo.SysDictDataVo
import com.soy.system.domain.vo.SysDictTypeVo
import com.soy.system.domain.vo.SysLoginInfoVo
import com.soy.system.domain.vo.SysNoticeVo
import com.soy.system.domain.vo.SysOperLogVo
import com.soy.system.domain.vo.SysPostVo
import com.soy.system.domain.vo.SysRoleVo
import com.soy.system.domain.vo.SysUserOnlineVo
import com.soy.system.domain.vo.SysUserVo
import com.soy.system.domain.vo.UserInfoVo
import com.soy.system.domain.vo.ProfileUserVo
import com.soy.system.domain.vo.SysRoleMenuPermVo
import io.quarkus.runtime.annotations.RegisterForReflection

@RegisterForReflection(
    targets = [
        R::class, PageResult::class, LoginUser::class, RoleDTO::class, PostDTO::class,
        PushDTO::class, PushPayloadDTO::class,
        BaseEntity::class, PageQuery::class, SysDictType::class, SysOperLog::class, OperLogEvent::class,
        XssValidator::class, CaptchaResource.CaptchaVo::class,
        LoginVo::class, LoginBody::class, PasswordLoginBody::class, LoginInfoEvent::class,
        SysClient::class, SysPost::class, SysLoginInfo::class, SysRoleMenuPermVo::class,
        SysMenu::class, RouterVo::class, MetaVo::class, SysUserVo::class, SysRoleVo::class, UserInfoVo::class,
        ProfileUserVo::class, SysUserProfileBo::class,
        SysProfileResource.ProfileVo::class, SysProfileResource.SysUserPasswordBo::class,
        SysConfig::class, SysConfigBo::class, SysConfigVo::class,
        SysDictData::class, SysDictTypeBo::class, SysDictDataBo::class, SysDictTypeVo::class, SysDictDataVo::class,
        SysPostBo::class, SysPostVo::class,
        SysNotice::class, SysNoticeBo::class, SysNoticeVo::class,
        SysOperLogBo::class, SysOperLogVo::class,
        SysLoginInfoBo::class, SysLoginInfoVo::class,
        SysUserOnlineVo::class, CacheListInfoVo::class,
        SysDeptBo::class, SysDeptVo::class,
    ]
)
class NativeReflectionConfig