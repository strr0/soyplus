package com.soy.common.oss.constant

import com.soy.common.core.constant.GlobalConstants

object OssConstant {
    const val DEFAULT_CONFIG_KEY = GlobalConstants.GLOBAL_REDIS_KEY + "sys_oss:default_config"
    const val PREVIEW_LIST_RESOURCE_KEY = "sys.oss.previewListResource"
    val CLOUD_SERVICE = arrayOf("aliyun", "qcloud", "qiniu", "obs")
    val SYSTEM_DATA_IDS = listOf(1761900000000000001L, 1761900000000000002L, 1761900000000000003L, 1761900000000000004L)
}
