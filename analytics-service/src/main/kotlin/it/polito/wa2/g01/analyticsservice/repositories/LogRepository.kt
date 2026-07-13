package it.polito.wa2.g01.analyticsservice.repositories

import it.polito.wa2.g01.analyticsservice.entities.AccessLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface AccessLogRepository : JpaRepository<AccessLog, Long> {

    @Query("""
        SELECT a FROM AccessLog a
        WHERE a.userId IS NOT NULL
          AND (:status IS NULL OR a.status = :status)
          AND (:serviceName IS NULL OR a.serviceName = :serviceName)
    """)
    fun search(
        @Param("status") status: String?,
        @Param("serviceName") serviceName: String?,
        pageable: Pageable
    ): Page<AccessLog>
}