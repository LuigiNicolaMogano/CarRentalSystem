package it.polito.wa2.g01.usermanagementservice.config

import org.springframework.core.convert.converter.Converter
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import java.util.stream.Collectors

class KeycloakRealmRoleConverter : Converter<Jwt?, MutableCollection<GrantedAuthority?>?> {
    override fun convert(jwt: Jwt): MutableCollection<GrantedAuthority?> {
        println("[Converter] Invoked")
        val realmAccess = jwt.getClaimAsMap("realm_access")
        println("[Converter] realm_access: $realmAccess")
        val roles = realmAccess?.get("roles") as? Collection<*> ?: emptyList<Any>()
        println("[Converter] roles: $roles")

        val final = roles.mapNotNull {
            (it as? String)?.let { role -> SimpleGrantedAuthority("ROLE_$role") }
        }.toMutableList<GrantedAuthority?>()
        println("[Converter] final: $final")
        return final
    }

}
