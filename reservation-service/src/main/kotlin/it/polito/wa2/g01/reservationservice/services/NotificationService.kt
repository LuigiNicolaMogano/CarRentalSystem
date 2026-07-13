package it.polito.wa2.g01.reservationservice.services

import it.polito.wa2.g01.reservationservice.dtos.NotificationDTO
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Sinks


@Service
class NotificationService {

    private val notificationSinks = java.util.concurrent.ConcurrentHashMap<String, Sinks.Many<NotificationDTO>>()


    // Obtain a Flux stream of notifications for a specific user
    fun getNotificationFlux(userId: String): Flux<NotificationDTO> {
        val sink = notificationSinks.getOrPut(userId) { Sinks.many().multicast().onBackpressureBuffer() }
        return sink.asFlux()
    }

    fun sendNotification(userId: String, notification: NotificationDTO) {
        val sink = notificationSinks.getOrPut(userId) { Sinks.many().multicast().onBackpressureBuffer() }
        val result = sink.tryEmitNext(notification)
    }
}
