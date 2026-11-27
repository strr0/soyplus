package com.soy.system.domain

import io.quarkus.runtime.annotations.RegisterForReflection
import java.io.Serializable

/**
 * 附件扩展字段对象（存储在 SysOss.ext1 的 JSON 字符串中）
 */
@RegisterForReflection
class SysOssExt(
    /**
     * 所属业务类型（如 avatar、report、contract）
     */
    var bizType: String? = null,

    /**
     * 文件大小（单位：字节）
     */
    var fileSize: Long? = null,

    /**
     * 文件类型（MIME类型，如 image/png）
     */
    var contentType: String? = null,

    /**
     * 来源标识（如 userUpload、systemImport）
     */
    var source: String? = null,

    /**
     * 上传 IP 地址，便于审计和追踪
     */
    var uploadIp: String? = null,

    /**
     * 附件说明或备注
     */
    var remark: String? = null,

    /**
     * 附件标签，如 ["图片", "证件"]
     */
    var tags: MutableList<String?>? = null,

    /**
     * 业务绑定ID（如某业务记录ID）
     */
    var refId: String? = null,

    /**
     * 绑定业务类型
     */
    var refType: String? = null,

    /**
     * 是否为临时文件，用于区分正式或待清理
     */
    var isTemp: Boolean? = null,

    /**
     * 文件MD5值（可用于去重或校验）
     */
    var md5: String? = null,
) : Serializable
