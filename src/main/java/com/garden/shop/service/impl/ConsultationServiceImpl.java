package com.garden.shop.service.impl;

import com.garden.shop.dto.ConsultationDTO;
import com.garden.shop.model.Consultation;
import com.garden.shop.model.User;
import com.garden.shop.repository.ConsultationRepository;
import com.garden.shop.service.ConsultationService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ConsultationServiceImpl implements ConsultationService {
    
    @Autowired
    private ConsultationRepository consultationRepository;
    
    @Override
    @Transactional
    public Consultation saveConsultation(Consultation consultation) {
        if (consultation.getReplyStatus() == null) {
            consultation.setReplyStatus("pending");
        }
        return consultationRepository.save(consultation);
    }
    
    @Override
    public Optional<Consultation> findById(Long id) {
        return consultationRepository.findById(id);
    }
    
    @Override
    public Page<ConsultationDTO> findAllConsultations(Pageable pageable) {
        Page<Consultation> consultationPage = consultationRepository.findAll(pageable);
        return consultationPage.map(this::convertToDTO);
    }
    
    @Override
    public Page<ConsultationDTO> findByUser(User user, Pageable pageable) {
        Page<Consultation> consultationPage = consultationRepository.findByUser(user, pageable);
        return consultationPage.map(this::convertToDTO);
    }
    
    @Override
    public List<ConsultationDTO> findByReplyStatus(String replyStatus) {
        List<Consultation> consultations = consultationRepository.findByReplyStatus(replyStatus);
        return consultations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public Consultation replyConsultation(Long id, String reply) {
        Optional<Consultation> consultationOpt = consultationRepository.findById(id);
        if (consultationOpt.isPresent()) {
            Consultation consultation = consultationOpt.get();
            consultation.setReply(reply);
            consultation.setReplyStatus("replied");
            consultation.setReplyTime(LocalDateTime.now());
            return consultationRepository.save(consultation);
        }
        return null;
    }
    
    @Override
    @Transactional
    public void deleteConsultation(Long id) {
        consultationRepository.deleteById(id);
    }
    
    private ConsultationDTO convertToDTO(Consultation consultation) {
        ConsultationDTO dto = new ConsultationDTO();
        BeanUtils.copyProperties(consultation, dto);
        if (consultation.getUser() != null) {
            dto.setUserId(consultation.getUser().getUserId());
        }
        return dto;
    }
}
