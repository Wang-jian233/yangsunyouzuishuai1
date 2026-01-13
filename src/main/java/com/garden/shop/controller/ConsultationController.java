package com.garden.shop.controller;

import com.garden.shop.dto.ConsultationDTO;
import com.garden.shop.model.Consultation;
import com.garden.shop.model.User;
import com.garden.shop.repository.UserRepository;
import com.garden.shop.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {
    
    @Autowired
    private ConsultationService consultationService;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 创建咨询
     */
    @PostMapping
    public ResponseEntity<Consultation> createConsultation(@Valid @RequestBody Consultation consultation) {
        Consultation savedConsultation = consultationService.saveConsultation(consultation);
        return ResponseEntity.ok(savedConsultation);
    }
    
    /**
     * 根据ID获取咨询详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Consultation> getConsultationById(@PathVariable Long id) {
        return consultationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 获取所有咨询（分页）
     */
    @GetMapping
    public ResponseEntity<Page<ConsultationDTO>> getAllConsultations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ConsultationDTO> consultations = consultationService.findAllConsultations(pageable);
        return ResponseEntity.ok(consultations);
    }
    
    /**
     * 根据用户ID获取咨询（分页）
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<ConsultationDTO>> getConsultationsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ConsultationDTO> consultations = consultationService.findByUser(userOpt.get(), pageable);
        return ResponseEntity.ok(consultations);
    }
    
    /**
     * 根据回复状态获取咨询
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ConsultationDTO>> getConsultationsByStatus(@PathVariable String status) {
        List<ConsultationDTO> consultations = consultationService.findByReplyStatus(status);
        return ResponseEntity.ok(consultations);
    }
    
    /**
     * 回复咨询
     */
    @PutMapping("/{id}/reply")
    public ResponseEntity<Consultation> replyConsultation(
            @PathVariable Long id,
            @RequestBody Map<String, String> requestBody) {
        String reply = requestBody.get("reply");
        if (reply == null || reply.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        Consultation consultation = consultationService.replyConsultation(id, reply);
        if (consultation == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(consultation);
    }
    
    /**
     * 删除咨询
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteConsultation(@PathVariable Long id) {
        consultationService.deleteConsultation(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Consultation deleted successfully!");
        return ResponseEntity.ok(response);
    }
}
