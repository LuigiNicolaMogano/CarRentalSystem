package it.polito.wa2.g01.analyticsservice.controllers



import it.polito.wa2.g01.analyticsservice.entities.AccessLog
import it.polito.wa2.g01.analyticsservice.repositories.AccessLogRepository
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.time.Instant
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam

data class AccessLogDto(
    val timestamp: String,      // ISO-8601 (es: 2025-12-27T10:11:12Z)
    val userId: String?,        // null se anonimo
    val action: String,         // es: "RESERVATION_CREATE", "PAYMENT_AUTHORIZE"
    val ipAddress: String?,     // se disponibile
    val status: String,         // es: "200", "403"
    val serviceName: String,    // es: "APIGATEWAY", "RESERVATION"
    val details: String? = null // opzionale (path, method, ecc.)
)

@RestController
@RequestMapping("/api/v1/access-logs")
class AccessLogIngestController(
    private val repo: AccessLogRepository
) {


    @PostMapping
    @PreAuthorize("hasRole('LOG_WRITER')")
    @ResponseStatus(HttpStatus.CREATED)
    fun ingest(@RequestBody dto: AccessLogDto) {
        val entity = AccessLog(
            timestamp = Instant.parse(dto.timestamp),
            userId = dto.userId,
            action = dto.action,
            ipAddress = dto.ipAddress,
            status = dto.status,
            serviceName = dto.serviceName,
            details = dto.details
        )
        repo.save(entity)
    }


    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    fun search(
        @RequestParam(required = false) status: String?,
        @RequestParam(required = false) action: String?,
        @RequestParam(required = false) serviceName: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "10") size: Int,
    ): Page<AccessLogDto> {

        val pageable: Pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.DESC, "timestamp")
        )

        fun norm(s: String?) = s?.trim()?.takeIf { it.isNotBlank() }

        val result = repo.search(
            status = norm(status),
            serviceName = norm(serviceName),
            pageable = pageable
        )

        return result.map { it.toDto() }
    }



    private fun AccessLog.toDto() = AccessLogDto(
        timestamp = this.timestamp.toString(),
        userId = this.userId,
        action = this.action,
        ipAddress = this.ipAddress,
        status = this.status,
        serviceName = this.serviceName,
        details = this.details
    )



}



