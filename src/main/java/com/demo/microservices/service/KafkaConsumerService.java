package com.demo.microservices.service;

import java.time.LocalDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.demo.microservices.model.AuditLog;

@Service
public class KafkaConsumerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerService.class);

    
    private static final Pattern USER_CREATED_PATTERN =
            Pattern.compile("^Usuário criado: (.+) \\| ID: (\\d+)$");

    private final AuditLogService auditLogService;

    public KafkaConsumerService(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @KafkaListener(topics = "audit-log-topic", groupId = "audit-group")
    public void consume(String message) {
        log.info("Evento recebido do Kafka: {}", message);

        Matcher matcher = USER_CREATED_PATTERN.matcher(message.trim());
        if (!matcher.matches()) {
            log.warn("Mensagem em formato desconhecido, ignorada: {}", message);
            return;
        }

        AuditLog auditLog = new AuditLog();
        auditLog.setUserName(matcher.group(1));
        auditLog.setUserId(Long.valueOf(matcher.group(2)));
        auditLog.setOperation("CREATE");
        auditLog.setTimestamp(LocalDateTime.now());

        auditLogService.save(auditLog);
    }
}
