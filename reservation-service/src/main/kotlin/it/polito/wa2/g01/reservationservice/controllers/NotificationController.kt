package it.polito.wa2.g01.reservationservice.controllers

import it.polito.wa2.g01.reservationservice.dtos.NotificationDTO
import it.polito.wa2.g01.reservationservice.services.NotificationService
import org.springframework.http.MediaType
import org.springframework.http.codec.ServerSentEvent
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import reactor.core.publisher.Flux

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController(
    private val notificationService: NotificationService
) {

    @GetMapping("/stream", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun streamNotifications(@RequestParam userId: String): Flux<ServerSentEvent<NotificationDTO>> {
        val hello = ServerSentEvent.builder<NotificationDTO>()
            .event("ping")
            .data(NotificationDTO(0, userId.toLongOrNull() ?: 0, "connected", java.time.LocalDateTime.now()))
            .build()

        return Flux.concat(
            Flux.just(hello),
            notificationService.getNotificationFlux(userId).map { n ->
                ServerSentEvent.builder(n).event("notification").data(n).id(n.id.toString()).build()
            }
        )
    }


}
