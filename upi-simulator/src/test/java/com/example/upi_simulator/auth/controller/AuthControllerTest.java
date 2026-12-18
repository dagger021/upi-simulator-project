
package com.example.upi_simulator.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.upi_simulator.auth.dto.AuthResponse;
import com.example.upi_simulator.auth.security.JwtAuthenticationFilter;
import com.example.upi_simulator.auth.service.AuthService;

@WebMvcTest(controllers = AuthController.class, excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthenticationFilter.class))
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private AuthService authService;

  @Test
  void register_shouldReturnToken() throws Exception {

    when(authService.register(any()))
        .thenReturn(new AuthResponse("mock-jwt-token"));

    String payload = """
        {
            "email": "john@example.com",
            "phone": "4372895723",
            "password": "password"
        }
        """;

    mockMvc.perform(post("/auth/register")
        .contentType(MediaType.APPLICATION_JSON)
        .content(payload))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token")
            .value("mock-jwt-token"));
  }

  @Test
  void login_shouldReturnToken() throws Exception {

    when(authService.login(any()))
        .thenReturn(new AuthResponse("mock-jwt-token"));

    String payload = """
        {
            "email": "john@example.com",
            "password": "password"
        }
        """;

    mockMvc.perform(post("/auth/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(payload))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token")
            .value("mock-jwt-token"));
  }
}
