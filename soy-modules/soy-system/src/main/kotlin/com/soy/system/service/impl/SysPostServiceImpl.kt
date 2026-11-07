package com.soy.system.service.impl

import com.soy.system.domain.SysPost
import com.soy.system.mapper.SysPostMapper
import com.soy.system.service.ISysPostService
import jakarta.enterprise.context.ApplicationScoped

@ApplicationScoped
class SysPostServiceImpl(
    private val postMapper: SysPostMapper,
) : ISysPostService {

    override fun selectPostsByUserId(userId: Long): List<SysPost> {
        return postMapper.selectPostsByUserId(userId)
    }
}