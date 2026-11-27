package com.soy.system.service

import com.soy.common.core.domain.PageResult
import com.soy.common.mybatis.core.page.PageQuery
import com.soy.system.domain.SysOssExt
import com.soy.system.domain.bo.SysOssBo
import com.soy.system.domain.vo.SysOssVo
import java.io.File
import java.io.InputStream

/**
 * 文件上传 服务层
 */
interface ISysOssService {
    /**
     * 查询OSS对象存储列表
     */
    fun queryPageList(sysOss: SysOssBo, pageQuery: PageQuery): PageResult<SysOssVo>

    /**
     * 根据一组 ossIds 获取对应的 SysOssVo 列表
     */
    fun listByIds(ossIds: List<Long>): List<SysOssVo>

    /**
     * 根据 ossId 从缓存或数据库中获取 SysOssVo 对象
     */
    fun getById(ossId: Long): SysOssVo?

    /**
     * 上传 InputStream 到对象存储服务，并保存文件信息到数据库
     */
    fun upload(input: InputStream, fileName: String, contentType: String?, size: Long, ossExt: SysOssExt?): SysOssVo

    /**
     * 上传文件到对象存储服务，并保存文件信息到数据库
     */
    fun upload(file: File, ossExt: SysOssExt?): SysOssVo

    /**
     * 文件下载方法，支持一次性下载完整文件
     */
    fun download(ossId: Long): OssDownload

    /**
     * 删除OSS对象存储
     */
    fun deleteWithValidByIds(ids: List<Long>, isValid: Boolean): Boolean
}

data class OssDownload(
    val fileName: String,
    val contentType: String,
    val size: Long,
    val content: ByteArray,
)
