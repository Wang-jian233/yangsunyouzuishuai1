package com.garden.shop.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ConsultationDTO {
    private Long consultationId;
    private Long userId;
    private String questionType;
    private String content;
    private String reply;
    private String replyStatus;
    private LocalDateTime createTime;
    private LocalDateTime replyTime;
}