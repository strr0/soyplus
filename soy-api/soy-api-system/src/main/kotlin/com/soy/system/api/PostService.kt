package com.soy.system.api

/**
 * 通用 岗位服务
 */
interface PostService {
    /**
     * 根据岗位 ID 列表查询岗位名称映射关系
     */
    fun selectPostNamesByIds(postIds: List<Long>): Map<Long, String>
}
