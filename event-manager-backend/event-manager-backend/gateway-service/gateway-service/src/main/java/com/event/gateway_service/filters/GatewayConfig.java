package com.event.gateway_service.filters;

import com.event.gateway_service.security.JwtUtils;
import org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.util.List;

import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;

@Configuration
public class GatewayConfig {

    private final JwtUtils jwtUtils;

    public GatewayConfig(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    @Bean
    public RouterFunction<ServerResponse> userServiceRoute() {
        return route("user_service")
                .GET("/users/**", http("http://localhost:8081"))
                .POST("/users/register", http("http://localhost:8081"))
                .POST("/users/login", http("http://localhost:8081"))
                .filter((request, next) -> {
                    String path = request.path();
                    // Bypass auth for login and register
                    if (path.equals("/users/login") || path.equals("/users/register")) {
                        return next.handle(request);
                    }

                    String authHeader = request.headers().firstHeader("Authorization");
                    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                        return ServerResponse.status(HttpStatus.UNAUTHORIZED).build();
                    }

                    String token = authHeader.substring(7);
                    if (!jwtUtils.validateToken(token)) {
                        return ServerResponse.status(HttpStatus.UNAUTHORIZED).build();
                    }

                    return next.handle(request);
                })
                .build();
    }
}
