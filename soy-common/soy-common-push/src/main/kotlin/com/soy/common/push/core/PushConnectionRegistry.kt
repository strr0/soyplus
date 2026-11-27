package com.soy.common.push.core

import java.util.concurrent.ConcurrentHashMap

internal data class PushConnectionEntry<T>(
    val userId: Long,
    val token: String,
    val connection: T,
)

internal class PushConnectionRegistry<T> {
    private val connections = ConcurrentHashMap<Long, ConcurrentHashMap<String, T>>()

    fun replace(userId: Long, token: String, connection: T): T? =
        connections.computeIfAbsent(userId) { ConcurrentHashMap() }.put(token, connection)

    fun remove(userId: Long, token: String, expected: T): Boolean {
        val current = connections[userId] ?: return false
        val removed = current.remove(token, expected)
        if (current.isEmpty()) {
            connections.remove(userId, current)
        }
        return removed
    }

    fun remove(userId: Long, token: String): T? {
        val current = connections[userId] ?: return null
        val removed = current.remove(token)
        if (current.isEmpty()) {
            connections.remove(userId, current)
        }
        return removed
    }

    fun entries(): List<PushConnectionEntry<T>> = connections.flatMap { (userId, userConnections) ->
        userConnections.map { (token, connection) -> PushConnectionEntry(userId, token, connection) }
    }

    fun connections(userId: Long): List<T> = connections[userId]?.values?.toList().orEmpty()

    fun clear(): List<T> {
        val removed = entries().map { it.connection }
        connections.clear()
        return removed
    }
}
