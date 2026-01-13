package com.garden.shop.controller;

import com.garden.shop.model.HelpQuestion;
import com.garden.shop.service.HelpQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/help-questions")
@CrossOrigin(origins = "*")
public class HelpQuestionController {
    
    @Autowired
    private HelpQuestionService helpQuestionService;
    
    /**
     * 获取所有问题（分页）
     */
    @GetMapping
    public ResponseEntity<Page<HelpQuestion>> getAllQuestions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<HelpQuestion> questions = helpQuestionService.findAllQuestions(pageable);
        return ResponseEntity.ok(questions);
    }
    
    /**
     * 根据ID获取问题详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<HelpQuestion> getQuestionById(@PathVariable Long id) {
        // 增加浏览次数
        helpQuestionService.incrementViewCount(id);
        
        return helpQuestionService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * 根据分类查询问题
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Page<HelpQuestion>> getQuestionsByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        Page<HelpQuestion> questions = helpQuestionService.findByCategory(category, pageable);
        return ResponseEntity.ok(questions);
    }
    
    /**
     * 根据解决状态查询问题
     */
    @GetMapping("/solved/{isSolved}")
    public ResponseEntity<Page<HelpQuestion>> getQuestionsBySolved(
            @PathVariable Boolean isSolved,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        Page<HelpQuestion> questions = helpQuestionService.findByIsSolved(isSolved, pageable);
        return ResponseEntity.ok(questions);
    }
    
    /**
     * 搜索问题
     */
    @GetMapping("/search")
    public ResponseEntity<Page<HelpQuestion>> searchQuestions(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        Page<HelpQuestion> questions = helpQuestionService.searchQuestions(keyword, pageable);
        return ResponseEntity.ok(questions);
    }
    
    /**
     * 创建新问题
     */
    @PostMapping
    public ResponseEntity<HelpQuestion> createQuestion(@RequestBody HelpQuestion question) {
        HelpQuestion createdQuestion = helpQuestionService.createQuestion(question);
        return ResponseEntity.ok(createdQuestion);
    }
    
    /**
     * 更新问题
     */
    @PutMapping("/{id}")
    public ResponseEntity<HelpQuestion> updateQuestion(
            @PathVariable Long id,
            @RequestBody HelpQuestion question) {
        try {
            HelpQuestion updatedQuestion = helpQuestionService.updateQuestion(id, question);
            return ResponseEntity.ok(updatedQuestion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 标记问题为已解决
     */
    @PatchMapping("/{id}/solve")
    public ResponseEntity<HelpQuestion> markAsSolved(@PathVariable Long id) {
        try {
            HelpQuestion question = helpQuestionService.markAsSolved(id);
            return ResponseEntity.ok(question);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 删除问题
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        helpQuestionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }
}
