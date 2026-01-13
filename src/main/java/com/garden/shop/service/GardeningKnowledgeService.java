package com.garden.shop.service;

import com.garden.shop.dto.GardeningKnowledgeDTO;
import com.garden.shop.model.GardeningKnowledge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface GardeningKnowledgeService {
    GardeningKnowledge saveKnowledge(GardeningKnowledge knowledge);
    
    Optional<GardeningKnowledge> findById(Long id);
    
    Page<GardeningKnowledgeDTO> findAllKnowledge(Pageable pageable);
    
    Page<GardeningKnowledgeDTO> findByCategory(String category, Pageable pageable);
    
    Page<GardeningKnowledgeDTO> searchKnowledge(String keyword, Pageable pageable);
    
    void incrementViewCount(Long id);
    
    void deleteKnowledge(Long id);
}
