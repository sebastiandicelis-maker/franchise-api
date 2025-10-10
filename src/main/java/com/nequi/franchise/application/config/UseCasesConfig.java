package com.nequi.franchise.application.config;

import com.nequi.franchise.domain.api.BranchServicePort;
import com.nequi.franchise.domain.api.FranchiseServicePort;
import com.nequi.franchise.domain.api.ProductServicePort;
import com.nequi.franchise.domain.spi.BranchPersistencePort;
import com.nequi.franchise.domain.spi.FranchisePersistencePort;
import com.nequi.franchise.domain.spi.ProductPersistencePort;
import com.nequi.franchise.domain.usecase.BranchUseCase;
import com.nequi.franchise.domain.usecase.FranchiseUseCase;
import com.nequi.franchise.domain.usecase.ProductUseCase;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.BranchPersistenceAdapter;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.FranchisePersistenceAdapter;
import com.nequi.franchise.infrastructure.adapters.persistenceadapter.ProductPersistenceAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class UseCasesConfig {

	@Bean
	public FranchisePersistencePort franchisePersistencePort(FranchisePersistenceAdapter franchisePersistenceAdapter) {
		return franchisePersistenceAdapter;
	}

	@Bean
	public BranchPersistencePort branchPersistencePort(BranchPersistenceAdapter branchPersistenceAdapter) {
		return branchPersistenceAdapter;
	}

	@Bean
	public ProductPersistencePort productPersistencePort(ProductPersistenceAdapter productPersistenceAdapter) {
		return productPersistenceAdapter;
	}

	@Bean
	public FranchiseServicePort franchiseServicePort(FranchisePersistencePort franchisePersistencePort, 
													 ProductPersistencePort productPersistencePort) {
		return new FranchiseUseCase(franchisePersistencePort, productPersistencePort);
	}

	@Bean
	public BranchServicePort branchServicePort(BranchPersistencePort branchPersistencePort, 
											   FranchisePersistencePort franchisePersistencePort) {
		return new BranchUseCase(branchPersistencePort, franchisePersistencePort);
	}

	@Bean
	public ProductServicePort productServicePort(ProductPersistencePort productPersistencePort, 
												 BranchPersistencePort branchPersistencePort) {
		return new ProductUseCase(productPersistencePort, branchPersistencePort);
	}
}
