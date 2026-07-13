package it.polito.wa2.g01.analyticsservice.configs

import org.springframework.core.convert.converter.Converter
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt

class KeycloakRealmRoleConverter : Converter<Jwt, Collection<GrantedAuthority>> {
    override fun convert(jwt: Jwt): Collection<GrantedAuthority> {
        val realmAccess = jwt.getClaim<Map<String, Any>>("realm_access")
        val roles = realmAccess?.get("roles") as? Collection<*> ?: emptyList<Any>()
        return roles.mapNotNull { role ->
            (role as? String)?.let { SimpleGrantedAuthority("ROLE_" + it) }
        }
    }
}


