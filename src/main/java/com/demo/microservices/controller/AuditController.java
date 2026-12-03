package com.demo.microservices.controller;

import com.demo.microservices.model.AuditLog;
import com.demo.microservices.service.AuditLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/audit")
@Tag(name = "Audit API", description = "Recebe e armazena logs de outros microserviços")
public class AuditController {

    private final AuditLogService auditLogService;

    public AuditController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @PostMapping("/log")
    @Operation(summary = "Registra um novo evento de auditoria")
    public AuditLog createLog(@RequestBody AuditLog auditLog) {
        auditLog.setTimestamp(LocalDateTime.now());
        return auditLogService.save(auditLog);
    }

    @GetMapping
    @Operation(summary = "Lista todos os logs registrados")
    public List<AuditLog> getAllLogs() {
        return auditLogService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um log de auditoria pelo ID")
    public AuditLog getLogById(@PathVariable Long id) {
        return auditLogService.findById(id);
    }
}
