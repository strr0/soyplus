package com.soy.system.api

import com.soy.system.api.domain.OssDTO

/**
 * 通用 OSS服务
 */
interface OssService {
    /**
     * 通过ossId查询对应的url
     */
    fun selectUrlByIds(ossIds: String): String

    /**
     * 通过ossId查询列表
     */
    fun selectByIds(ossIds: String): List<OssDTO>
}
