package com.SaifHunYar.Productivity_Manager.service;

import com.SaifHunYar.Productivity_Manager.dto.CreateUserRequest;
import com.SaifHunYar.Productivity_Manager.dto.UserResponse;
import com.SaifHunYar.Productivity_Manager.entity.User;
import com.SaifHunYar.Productivity_Manager.exception.EmailAlreadyRegisteredException;
import com.SaifHunYar.Productivity_Manager.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepo,PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createUser(CreateUserRequest request) {

        if (userRepo.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyRegisteredException(
                    "Email already registered"
            );
        }

        User user = new User(
                request.getName(),
                request.getEmail(),
                passwordEncoder.encode(request.getPassword())
        );

        User saved = userRepo.save(user);

        return new UserResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail()
        );
    }
}