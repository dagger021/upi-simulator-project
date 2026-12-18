package com.example.upi_simulator.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.upi_simulator.auth.dto.AuthResponse;
import com.example.upi_simulator.auth.dto.LoginRequest;
import com.example.upi_simulator.auth.dto.RegisterRequest;
import com.example.upi_simulator.auth.entity.User;
import com.example.upi_simulator.auth.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private AuthenticationProvider authenticationProvider;

	@Mock
	private JwtService jwtService;

	@InjectMocks
	private AuthService authService;

	private RegisterRequest registerRequest;
	private LoginRequest loginRequest;

	@BeforeEach
	void setup() {
		registerRequest = new RegisterRequest(
				"john@example.com", "8294343782", "password");
		loginRequest = new LoginRequest("john@example.com", "password");
	}

	@Test
	void register_shouldRegisterUserSuccessfully() {
		when(userRepository.existsByEmail("john@example.com"))
				.thenReturn(false);

		when(userRepository.existsByPhone("8294343782"))
				.thenReturn(false);

		when(passwordEncoder.encode("password"))
				.thenReturn("encryptedPassword");

		when(userRepository.save(any(User.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		when(jwtService.generateToken("john@example.com"))
				.thenReturn("mock-jwt-token");

		AuthResponse response = authService.register(registerRequest);
		assertEquals("mock-jwt-token", response.token());

		verify(passwordEncoder).encode(registerRequest.password());
		verify(userRepository).save(any(User.class));
		verify(jwtService).generateToken("john@example.com");
	}

	@Test
	void register_shouldThrowExceptionWhenEmailAlreadyExists() {
		when(userRepository.existsByEmail("john@example.com"))
				.thenReturn(true);

		assertThrows(
				IllegalArgumentException.class,
				() -> authService.register(registerRequest));

		verify(userRepository, never()).save(any(User.class));

	}

	@Test
	void register_shouldThrowExceptionWhenPhoneAlreadyExists() {
		when(userRepository.existsByPhone("8294343782"))
				.thenReturn(true);

		assertThrows(
				IllegalArgumentException.class,
				() -> authService.register(registerRequest));

		verify(userRepository, never()).save(any(User.class));

	}

	@Test
	void login_shouldLoginUserSuccessfully() {
		when(jwtService.generateToken("john@example.com"))
				.thenReturn("mock-jwt-token");

		AuthResponse response = authService.login(loginRequest);
		assertNotNull(response);

		assertEquals("mock-jwt-token", response.token());

		verify(authenticationProvider).authenticate(
				any(UsernamePasswordAuthenticationToken.class));

		verify(jwtService).generateToken("john@example.com");
	}

	@Test
	void login_shouldThrowExceptionWhenEmailDoesNotExist() {
		when(authenticationProvider.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenThrow(new BadCredentialsException("User not found"));

		assertThrows(
				BadCredentialsException.class,
				() -> authService.login(loginRequest));

		verify(jwtService, never()).generateToken(anyString());
	}

	@Test
	void login_shouldThrowExceptionForInvalidPassword() {
		when(authenticationProvider.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenThrow(new BadCredentialsException("Invalid password"));

		assertThrows(
				BadCredentialsException.class,
				() -> authService.login(loginRequest));

		verify(jwtService, never()).generateToken(anyString());
	}
}
