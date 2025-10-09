package com.nequi.franchise.infrastructure.web.router;

import com.nequi.franchise.infrastructure.web.handler.FranchiseHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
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

import static org.springframework.web.reactive.function.server.RequestPredicates.*;

@Configuration
public class FranchiseRouter {
    
    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/api/v1/franchises",
            method = RequestMethod.POST,
            operation = @Operation(
                operationId = "createFranchise",
                summary = "Create a new franchise",
                description = "Creates a new franchise with the provided name",
                requestBody = @RequestBody(
                    description = "Franchise creation request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.request.CreateFranchiseRequest.class)
                    )
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "201",
                        description = "Franchise created successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.FranchiseResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request data"),
                    @ApiResponse(responseCode = "409", description = "Franchise with same name already exists")
                }
            )
        ),
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/name",
            method = RequestMethod.PUT,
            operation = @Operation(
                operationId = "updateFranchiseName",
                summary = "Update franchise name",
                description = "Updates the name of an existing franchise",
                parameters = {
                    @Parameter(
                        name = "franchiseId",
                        description = "Franchise ID",
                        required = true,
                        in = ParameterIn.PATH
                    )
                },
                requestBody = @RequestBody(
                    description = "Franchise name update request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.request.UpdateFranchiseNameRequest.class)
                    )
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Franchise name updated successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.FranchiseResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request data"),
                    @ApiResponse(responseCode = "404", description = "Franchise not found"),
                    @ApiResponse(responseCode = "409", description = "Franchise with same name already exists")
                }
            )
        ),
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/top-stock-products",
            method = RequestMethod.GET,
            operation = @Operation(
                operationId = "getTopStockProducts",
                summary = "Get top stock products by franchise",
                description = "Gets the product with highest stock for each branch in a franchise",
                parameters = {
                    @Parameter(
                        name = "franchiseId",
                        description = "Franchise ID",
                        required = true,
                        in = ParameterIn.PATH
                    )
                },
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Top stock products retrieved successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.TopStockProductResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "404", description = "Franchise not found")
                }
            )
        )
    })
    public RouterFunction<ServerResponse> franchiseRoutes(FranchiseHandler franchiseHandler) {
        return RouterFunctions.route()
                .POST("/api/v1/franchises", 
                    accept(MediaType.APPLICATION_JSON), 
                    franchiseHandler::createFranchise)
                .PUT("/api/v1/franchises/{franchiseId}/name", 
                    accept(MediaType.APPLICATION_JSON), 
                    franchiseHandler::updateFranchiseName)
                .GET("/api/v1/franchises/{franchiseId}/top-stock-products", 
                    franchiseHandler::getTopStockProducts)
                .build();
    }
}
