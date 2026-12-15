package com.scente.ecommerce.controller;

import com.scente.ecommerce.dto.AuditLogDTO;
import com.scente.ecommerce.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AuditLogController {

    private final AuditLogService auditLogService;

    // GET /api/v1/audit-logs
    @GetMapping
    public ResponseEntity<Page<AuditLogDTO>> getAllLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) Long userId) {

        Pageable pageable = PageRequest.of(page, size);

        if (userId != null) {
            return ResponseEntity.ok(auditLogService.getLogsByUser(userId, pageable));
        }
        return ResponseEntity.ok(auditLogService.getAllLogs(pageable));
    }
}
