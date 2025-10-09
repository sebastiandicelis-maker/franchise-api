package com.nequi.franchise.infrastructure.repository.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "branches")
@CompoundIndex(name = "name_franchise_idx", def = "{'name': 1, 'franchiseId': 1}", unique = true)
public class BranchEntity {
    
    @Id
    private String id;
    
    @Field("name")
    private String name;
    
    @Indexed
    @Field("franchiseId")
    private String franchiseId;
    
    @Field("productIds")
    @Builder.Default
    private List<String> productIds = new ArrayList<>();
    
    @Field("createdAt")
    private LocalDateTime createdAt;
    
    @Field("updatedAt")
    private LocalDateTime updatedAt;
}
