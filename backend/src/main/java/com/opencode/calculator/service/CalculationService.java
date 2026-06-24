package com.opencode.calculator.service;

import com.opencode.calculator.dto.CalculationRequest;
import com.opencode.calculator.dto.CalculationResponse;
import com.opencode.calculator.dto.HistoryResponse;
import com.opencode.calculator.entity.AppUserEntity;
import com.opencode.calculator.entity.HistoryEntity;
import com.opencode.calculator.exception.InvalidExpressionException;
import com.opencode.calculator.exception.ResourceNotFoundException;
import com.opencode.calculator.exception.UnauthorizedAccessException;
import com.opencode.calculator.repository.HistoryRepository;
import com.opencode.calculator.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CalculationService {

    private final HistoryRepository historyRepository;
    private final UserRepository userRepository;

    public CalculationService(HistoryRepository historyRepository, UserRepository userRepository) {
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    public CalculationResponse storeCalculation(CalculationRequest request, String currentUserEmail) {
        validateExpression(request.expression());
        AppUserEntity user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        HistoryEntity saved = historyRepository.save(new HistoryEntity(
                null,
                user,
                request.expression(),
                request.operationType(),
                Instant.now()));
        return new CalculationResponse(saved.getId(), saved.getExpression(), saved.getOperationType(), saved.getCreatedAt());
    }

    public List<HistoryResponse> getHistory(String currentUserEmail, UUID requestedUserId) {
        AppUserEntity currentUser = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        boolean admin = currentUser.getRole() != null && "ADMIN".equalsIgnoreCase(currentUser.getRole().getCode());
        UUID userId = requestedUserId != null ? requestedUserId : currentUser.getId();
        if (!admin && !currentUser.getId().equals(userId)) {
            throw new UnauthorizedAccessException("You can only access your own history");
        }

        List<HistoryEntity> items = admin && requestedUserId == null
                ? historyRepository.findAll()
                : historyRepository.findByUser_IdOrderByCreatedAtDesc(userId);

        return items.stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateExpression(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new InvalidExpressionException("Expression is required");
        }
        if (!expression.matches("[0-9+\\-*/().\\s]+")) {
            throw new InvalidExpressionException("Expression contains invalid characters");
        }
        if (expression.matches(".*\\/\\s*0+(?:\\.0+)?(?![0-9]).*")) {
            throw new InvalidExpressionException("Division by zero is not allowed");
        }
    }

    private HistoryResponse toResponse(HistoryEntity history) {
        return new HistoryResponse(
                history.getId(),
                history.getUser().getId(),
                history.getUser().getEmail(),
                history.getExpression(),
                history.getOperationType(),
                history.getCreatedAt());
    }
}
