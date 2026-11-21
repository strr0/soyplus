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
import com.soy.system.domain.bo.SysDictDataBo
import com.soy.system.domain.vo.SysDictDataVo
import com.soy.system.service.ISysDictDataService
import com.soy.system.service.ISysDictTypeService
import jakarta.validation.Valid
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response

/**
 * 数据字典信息
 */
@SaCheckLogin
@Path("/system/dict/data")
@Produces(MediaType.APPLICATION_JSON)
class SysDictDataResource(
    private val dictDataService: ISysDictDataService,
    private val dictTypeService: ISysDictTypeService,
) {

    /**
     * 分页查询字典数据列表。
     */
    @SaCheckPermission("system:dict:list")
    @GET
    @Path("/list")
    fun list(
        @QueryParam("dictCode") dictCode: Long?,
        @QueryParam("dictSort") dictSort: Int?,
        @QueryParam("dictLabel") dictLabel: String?,
        @QueryParam("dictValue") dictValue: String?,
        @QueryParam("dictType") dictType: String?,
        @BeanParam pageQuery: PageQuery,
    ): R<PageResult<SysDictDataVo>> {
        val bo = SysDictDataBo(
            dictCode = dictCode,
            dictSort = dictSort,
            dictLabel = dictLabel,
            dictValue = dictValue,
            dictType = dictType,
        )
        return R.ok(dictDataService.selectPageDictDataList(bo, pageQuery))
    }

    /**
     * 导出字典数据列表。
     */
    @Log(title = "字典数据", businessType = BusinessType.EXPORT)
    @SaCheckPermission("system:dict:export")
    @POST
    @Path("/export")
    fun export(
        @QueryParam("dictCode") dictCode: Long?,
        @QueryParam("dictSort") dictSort: Int?,
        @QueryParam("dictLabel") dictLabel: String?,
        @QueryParam("dictValue") dictValue: String?,
        @QueryParam("dictType") dictType: String?,
    ): Response {
        val bo = SysDictDataBo(
            dictCode = dictCode,
            dictSort = dictSort,
            dictLabel = dictLabel,
            dictValue = dictValue,
            dictType = dictType,
        )
        val list: List<SysDictDataVo> = dictDataService.selectDictDataList(bo)
        return ExcelBuilder.of(list, SysDictDataVo::class.java).sheetName("字典数据").toResponse()
    }

    /**
     * 查询字典数据详细
     */
    @SaCheckPermission("system:dict:query")
    @GET
    @Path("/{dictCode}")
    fun getInfo(@PathParam("dictCode") dictCode: Long): R<SysDictDataVo> {
        val vo = dictDataService.selectDictDataById(dictCode)
        return R.ok<SysDictDataVo>().apply { data = vo }
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GET
    @Path("/type/{dictType}")
    fun dictType(@PathParam("dictType") dictType: String): R<List<SysDictDataVo>> =
        R.ok(dictTypeService.selectDictDataByType(dictType))

    /**
     * 新增字典数据。
     */
    @SaCheckPermission("system:dict:add")
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @RepeatSubmit
    @POST
    fun add(@Valid dict: SysDictDataBo): R<Void> {
        if (!dictDataService.checkDictDataUnique(dict)) {
            return R.fail<Void>("新增字典数据'${dict.dictValue}'失败，字典键值已存在")
        }
        dictDataService.insertDictData(dict)
        return R.ok<Void>()
    }

    /**
     * 修改字典数据。
     */
    @SaCheckPermission("system:dict:edit")
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PUT
    fun edit(@Valid dict: SysDictDataBo): R<Void> {
        if (!dictDataService.checkDictDataUnique(dict)) {
            return R.fail<Void>("修改字典数据'${dict.dictValue}'失败，字典键值已存在")
        }
        dictDataService.updateDictData(dict)
        return R.ok<Void>()
    }

    /**
     * 删除字典数据
     */
    @SaCheckPermission("system:dict:remove")
    @Log(title = "字典数据", businessType = BusinessType.DELETE)
    @DELETE
    @Path("/{dictCodes}")
    fun remove(@PathParam("dictCodes") dictCodes: String): R<Void> {
        dictDataService.deleteDictDataByIds(dictCodes.split(",").map { it.trim().toLong() })
        return R.ok<Void>()
    }
}