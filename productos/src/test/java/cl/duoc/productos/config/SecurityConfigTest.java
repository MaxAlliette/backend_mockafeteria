package cl.duoc.productos.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

/** El claim "role" del token se convierte en la autoridad ROLE_<rol>. */
class SecurityConfigTest {

    private final JwtAuthenticationConverter converter = new SecurityConfig().jwtAuthenticationConverter();

    private Jwt jwtConRol(String rol) {
        Jwt.Builder b = Jwt.withTokenValue("token").header("alg", "HS256").subject("kim@correo.com");
        if (rol != null) {
            b.claim("role", rol);
        }
        return b.build();
    }

    private List<String> autoridades(Jwt jwt) {
        AbstractAuthenticationToken auth = converter.convert(jwt);
        return auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    }

    @Test
    void rolAdminSeConvierteEnROLE_ADMIN() {
        assertEquals(List.of("ROLE_ADMIN"), autoridades(jwtConRol("ADMIN")));
    }

    @Test
    void rolVendedorSeConvierteEnROLE_VENDEDOR() {
        assertEquals(List.of("ROLE_VENDEDOR"), autoridades(jwtConRol("VENDEDOR")));
    }

    @Test
    void rolClienteSeConvierteEnROLE_CLIENTE() {
        assertEquals(List.of("ROLE_CLIENTE"), autoridades(jwtConRol("CLIENTE")));
    }

    @Test
    void tokenSinRolNoTieneAutoridades() {
        assertTrue(autoridades(jwtConRol(null)).isEmpty());
    }
}
