package it.polito.wa2.g01.usermanagementservice.repositories

import it.polito.wa2.g01.usermanagementservice.entities.Notification
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface NotificationRepository : JpaRepository<Notification, Long> {
    fun findAllByUserId(userId: Long): List<Notification>
}