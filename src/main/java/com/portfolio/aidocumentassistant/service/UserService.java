package com.portfolio.aidocumentassistant.service;

import com.portfolio.aidocumentassistant.domain.User;
import com.portfolio.aidocumentassistant.exception.ResourceNotFoundException;
import com.portfolio.aidocumentassistant.repository.UserRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User require(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
