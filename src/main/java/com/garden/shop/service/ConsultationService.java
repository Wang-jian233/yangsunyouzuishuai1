package com.garden.shop.service;

import com.garden.shop.dto.ConsultationDTO;
import com.garden.shop.model.Consultation;
import com.garden.shop.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ConsultationService {
    Consultation saveConsultation(Consultation consultation);
    
    Optional<Consultation> findById(Long id);
    
    Page<ConsultationDTO> findAllConsultations(Pageable pageable);
    
    Page<ConsultationDTO> findByUser(User user, Pageable pageable);
    
    List<ConsultationDTO> findByReplyStatus(String replyStatus);
    
    Consultation replyConsultation(Long id, String reply);
    
    void deleteConsultation(Long id);
}
