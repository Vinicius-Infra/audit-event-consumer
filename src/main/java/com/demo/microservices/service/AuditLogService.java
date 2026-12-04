package com.demo.microservices.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.demo.microservices.exception.AuditLogNotFoundException;
import com.demo.microservices.model.AuditLog;
import com.demo.microservices.repository.AuditLogRepository;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    private final AuditLogRepository repository;

    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public List<AuditLog> findAll() {
        return repository.findAll();
    }
    
    public AuditLog findById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new AuditLogNotFoundException(id));
    }

    public AuditLog save(AuditLog auditLog) {
        AuditLog saved = repository.save(auditLog);
        log.info("Log de auditoria registrado: id={}, userId={}, operation={}",
                saved.getId(), saved.getUserId(), saved.getOperation());
        return saved;
    }
}
