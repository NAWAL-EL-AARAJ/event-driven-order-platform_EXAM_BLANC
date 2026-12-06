package nawal.enset.ma.security;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest(classes = ServletJwtSecurityTest.TestApplication.class, properties = {
        "spring.security.oauth2.resourceserver.jwt.issuer-uri=http://localhost:8180/realms/order-platform",
        "spring.security.oauth2.resourceserver.jwt.jwk-set-uri=http://localhost:8180/realms/order-platform/protocol/openid-connect/certs"
})
@AutoConfigureMockMvc
class ServletJwtSecurityTest {
    @Autowired private MockMvc mockMvc;
    @MockitoBean private JwtDecoder jwtDecoder;

    @BeforeEach
    void configureDecoder() {
        when(jwtDecoder.decode("user-token")).thenReturn(jwt("user-token", "USER"));
        when(jwtDecoder.decode("admin-token")).thenReturn(jwt("admin-token", "ADMIN"));
    }

    @Test
    void rejectsRequestsWithoutJwt() throws Exception {
        mockMvc.perform(get("/secure"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsUserToReadButForbidsWrites() throws Exception {
        mockMvc.perform(get("/secure").header("Authorization", "Bearer user-token"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/secure").header("Authorization", "Bearer user-token"))
                .andExpect(status().isForbidden());
    }

    @Test
    void allowsAdminToWrite() throws Exception {
        mockMvc.perform(post("/secure").header("Authorization", "Bearer admin-token"))
                .andExpect(status().isOk());
    }

    private Jwt jwt(String token, String role) {
        Instant now = Instant.now();
        return Jwt.withTokenValue(token).header("alg", "none").issuedAt(now).expiresAt(now.plusSeconds(300))
                .claim("realm_access", Map.of("roles", java.util.List.of(role))).build();
    }

    @Configuration
    @EnableAutoConfiguration
    @ImportAutoConfiguration(ServletJwtSecurityAutoConfiguration.class)
    @RestController
    static class TestApplication {
        @GetMapping("/secure") String read() { return "ok"; }
        @PostMapping("/secure") String write() { return "ok"; }
    }
}
