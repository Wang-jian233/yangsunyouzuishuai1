package com.garden.shop.repository;

import com.garden.shop.model.Consultation;
import com.garden.shop.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultationRepository extends JpaRepository<Consultation, Long> {
    Page<Consultation> findByUser(User user, Pageable pageable);
    List<Consultation> findByReplyStatus(String replyStatus);
}