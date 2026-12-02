package com.fruitshop.service;

import com.fruitshop.model.AuditLog;
import com.fruitshop.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entityType, Object entityId, String details) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null && auth.isAuthenticated()) ? auth.getName() : "system";
        AuditLog entry = new AuditLog(username, action, entityType,
                entityId != null ? entityId.toString() : null, details);
        auditLogRepository.save(entry);
    }
}
