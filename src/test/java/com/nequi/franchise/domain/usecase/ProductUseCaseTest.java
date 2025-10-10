package com.nequi.franchise.domain.usecase;

import com.nequi.franchise.domain.exceptions.BusinessException;
import com.nequi.franchise.domain.exceptions.TechnicalException;
import com.nequi.franchise.domain.model.Branch;
import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.domain.spi.BranchPersistencePort;
import com.nequi.franchise.domain.spi.ProductPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {

	@Mock
	private ProductPersistencePort productPersistencePort;

	@Mock
	private BranchPersistencePort branchPersistencePort;

	private ProductUseCase productUseCase;

	@BeforeEach
	void setUp() {
		productUseCase = new ProductUseCase(productPersistencePort, branchPersistencePort);
	}

	@Test
	void shouldAddProductToBranchSuccessfully() {
		// Given
		String branchId = "123";
		String productName = "Test Product";
		Integer stock = 50;
		Branch branch = new Branch(branchId, "Test Branch", "franchise123", List.of(), LocalDateTime.now(), LocalDateTime.now());
		Product newProduct = new Product("456", productName, stock, branchId, LocalDateTime.now(), LocalDateTime.now());

		when(branchPersistencePort.findById(branchId)).thenReturn(Mono.just(branch));
		when(productPersistencePort.save(any(Product.class))).thenReturn(Mono.just(newProduct));

		// When & Then
		StepVerifier.create(productUseCase.addProductToBranch(branchId, productName, stock))
				.expectNext(newProduct)
				.verifyComplete();
	}

	@Test
	void shouldThrowBusinessExceptionWhenBranchNotFound() {
		// Given
		String branchId = "123";
		String productName = "Test Product";
		Integer stock = 50;

		when(branchPersistencePort.findById(branchId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(productUseCase.addProductToBranch(branchId, productName, stock))
				.expectError(BusinessException.class)
				.verify();
	}

	@Test
	void shouldRemoveProductFromBranchSuccessfully() {
		// Given
		String branchId = "123";
		String productId = "456";
		Product product = new Product(productId, "Test Product", 50, branchId, LocalDateTime.now(), LocalDateTime.now());

		when(productPersistencePort.findById(productId)).thenReturn(Mono.just(product));
		when(productPersistencePort.deleteById(productId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(productUseCase.removeProductFromBranch(branchId, productId))
				.expectNext(product)
				.verifyComplete();
	}

	@Test
	void shouldUpdateProductStockSuccessfully() {
		// Given
		String productId = "456";
		Integer newStock = 100;
		Product existingProduct = new Product(productId, "Test Product", 50, "branch123", LocalDateTime.now(), LocalDateTime.now());
		Product updatedProduct = new Product(productId, "Test Product", newStock, "branch123", LocalDateTime.now(), LocalDateTime.now());

		when(productPersistencePort.findById(productId)).thenReturn(Mono.just(existingProduct));
		when(productPersistencePort.save(any(Product.class))).thenReturn(Mono.just(updatedProduct));

		// When & Then
		StepVerifier.create(productUseCase.updateProductStock(productId, newStock))
				.expectNext(updatedProduct)
				.verifyComplete();
	}

	@Test
	void shouldGetProductByIdSuccessfully() {
		// Given
		String productId = "456";
		Product expectedProduct = new Product(productId, "Test Product", 50, "branch123", LocalDateTime.now(), LocalDateTime.now());

		when(productPersistencePort.findById(productId)).thenReturn(Mono.just(expectedProduct));

		// When & Then
		StepVerifier.create(productUseCase.getProductById(productId))
				.expectNext(expectedProduct)
				.verifyComplete();
	}

	@Test
	void shouldHandleTechnicalExceptionWhenPersistenceFails() {
		// Given
		String branchId = "123";
		String productName = "Test Product";
		Integer stock = 50;

		when(branchPersistencePort.findById(branchId)).thenReturn(Mono.error(new RuntimeException("Database error")));

		// When & Then
		StepVerifier.create(productUseCase.addProductToBranch(branchId, productName, stock))
				.expectError(RuntimeException.class)
				.verify();
	}
}