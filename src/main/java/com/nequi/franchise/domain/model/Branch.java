package com.nequi.franchise.domain.model;

import com.nequi.franchise.domain.constants.Constants;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;

import java.time.LocalDateTime;
import java.util.List;

public record Branch(
	String id,
	String name,
	String franchiseId,
	List<String> productIds,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
	
	public Branch {
		if (name == null || name.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.BRANCH_NAME_EMPTY);
		}
		if (name.trim().length() < Constants.MIN_NAME_LENGTH || name.trim().length() > Constants.MAX_NAME_LENGTH) {
			throw new BusinessException(TechnicalMessage.BRANCH_NAME_INVALID);
		}
		if (franchiseId == null || franchiseId.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.FRANCHISE_NOT_FOUND);
		}
	}
	
	public static Branch create(String name, String franchiseId) {
		return new Branch(
			null,
			name.trim(),
			franchiseId,
			List.of(),
			LocalDateTime.now(),
			LocalDateTime.now()
		);
	}
	
	public Branch updateName(String newName) {
		if (newName == null || newName.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.BRANCH_NAME_EMPTY);
		}
		if (newName.trim().length() < Constants.MIN_NAME_LENGTH || newName.trim().length() > Constants.MAX_NAME_LENGTH) {
			throw new BusinessException(TechnicalMessage.BRANCH_NAME_INVALID);
		}
		
		return new Branch(
			this.id,
			newName.trim(),
			this.franchiseId,
			this.productIds,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public Branch addProduct(String productId) {
		if (productId == null || productId.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.PRODUCT_ID_INVALID);
		}
		
		List<String> updatedProductIds = this.productIds.contains(productId) 
			? this.productIds 
			: List.of(this.productIds, List.of(productId)).stream()
				.flatMap(List::stream)
				.toList();
		
		return new Branch(
			this.id,
			this.name,
			this.franchiseId,
			updatedProductIds,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public Branch removeProduct(String productId) {
		List<String> updatedProductIds = this.productIds.stream()
			.filter(id -> !id.equals(productId))
			.toList();
		
		return new Branch(
			this.id,
			this.name,
			this.franchiseId,
			updatedProductIds,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public boolean isValidName(String name) {
		return name != null && !name.trim().isEmpty() 
			&& name.trim().length() >= Constants.MIN_NAME_LENGTH 
			&& name.trim().length() <= Constants.MAX_NAME_LENGTH;
	}
	
	public boolean belongsToFranchise(String franchiseId) {
		return this.franchiseId != null && this.franchiseId.equals(franchiseId);
	}
}
