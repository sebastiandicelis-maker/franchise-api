package com.nequi.franchise.infrastructure.web.router;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;

@Configuration
public class HealthRouter {

    @Bean
    public RouterFunction<ServerResponse> healthRoutes() {
        return RouterFunctions.route()
                .GET("/health", request -> 
                    ServerResponse.ok()
                        .body(Mono.just("Franchise API is running!"), String.class))
                .build();
    }
}
