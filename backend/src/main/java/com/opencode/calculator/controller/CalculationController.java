package com.opencode.calculator.controller;

import com.opencode.calculator.dto.CalculationRequest;
import com.opencode.calculator.dto.CalculationResponse;
import com.opencode.calculator.dto.HistoryResponse;
import com.opencode.calculator.service.CalculationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calculations")
public class CalculationController {

    private final CalculationService calculationService;

    public CalculationController(CalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @PostMapping
    public CalculationResponse store(@Valid @RequestBody CalculationRequest request,
                                     @AuthenticationPrincipal UserDetails principal) {
        return calculationService.storeCalculation(request, principal.getUsername());
    }

    @GetMapping("/history")
    public List<HistoryResponse> history(@AuthenticationPrincipal UserDetails principal,
                                         @RequestParam(required = false) UUID userId) {
        return calculationService.getHistory(principal.getUsername(), userId);
    }
}
