package com.scente.ecommerce.service;

import com.scente.ecommerce.dto.AuditLogDTO;
import com.scente.ecommerce.model.*;
import com.scente.ecommerce.repository.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    // Call this from any service/controller to log an admin action
    @Async   // Runs in background — doesn't slow down the main request
    public void log(UserDetails actor, String action,
                    String entityType, Long entityId, String description) {
        try {
            User user = userRepository.findByEmail(actor.getUsername())
                .orElse(null);
            if (user == null) return;

            AuditLog entry = AuditLog.builder()
                .performedBy(user)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .description(description)
                .ipAddress(getClientIp())
                .build();

            auditLogRepository.save(entry);
        } catch (Exception e) {
            log.error("Failed to save audit log: {}", e.getMessage());
        }
    }

    // GET all logs (paginated, newest first)
    public Page<AuditLogDTO> getAllLogs(Pageable pageable) {
        return auditLogRepository
            .findAllByOrderByPerformedAtDesc(pageable)
            .map(this::toDTO);
    }

    // GET logs by admin user
    public Page<AuditLogDTO> getLogsByUser(Long userId, Pageable pageable) {
        return auditLogRepository
            .findByPerformedById(userId, pageable)
            .map(this::toDTO);
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                String forwarded = req.getHeader("X-Forwarded-For");
                return forwarded != null ? forwarded.split(",")[0] : req.getRemoteAddr();
            }
        } catch (Exception ignored) {}
        return "unknown";
    }

    private AuditLogDTO toDTO(AuditLog log) {
        AuditLogDTO dto = new AuditLogDTO();
        dto.setId(log.getId());
        dto.setAction(log.getAction());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setDescription(log.getDescription());
        dto.setIpAddress(log.getIpAddress());
        dto.setPerformedAt(log.getPerformedAt());
        if (log.getPerformedBy() != null) {
            dto.setPerformedByEmail(log.getPerformedBy().getEmail());
        }
        return dto;
    }
}
