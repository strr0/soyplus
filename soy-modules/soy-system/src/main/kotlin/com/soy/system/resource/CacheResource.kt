package com.soy.system.resource

import cn.dev33.satoken.annotation.SaCheckLogin
import cn.dev33.satoken.annotation.SaCheckPermission
import com.soy.common.core.domain.R
import com.soy.common.redis.utils.RedisUtils
import com.soy.system.domain.vo.CacheListInfoVo
import jakarta.ws.rs.GET
import jakarta.ws.rs.Path
import jakarta.ws.rs.PathParam
import jakarta.ws.rs.Produces
import jakarta.ws.rs.core.MediaType
import org.redisson.api.redisnode.RedisNodes
import org.redisson.api.redisnode.RedisNode

/**
 * 缓存监控
 */
@SaCheckLogin
@Path("/monitor/cache")
@Produces(MediaType.APPLICATION_JSON)
class CacheResource {

    @SaCheckPermission("monitor:cache:list")
    @GET
    fun getInfo(): R<CacheListInfoVo> {
        val node = RedisUtils.getClient().getRedisNodes(RedisNodes.SINGLE).getInstance()
        val commandStats = node.info(RedisNode.InfoSection.COMMANDSTATS).map { (key, property) ->
            mapOf(
                "name" to key.removePrefix("cmdstat_"),
                "value" to property.substringAfter("calls=").substringBefore(",usec"),
            )
        }
        return R.ok(CacheListInfoVo(node.info(RedisNode.InfoSection.DEFAULT), node.size(), commandStats))
    }

    @SaCheckPermission("monitor:cache:list")
    @GET
    @Path("/getKeys/{cacheName}")
    fun getCacheKeys(@PathParam("cacheName") cacheName: String): R<Collection<String>> =
        R.ok(RedisUtils.keys("$cacheName*"))
}
