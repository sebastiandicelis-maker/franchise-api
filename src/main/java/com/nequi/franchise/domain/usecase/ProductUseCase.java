package com.nequi.franchise.domain.usecase;

import com.nequi.franchise.domain.api.ProductServicePort;
import com.nequi.franchise.domain.enums.TechnicalMessage;
import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.domain.spi.BranchPersistencePort;
import com.nequi.franchise.domain.spi.ProductPersistencePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
public class ProductUseCase implements ProductServicePort {

	private final ProductPersistencePort productPersistencePort;
	private final BranchPersistencePort branchPersistencePort;

	@Override
	public Mono<Product> addProductToBranch(String branchId, String productName, Integer stock) {
		log.info("Adding product '{}' with stock {} to branch ID: {}", productName, stock, branchId);
		
		return branchPersistencePort.findById(branchId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.BRANCH_NOT_FOUND)))
				.then(Mono.just(Product.create(productName, stock, branchId)))
				.flatMap(productPersistencePort::save)
				.doOnSuccess(product -> log.info("Product created successfully with ID: {} for branch: {}", 
					product.id(), branchId))
				.doOnError(error -> log.error("Error adding product to branch: {}", error.getMessage()));
	}

	@Override
	public Mono<Product> removeProductFromBranch(String branchId, String productId) {
		log.info("Removing product ID: {} from branch ID: {}", productId, branchId);
		
		return productPersistencePort.findById(productId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.PRODUCT_NOT_FOUND)))
				.filter(product -> product.belongsToBranch(branchId))
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.PRODUCT_NOT_FOUND)))
				.flatMap(product -> productPersistencePort.deleteById(productId)
						.then(Mono.just(product)))
				.doOnSuccess(product -> log.info("Product removed successfully: {}", product.name()))
				.doOnError(error -> log.error("Error removing product: {}", error.getMessage()));
	}

	@Override
	public Mono<Product> updateProductStock(String productId, Integer newStock) {
		log.info("Updating stock to {} for product ID: {}", newStock, productId);
		
		return productPersistencePort.findById(productId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.PRODUCT_NOT_FOUND)))
				.map(product -> product.updateStock(newStock))
				.flatMap(productPersistencePort::save)
				.doOnSuccess(product -> log.info("Product stock updated successfully for ID: {}", productId))
				.doOnError(error -> log.error("Error updating product stock: {}", error.getMessage()));
	}

	@Override
	public Mono<Product> updateProductName(String productId, String newName) {
		log.info("Updating product name to '{}' for product ID: {}", newName, productId);
		
		return productPersistencePort.findById(productId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.PRODUCT_NOT_FOUND)))
				.map(product -> product.updateName(newName))
				.flatMap(productPersistencePort::save)
				.doOnSuccess(product -> log.info("Product name updated successfully for ID: {}", productId))
				.doOnError(error -> log.error("Error updating product name: {}", error.getMessage()));
	}

	@Override
	public Mono<Product> getProductById(String productId) {
		log.info("Getting product by ID: {}", productId);
		
		return productPersistencePort.findById(productId)
				.switchIfEmpty(Mono.error(new BusinessException(TechnicalMessage.PRODUCT_NOT_FOUND)))
				.doOnSuccess(product -> log.info("Product retrieved successfully: {}", product.name()))
				.doOnError(error -> log.error("Error getting product: {}", error.getMessage()));
	}

	@Override
	public Mono<Boolean> existsById(String productId) {
		log.debug("Checking if product exists by ID: {}", productId);
		
		return productPersistencePort.existsById(productId)
				.doOnNext(exists -> log.debug("Product exists by ID: {}", exists));
	}
}
