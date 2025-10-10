package com.nequi.franchise.infrastructure.entrypoints.mapper;

import com.nequi.franchise.domain.model.Franchise;
import com.nequi.franchise.domain.model.TopStockProduct;
import com.nequi.franchise.infrastructure.entrypoints.dto.FranchiseDTO;
import com.nequi.franchise.infrastructure.entrypoints.dto.TopStockProductDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FranchiseMapper {
    
    FranchiseDTO franchiseToDTO(Franchise franchise);
    
    TopStockProductDTO topStockProductToDTO(TopStockProduct topStockProduct);
}
