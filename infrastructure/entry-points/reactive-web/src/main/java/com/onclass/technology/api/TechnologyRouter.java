package com.onclass.technology.api;

import com.onclass.technology.api.dto.ErrorResponse;
import com.onclass.technology.api.dto.RegisterTechnologyRequest;
import com.onclass.technology.api.dto.TechnologyResponse;
import com.onclass.technology.api.dto.TechnologySummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class TechnologyRouter {

    public static final String TECHNOLOGIES_PATH = "/api/v1/technologies";

    @Bean
    @RouterOperations({
            @RouterOperation(path = TECHNOLOGIES_PATH, method = RequestMethod.POST, operation = @Operation(
                    operationId = "registerTechnology",
                    summary = "Registrar una tecnología",
                    description = "Solo para administradores. El nombre no se puede repetir, sin distinguir mayúsculas.",
                    tags = "Tecnologías",
                    requestBody = @RequestBody(required = true,
                            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                    schema = @Schema(implementation = RegisterTechnologyRequest.class))),
                    responses = {
                            @ApiResponse(responseCode = "201", description = "Tecnología registrada",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = TechnologyResponse.class))),
                            @ApiResponse(responseCode = "400", description = "Datos inválidos",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "403", description = "El usuario no es administrador",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "409", description = "El nombre ya está registrado",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Error interno",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class)))
                    })),
            @RouterOperation(path = TECHNOLOGIES_PATH, method = RequestMethod.GET, operation = @Operation(
                    operationId = "findTechnologiesByIds",
                    summary = "Consultar tecnologías por id",
                    description = "Solo para administradores. Devuelve las que existen y omite las demás.",
                    tags = "Tecnologías",
                    parameters = @Parameter(name = "ids", in = ParameterIn.QUERY, required = true,
                            description = "Ids separados por comas", example = "1,2,3",
                            schema = @Schema(type = "string")),
                    responses = {
                            @ApiResponse(responseCode = "200", description = "Tecnologías encontradas",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            array = @ArraySchema(schema = @Schema(
                                                    implementation = TechnologySummaryResponse.class)))),
                            @ApiResponse(responseCode = "400", description = "Falta el parámetro ids o no es numérico",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "401", description = "Token ausente, inválido o vencido",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "403", description = "El usuario no es administrador",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class))),
                            @ApiResponse(responseCode = "500", description = "Error interno",
                                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = ErrorResponse.class)))
                    }))
    })
    public RouterFunction<ServerResponse> technologyRoutes(TechnologyHandler handler) {
        return RouterFunctions.route()
                .POST(TECHNOLOGIES_PATH, handler::register)
                .GET(TECHNOLOGIES_PATH, handler::findByIds)
                .build();
    }
}
