package com.soy.system.service.impl

import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.utils.StringUtils
import com.soy.system.domain.SysSocial
import com.soy.system.domain.bo.SysSocialBo
import com.soy.system.domain.vo.SysSocialVo
import com.soy.system.mapper.SysSocialMapper
import com.soy.system.service.ISysSocialService
import jakarta.enterprise.context.ApplicationScoped

/**
 * 社会化关系Service业务层处理
 */
@ApplicationScoped
class SysSocialServiceImpl(
    private val socialMapper: SysSocialMapper,
    private val objectMapper: ObjectMapper,
) : ISysSocialService {


    /**
     * 查询社会化关系
     */
    override fun queryById(id: String): SysSocialVo? {
        return socialMapper.selectVoById(id)
    }

    /**
     * 授权列表
     */
    override fun queryList(bo: SysSocialBo): List<SysSocialVo> {
        return socialMapper.selectVoList(KtQueryWrapper(SysSocial::class.java)
            .eq(bo.userId != null, SysSocial::userId, bo.userId)
            .eq(StringUtils.isNotEmpty(bo.authId), SysSocial::authId, bo.authId)
            .eq(StringUtils.isNotEmpty(bo.source), SysSocial::source, bo.source))
    }

    /**
     * 按用户主键查询其绑定的社会化授权列表。
     */
    override fun queryListByUserId(userId: Long): List<SysSocialVo> {
        return socialMapper.selectVoList(KtQueryWrapper(SysSocial::class.java).eq(SysSocial::userId, userId))
    }


    /**
     * 新增社会化关系
     */
    override fun insertByBo(bo: SysSocialBo): Boolean {
        val add: SysSocial = objectMapper.convertValue(bo, SysSocial::class.java)
        validEntityBeforeSave(add)
        val flag = socialMapper.insert(add) > 0
        if (flag) {
            if (add != null) {
                bo.id = add.id
            } else {
                return false
            }
        }
        return flag
    }

    /**
     * 更新社会化关系
     */
    override fun updateByBo(bo: SysSocialBo): Boolean {
        val update: SysSocial = objectMapper.convertValue(bo, SysSocial::class.java)
        validEntityBeforeSave(update)
        return socialMapper.updateById(update) > 0
    }

    /**
     * 保存前的数据校验
     */
    private fun validEntityBeforeSave(entity: SysSocial) {
        //TODO 做一些数据校验,如唯一约束
    }


    /**
     * 删除社会化关系
     */
    override fun deleteWithValidById(id: Long): Boolean {
        return socialMapper.deleteById(id) > 0
    }


    /**
     * 根据 authId 查询用户信息
     */
    override fun selectByAuthId(authId: String): List<SysSocialVo> {
        return socialMapper.selectVoList(KtQueryWrapper(SysSocial::class.java).eq(SysSocial::authId, authId))
    }
}
