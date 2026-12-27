package com.onclass.technology.api.error;

import com.onclass.technology.api.dto.ErrorResponse;
import com.onclass.technology.model.exception.BusinessException;
import com.onclass.technology.model.technology.exception.TechnologyAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

@Slf4j
@Order(-2)
@Component
@RequiredArgsConstructor
public class GlobalExceptionHandler implements WebExceptionHandler {

    private final ErrorResponseWriter errorResponseWriter;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable error) {
        if (exchange.getResponse().isCommitted()) {
            return Mono.error(error);
        }
        return switch (error) {
            case TechnologyAlreadyExistsException conflict ->
                    writeBusinessError(exchange, HttpStatus.CONFLICT, conflict);
            case BusinessException invalid -> writeBusinessError(exchange, HttpStatus.BAD_REQUEST, invalid);
            case ResponseStatusException httpError when httpError.getStatusCode().is4xxClientError() ->
                    errorResponseWriter.write(exchange, httpError.getStatusCode(),
                            describe(httpError.getStatusCode()));
            default -> writeUnexpectedError(exchange, error);
        };
    }

    private Mono<Void> writeBusinessError(ServerWebExchange exchange, HttpStatus status, BusinessException error) {
        return errorResponseWriter.write(exchange, status, new ErrorResponse(error.getCode(), error.getMessage()));
    }

    private Mono<Void> writeUnexpectedError(ServerWebExchange exchange, Throwable error) {
        log.error("Error no previsto al procesar la petición", error);
        return errorResponseWriter.write(exchange, HttpStatus.INTERNAL_SERVER_ERROR,
                new ErrorResponse("INTERNAL_ERROR", "Ocurrió un error inesperado. Intenta de nuevo más tarde"));
    }

    private static ErrorResponse describe(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> new ErrorResponse("RESOURCE_NOT_FOUND", "El recurso solicitado no existe");
            case 415 -> new ErrorResponse("UNSUPPORTED_MEDIA_TYPE", "El contenido debe enviarse como application/json");
            default -> new ErrorResponse("INVALID_REQUEST", "La petición está vacía o tiene un formato inválido");
        };
    }
}
