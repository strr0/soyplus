package com.soy.system.listener

import cn.hutool.core.bean.BeanUtil
import cn.hutool.core.util.ObjectUtil
import cn.hutool.crypto.digest.BCrypt
import com.soy.common.core.exception.ServiceException
import com.soy.common.core.utils.StringUtils
import com.soy.common.excel.core.ExcelListener
import com.soy.common.excel.core.ExcelResult
import com.soy.common.satoken.utils.LoginHelper
import com.soy.system.domain.bo.SysUserBo
import com.soy.system.domain.vo.SysUserImportVo
import com.soy.system.domain.vo.SysUserVo
import com.soy.system.service.ISysConfigService
import com.soy.system.service.ISysUserService
import io.quarkus.arc.Arc
import jakarta.validation.ConstraintViolationException
import org.apache.fesod.sheet.context.AnalysisContext
import org.apache.fesod.sheet.event.AnalysisEventListener
import org.jboss.logging.Logger

/**
 * 系统用户自定义导入
 */
class SysUserImportListener(isUpdateSupport: Boolean) : AnalysisEventListener<SysUserImportVo>(),
    ExcelListener<SysUserImportVo> {
    private val userService: ISysUserService

    private val password: String?

    private val isUpdateSupport: Boolean

    private val operUserId: Long?

    private var successNum = 0
    private var failureNum = 0
    private val successMsg = StringBuilder()
    private val failureMsg = StringBuilder()

    /**
     * 构造用户导入监听器。
     */
    init {
        val initPassword: String = Arc.container().instance(ISysConfigService::class.java).get().selectConfigByKey("sys.user.initPassword")
        this.userService = Arc.container().instance(ISysUserService::class.java).get()
        this.password = BCrypt.hashpw(initPassword)
        this.isUpdateSupport = isUpdateSupport
        this.operUserId = LoginHelper.getUserId()
    }

    /**
     * 逐行处理用户导入数据。
     *
     * @param userVo  导入用户数据
     * @param context Excel 解析上下文
     */
    override fun invoke(userVo: SysUserImportVo, context: AnalysisContext?) {
        val sysUser: SysUserVo? = this.userService.selectUserByUserName(userVo.userName!!)
        try {
            // 验证是否存在这个用户
            if (ObjectUtil.isNull(sysUser)) {
                val user: SysUserBo = BeanUtil.toBean<SysUserBo>(userVo, SysUserBo::class.java)
//                ValidatorUtils.validate(user)
                user.password = password
                user.createBy = operUserId
                userService.insertUser(user)
                successNum++
                successMsg.append(NL).append(successNum).append("、账号 ").append(user.userName).append(" 导入成功")
            } else if (isUpdateSupport) {
                val userId: Long? = sysUser?.userId
                val user: SysUserBo = BeanUtil.toBean<SysUserBo>(userVo, SysUserBo::class.java)
                user.userId = userId
//                ValidatorUtils.validate(user)
                userService.checkUserAllowed(user.userId!!)
                userService.checkUserDataScope(user.userId!!)
                user.updateBy = operUserId
                userService.updateUserImport(user)
                successNum++
                successMsg.append(NL).append(successNum).append("、账号 ").append(user.userName).append(" 更新成功")
            } else {
                failureNum++
                failureMsg.append(NL).append(failureNum).append("、账号 ").append(sysUser?.userName)
                    .append(" 已存在")
            }
        } catch (e: Exception) {
            failureNum++
            val msg: String = NL + failureNum + "、账号 " + userVo.userName + " 导入失败："
            var message = e.message
            if (e is ConstraintViolationException) {
                message = e.constraintViolations.map { it.message }.joinToString(StringUtils.SEPARATOR)
            }
            failureMsg.append(msg).append(message)
            log.error(msg, e)
        }
    }

    /**
     * 所有数据解析完成后的回调。
     */
    override fun doAfterAllAnalysed(context: AnalysisContext?) {
    }

    /**
     * 获取用户导入结果。
     */
    override fun getExcelResult(): ExcelResult<SysUserImportVo> {
        return object: ExcelResult<SysUserImportVo> {
            /**
             * 获取导入结果分析消息。
             */
            override val analysis: String get() {
                if (failureNum > 0) {
                    failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：")
                    throw ServiceException(failureMsg.toString())
                } else {
                    successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：")
                }
                return successMsg.toString()
            }

            /**
             * 获取导入成功数据列表。
             */
            override val list: List<SysUserImportVo> get() = emptyList()

            /**
             * 获取导入错误信息列表。
             */
            override val errorList: List<String> get() = emptyList()
        }
    }

    companion object {
        private const val NL = "\n"

        private val log: Logger = Logger.getLogger(SysUserImportListener::class.java)
    }
}
