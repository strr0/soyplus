package com.soy.system.service

import com.soy.system.domain.SysPost

interface ISysPostService {
    fun selectPostsByUserId(userId: Long): List<SysPost>
}