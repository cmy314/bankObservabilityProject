package com.bank.risk.api;

import com.bank.risk.service.RiskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RiskController {
    private final RiskService riskService;

    public RiskController(RiskService riskService) {
        this.riskService = riskService;
    }

    @PostMapping("/ruleList")
    public ResponseEntity<RiskDtos.RuleListResponse> ruleList(@Valid @RequestBody RiskDtos.RuleListRequest request) {
        return ResponseEntity.ok(riskService.ruleList(request));
    }

    @PostMapping("/toggleRule")
    public ResponseEntity<RiskDtos.ToggleRuleResponse> toggleRule(@Valid @RequestBody RiskDtos.ToggleRuleRequest request) {
        return ResponseEntity.ok(riskService.toggleRule(request));
    }

    @PostMapping("/updateRuleThreshold")
    public ResponseEntity<RiskDtos.UpdateRuleThresholdResponse> updateRuleThreshold(
            @Valid @RequestBody RiskDtos.UpdateRuleThresholdRequest request) {
        return ResponseEntity.ok(riskService.updateRuleThreshold(request));
    }

    @PostMapping("/intercept")
    public ResponseEntity<RiskDtos.InterceptResponse> intercept(@Valid @RequestBody RiskDtos.InterceptRequest request) {
        return ResponseEntity.ok(riskService.intercept(request));
    }

    @PostMapping("/blacklist")
    public ResponseEntity<RiskDtos.BlacklistResponse> blacklist(@Valid @RequestBody RiskDtos.BlacklistRequest request) {
        return ResponseEntity.ok(riskService.blacklist(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handle(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
