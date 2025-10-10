package com.nequi.franchise.domain.model;

public record TopStockProduct(
	String branchId,
	String branchName,
	String productId,
	String productName,
	Integer stock
) {
	
	public static TopStockProduct of(String branchId, String branchName, Product product) {
		return new TopStockProduct(
			branchId,
			branchName,
			product.id(),
			product.name(),
			product.stock()
		);
	}
}
