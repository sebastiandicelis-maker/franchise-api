package com.nequi.franchise.infrastructure.entrypoints;

import com.nequi.franchise.infrastructure.entrypoints.handler.BranchHandlerImpl;
import com.nequi.franchise.infrastructure.entrypoints.handler.FranchiseHandlerImpl;
import com.nequi.franchise.infrastructure.entrypoints.handler.ProductHandlerImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.*;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {
	
	@Bean
	public RouterFunction<ServerResponse> routerFunction(FranchiseHandlerImpl franchiseHandler,
														BranchHandlerImpl branchHandler,
														ProductHandlerImpl productHandler) {
		return route(POST("/api/v1/franchises"), franchiseHandler::createFranchise)
				.andRoute(PUT("/api/v1/franchises/{franchiseId}/name"), franchiseHandler::updateFranchiseName)
				.andRoute(GET("/api/v1/franchises/{franchiseId}/top-stock-products"), franchiseHandler::getTopStockProducts)
				.andRoute(POST("/api/v1/franchises/{franchiseId}/branches"), branchHandler::addBranchToFranchise)
				.andRoute(PUT("/api/v1/franchises/{franchiseId}/branches/{branchId}/name"), branchHandler::updateBranchName)
				.andRoute(GET("/api/v1/branches/{branchId}"), branchHandler::getBranchById)
				.andRoute(POST("/api/v1/branches/{branchId}/products"), productHandler::addProductToBranch)
				.andRoute(DELETE("/api/v1/branches/{branchId}/products/{productId}"), productHandler::removeProductFromBranch)
				.andRoute(PUT("/api/v1/products/{productId}/stock"), productHandler::updateProductStock)
				.andRoute(PUT("/api/v1/products/{productId}/name"), productHandler::updateProductName)
				.andRoute(GET("/api/v1/products/{productId}"), productHandler::getProductById);
	}
}
