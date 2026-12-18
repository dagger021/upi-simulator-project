package com.example.upi_simulator.auth.service;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.upi_simulator.auth.dto.AuthResponse;
import com.example.upi_simulator.auth.dto.LoginRequest;
import com.example.upi_simulator.auth.dto.RegisterRequest;
import com.example.upi_simulator.auth.entity.User;
import com.example.upi_simulator.auth.repository.UserRepository;
import com.example.upi_simulator.common.enums.Role;

@Service
public class AuthService {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationProvider authenticationProvider;
  private final JwtService jwtService;

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
      AuthenticationProvider authenticationProvider, JwtService jwtService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.authenticationProvider = authenticationProvider;
    this.jwtService = jwtService;
  }

  public AuthResponse login(LoginRequest request) {
    authenticationProvider.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.email(), request.password()));

    return new AuthResponse(
        jwtService.generateToken(request.email()));
  }

  public AuthResponse register(RegisterRequest request) {
    if (userRepository.existsByEmail(request.email()))
      throw new IllegalArgumentException("Email already exists");

    if (userRepository.existsByPhone(request.phone()))
      throw new IllegalArgumentException("Phone already exists");

    User user = User.builder()
        .email(request.email())
        .phone(request.phone())
        .password(passwordEncoder.encode(request.password()))
        .role(Role.CUSTOMER)
        .build();

    userRepository.save(user);

    return new AuthResponse(
        jwtService.generateToken(user.getEmail()));
  }
}
