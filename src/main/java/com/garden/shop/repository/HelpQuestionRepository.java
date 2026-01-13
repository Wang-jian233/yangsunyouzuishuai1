package com.garden.shop.repository;

import com.garden.shop.model.HelpQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface HelpQuestionRepository extends JpaRepository<HelpQuestion, Long> {
    
    /**
     * 根据分类查询问题（分页）
     */
    Page<HelpQuestion> findByCategory(String category, Pageable pageable);
    
    /**
     * 根据解决状态查询问题（分页）
     */
    Page<HelpQuestion> findByIsSolved(Boolean isSolved, Pageable pageable);
    
    /**
     * 根据分类和解决状态查询问题（分页）
     */
    Page<HelpQuestion> findByCategoryAndIsSolved(String category, Boolean isSolved, Pageable pageable);
    
    /**
     * 搜索问题（标题或内容包含关键词）
     */
    @Query("SELECT hq FROM HelpQuestion hq WHERE hq.title LIKE %:keyword% OR hq.content LIKE %:keyword%")
    Page<HelpQuestion> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 增加浏览次数
     */
    @Modifying
    @Query("UPDATE HelpQuestion hq SET hq.viewCount = hq.viewCount + 1 WHERE hq.questionId = :id")
    void incrementViewCount(@Param("id") Long id);
}
