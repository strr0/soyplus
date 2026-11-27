package com.soy.common.oss.config

interface Config<T, B> {
    fun copy(): T
    fun toBuilder(): B
}
