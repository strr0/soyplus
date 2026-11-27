package com.soy.common.mybatis.config

import com.baomidou.mybatisplus.annotation.DbType
import com.baomidou.mybatisplus.core.MybatisConfiguration
import com.baomidou.mybatisplus.core.toolkit.GlobalConfigUtils
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor
import com.soy.common.mybatis.handler.InjectionMetaObjectHandler
import com.soy.common.mybatis.handler.PlusDataPermissionHandler
import com.soy.common.mybatis.interceptor.PlusDataPermissionInterceptor
import com.soy.common.mybatis.spi.DataPermissionScopeProvider
import io.quarkus.runtime.StartupEvent
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes
import jakarta.enterprise.inject.Instance
import org.apache.ibatis.session.SqlSessionFactory

/**
 * quarkus-mybatis-plus 已注册 MybatisPlusInterceptor（重复注册会产生双重 LIMIT），
 * 这里只补齐 DbType/分页合理化/乐观锁，并装配审计字段填充器。
 */
@ApplicationScoped
open class MybatisPlusSetup(
    private val sqlSessionFactory: SqlSessionFactory,
    private val scopeProviders: Instance<DataPermissionScopeProvider>,
) {

    fun onStart(@Observes event: StartupEvent) {
        val configuration = sqlSessionFactory.configuration
        configuration.interceptors
            .filterIsInstance<MybatisPlusInterceptor>()
            .forEach { interceptor ->
                interceptor.interceptors
                    .filterIsInstance<PaginationInnerInterceptor>()
                    .forEach {
                        it.dbType = DbType.MYSQL
                        it.isOverflow = true
                    }
                if (interceptor.interceptors.none { it is PlusDataPermissionInterceptor }) {
                    val handler = PlusDataPermissionHandler { scopeProviders.get() }
                    interceptor.addInnerInterceptor(PlusDataPermissionInterceptor(handler))
                }
                if (interceptor.interceptors.none { it is OptimisticLockerInnerInterceptor }) {
                    interceptor.addInnerInterceptor(OptimisticLockerInnerInterceptor())
                }
            }
        if (configuration is MybatisConfiguration) {
            GlobalConfigUtils.getGlobalConfig(configuration).metaObjectHandler = InjectionMetaObjectHandler()
        }
    }
}