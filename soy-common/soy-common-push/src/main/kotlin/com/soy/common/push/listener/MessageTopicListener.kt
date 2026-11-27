package com.soy.common.push.listener

import com.soy.common.json.utils.JsonUtils
import com.soy.common.push.config.MessageProperties
import com.soy.common.push.constant.MessageConstants
import com.soy.common.push.core.PushDispatcher
import com.soy.common.push.dto.PushDTO
import com.soy.common.redis.utils.RedisUtils
import io.quarkus.runtime.ShutdownEvent
import io.quarkus.runtime.StartupEvent
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes

/**
 * Redis 消息主题订阅
 */
@ApplicationScoped
open class MessageTopicListener(
    private val properties: MessageProperties,
    private val dispatcher: PushDispatcher,
) {
    @Volatile
    private var listenerId: Int? = null

    fun start(@Observes event: StartupEvent) {
        if (!properties.enabled) {
            return
        }
        synchronized(this) {
            if (listenerId == null) {
                listenerId = RedisUtils.subscribeAndGetListenerId(
                    MessageConstants.MESSAGE_TOPIC,
                    String::class.java,
                ) { message -> dispatch(message) }
            }
        }
    }

    fun stop(@Observes event: ShutdownEvent) {
        synchronized(this) {
            listenerId?.let {
                RedisUtils.unsubscribe(MessageConstants.MESSAGE_TOPIC, it)
                listenerId = null
            }
        }
    }

    private fun dispatch(message: String) {
        val pushDTO = try {
            JsonUtils.parseObject(message, PushDTO::class.java) ?: return
        } catch (_: Exception) {
            return
        }
        dispatcher.deliver(pushDTO)
    }
}
