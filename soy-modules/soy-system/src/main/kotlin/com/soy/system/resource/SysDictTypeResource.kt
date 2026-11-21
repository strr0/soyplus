package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.domain.PageResult
import com.soy.common.core.domain.R
import com.soy.common.excel.utils.ExcelBuilder
import com.soy.common.log.annotation.Log
import com.soy.common.log.enums.BusinessType
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.common.redis.annotation.RepeatSubmit
import com.soy.system.domain.bo.SysDictTypeBo
import com.soy.system.domain.vo.SysDictTypeVo
import com.soy.system.service.ISysDictTypeService
import jakarta.validation.Valid
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

/**
 * 数据字典信息
 */
@SaCheckLogin
@Path("/system/dict/type")
@Produces(MediaType.APPLICATION_JSON)
class SysDictTypeResource(
    private val dictTypeService: ISysDictTypeService,
) {

    /**
     * 分页查询字典类型列表。
     */
    @SaCheckPermission("system:dict:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("dictName") dictName: String?,
        @QueryParam("dictType") dictType: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysDictTypeVo>> {
        val bo = SysDictTypeBo(dictName = dictName, dictType = dictType)
        return R.ok(dictTypeService.selectPageDictTypeList(bo, pageQuery))
    }

    /**
     * 导出字典类型列表。
     */
    @Log(title = "字典类型", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:dict:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("dictName") dictName: String?,
        @QueryParam("dictType") dictType: String?,
    ): Response {
        val bo = SysDictTypeBo(dictName = dictName, dictType = dictType)
        val list: List<SysDictTypeVo> = dictTypeService.selectDictTypeList(bo)
        return ExcelBuilder.of(list, SysDictTypeVo::class.java).sheetName("字典类型").toResponse()
    }

    /**
     * 查询字典类型详细
     */
    @SaCheckPermission("system:dict:query")
    @GET
    @Path("/{dictId}")
    fun getInfo(@PathParam("dictId") dictId: Long): R<SysDictTypeVo> {
        val vo = dictTypeService.selectDictTypeById(dictId)
        return R.ok<SysDictTypeVo>().apply { data = vo }
    }

    /**
     * 新增字典类型。
     */
    @SaCheckPermission("system:dict:add")
    @Log(title = "字典类型", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid dict: SysDictTypeBo): R<Void> {
        if (!dictTypeService.checkDictTypeUnique(dict)) {
            return R.fail<Void>("新增字典'${dict.dictName}'失败，字典类型已存在")
        }
        dictTypeService.insertDictType(dict)
        return R.ok<Void>()
    }

    /**
     * 修改字典类型。
     */
    @SaCheckPermission("system:dict:edit")
    @Log(title = "字典类型", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid dict: SysDictTypeBo): R<Void> {
        if (!dictTypeService.checkDictTypeUnique(dict)) {
            return R.fail<Void>("修改字典'${dict.dictName}'失败，字典类型已存在")
        }
        dictTypeService.updateDictType(dict)
        return R.ok<Void>()
    }

    /**
     * 删除字典类型
     */
    @SaCheckPermission("system:dict:remove")
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{dictIds}")
    fun remove(@PathParam("dictIds") dictIds: String): R<Void> {
        dictTypeService.deleteDictTypeByIds(dictIds.split(",").map { it.trim().toLong() })
        return R.ok<Void>()
    }

    /**
     * 刷新字典缓存。
     */
    @SaCheckPermission("system:dict:remove")
    @Log(title = "字典类型", businessType = BusinessType.CLEAN)
    @DELETE
    @Path("/refreshCache")
    fun refreshCache(): R<Void> {
        dictTypeService.resetDictCache()
        return R.ok<Void>()
    }

    /**
     * 获取字典类型下拉选择列表。
     */
    @GET
    @Path("/optionselect")
    fun optionselect(): R<List<SysDictTypeVo>> = R.ok(dictTypeService.selectDictTypeAll())
}