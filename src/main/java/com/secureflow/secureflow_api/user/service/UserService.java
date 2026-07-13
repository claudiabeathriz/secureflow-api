package com.secureflow.secureflow_api.user.service;

import com.secureflow.secureflow_api.auth.dto.LoginRequest;
import com.secureflow.secureflow_api.auth.dto.RegisterRequest;
import com.secureflow.secureflow_api.exception.DuplicateEmailException;
import com.secureflow.secureflow_api.exception.InvalidCredentialsException;
import com.secureflow.secureflow_api.security.JwtService;
import com.secureflow.secureflow_api.user.entity.Role;
import com.secureflow.secureflow_api.user.entity.User;
import com.secureflow.secureflow_api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public void register(RegisterRequest request) {

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new DuplicateEmailException("Email already exists");
        }

        User user = new User();

        user.setName(request.name());
        user.setEmail(request.email());

        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        user.setRole(Role.ANALYST);

        userRepository.save(user);

    }

    public String login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new InvalidCredentialsException(
                                "Invalid credentials"
                        )
                );

        if (!passwordEncoder.matches(
                request.password(),
                user.getPassword()
        )) {

            throw new InvalidCredentialsException(
                    "Invalid credentials"
            );
        }

        return jwtService.generateToken(user);
    }
}