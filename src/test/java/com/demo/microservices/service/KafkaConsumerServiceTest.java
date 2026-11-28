package com.demo.microservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.demo.microservices.model.AuditLog;

@ExtendWith(MockitoExtension.class)
class KafkaConsumerServiceTest {

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private KafkaConsumerService kafkaConsumerService;

    @Test
    void deveSalvarLogDeAuditoriaQuandoMensagemForValida() {
        kafkaConsumerService.consume("Usuário criado: João Silva | ID: 42");

        ArgumentCaptor<AuditLog> captor = ArgumentCaptor.forClass(AuditLog.class);
        verify(auditLogService).save(captor.capture());

        AuditLog auditLog = captor.getValue();
        assertEquals(Long.valueOf(42), auditLog.getUserId());
        assertEquals("João Silva", auditLog.getUserName());
        assertEquals("CREATE", auditLog.getOperation());
        assertNotNull(auditLog.getTimestamp());
    }

    @Test
    void deveIgnorarMensagemEmFormatoDesconhecido() {
        kafkaConsumerService.consume("mensagem em formato inesperado");

        verifyNoInteractions(auditLogService);
    }
}
