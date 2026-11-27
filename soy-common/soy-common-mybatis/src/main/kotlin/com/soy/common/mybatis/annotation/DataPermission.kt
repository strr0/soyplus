package com.soy.common.mybatis.annotation

import jakarta.enterprise.util.Nonbinding
import jakarta.interceptor.InterceptorBinding

@InterceptorBinding
@Target(AnnotationTarget.FUNCTION, AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class DataPermission(
    @get:Nonbinding vararg val value: DataColumn,
    @get:Nonbinding val joinStr: String = "",
)
