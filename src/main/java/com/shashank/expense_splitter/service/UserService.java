package com.shashank.expense_splitter.service;

import com.shashank.expense_splitter.dto.RegisterRequest;
import com.shashank.expense_splitter.dto.UpdateProfileRequest;
import com.shashank.expense_splitter.dto.UserResponse;
import com.shashank.expense_splitter.entity.User;
import com.shashank.expense_splitter.exception.EmailAlreadyExistsException;
import com.shashank.expense_splitter.exception.UserNotFoundException;
import com.shashank.expense_splitter.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest request) {
        if( userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException();
        }
        User user = new User(request.name(), request.email(), passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    public UserResponse getProfile(Long userId) {
        return toResponse(findUser(userId));
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        user.rename(request.name());
        return toResponse(user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(UserNotFoundException::new);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
