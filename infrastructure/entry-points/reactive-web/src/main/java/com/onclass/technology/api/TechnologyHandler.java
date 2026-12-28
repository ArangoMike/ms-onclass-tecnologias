package com.onclass.technology.api;

import com.onclass.technology.api.dto.RegisterTechnologyRequest;
import com.onclass.technology.api.dto.TechnologyResponse;
import com.onclass.technology.api.dto.TechnologySummaryResponse;
import com.onclass.technology.usecase.findtechnologiesbyids.FindTechnologiesByIdsUseCase;
import com.onclass.technology.usecase.registertechnology.RegisterTechnologyUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TechnologyHandler {

    private static final String IDS_PARAM = "ids";
    private static final String IDS_SEPARATOR = ",";

    private final RegisterTechnologyUseCase registerTechnologyUseCase;
    private final FindTechnologiesByIdsUseCase findTechnologiesByIdsUseCase;

    public Mono<ServerResponse> register(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(RegisterTechnologyRequest.class)
                .switchIfEmpty(Mono.error(() -> new ServerWebInputException("Request body is required")))
                .flatMap(request -> registerTechnologyUseCase.register(request.name(), request.description()))
                .map(TechnologyResponse::from)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED).bodyValue(response));
    }

    public Mono<ServerResponse> findByIds(ServerRequest serverRequest) {
        return Mono.fromSupplier(() -> readIds(serverRequest))
                .flatMapMany(findTechnologiesByIdsUseCase::find)
                .map(TechnologySummaryResponse::from)
                .collectList()
                .flatMap(response -> ServerResponse.ok().bodyValue(response));
    }

    private static List<Long> readIds(ServerRequest serverRequest) {
        String ids = serverRequest.queryParam(IDS_PARAM)
                .orElseThrow(() -> new ServerWebInputException("Query parameter 'ids' is required"));
        try {
            return Arrays.stream(ids.split(IDS_SEPARATOR, -1))
                    .map(String::strip)
                    .map(Long::valueOf)
                    .distinct()
                    .toList();
        } catch (NumberFormatException error) {
            throw new ServerWebInputException("Query parameter 'ids' must contain numbers", null, error);
        }
    }
}
