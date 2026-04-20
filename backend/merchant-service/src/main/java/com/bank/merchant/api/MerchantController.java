package com.bank.merchant.api;

import com.bank.merchant.service.MerchantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/")
public class MerchantController {
    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @PostMapping("/onboard")
    public ResponseEntity<?> onboard(@RequestBody Map<String, String> request) {
        return ResponseEntity.ok(merchantService.onboard(
            request.get("name"),
            request.get("type"),
            request.get("contact"),
            request.get("phone")
        ));
    }

    @GetMapping("/rates")
    public ResponseEntity<?> getRates(@RequestParam Long merchantId) {
        return ResponseEntity.ok(merchantService.getRates(merchantId));
    }

    @GetMapping("/settlement")
    public ResponseEntity<?> getSettlement(@RequestParam Long merchantId) {
        return ResponseEntity.ok(merchantService.getSettlement(merchantId));
    }
}
