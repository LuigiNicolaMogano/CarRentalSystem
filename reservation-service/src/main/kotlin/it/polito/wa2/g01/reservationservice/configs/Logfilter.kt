package it.polito.wa2.g01.reservationservice.configs

import it.polito.wa2.g01.reservationservice.services.AccessLogDto
import it.polito.wa2.g01.reservationservice.services.AnalyticsLogSender
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Instant
import org.springframework.web.util.ContentCachingRequestWrapper
import org.springframework.web.util.ContentCachingResponseWrapper
import org.slf4j.LoggerFactory

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
class AccessLogFilter(
    private val analyticsLogSender: AnalyticsLogSender
) : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(AccessLogFilter::class.java)

    override fun shouldNotFilter(request: HttpServletRequest): Boolean =
        !request.requestURI.startsWith("/api/")

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val req = if (request is ContentCachingRequestWrapper) request else ContentCachingRequestWrapper(request)
        val res = if (response is ContentCachingResponseWrapper) response else ContentCachingResponseWrapper(response)

        var thrown: Throwable? = null
        try {
            filterChain.doFilter(req, res)
        } catch (t: Throwable) {
            thrown = t
            throw t
        } finally {
            val authentication = SecurityContextHolder.getContext().authentication
            val userId: String? = when (val principal = authentication?.principal) {
                is Jwt -> principal.getClaimAsString("email")
                else -> authentication?.name?.takeIf { it != "anonymousUser" }
            }

            val ip = req.getHeader("X-Forwarded-For")?.split(",")?.firstOrNull()?.trim()
                ?: req.remoteAddr

            val statusCode = if (thrown != null && res.status == 200) "500" else res.status.toString()
            val log = AccessLogDto(
                timestamp = Instant.now().toString(),
                userId = userId,
                action = "${req.method} ${req.requestURI}",
                ipAddress = ip,
                status = statusCode,
                serviceName = "RESERVATION",
                details = "query=${req.queryString ?: ""}"
            )

            try {
                analyticsLogSender.send(log)
            } catch (ex: Exception) {
                logger.warn("Log ingest failed: ${ex.message}")
            } finally {
                res.copyBodyToResponse()
            }
        }

    }
}
