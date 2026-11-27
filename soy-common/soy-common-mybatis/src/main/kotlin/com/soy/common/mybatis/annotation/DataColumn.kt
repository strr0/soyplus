package com.soy.common.mybatis.annotation

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class DataColumn(
    val key: Array<String> = ["deptName"],
    val value: Array<String> = ["dept_id"],
)
