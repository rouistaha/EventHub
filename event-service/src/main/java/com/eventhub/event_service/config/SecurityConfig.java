
package com.eventhub.event_service.config;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@Configuration
public class SecurityConfig {

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess =
                    jwt.getClaim("realm_access");

            if (realmAccess == null ||
                !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return List.of();
            }

            return roles.stream()
                    .map(role -> new SimpleGrantedAuthority(
                            "ROLE_" + role.toString()))
                    .collect(Collectors.toList());
        });

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth

                // Viewing events: any authenticated user
                .requestMatchers(HttpMethod.GET, "/api/events/**")
                    .authenticated()

                // Reserving and releasing seats
                .requestMatchers(HttpMethod.POST,
                        "/api/events/*/reserve",
                        "/api/events/*/release")
                    .hasAnyRole("PARTICIPANT", "ORGANISATEUR", "ADMIN")

                // Creating, updating and deleting events
                .requestMatchers(HttpMethod.POST, "/api/events/**")
                    .hasAnyRole("ORGANISATEUR", "ADMIN")

                .requestMatchers(HttpMethod.PUT, "/api/events/**")
                    .hasAnyRole("ORGANISATEUR", "ADMIN")

                .requestMatchers(HttpMethod.DELETE, "/api/events/**")
                    .hasAnyRole("ORGANISATEUR", "ADMIN")

                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(
                        jwtAuthenticationConverter()))
            );

        return http.build();
    }
}
