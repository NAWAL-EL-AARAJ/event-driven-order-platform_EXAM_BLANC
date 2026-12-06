package nawal.enset.ma.gateway.security;

import nawal.enset.ma.security.RealmRoles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.core.convert.converter.Converter;
import reactor.core.publisher.Mono;

@Configuration
public class GatewaySecurityConfiguration {
    @Bean
    SecurityWebFilterChain gatewaySecurityFilterChain(ServerHttpSecurity http) {
        Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtConverter = jwt ->
                Mono.just(new JwtAuthenticationToken(jwt, RealmRoles.from(jwt)));
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(authorize -> authorize
                        .pathMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers(HttpMethod.POST, "/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.GET, "/**").hasAnyRole("ADMIN", "USER")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)))
                .build();
    }
}
