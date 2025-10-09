package com.nequi.franchise.application.usecase.product;

import com.nequi.franchise.domain.exception.BranchNotFoundException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.exception.ProductNotFoundException;
import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.domain.repository.BranchRepository;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import com.nequi.franchise.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class RemoveProductFromBranchUseCase {
    
    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    
    /**
     * Removes a product from a branch
     * 
     * @param franchiseId the franchise ID
     * @param branchId the branch ID
     * @param productId the product ID
     * @return Mono<Void> indicating completion
     * @throws FranchiseNotFoundException if the franchise doesn't exist
     * @throws BranchNotFoundException if the branch doesn't exist or doesn't belong to the franchise
     * @throws ProductNotFoundException if the product doesn't exist or doesn't belong to the branch
     * @throws IllegalArgumentException if inputs are invalid
     */
    public Mono<Void> execute(String franchiseId, String branchId, String productId) {
        log.info("Removing product ID: {} from branch: {} in franchise: {}", 
            productId, branchId, franchiseId);
        
        return validateInputs(franchiseId, branchId, productId)
                .then(checkFranchiseExists(franchiseId))
                .then(branchRepository.findById(branchId))
                .switchIfEmpty(Mono.error(BranchNotFoundException.byId(branchId)))
                .flatMap(branch -> validateBranchBelongsToFranchise(branch, franchiseId))
                .then(productRepository.findById(productId))
                .switchIfEmpty(Mono.error(ProductNotFoundException.byId(productId)))
                .flatMap(product -> validateProductBelongsToBranch(product, branchId))
                .flatMap(product -> removeProductFromBranch(product))
                .doOnSuccess(v -> log.info("Product removed successfully: {}", productId))
                .doOnError(error -> log.error("Error removing product: {}", error.getMessage()));
    }
    
    private Mono<Void> validateInputs(String franchiseId, String branchId, String productId) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
        }
        
        if (branchId == null || branchId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch ID cannot be empty"));
        }
        
        if (productId == null || productId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product ID cannot be empty"));
        }
        
        return Mono.empty();
    }
    
    private Mono<Void> checkFranchiseExists(String franchiseId) {
        return franchiseRepository.existsById(franchiseId)
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(FranchiseNotFoundException.byId(franchiseId));
                    }
                    return Mono.empty();
                });
    }
    
    private Mono<Branch> validateBranchBelongsToFranchise(Branch branch, String franchiseId) {
        if (!branch.belongsToFranchise(franchiseId)) {
            return Mono.error(BranchNotFoundException.inFranchise(branch.getId(), franchiseId));
        }
        return Mono.just(branch);
    }
    
    private Mono<Product> validateProductBelongsToBranch(Product product, String branchId) {
        if (!product.belongsToBranch(branchId)) {
            return Mono.error(ProductNotFoundException.byNameAndBranch(product.getName(), branchId));
        }
        return Mono.just(product);
    }
    
    private Mono<Void> removeProductFromBranch(Product product) {
        return branchRepository.findById(product.getBranchId())
                .switchIfEmpty(Mono.error(BranchNotFoundException.byId(product.getBranchId())))
                .flatMap(branch -> {
                    branch.removeProduct(product.getId());
                    return branchRepository.save(branch);
                })
                .then(productRepository.deleteById(product.getId()));
    }
}
