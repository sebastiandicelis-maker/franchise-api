package com.nequi.franchise.domain.api;

import com.nequi.franchise.domain.model.Branch;
import reactor.core.publisher.Mono;

public interface BranchServicePort {
	
	Mono<Branch> addBranchToFranchise(String franchiseId, String branchName);
	
	Mono<Branch> updateBranchName(String branchId, String newName);
	
	Mono<Branch> getBranchById(String branchId);
	
	Mono<Boolean> existsById(String branchId);
}
