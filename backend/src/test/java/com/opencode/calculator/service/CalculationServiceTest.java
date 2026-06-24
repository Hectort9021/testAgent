package com.opencode.calculator.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.opencode.calculator.dto.CalculationRequest;
import com.opencode.calculator.entity.AppUserEntity;
import com.opencode.calculator.entity.HistoryEntity;
import com.opencode.calculator.entity.RoleEntity;
import com.opencode.calculator.exception.InvalidExpressionException;
import com.opencode.calculator.repository.HistoryRepository;
import com.opencode.calculator.repository.UserRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalculationServiceTest {

    @Mock
    private HistoryRepository historyRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CalculationService calculationService;

    @Test
    void storeCalculationPersistsHistory() {
        RoleEntity role = new RoleEntity(UUID.randomUUID(), "User", "USER", null, null, null, null);
        AppUserEntity user = new AppUserEntity(UUID.randomUUID(), "user@example.com", "hash", "User", "user", Instant.now(), Instant.now(), role);
        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(historyRepository.save(any())).thenAnswer(invocation -> {
            HistoryEntity history = invocation.getArgument(0);
            return new HistoryEntity(UUID.randomUUID(), history.getUser(), history.getExpression(), history.getOperationType(), Instant.now());
        });

        var response = calculationService.storeCalculation(new CalculationRequest("1+2", "ADDITION"), "user@example.com");

        assertThat(response.expression()).isEqualTo("1+2");
    }

    @Test
    void validateExpressionRejectsDivisionByZero() {
        assertThatThrownBy(() -> calculationService.storeCalculation(new CalculationRequest("5/0", "DIVISION"), "user@example.com"))
                .isInstanceOf(InvalidExpressionException.class)
                .hasMessageContaining("Division by zero");
    }
}
