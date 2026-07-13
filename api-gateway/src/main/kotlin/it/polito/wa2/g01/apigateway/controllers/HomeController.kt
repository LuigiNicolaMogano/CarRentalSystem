package it.polito.wa2.g01.apigateway.controllers

import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.core.convert.converter.Converter
import org.springframework.security.core.Authentication
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.core.oidc.user.OidcUser
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import java.util.stream.Collectors


@RestController
class HomeController {

    @GetMapping("/")
    fun home(httpServletResponse: HttpServletResponse) {
        httpServletResponse.sendRedirect("/ui")
    }

    @GetMapping("/serverLogin")
    fun login(httpServletResponse: HttpServletResponse) {
        httpServletResponse.sendRedirect("/oauth2/authorization/keycloak")
    }


    @GetMapping("/me")
    fun me(authentication: Authentication?, csrfToken: CsrfToken): Map<String, Any?> {
        if (authentication != null) {
            val user = authentication.principal as OidcUser

            val allRealmRoles = (user.getClaimAsMap("realm_access")?.get("roles") as? List<*>)?.map { it.toString() } ?: emptyList()
            val rolesAvailableList = listOf("CUSTOMER", "STAFF", "FLEET_MANAGER", "MANAGER")
            val userRole = allRealmRoles.firstOrNull { rolesAvailableList.contains(it) }

            return mapOf(
                "name" to user.getClaimAsString("preferred_username"),
                "userInfo" to user.userInfo,
                "role" to userRole,
                "csrf" to csrfToken.token,
            )
        } else {
            return mapOf(
                "error" to "User not authenticated or invalid token",
                "csrf" to csrfToken.token,
            )
        }
    }
}