package com.garden.shop.service.impl;

import com.garden.shop.model.HelpQuestion;
import com.garden.shop.repository.HelpQuestionRepository;
import com.garden.shop.service.HelpQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class HelpQuestionServiceImpl implements HelpQuestionService {
    
    @Autowired
    private HelpQuestionRepository helpQuestionRepository;
    
    @Override
    public Page<HelpQuestion> findAllQuestions(Pageable pageable) {
        return helpQuestionRepository.findAll(pageable);
    }
    
    @Override
    public Optional<HelpQuestion> findById(Long id) {
        return helpQuestionRepository.findById(id);
    }
    
    @Override
    public Page<HelpQuestion> findByCategory(String category, Pageable pageable) {
        return helpQuestionRepository.findByCategory(category, pageable);
    }
    
    @Override
    public Page<HelpQuestion> findByIsSolved(Boolean isSolved, Pageable pageable) {
        return helpQuestionRepository.findByIsSolved(isSolved, pageable);
    }
    
    @Override
    public Page<HelpQuestion> findByCategoryAndIsSolved(String category, Boolean isSolved, Pageable pageable) {
        return helpQuestionRepository.findByCategoryAndIsSolved(category, isSolved, pageable);
    }
    
    @Override
    public Page<HelpQuestion> searchQuestions(String keyword, Pageable pageable) {
        return helpQuestionRepository.searchByKeyword(keyword, pageable);
    }
    
    @Override
    @Transactional
    public HelpQuestion createQuestion(HelpQuestion question) {
        return helpQuestionRepository.save(question);
    }
    
    @Override
    @Transactional
    public HelpQuestion updateQuestion(Long id, HelpQuestion question) {
        HelpQuestion existingQuestion = helpQuestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("问题不存在"));
        
        existingQuestion.setTitle(question.getTitle());
        existingQuestion.setContent(question.getContent());
        existingQuestion.setCategory(question.getCategory());
        
        return helpQuestionRepository.save(existingQuestion);
    }
    
    @Override
    @Transactional
    public HelpQuestion markAsSolved(Long id) {
        HelpQuestion question = helpQuestionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("问题不存在"));
        
        question.setIsSolved(true);
        return helpQuestionRepository.save(question);
    }
    
    @Override
    @Transactional
    public void deleteQuestion(Long id) {
        helpQuestionRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void incrementViewCount(Long id) {
        helpQuestionRepository.incrementViewCount(id);
    }
}
