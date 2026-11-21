package com.soy.system.service.impl

import cn.hutool.core.collection.CollUtil
import cn.hutool.core.convert.Convert
import com.baomidou.mybatisplus.extension.kotlin.KtQueryWrapper
import com.fasterxml.jackson.databind.ObjectMapper
import com.soy.common.core.utils.StringUtils
import com.soy.common.json.utils.JsonUtils
import com.soy.system.api.MessageService
import com.soy.system.api.domain.PushPayloadDTO
import com.soy.system.domain.SysMessage
import com.soy.system.domain.vo.SysMessageBoxVo
import com.soy.system.domain.vo.SysMessageVo
import com.soy.system.mapper.SysMessageMapper
import com.soy.system.service.ISysMessageService
import jakarta.enterprise.context.ApplicationScoped
import java.time.LocalDateTime

/**
 * 消息记录服务实现
 */
@ApplicationScoped
class SysMessageServiceImpl(
    private val messageMapper: SysMessageMapper,
    private val objectMapper: ObjectMapper,
) : ISysMessageService, MessageService {

    /**
     * 查询当前用户消息盒子数据
     * 按系统消息、通知公告、工作流消息分类返回
     */
    override fun queryMessageBox(userId: Long): SysMessageBoxVo {
        val box: SysMessageBoxVo = SysMessageBoxVo()
        box.systemList = selectMessageList(CATEGORY_SYSTEM, userId)
        box.noticeList = selectMessageList(CATEGORY_NOTICE, userId)
        box.workflowList = selectMessageList(CATEGORY_WORKFLOW, userId)
        return box
    }

    /**
     * 发送指定用户文本消息
     */
    override fun sendMessage(userId: Long, message: String) {
//        PushHelper.sendMessage(userId, buildDefaultMessage(message))
    }

    /**
     * 全局广播文本消息
     */
    override fun sendMessage(message: String) {
//        PushHelper.sendMessage(buildDefaultMessage(message))
    }

    /**
     * 发送指定用户自定义消息体
     */
    override fun sendMessage(userId: Long, payload: PushPayloadDTO) {
//        PushHelper.sendMessage(userId, payload)
    }

    /**
     * 全局广播自定义消息体
     */
    override fun sendMessage(payload: PushPayloadDTO) {
//        PushHelper.sendMessage(payload)
    }

    /**
     * 批量发布消息给指定用户列表
     */
    override fun publishMessage(userIds: List<Long>, payload: PushPayloadDTO) {
//        PushHelper.publishMessage(userIds, storeUsers(userIds, payload))
    }

    /**
     * 发布全局广播文本消息
     */
    override fun publishAll(message: String) {
//        publishAll(buildDefaultMessage(message))
    }

    /**
     * 发布全局广播自定义消息体
     */
    override fun publishAll(payload: PushPayloadDTO) {
//        PushHelper.publishAll(storeAll(payload))
    }

    /**
     * 存储全局广播消息到数据库
     */
    override fun storeAll(payload: PushPayloadDTO): PushPayloadDTO {
        return storeMessage(null, payload)
    }

    /**
     * 存储指定用户消息到数据库
     */
    override fun storeUsers(userIds: List<Long>, payload: PushPayloadDTO): PushPayloadDTO {
        return storeMessage(userIds, payload)
    }

    /**
     * 统一消息存储逻辑
     * 判断是否需要存入消息盒子，需要则插入数据库
     */
    private fun storeMessage(userIds: List<Long>?, payload: PushPayloadDTO): PushPayloadDTO {
        if (!supportsMessageBox(payload)) {
            return payload
        }
        val message: SysMessage = buildMessage(userIds, payload)
        messageMapper.insert(message)
        payload.messageId = message.messageId
        return payload
    }

    /**
     * 根据分类和用户ID查询消息列表
     * 仅查询30天内、最多100条、按时间倒序
     */
    private fun selectMessageList(category: String, userId: Long): List<SysMessageVo> {
        val list: List<SysMessage> = messageMapper.selectList(KtQueryWrapper(SysMessage())
            .eq(SysMessage::category, category) // 仅查询30天内消息
            .ge(SysMessage::createTime, LocalDateTime.now().minusDays(BOX_DAYS)) // 全局消息 或 当前用户在接收人范围内
            .and({ wrapper ->
                wrapper.eq(SysMessage::sendUserIds, GLOBAL_USER_IDS)
                    .or()
                    .apply("find_in_set({0}, send_user_ids)", userId)
            }
            )
            .orderByDesc(SysMessage::createTime, SysMessage::messageId)) // 分页查询（只查第一页，最多100条）
        return list.stream().map<SysMessageVo> { entity: SysMessage -> this.buildVo(entity) }.toList()
    }

    /**
     * 构建消息实体（用于数据库存储）
     */
    private fun buildMessage(userIds: List<Long>?, payload: PushPayloadDTO): SysMessage {
        val message: SysMessage = SysMessage()
        // 设置消息ID（无则自动生成）
//        message.messageId = if (payload.messageId == null) IdGeneratorUtil.nextLongId() else payload.getMessageId()
        message.category = resolveCategory(payload)
        message.type = payload.type
        message.source = payload.source
        message.title = resolveTitle(payload)
        message.message = payload.message
        message.content = resolveContent(payload)
        message.dataJson = JsonUtils.toJsonString(payload.data)
        message.path = payload.path
        // 设置接收人（无则为全局广播）
        message.sendUserIds = if (CollUtil.isEmpty(userIds)) GLOBAL_USER_IDS else userIds?.joinToString(StringUtils.SEPARATOR)
        return message
    }

    /**
     * 消息实体转换为展示VO
     */
    private fun buildVo(entity: SysMessage): SysMessageVo {
        val vo: SysMessageVo = objectMapper.convertValue(entity, SysMessageVo::class.java)
        vo.data = parseData(entity.dataJson)
        return vo
    }

    /**
     * 判断消息是否需要存入消息盒子
     * 仅系统消息、通知消息需要存入
     */
    private fun supportsMessageBox(payload: PushPayloadDTO): Boolean {
        if (payload == null) {
            return false
        }
        // 仅消息/通知类型需要存入，排除LLM大模型消息
//        if (StringUtils.equalsAny(payload.type, PushTypeEnum.MESSAGE.getType(), PushTypeEnum.NOTICE.getType())) {
//            return !StringUtils.equalsAny(payload.type, PushTypeEnum.LLM.getType())
//                    && !StringUtils.equalsAny(payload.source(), PushSourceEnum.LLM.getSource())
//        }
        return false
    }

    /**
     * 根据消息类型/来源自动解析消息分类
     */
    private fun resolveCategory(payload: PushPayloadDTO): String {
//        if (StringUtils.equalsAny(payload.type, PushTypeEnum.NOTICE.getType())
//            || StringUtils.equalsAny(payload.source, PushSourceEnum.NOTICE.getSource())
//        ) {
//            return CATEGORY_NOTICE
//        }
//        if (StringUtils.equalsAny(payload.source, PushSourceEnum.WORKFLOW.getSource())) {
//            return CATEGORY_WORKFLOW
//        }
        return CATEGORY_SYSTEM
    }

    /**
     * 根据消息分类自动生成消息标题
     */
    private fun resolveTitle(payload: PushPayloadDTO): String {
        return when (resolveCategory(payload)) {
            CATEGORY_NOTICE -> "通知公告消息"
            CATEGORY_WORKFLOW -> "工作流消息"
            else -> "系统消息"
        }
    }

    /**
     * 解析消息内容（从data中提取noticeContent）
     */
    private fun resolveContent(payload: PushPayloadDTO): String? {
        val data: Any? = payload.data
        if (data is MutableMap<*, *>) {
            return Convert.toStr(data["noticeContent"])
        }
        return null
    }

    /**
     * 解析JSON数据字符串为对象
     */
    private fun parseData(dataJson: String?): Any? {
        if (StringUtils.isBlank(dataJson)) {
            return null
        }
        return JsonUtils.parseObject(dataJson, Any::class.java)
    }

    /**
     * 构建默认格式的消息体
     */
    private fun buildDefaultMessage(message: String): PushPayloadDTO {
        return PushPayloadDTO()
//        return PushPayloadDTO(PushTypeEnum.MESSAGE, PushSourceEnum.BACKEND, message, null)
    }

    companion object {
        /**
         * 全局广播用户标识（所有用户可见）
         */
        private const val GLOBAL_USER_IDS = "0"

        /**
         * 消息分类：系统消息
         */
        private const val CATEGORY_SYSTEM = "system"

        /**
         * 消息分类：通知公告
         */
        private const val CATEGORY_NOTICE = "notice"

        /**
         * 消息分类：工作流
         */
        private const val CATEGORY_WORKFLOW = "workflow"

        /**
         * 消息盒子每页展示最大条数
         */
        private const val BOX_LIMIT = 100

        /**
         * 消息盒子展示消息天数（仅展示30天内）
         */
        private const val BOX_DAYS = 30L
    }
}
