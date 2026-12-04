package cl.duoc.productos.config;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.util.ReflectionTestUtils;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

/** Verifica que el decoder acepte solo tokens bien firmados y vigentes. */
class JwtConfigTest {

    private static final String SECRET = "mokafeteria-test-secret-0123456789-abcdefghij";
    private static final String OTRO_SECRET = "otro-secreto-distinto-0123456789-abcdefghijk";

    private JwtDecoder decoder;

    @BeforeEach
    void setUp() {
        JwtConfig config = new JwtConfig();
        ReflectionTestUtils.setField(config, "secret", SECRET);
        decoder = config.jwtDecoder();
    }

    private String token(String secret, Instant expira) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
            .subject("kim@correo.com")
            .claim("role", "ADMIN")
            .expirationTime(Date.from(expira))
            .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(secret.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }

    @Test
    void tokenValidoSeDecodificaConSusClaims() throws Exception {
        Jwt jwt = decoder.decode(token(SECRET, Instant.now().plusSeconds(300)));

        assertEquals("kim@correo.com", jwt.getSubject());
        assertEquals("ADMIN", jwt.getClaimAsString("role"));
    }

    @Test
    void tokenExpiradoSeRechaza() throws Exception {
        String expirado = token(SECRET, Instant.now().minusSeconds(3600));

        assertThrows(JwtException.class, () -> decoder.decode(expirado));
    }

    @Test
    void tokenFirmadoConOtroSecretoSeRechaza() throws Exception {
        String falso = token(OTRO_SECRET, Instant.now().plusSeconds(300));

        assertThrows(JwtException.class, () -> decoder.decode(falso));
    }

    @Test
    void tokenMalFormadoSeRechaza() {
        assertThrows(JwtException.class, () -> decoder.decode("esto-no-es-un-jwt"));
    }
}
