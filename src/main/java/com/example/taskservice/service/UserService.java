package com.example.taskservice.service;

import com.example.taskservice.dto.CreateUserRequest;
import com.example.taskservice.dto.UserResponse;
import com.example.taskservice.entity.User;
import com.example.taskservice.exception.ConflictException;
import com.example.taskservice.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(UserResponse::fromEntity);
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("User with email already exists: " + request.email());
        }

        User user = new User(request.name(), request.email());
        User savedUser = userRepository.save(user);

        return UserResponse.fromEntity(savedUser);
    }
}