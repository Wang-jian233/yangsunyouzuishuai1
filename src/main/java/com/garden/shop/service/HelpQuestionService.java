package com.garden.shop.service;

import com.garden.shop.model.HelpQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface HelpQuestionService {
    
    /**
     * 获取所有问题（分页）
     */
    Page<HelpQuestion> findAllQuestions(Pageable pageable);
    
    /**
     * 根据ID获取问题详情
     */
    Optional<HelpQuestion> findById(Long id);
    
    /**
     * 根据分类查询问题
     */
    Page<HelpQuestion> findByCategory(String category, Pageable pageable);
    
    /**
     * 根据解决状态查询问题
     */
    Page<HelpQuestion> findByIsSolved(Boolean isSolved, Pageable pageable);
    
    /**
     * 根据分类和解决状态查询问题
     */
    Page<HelpQuestion> findByCategoryAndIsSolved(String category, Boolean isSolved, Pageable pageable);
    
    /**
     * 搜索问题
     */
    Page<HelpQuestion> searchQuestions(String keyword, Pageable pageable);
    
    /**
     * 创建新问题
     */
    HelpQuestion createQuestion(HelpQuestion question);
    
    /**
     * 更新问题
     */
    HelpQuestion updateQuestion(Long id, HelpQuestion question);
    
    /**
     * 标记问题为已解决
     */
    HelpQuestion markAsSolved(Long id);
    
    /**
     * 删除问题
     */
    void deleteQuestion(Long id);
    
    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
}
