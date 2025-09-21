package com.example.microservice_spring_cloud_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoders;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoders;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import org.springframework.core.convert.converter.Converter;

@Configuration
public class SecurityConfig {

    //    Gateway только делает легкую проверку, что JWT валиден (подпись, issuer, срок действия).
    //    Если токен неверный → 401. Gateway не проверяет роли — это делают микросервисы.
    @Bean
    public SecurityWebFilterChain springWebFilterChain(ServerHttpSecurity http) {
        http
            .cors(cors -> cors.disable())  // отключаем проверку
            .csrf(csrf -> csrf.disable())
            .authorizeExchange(exchanges -> exchanges
                    .pathMatchers("/api/**").authenticated() // тоже самое что и requestMatchers("/api/**").permitAll() но для WebFlux
                    .anyExchange().permitAll()     // тоже самое что и .anyRequest().authenticated() но для WebFlux
                    //.pathMatchers("/api/admin/**").hasRole("ADMIN") // можно и по ролям делать теперь

            )
            .oauth2ResourceServer(oauth2 -> oauth2
                    .jwt(jwt -> { jwt // Spring автоматически подтянет JwtDecoder по issuer-uri
                            .jwtAuthenticationConverter(jwtAuthenticationConverter()); // твой конвертер ролей
                    }));
        return http.build();
    }

    @Bean  //чтобы можно было по ролям фильтровать
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_"); // префикс для ролей
        grantedAuthoritiesConverter.setAuthoritiesClaimName("realm_access.roles"); // где лежат роли в JWT

        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);

        return new ReactiveJwtAuthenticationConverterAdapter(jwtConverter);
    }


    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder() {
        // Реактивный декодер JWT токена  для WebFlux.
        return ReactiveJwtDecoders.fromIssuerLocation("http://localhost:8080/realms/armhub");
    }
}
