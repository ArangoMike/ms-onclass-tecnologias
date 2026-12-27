package com.onclass.technology.api;

import com.onclass.technology.api.dto.RegisterTechnologyRequest;
import com.onclass.technology.api.dto.TechnologyResponse;
import com.onclass.technology.usecase.registertechnology.RegisterTechnologyUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class TechnologyHandler {

    private final RegisterTechnologyUseCase registerTechnologyUseCase;

    public Mono<ServerResponse> register(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(RegisterTechnologyRequest.class)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Request body is required")))
                .flatMap(request -> registerTechnologyUseCase.register(request.name(), request.description()))
                .map(TechnologyResponse::from)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }
}
