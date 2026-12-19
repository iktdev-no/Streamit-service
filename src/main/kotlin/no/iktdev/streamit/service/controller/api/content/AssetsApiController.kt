package no.iktdev.streamit.service.controller.api.content

import io.swagger.v3.oas.annotations.tags.Tag
import mu.KotlinLogging
import no.iktdev.streamit.service.ApiRestController
import no.iktdev.streamit.service.Env
import no.iktdev.streamit.service.auth.RequiresAuthentication
import no.iktdev.streamit.service.auth.Scope
import no.iktdev.streamit.service.getOnlyFiles
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping

@ApiRestController
@Tag(name = "Assets", description = "List client-accessible media assets")
@RequestMapping("/v1/assets")
class AssetsApiController {
    val log = KotlinLogging.logger {}

    @RequiresAuthentication(Scope.None)
    @GetMapping("/profile-image")
    fun profileImage(): List<String> {
        log.debug { "Processing '/assets/profile-image'" }
        return Env.getAssetsFolder().getOnlyFiles().filter { it.nameWithoutExtension.isNotBlank() }.map { it.name }
    }
}
