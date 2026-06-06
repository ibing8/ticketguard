package com.ticketguard.auth.service;

import com.ticketguard.auth.model.entity.Users;
import com.ticketguard.auth.model.dto.AuthRequest;
import com.ticketguard.auth.model.dto.AuthResponse;
import com.ticketguard.auth.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(AuthRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new RuntimeException("Username sudah terpakai!");
        }

        Users newUser = Users.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role("ROLE_USER")
                .build();
        userRepository.save(newUser);

        return new AuthResponse(null, "Registrasi berhasil, silakan login.");
    }

    public AuthResponse login(AuthRequest request) {
        Optional<Users> userOpt = userRepository.findByUsername(request.username());

        if (userOpt.isPresent() && passwordEncoder.matches(request.password(), userOpt.get().getPassword())) {
            Users user = userOpt.get();
            String token = jwtService.generateToken(user.getId(), user.getRole());
            return new AuthResponse(token, "Login Sukses!");
        }

        throw new RuntimeException("Username atau Password salah!");
    }
}