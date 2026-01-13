package com.garden.shop.dto;

import com.garden.shop.model.User;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long userId;
    private String username;
    private String phoneNumber;
    private String email;
    private String avatar;
    private String memberLevel;
    private String experience;
    private String experienceTags;
    private LocalDateTime createTime;
    
    /**
     * 从User实体创建UserDTO
     */
    public static UserDTO fromUser(User user) {
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setEmail(user.getEmail());
        dto.setAvatar(user.getAvatar());
        dto.setMemberLevel(user.getMemberLevel());
        dto.setExperience(user.getExperience());
        dto.setExperienceTags(user.getExperienceTags());
        dto.setCreateTime(user.getCreateTime());
        return dto;
    }
}