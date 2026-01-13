package com.garden.shop.service.impl;

import com.garden.shop.dto.GardeningKnowledgeDTO;
import com.garden.shop.model.GardeningKnowledge;
import com.garden.shop.repository.GardeningKnowledgeRepository;
import com.garden.shop.service.GardeningKnowledgeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class GardeningKnowledgeServiceImpl implements GardeningKnowledgeService {
    
    @Autowired
    private GardeningKnowledgeRepository knowledgeRepository;
    
    @Override
    @Transactional
    public GardeningKnowledge saveKnowledge(GardeningKnowledge knowledge) {
        return knowledgeRepository.save(knowledge);
    }
    
    @Override
    public Optional<GardeningKnowledge> findById(Long id) {
        return knowledgeRepository.findById(id);
    }
    
    @Override
    public Page<GardeningKnowledgeDTO> findAllKnowledge(Pageable pageable) {
        Page<GardeningKnowledge> knowledgePage = knowledgeRepository.findAll(pageable);
        return knowledgePage.map(this::convertToDTO);
    }
    
    @Override
    public Page<GardeningKnowledgeDTO> findByCategory(String category, Pageable pageable) {
        Page<GardeningKnowledge> knowledgePage = knowledgeRepository.findByCategory(category, pageable);
        return knowledgePage.map(this::convertToDTO);
    }
    
    @Override
    public Page<GardeningKnowledgeDTO> searchKnowledge(String keyword, Pageable pageable) {
        Page<GardeningKnowledge> knowledgePage = knowledgeRepository.findByKeyword(keyword, pageable);
        return knowledgePage.map(this::convertToDTO);
    }
    
    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        Optional<GardeningKnowledge> knowledgeOpt = knowledgeRepository.findById(id);
        if (knowledgeOpt.isPresent()) {
            GardeningKnowledge knowledge = knowledgeOpt.get();
            knowledge.setViewCount(knowledge.getViewCount() + 1);
            knowledgeRepository.save(knowledge);
        }
    }
    
    @Override
    @Transactional
    public void deleteKnowledge(Long id) {
        knowledgeRepository.deleteById(id);
    }
    
    private GardeningKnowledgeDTO convertToDTO(GardeningKnowledge knowledge) {
        GardeningKnowledgeDTO dto = new GardeningKnowledgeDTO();
        BeanUtils.copyProperties(knowledge, dto);
        return dto;
    }
}
