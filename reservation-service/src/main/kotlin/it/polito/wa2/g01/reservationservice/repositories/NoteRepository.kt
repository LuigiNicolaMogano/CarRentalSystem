package it.polito.wa2.g01.reservationservice.repositories

import it.polito.wa2.g01.reservationservice.entities.Note
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.query.Param
import java.time.LocalDateTime

@Repository
interface NoteRepository : JpaRepository<Note, Long> {

    @Query("""
        SELECT n FROM Note n 
        WHERE n.vehicle.id = :vehicleId 
        AND (:author IS NULL OR n.author = :author)
        AND (COALESCE(:startDate, n.date) <= n.date)
    """)
    fun findNotesByFilters(
        @Param("vehicleId") vehicleId: Long,
        @Param("author") author: String?,
        @Param("startDate") startDate: LocalDateTime?,
        pageable: Pageable
    ): Page<Note>
}
