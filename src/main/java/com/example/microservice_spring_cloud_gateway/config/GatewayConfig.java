package com.example.microservice_spring_cloud_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {


    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // с 8080/api/test => перекинет на 7077/api/test-gatway
                .route("rewrite_example",
                        r -> r.path("/api/test")
                                .filters(f -> f.rewritePath("/api/test", "/api/test-gatway"))// Применяем фильтр переписывания пути
                                .uri("http://localhost:7077")) // Все подходящие запросы будут проксированы на этот URI

                .route("host_route",  // Host Route
                        r -> r.host("*.myhost.org") //Применяется, если хост запроса соответствует шаблону *.myhost.org
                          .uri("https://httpbin.org"))      // Gateway перенаправляет (проксирует) запрос на этот адрес.
                .build();
    }
}


//.route("path_route", r -> r.path("/get") //Условие маршрута: путь запроса /get
//.route("host_route", r -> r.host("*.myhost.org") //Условие маршрута: хост запроса соответствует *.myhost.org
//.route("rewrite_route", r -> r.host("*.rewrite.org")  //Фильтр: переписывает путь /foo/... → /...
//.route("circuit_breaker_route", r -> r.host("*.circuitbreaker.org") //прервётся/выдаст ошибку, без fallback
//.route("circuit_breaker_fallback_route", r -> r.host("*.circuitbreakerfallback.org") //Фильтр: Circuit Breaker → если целевой
// сервис недоступен, использовать fallback /circuitbreakerfallback
//.route("limit_route", r -> r  //RequestRateLimiter → ограничение числа запросов (rate limiting) и от dos-атак


//@Bean
//public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
//    return builder.routes()
//        .route("path_route", r -> r.path("/get") //Условие маршрута: путь запроса /get
//                .uri("https://httpbin.org"))
//        .route("host_route", r -> r.host("*.myhost.org") //Условие маршрута: хост запроса соответствует *.myhost.org
//                .uri("https://httpbin.org"))
//        .route("rewrite_route", r -> r.host("*.rewrite.org")  //Фильтр: переписывает путь /foo/... → /...
//                .filters(f -> f.rewritePath("/foo/(?<segment>.*)", "/${segment}"))
//                .uri("https://httpbin.org"))
//        .route("circuit_breaker_route", r -> r.host("*.circuitbreaker.org") //прервётся/выдаст ошибку, без fallback
//                .filters(f -> f.circuitBreaker(c -> c.setName("slowcmd")))
//                .uri("https://httpbin.org"))
//        .route("circuit_breaker_fallback_route", r -> r.host("*.circuitbreakerfallback.org") //Фильтр: Circuit Breaker → если целевой сервис недоступен, использовать fallback /circuitbreakerfallback
//                .filters(f -> f.circuitBreaker(c -> c.setName("slowcmd").setFallbackUri("forward:/circuitbrekerfallback")))
//                .uri("https://httpbin.org"))
//        .route("limit_route", r -> r  //RequestRateLimiter → ограничение числа запросов (rate limiting) и от dos-атак
//                .host("*.limited.org").and().path("/anything/**")
//                .filters(f -> f.requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter())))
//                .uri("https://httpbin.org"))
//        .build();
//}