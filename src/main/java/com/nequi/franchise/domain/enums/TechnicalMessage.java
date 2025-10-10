package com.nequi.franchise.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum TechnicalMessage {

	// General errors
	INTERNAL_ERROR("500", "Something went wrong, please try again", ""),
	INTERNAL_ERROR_IN_ADAPTERS("PRC501", "Something went wrong in adapters, please try again", ""),
	INVALID_REQUEST("400", "Bad Request, please verify data", ""),
	INVALID_PARAMETERS("400", "Bad Parameters, please verify data", ""),
	UNSUPPORTED_OPERATION("501", "Method not supported, please try again", ""),

	// Franchise errors
	FRANCHISE_CREATED("201", "Franchise created successfully", ""),
	FRANCHISE_NOT_FOUND("404", "Franchise not found", "franchiseId"),
	FRANCHISE_ALREADY_EXISTS("400", "Franchise already exists", "name"),
	FRANCHISE_NAME_INVALID("400", "Invalid franchise name", "name"),
	FRANCHISE_NAME_EMPTY("400", "Franchise name cannot be empty", "name"),

	// Branch errors
	BRANCH_CREATED("201", "Branch created successfully", ""),
	BRANCH_NOT_FOUND("404", "Branch not found", "branchId"),
	BRANCH_NAME_INVALID("400", "Invalid branch name", "name"),
	BRANCH_NAME_EMPTY("400", "Branch name cannot be empty", "name"),
	BRANCH_ID_INVALID("400", "Invalid branch ID", "branchId"),

	// Product errors
	PRODUCT_CREATED("201", "Product created successfully", ""),
	PRODUCT_NOT_FOUND("404", "Product not found", "productId"),
	PRODUCT_NAME_INVALID("400", "Invalid product name", "name"),
	PRODUCT_NAME_EMPTY("400", "Product name cannot be empty", "name"),
	PRODUCT_STOCK_INVALID("400", "Invalid product stock", "stock"),
	PRODUCT_STOCK_NEGATIVE("400", "Product stock cannot be negative", "stock"),
	PRODUCT_ID_INVALID("400", "Invalid product ID", "productId"),

	// Top Stock Products
	TOP_STOCK_PRODUCTS_RETRIEVED("200", "Top stock products retrieved successfully", ""),
	NO_PRODUCTS_FOUND("404", "No products found for franchise", "franchiseId");

	private final String code;
	private final String message;
	private final String param;
}
