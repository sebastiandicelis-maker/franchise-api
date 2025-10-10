package com.nequi.franchise.infrastructure.adapters.persistenceadapter;

import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.domain.model.TopStockProduct;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.ProductEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper.ProductEntityMapper;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.BranchRepository;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductPersistenceAdapterTest {

	@Mock
	private ProductRepository productRepository;

	@Mock
	private BranchRepository branchRepository;

	@Mock
	private ProductEntityMapper productEntityMapper;

	@Mock
	private ReactiveMongoTemplate reactiveMongoTemplate;

	private ProductPersistenceAdapter productPersistenceAdapter;

	@BeforeEach
	void setUp() {
		productPersistenceAdapter = new ProductPersistenceAdapter(productRepository, branchRepository, productEntityMapper, reactiveMongoTemplate);
	}

	@Test
	void shouldSaveProductSuccessfully() {
		// Given
		Product product = new Product("123", "Test Product", 50, "branch123", LocalDateTime.now(), LocalDateTime.now());
		ProductEntity entity = new ProductEntity("123", "Test Product", 50, "branch123", LocalDateTime.now(), LocalDateTime.now());

		when(productEntityMapper.toEntity(product)).thenReturn(entity);
		when(productRepository.save(entity)).thenReturn(Mono.just(entity));
		when(productEntityMapper.toDomain(entity)).thenReturn(product);

		// When & Then
		StepVerifier.create(productPersistenceAdapter.save(product))
				.expectNext(product)
				.verifyComplete();
	}

	@Test
	void shouldFindProductByIdSuccessfully() {
		// Given
		String productId = "123";
		Product product = new Product(productId, "Test Product", 50, "branch123", LocalDateTime.now(), LocalDateTime.now());
		ProductEntity entity = new ProductEntity(productId, "Test Product", 50, "branch123", LocalDateTime.now(), LocalDateTime.now());

		when(productRepository.findById(productId)).thenReturn(Mono.just(entity));
		when(productEntityMapper.toDomain(entity)).thenReturn(product);

		// When & Then
		StepVerifier.create(productPersistenceAdapter.findById(productId))
				.expectNext(product)
				.verifyComplete();
	}

	@Test
	void shouldReturnEmptyWhenProductNotFound() {
		// Given
		String productId = "123";

		when(productRepository.findById(productId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(productPersistenceAdapter.findById(productId))
				.verifyComplete();
	}


	@Test
	void shouldDeleteProductByIdSuccessfully() {
		// Given
		String productId = "123";

		when(productRepository.deleteById(productId)).thenReturn(Mono.empty());

		// When & Then
		StepVerifier.create(productPersistenceAdapter.deleteById(productId))
				.verifyComplete();
	}
}