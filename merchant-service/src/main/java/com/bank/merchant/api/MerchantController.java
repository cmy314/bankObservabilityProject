package com.bank.merchant.api;

import com.bank.merchant.service.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MerchantController {
    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @PostMapping("/onboard")
    public ResponseEntity<MerchantDtos.OnboardResponse> onboard(@Valid @RequestBody MerchantDtos.OnboardRequest request) {
        return ResponseEntity.ok(merchantService.onboard(request));
    }

    @PostMapping("/rateConfig")
    public ResponseEntity<MerchantDtos.RateConfigResponse> rateConfig(@Valid @RequestBody MerchantDtos.RateConfigRequest request) {
        return ResponseEntity.ok(merchantService.rateConfig(request));
    }

    @PostMapping("/settlement")
    public ResponseEntity<MerchantDtos.SettlementResponse> settlement(@Valid @RequestBody MerchantDtos.SettlementRequest request) {
        return ResponseEntity.ok(merchantService.settlement(request));
    }

    @PostMapping("/merchantList")
    public ResponseEntity<MerchantDtos.MerchantListResponse> merchantList() {
        return ResponseEntity.ok(merchantService.merchantList());
    }

    @PostMapping("/rateTable")
    public ResponseEntity<MerchantDtos.RateTableResponse> rateTable(@Valid @RequestBody MerchantDtos.RateTableRequest request) {
        return ResponseEntity.ok(merchantService.rateTable(request));
    }

    @PostMapping("/settlementOverview")
    public ResponseEntity<MerchantDtos.SettlementOverviewResponse> settlementOverview(
            @Valid @RequestBody MerchantDtos.SettlementOverviewRequest request) {
        return ResponseEntity.ok(merchantService.settlementOverview(request));
    }

    @PostMapping("/recordPayment")
    public ResponseEntity<MerchantDtos.RecordPaymentResponse> recordPayment(
            @Valid @RequestBody MerchantDtos.RecordPaymentRequest request) {
        return ResponseEntity.ok(merchantService.recordPayment(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handle(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
