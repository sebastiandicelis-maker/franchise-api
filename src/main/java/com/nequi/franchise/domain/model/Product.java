package com.nequi.franchise.domain.model;

import com.nequi.franchise.domain.constants.Constants;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;

import java.time.LocalDateTime;

public record Product(
	String id,
	String name,
	Integer stock,
	String branchId,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
	
	public Product {
		if (name == null || name.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.PRODUCT_NAME_EMPTY);
		}
		if (name.trim().length() < Constants.MIN_NAME_LENGTH || name.trim().length() > Constants.MAX_NAME_LENGTH) {
			throw new BusinessException(TechnicalMessage.PRODUCT_NAME_INVALID);
		}
		if (stock == null || stock < Constants.MIN_STOCK_VALUE || stock > Constants.MAX_STOCK_VALUE) {
			throw new BusinessException(TechnicalMessage.PRODUCT_STOCK_INVALID);
		}
		if (branchId == null || branchId.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.BRANCH_NOT_FOUND);
		}
	}
	
	public static Product create(String name, Integer stock, String branchId) {
		return new Product(
			null,
			name.trim(),
			stock,
			branchId,
			LocalDateTime.now(),
			LocalDateTime.now()
		);
	}
	
	public Product updateName(String newName) {
		if (newName == null || newName.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.PRODUCT_NAME_EMPTY);
		}
		if (newName.trim().length() < Constants.MIN_NAME_LENGTH || newName.trim().length() > Constants.MAX_NAME_LENGTH) {
			throw new BusinessException(TechnicalMessage.PRODUCT_NAME_INVALID);
		}
		
		return new Product(
			this.id,
			newName.trim(),
			this.stock,
			this.branchId,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public Product updateStock(Integer newStock) {
		if (newStock == null || newStock < Constants.MIN_STOCK_VALUE || newStock > Constants.MAX_STOCK_VALUE) {
			throw new BusinessException(TechnicalMessage.PRODUCT_STOCK_INVALID);
		}
		
		return new Product(
			this.id,
			this.name,
			newStock,
			this.branchId,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public Product increaseStock(Integer quantity) {
		if (quantity == null || quantity < 0) {
			throw new BusinessException(TechnicalMessage.PRODUCT_STOCK_NEGATIVE);
		}
		
		int newStock = this.stock + quantity;
		if (newStock > Constants.MAX_STOCK_VALUE) {
			throw new BusinessException(TechnicalMessage.PRODUCT_STOCK_INVALID);
		}
		
		return new Product(
			this.id,
			this.name,
			newStock,
			this.branchId,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public Product decreaseStock(Integer quantity) {
		if (quantity == null || quantity < 0) {
			throw new BusinessException(TechnicalMessage.PRODUCT_STOCK_NEGATIVE);
		}
		if (this.stock < quantity) {
			throw new BusinessException(TechnicalMessage.PRODUCT_STOCK_INVALID);
		}
		
		return new Product(
			this.id,
			this.name,
			this.stock - quantity,
			this.branchId,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public boolean isValidName(String name) {
		return name != null && !name.trim().isEmpty() 
			&& name.trim().length() >= Constants.MIN_NAME_LENGTH 
			&& name.trim().length() <= Constants.MAX_NAME_LENGTH;
	}
	
	public boolean isValidStock(Integer stock) {
		return stock != null && stock >= Constants.MIN_STOCK_VALUE && stock <= Constants.MAX_STOCK_VALUE;
	}
	
	public boolean belongsToBranch(String branchId) {
		return this.branchId != null && this.branchId.equals(branchId);
	}
}
