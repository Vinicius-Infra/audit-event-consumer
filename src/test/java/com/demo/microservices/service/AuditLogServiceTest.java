package com.demo.microservices.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.demo.microservices.model.AuditLog;
import com.demo.microservices.repository.AuditLogRepository;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository repository;

    @InjectMocks
    private AuditLogService auditLogService;

    private AuditLog criarLog(Long id) {
        return new AuditLog(id, 42L, "João Silva", "CREATE", LocalDateTime.now());
    }

    @Test
    void deveRetornarTodosOsLogs() {
        List<AuditLog> logs = List.of(criarLog(1L), criarLog(2L));
        when(repository.findAll()).thenReturn(logs);

        List<AuditLog> resultado = auditLogService.findAll();

        assertEquals(2, resultado.size());
    }

    @Test
    void deveRetornarLogQuandoIdExistir() {
        AuditLog log = criarLog(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(log));

        AuditLog resultado = auditLogService.findById(1L);

        assertSame(log, resultado);
    }

    @Test
    void deveLancarExcecaoQuandoIdNaoExistir() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException excecao = assertThrows(RuntimeException.class,
                () -> auditLogService.findById(99L));

        assertEquals("Log de auditoria não encontrado com id 99", excecao.getMessage());
    }

    @Test
    void deveSalvarLogERetornarEntidadePersistida() {
        AuditLog novo = criarLog(null);
        AuditLog salvo = criarLog(1L);
        when(repository.save(novo)).thenReturn(salvo);

        AuditLog resultado = auditLogService.save(novo);

        assertSame(salvo, resultado);
        verify(repository).save(novo);
    }
}
