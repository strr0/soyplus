package com.soy.system.listener

import com.soy.system.service.ISysOssConfigService
import io.quarkus.runtime.StartupEvent
import jakarta.enterprise.context.ApplicationScoped
import jakarta.enterprise.event.Observes

@ApplicationScoped
class OssConfigStartup(
    private val ossConfigService: ISysOssConfigService,
) {
    fun initialize(@Observes event: StartupEvent) {
        ossConfigService.init()
    }
}
