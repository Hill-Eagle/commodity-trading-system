package com.trading.settlement.interfaces;

import com.trading.settlement.domain.SettlementRecord;
import com.trading.settlement.application.SettlementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

/**
 * 结算 REST API
 *
 * POST /api/settlements/run/{merchantId}?date=2026-07-23
 * — 对指定商家执行结算，不传 date 默认当天
 */
@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping("/run/{merchantId}")
    public ResponseEntity<Map<String, Object>> runSettlement(
            @PathVariable UUID merchantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate settlementDate = date != null ? date : LocalDate.now();
        SettlementRecord record = settlementService.settleMerchant(merchantId, settlementDate);
        return ResponseEntity.ok(Map.of(
                "settlementId", record.getId(),
                "merchantId", record.getMerchantId(),
                "date", record.getSettlementDate().toString(),
                "soldValue", record.getSoldValue().getAmount(),
                "merchantBalance", record.getMerchantBalance().getAmount(),
                "matched", record.isMatched(),
                "notes", record.getNotes()
        ));
    }
}
