package com.garden.shop.repository;

import com.garden.shop.model.GardeningKnowledge;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GardeningKnowledgeRepository extends JpaRepository<GardeningKnowledge, Long> {
    Page<GardeningKnowledge> findByCategory(String category, Pageable pageable);
    
    @Query("SELECT g FROM GardeningKnowledge g WHERE LOWER(g.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(g.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<GardeningKnowledge> findByKeyword(@Param("keyword") String keyword, Pageable pageable);
}