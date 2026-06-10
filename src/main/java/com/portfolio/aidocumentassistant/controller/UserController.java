package com.portfolio.aidocumentassistant.controller;

import com.portfolio.aidocumentassistant.dto.AuthDtos.UserResponse;
import com.portfolio.aidocumentassistant.mapper.UserMapper;
import com.portfolio.aidocumentassistant.security.AuthenticatedUser;
import com.portfolio.aidocumentassistant.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal AuthenticatedUser principal) {
        return userMapper.toResponse(userService.require(principal.id()));
    }
}
