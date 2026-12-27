package no.iktdev.streamit.service.controller.api

import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import no.iktdev.streamit.service.ApiRestController
import no.iktdev.streamit.service.services.ConfigValueService
import no.iktdev.streamit.service.auth.RequiresAuthentication
import no.iktdev.streamit.service.auth.Scope
import no.iktdev.streamit.service.doesEndpointRequireAuthorization
import no.iktdev.streamit.service.model.shared.consumer.CapabilitiesObject
import no.iktdev.streamit.service.model.shared.consumer.Heartbeat
import no.iktdev.streamit.service.model.shared.consumer.Server
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

@ApiRestController
@Tag(name = "Server", description = "Server status, metadata, and client capabilities")
@RequestMapping()
class GeneralController(
    @Autowired val config: ConfigValueService
) {

    @RequiresAuthentication(Scope.None)
    @GetMapping("/v1/heartbeat")
    fun heartbeatPath(): Heartbeat {
        return Heartbeat(true, System.currentTimeMillis() / 1000L)
    }

    @GetMapping("/v1/capabilities")
    @RequiresAuthentication(Scope.None)
    fun capabilities(): ResponseEntity<CapabilitiesObject> {
        return ResponseEntity.ok().body(CapabilitiesObject)
    }

    @GetMapping("/v1/info/id")
    @RequiresAuthentication(Scope.None)
    fun serverId(): ResponseEntity<String> {
        val serverId = config.serverId
        return if (serverId.isNullOrBlank()) {
            ResponseEntity.notFound().build()
        } else {
            ResponseEntity.ok(serverId)
        }
    }

    @GetMapping("/v1/info/server")
    @RequiresAuthentication(Scope.None)
    fun serverInfo(): ResponseEntity<Server?> {
        val server = config.server ?: return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null)
        return ResponseEntity.ok(server)
    }

    @GetMapping(value = ["/v1/info/auth/required"])
    @RequiresAuthentication(Scope.None)
    fun doesRequireDelegate(request: HttpServletRequest): ResponseEntity<Boolean> {
        val doesRequire = request.doesEndpointRequireAuthorization()
        return ResponseEntity.ok(doesRequire)
    }

    @GetMapping("/v1/info/serverqr")
    @RequiresAuthentication(Scope.None)
    fun serverQR(): ResponseEntity<ByteArray> {

        val image = config.generateQRCode()
        val outputStream = ByteArrayOutputStream()
        ImageIO.write(image, "PNG", outputStream)

        return ResponseEntity.ok()
            .header("Content-Type", "image/png")
            .body(outputStream.toByteArray())
    }

}
