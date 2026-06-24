package com.opencode.calculator.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.opencode.calculator.config.JwtProperties;
import com.opencode.calculator.dto.CalculationRequest;
import com.opencode.calculator.entity.AppUserEntity;
import com.opencode.calculator.entity.HistoryEntity;
import com.opencode.calculator.entity.RoleEntity;
import com.opencode.calculator.repository.HistoryRepository;
import com.opencode.calculator.repository.RoleRepository;
import com.opencode.calculator.repository.UserRepository;
import com.opencode.calculator.security.JwtService;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CalculationAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRepository userRepository;
    @MockBean
    private HistoryRepository historyRepository;
    @MockBean
    private RoleRepository roleRepository;

    @Test
    void historyRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/calculations/history"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanStoreAndReadOwnHistory() throws Exception {
        RoleEntity role = new RoleEntity(UUID.randomUUID(), "User", "USER", null, null, null, null);
        AppUserEntity user = new AppUserEntity(UUID.randomUUID(), "user@example.com", "hash", "User", "user", Instant.now(), Instant.now(), role);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(historyRepository.save(any())).thenAnswer(invocation -> {
            HistoryEntity history = invocation.getArgument(0);
            return new HistoryEntity(UUID.randomUUID(), history.getUser(), history.getExpression(), history.getOperationType(), Instant.now());
        });
        when(historyRepository.findByUser_IdOrderByCreatedAtDesc(user.getId())).thenReturn(List.of());

        String token = new JwtService(new JwtProperties("base64:Q2FsY3VsYXRvclNlY3JldEtleUNhbGN1bGF0b3JTZWNyZXRLZXk=", 120, "opencode-calculator"))
                .generateToken("user@example.com", "USER");

        mockMvc.perform(post("/api/calculations")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"expression\":\"1+2\",\"operationType\":\"ADDITION\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/calculations/history")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanReadAllHistory() throws Exception {
        RoleEntity adminRole = new RoleEntity(UUID.randomUUID(), "Admin", "ADMIN", null, null, null, null);
        AppUserEntity admin = new AppUserEntity(UUID.randomUUID(), "admin@example.com", "hash", "Admin", "admin", Instant.now(), Instant.now(), adminRole);
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(admin));
        when(historyRepository.findAll()).thenReturn(List.of());

        String token = new JwtService(new JwtProperties("base64:Q2FsY3VsYXRvclNlY3JldEtleUNhbGN1bGF0b3JTZWNyZXRLZXk=", 120, "opencode-calculator"))
                .generateToken("admin@example.com", "ADMIN");

        mockMvc.perform(get("/api/calculations/history")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
