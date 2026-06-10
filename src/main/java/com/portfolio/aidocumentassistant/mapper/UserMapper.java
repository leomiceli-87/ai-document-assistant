package com.portfolio.aidocumentassistant.mapper;

import com.portfolio.aidocumentassistant.domain.User;
import com.portfolio.aidocumentassistant.dto.AuthDtos.UserResponse;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getCreatedAt());
    }
}
