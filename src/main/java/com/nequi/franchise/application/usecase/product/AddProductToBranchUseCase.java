package com.nequi.franchise.application.usecase.product;

import com.nequi.franchise.domain.exception.BranchNotFoundException;
import com.nequi.franchise.domain.exception.DuplicateEntityException;
import com.nequi.franchise.domain.exception.FranchiseNotFoundException;
import com.nequi.franchise.domain.model.branch.Branch;
import com.nequi.franchise.domain.model.product.Product;
import com.nequi.franchise.domain.repository.BranchRepository;
import com.nequi.franchise.domain.repository.FranchiseRepository;
import com.nequi.franchise.domain.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddProductToBranchUseCase {
    
    private final FranchiseRepository franchiseRepository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    
    /**
     * Adds a new product to an existing branch
     * 
     * @param franchiseId the franchise ID
     * @param branchId the branch ID
     * @param productName the product name
     * @param stock the initial stock quantity
     * @return Mono<Product> the created product
     * @throws FranchiseNotFoundException if the franchise doesn't exist
     * @throws BranchNotFoundException if the branch doesn't exist or doesn't belong to the franchise
     * @throws IllegalArgumentException if inputs are invalid
     * @throws DuplicateEntityException if a product with the same name already exists in the branch
     */
    public Mono<Product> execute(String franchiseId, String branchId, String productName, Integer stock) {
        log.info("Adding product '{}' with stock {} to branch ID: {} in franchise: {}", 
            productName, stock, branchId, franchiseId);
        
        return validateInputs(franchiseId, branchId, productName, stock)
                .then(checkFranchiseExists(franchiseId))
                .then(branchRepository.findById(branchId))
                .switchIfEmpty(Mono.error(BranchNotFoundException.byId(branchId)))
                .flatMap(branch -> validateBranchBelongsToFranchise(branch, franchiseId))
                .then(checkProductNameUniqueness(branchId, productName))
                .then(createAndSaveProduct(branchId, productName, stock))
                .flatMap(this::updateBranchWithProduct)
                .doOnSuccess(product -> log.info("Product created successfully with ID: {} for branch: {}", 
                    product.getId(), branchId))
                .doOnError(error -> log.error("Error adding product to branch: {}", error.getMessage()));
    }
    
    private Mono<Void> validateInputs(String franchiseId, String branchId, String productName, Integer stock) {
        if (franchiseId == null || franchiseId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Franchise ID cannot be empty"));
        }
        
        if (branchId == null || branchId.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Branch ID cannot be empty"));
        }
        
        if (productName == null || productName.trim().isEmpty()) {
            return Mono.error(new IllegalArgumentException("Product name cannot be empty"));
        }
        
        if (stock == null || stock < 0) {
            return Mono.error(new IllegalArgumentException("Stock quantity cannot be negative"));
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
    
    private Mono<Void> checkProductNameUniqueness(String branchId, String productName) {
        return productRepository.existsByNameAndBranchId(productName.trim(), branchId)
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(DuplicateEntityException.product(productName.trim(), branchId));
                    }
                    return Mono.empty();
                });
    }
    
    private Mono<Product> createAndSaveProduct(String branchId, String productName, Integer stock) {
        Product product = Product.builder()
                .name(productName.trim())
                .stock(stock)
                .branchId(branchId)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        
        return productRepository.save(product);
    }
    
    private Mono<Product> updateBranchWithProduct(Product product) {
        return branchRepository.findById(product.getBranchId())
                .switchIfEmpty(Mono.error(BranchNotFoundException.byId(product.getBranchId())))
                .flatMap(branch -> {
                    branch.addProduct(product.getId());
                    return branchRepository.save(branch);
                })
                .then(Mono.just(product));
    }
}
