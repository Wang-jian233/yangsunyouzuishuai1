package com.garden.shop.controller;

import com.garden.shop.dto.GardeningKnowledgeDTO;
import com.garden.shop.model.GardeningKnowledge;
import com.garden.shop.service.GardeningKnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class GardeningKnowledgeController {
    
    @Autowired
    private GardeningKnowledgeService knowledgeService;
    
    /**
     * 创建园艺知识文章
     */
    @PostMapping
    public ResponseEntity<GardeningKnowledge> createKnowledge(@Valid @RequestBody GardeningKnowledge knowledge) {
        GardeningKnowledge savedKnowledge = knowledgeService.saveKnowledge(knowledge);
        return ResponseEntity.ok(savedKnowledge);
    }
    
    /**
     * 根据ID获取园艺知识详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<GardeningKnowledge> getKnowledgeById(@PathVariable Long id) {
        // 增加浏览次数
        knowledgeService.incrementViewCount(id);
        
        return knowledgeService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 获取所有园艺知识（分页）
     */
    @GetMapping
    public ResponseEntity<Page<GardeningKnowledgeDTO>> getAllKnowledge(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GardeningKnowledgeDTO> knowledge = knowledgeService.findAllKnowledge(pageable);
        return ResponseEntity.ok(knowledge);
    }
    
    /**
     * 根据分类获取园艺知识（分页）
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Page<GardeningKnowledgeDTO>> getKnowledgeByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GardeningKnowledgeDTO> knowledge = knowledgeService.findByCategory(category, pageable);
        return ResponseEntity.ok(knowledge);
    }
    
    /**
     * 搜索园艺知识（分页）
     */
    @GetMapping("/search")
    public ResponseEntity<Page<GardeningKnowledgeDTO>> searchKnowledge(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<GardeningKnowledgeDTO> knowledge = knowledgeService.searchKnowledge(keyword, pageable);
        return ResponseEntity.ok(knowledge);
    }
    
    /**
     * 删除园艺知识
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteKnowledge(@PathVariable Long id) {
        knowledgeService.deleteKnowledge(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Knowledge deleted successfully!");
        return ResponseEntity.ok(response);
    }
}
