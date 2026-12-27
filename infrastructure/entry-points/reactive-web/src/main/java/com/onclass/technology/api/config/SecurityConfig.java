package com.onclass.technology.api.config;

import com.onclass.technology.api.TechnologyRouter;
import com.onclass.technology.api.dto.ErrorResponse;
import com.onclass.technology.api.error.ErrorResponseWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.security.web.server.savedrequest.NoOpServerRequestCache;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    private static final String ADMIN_ROLE = "ADMIN";
    private static final String[] DOCUMENTATION_PATHS = {
            "/swagger-ui.html", "/swagger-ui/**", "/webjars/**", "/v3/api-docs", "/v3/api-docs/**"
    };

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                                                         ServerAuthenticationEntryPoint authenticationEntryPoint,
                                                         ServerAccessDeniedHandler accessDeniedHandler) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .logout(ServerHttpSecurity.LogoutSpec::disable)
                .requestCache(cache -> cache.requestCache(NoOpServerRequestCache.getInstance()))
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers(DOCUMENTATION_PATHS).permitAll()
                        .pathMatchers(HttpMethod.POST, TechnologyRouter.TECHNOLOGIES_PATH).hasRole(ADMIN_ROLE)
                        .anyExchange().authenticated())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .oauth2ResourceServer(server -> server
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(Customizer.withDefaults()))
                .build();
    }

    @Bean
    public ServerAuthenticationEntryPoint authenticationEntryPoint(ErrorResponseWriter errorResponseWriter) {
        return (exchange, error) -> errorResponseWriter.write(exchange, HttpStatus.UNAUTHORIZED,
                new ErrorResponse("UNAUTHENTICATED", "Debes enviar un token válido y vigente"));
    }

    @Bean
    public ServerAccessDeniedHandler accessDeniedHandler(ErrorResponseWriter errorResponseWriter) {
        return (exchange, error) -> errorResponseWriter.write(exchange, HttpStatus.FORBIDDEN,
                new ErrorResponse("ACCESS_DENIED", "No tienes permiso para realizar esta acción"));
    }
}
