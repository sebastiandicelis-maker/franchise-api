package com.nequi.franchise.infrastructure.web.router;

import com.nequi.franchise.infrastructure.web.handler.BranchHandler;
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
public class BranchRouter {
    
    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/branches",
            method = RequestMethod.POST,
            operation = @Operation(
                operationId = "addBranch",
                summary = "Add branch to franchise",
                description = "Adds a new branch to an existing franchise",
                parameters = {
                    @Parameter(
                        name = "franchiseId",
                        description = "Franchise ID",
                        required = true,
                        in = ParameterIn.PATH
                    )
                },
                requestBody = @RequestBody(
                    description = "Branch creation request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.request.CreateBranchRequest.class)
                    )
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "201",
                        description = "Branch created successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.BranchResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request data"),
                    @ApiResponse(responseCode = "404", description = "Franchise not found"),
                    @ApiResponse(responseCode = "409", description = "Branch with same name already exists in franchise")
                }
            )
        ),
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/branches/{branchId}/name",
            method = RequestMethod.PUT,
            operation = @Operation(
                operationId = "updateBranchName",
                summary = "Update branch name",
                description = "Updates the name of an existing branch",
                parameters = {
                    @Parameter(
                        name = "franchiseId",
                        description = "Franchise ID",
                        required = true,
                        in = ParameterIn.PATH
                    ),
                    @Parameter(
                        name = "branchId",
                        description = "Branch ID",
                        required = true,
                        in = ParameterIn.PATH
                    )
                },
                requestBody = @RequestBody(
                    description = "Branch name update request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.request.UpdateBranchNameRequest.class)
                    )
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Branch name updated successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.BranchResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request data"),
                    @ApiResponse(responseCode = "404", description = "Franchise or branch not found"),
                    @ApiResponse(responseCode = "409", description = "Branch with same name already exists in franchise")
                }
            )
        )
    })
    public RouterFunction<ServerResponse> branchRoutes(BranchHandler branchHandler) {
        return RouterFunctions.route()
                .POST("/api/v1/franchises/{franchiseId}/branches", 
                    accept(MediaType.APPLICATION_JSON),
                    branchHandler::addBranch)
                .PUT("/api/v1/franchises/{franchiseId}/branches/{branchId}/name", 
                    accept(MediaType.APPLICATION_JSON),
                    branchHandler::updateBranchName)
                .build();
    }
}
