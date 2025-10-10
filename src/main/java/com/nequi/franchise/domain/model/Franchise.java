package com.nequi.franchise.domain.model;

import com.nequi.franchise.domain.constants.Constants;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;

import java.time.LocalDateTime;
import java.util.List;

public record Franchise(
	String id,
	String name,
	List<String> branchIds,
	LocalDateTime createdAt,
	LocalDateTime updatedAt
) {
	
	public Franchise {
		if (name == null || name.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.FRANCHISE_NAME_EMPTY);
		}
		if (name.trim().length() < Constants.MIN_NAME_LENGTH || name.trim().length() > Constants.MAX_NAME_LENGTH) {
			throw new BusinessException(TechnicalMessage.FRANCHISE_NAME_INVALID);
		}
	}
	
	public static Franchise create(String name) {
		return new Franchise(
			null,
			name.trim(),
			List.of(),
			LocalDateTime.now(),
			LocalDateTime.now()
		);
	}
	
	public Franchise updateName(String newName) {
		if (newName == null || newName.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.FRANCHISE_NAME_EMPTY);
		}
		if (newName.trim().length() < Constants.MIN_NAME_LENGTH || newName.trim().length() > Constants.MAX_NAME_LENGTH) {
			throw new BusinessException(TechnicalMessage.FRANCHISE_NAME_INVALID);
		}
		
		return new Franchise(
			this.id,
			newName.trim(),
			this.branchIds,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public Franchise addBranch(String branchId) {
		if (branchId == null || branchId.trim().isEmpty()) {
			throw new BusinessException(TechnicalMessage.BRANCH_ID_INVALID);
		}
		
		List<String> updatedBranchIds = this.branchIds.contains(branchId) 
			? this.branchIds 
			: List.of(this.branchIds, List.of(branchId)).stream()
				.flatMap(List::stream)
				.toList();
		
		return new Franchise(
			this.id,
			this.name,
			updatedBranchIds,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public Franchise removeBranch(String branchId) {
		List<String> updatedBranchIds = this.branchIds.stream()
			.filter(id -> !id.equals(branchId))
			.toList();
		
		return new Franchise(
			this.id,
			this.name,
			updatedBranchIds,
			this.createdAt,
			LocalDateTime.now()
		);
	}
	
	public boolean isValidName(String name) {
		return name != null && !name.trim().isEmpty() 
			&& name.trim().length() >= Constants.MIN_NAME_LENGTH 
			&& name.trim().length() <= Constants.MAX_NAME_LENGTH;
	}
}
