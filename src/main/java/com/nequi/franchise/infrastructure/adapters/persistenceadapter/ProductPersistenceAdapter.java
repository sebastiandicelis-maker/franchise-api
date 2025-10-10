package com.nequi.franchise.infrastructure.adapters.persistenceadapter;

import com.nequi.franchise.domain.model.Product;
import com.nequi.franchise.domain.model.TopStockProduct;
import com.nequi.franchise.domain.spi.ProductPersistencePort;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.BranchEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.entity.ProductEntity;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.mapper.ProductEntityMapper;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.BranchRepository;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductPersistenceAdapter implements ProductPersistencePort {

	private final ProductRepository productRepository;
	private final BranchRepository branchRepository;
	private final ProductEntityMapper productEntityMapper;
	private final ReactiveMongoTemplate mongoTemplate;

	@Override
	public Mono<Product> save(Product product) {
		log.debug("Saving product: {}", product.name());
		ProductEntity entity = productEntityMapper.toEntity(product);
		return productRepository.save(entity)
				.map(productEntityMapper::toDomain);
	}

	@Override
	public Mono<Product> findById(String id) {
		log.debug("Finding product by ID: {}", id);
		return productRepository.findById(id)
				.map(productEntityMapper::toDomain);
	}

	@Override
	public Mono<Boolean> existsById(String id) {
		log.debug("Checking if product exists by ID: {}", id);
		return productRepository.existsById(id);
	}

	@Override
	public Mono<Void> deleteById(String id) {
		log.debug("Deleting product by ID: {}", id);
		return productRepository.deleteById(id).then();
	}

	public Flux<TopStockProduct> findTopStockProductsByFranchiseId(String franchiseId) {
		log.debug("Finding top stock products by franchise ID: {}", franchiseId);
		
		// First, get all branches for the franchise
		Query branchQuery = new Query(Criteria.where("franchiseId").is(franchiseId));
		
		return mongoTemplate.find(branchQuery, BranchEntity.class)
				.flatMap(branch -> {
					// For each branch, find the product with highest stock
					Query productQuery = new Query(Criteria.where("branchId").is(branch.getId()));
					productQuery.with(Sort.by(Sort.Direction.DESC, "stock"));
					productQuery.limit(1);
					
					return mongoTemplate.findOne(productQuery, ProductEntity.class)
							.map(product -> TopStockProduct.of(
								branch.getId(),
								branch.getName(),
								productEntityMapper.toDomain(product)
							));
				});
	}
}