package com.soy.common.mybatis.core.mapper

import com.baomidou.mybatisplus.core.conditions.Wrapper
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.baomidou.mybatisplus.core.metadata.IPage
import com.baomidou.mybatisplus.core.toolkit.reflect.GenericTypeUtils
import com.baomidou.mybatisplus.extension.plugins.pagination.Page
import com.baomidou.mybatisplus.extension.toolkit.Db
import com.fasterxml.jackson.databind.ObjectMapper
import io.quarkus.arc.Arc
import java.io.Serializable

/**
 * 自定义 Mapper 基类（对齐 RuoYi BaseMapperPlus 的 selectVo 系列与批量能力）。
 * VO 转换采用 Jackson convertValue（RuoYi 用 MapStruct；此处避免引入注解处理器，语义为同名字段拷贝）。
 */
@Suppress("UNCHECKED_CAST")
interface BaseMapperPlus<T : Any, V : Any> : BaseMapper<T> {

    fun currentVoClass(): Class<V> = currentMapperTypes()[1] as Class<V>

    fun currentModelClass(): Class<T> = currentMapperTypes()[0] as Class<T>

    private fun currentMapperTypes(): Array<Class<*>> {
        val types = TYPE_ARGUMENT_CACHE.get(this.javaClass)
        if (types == null || types.size < 2) {
            throw IllegalStateException("无法解析 Mapper 泛型类型: ${this.javaClass.name}")
        }
        return types
    }

    fun selectList(): List<T> = selectList(QueryWrapper())

    fun selectVoById(id: Serializable): V? = selectVoById(id, currentVoClass())

    fun <C : Any> selectVoById(id: Serializable, voClass: Class<C>): C? =
        convert(selectById(id), voClass)

    fun selectVoByIds(idList: Collection<Serializable>): List<V> = selectVoByIds(idList, currentVoClass())

    fun <C : Any> selectVoByIds(idList: Collection<Serializable>, voClass: Class<C>): List<C> =
        convertList(selectByIds(idList), voClass)

    fun selectVoOne(wrapper: Wrapper<T>): V? = selectVoOne(wrapper, currentVoClass())

    fun <C : Any> selectVoOne(wrapper: Wrapper<T>, voClass: Class<C>): C? =
        convert(selectOne(wrapper), voClass)

    fun selectVoList(): List<V> = selectVoList(QueryWrapper(), currentVoClass())

    fun selectVoList(wrapper: Wrapper<T>): List<V> = selectVoList(wrapper, currentVoClass())

    fun <C : Any> selectVoList(wrapper: Wrapper<T>, voClass: Class<C>): List<C> =
        convertList(selectList(wrapper), voClass)

    fun selectVoPage(page: IPage<T>, wrapper: Wrapper<T>): Page<V> =
        selectVoPage(page, wrapper, currentVoClass())

    fun <C : Any> selectVoPage(page: IPage<T>, wrapper: Wrapper<T>, voClass: Class<C>): Page<C> {
        val mpPage = page as? Page<T>
        // Quarkus 分页插件的内部 COUNT 不经过 MyBatis 拦截器，显式计数才能应用数据权限。
        val total = if (mpPage?.searchCount() == true) selectCount(wrapper) else page.total
        mpPage?.setSearchCount(false)
        val list = selectList(page, wrapper)
        val voPage = Page<C>(page.current, page.size, total)
        if (list.isNotEmpty()) {
            voPage.records = convertList(list, voClass)
        }
        return voPage
    }

    fun insertBatch(entityList: Collection<T>): Boolean = Db.saveBatch(entityList)

    fun insertBatch(entityList: Collection<T>, batchSize: Int): Boolean = Db.saveBatch(entityList, batchSize)

    fun updateBatchById(entityList: Collection<T>): Boolean = Db.updateBatchById(entityList)

    fun updateBatchById(entityList: Collection<T>, batchSize: Int): Boolean = Db.updateBatchById(entityList, batchSize)

    fun insertOrUpdateBatch(entityList: Collection<T>): Boolean = Db.saveOrUpdateBatch(entityList)

    fun insertOrUpdateBatch(entityList: Collection<T>, batchSize: Int): Boolean =
        Db.saveOrUpdateBatch(entityList, batchSize)

    fun <C> selectObjs(wrapper: Wrapper<T>, mapper: (Any?) -> C): List<C> =
        selectObjs<Any?>(wrapper).map(mapper)

    private fun <C : Any> convert(obj: Any?, voClass: Class<C>): C? =
        obj?.let { MAPPER.convertValue(it, voClass) }

    private fun <C : Any> convertList(list: List<T>?, voClass: Class<C>): List<C> {
        if (list.isNullOrEmpty()) {
            return emptyList()
        }
        return list.map { MAPPER.convertValue(it, voClass) }
    }

    companion object {
        private val TYPE_ARGUMENT_CACHE = object : ClassValue<Array<Class<*>>>() {
            override fun computeValue(type: Class<*>): Array<Class<*>> =
                GenericTypeUtils.resolveTypeArguments(type, BaseMapperPlus::class.java)
        }

        private val MAPPER: ObjectMapper by lazy {
            Arc.container().instance(ObjectMapper::class.java).get()
        }
    }
}