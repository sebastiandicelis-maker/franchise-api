package com.nequi.franchise.infrastructure.web.router;

import com.nequi.franchise.infrastructure.web.handler.ProductHandler;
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
public class ProductRouter {
    
    @Bean
    @RouterOperations({
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/branches/{branchId}/products",
            method = RequestMethod.POST,
            operation = @Operation(
                operationId = "addProduct",
                summary = "Add product to branch",
                description = "Adds a new product to an existing branch",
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
                    description = "Product creation request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.request.CreateProductRequest.class)
                    )
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "201",
                        description = "Product created successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.ProductResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request data"),
                    @ApiResponse(responseCode = "404", description = "Franchise or branch not found"),
                    @ApiResponse(responseCode = "409", description = "Product with same name already exists in branch")
                }
            )
        ),
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}",
            method = RequestMethod.DELETE,
            operation = @Operation(
                operationId = "removeProduct",
                summary = "Remove product from branch",
                description = "Removes a product from a branch",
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
                    ),
                    @Parameter(
                        name = "productId",
                        description = "Product ID",
                        required = true,
                        in = ParameterIn.PATH
                    )
                },
                responses = {
                    @ApiResponse(responseCode = "204", description = "Product removed successfully"),
                    @ApiResponse(responseCode = "404", description = "Franchise, branch, or product not found")
                }
            )
        ),
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock",
            method = RequestMethod.PUT,
            operation = @Operation(
                operationId = "updateProductStock",
                summary = "Update product stock",
                description = "Updates the stock quantity of an existing product",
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
                    ),
                    @Parameter(
                        name = "productId",
                        description = "Product ID",
                        required = true,
                        in = ParameterIn.PATH
                    )
                },
                requestBody = @RequestBody(
                    description = "Product stock update request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.request.UpdateProductStockRequest.class)
                    )
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Product stock updated successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.ProductResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request data"),
                    @ApiResponse(responseCode = "404", description = "Franchise, branch, or product not found")
                }
            )
        ),
        @RouterOperation(
            path = "/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name",
            method = RequestMethod.PUT,
            operation = @Operation(
                operationId = "updateProductName",
                summary = "Update product name",
                description = "Updates the name of an existing product",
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
                    ),
                    @Parameter(
                        name = "productId",
                        description = "Product ID",
                        required = true,
                        in = ParameterIn.PATH
                    )
                },
                requestBody = @RequestBody(
                    description = "Product name update request",
                    required = true,
                    content = @Content(
                        mediaType = "application/json",
                        schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.request.UpdateProductNameRequest.class)
                    )
                ),
                responses = {
                    @ApiResponse(
                        responseCode = "200",
                        description = "Product name updated successfully",
                        content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.nequi.franchise.infrastructure.web.dto.response.ProductResponse.class)
                        )
                    ),
                    @ApiResponse(responseCode = "400", description = "Invalid request data"),
                    @ApiResponse(responseCode = "404", description = "Franchise, branch, or product not found"),
                    @ApiResponse(responseCode = "409", description = "Product with same name already exists in branch")
                }
            )
        )
    })
    public RouterFunction<ServerResponse> productRoutes(ProductHandler productHandler) {
        return RouterFunctions.route()
                .POST("/api/v1/franchises/{franchiseId}/branches/{branchId}/products", 
                    accept(MediaType.APPLICATION_JSON), 
                    productHandler::addProduct)
                .DELETE("/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}", 
                    productHandler::removeProduct)
                .PUT("/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock", 
                    accept(MediaType.APPLICATION_JSON), 
                    productHandler::updateProductStock)
                .PUT("/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name", 
                    accept(MediaType.APPLICATION_JSON), 
                    productHandler::updateProductName)
                .build();
    }
}
