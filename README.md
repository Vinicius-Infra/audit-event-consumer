# 🚀 Java Audit Service - Microservices

[![CI](https://github.com/Vinicius-Infra/audit-event-consumer/actions/workflows/ci.yml/badge.svg)](https://github.com/Vinicius-Infra/audit-event-consumer/actions/workflows/ci.yml)

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring](https://img.shields.io/badge/spring-%236DB33F.svg?style=for-the-badge&logo=spring&logoColor=white)
![Postgres](https://img.shields.io/badge/postgres-%23316192.svg?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/docker-%232496ED.svg?style=for-the-badge&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Apache%20Maven-C71A36?style=for-the-badge&logo=Apache%20Maven&logoColor=white)
![Swagger](https://img.shields.io/badge/-Swagger-%23C1272D?style=for-the-badge&logo=swagger&logoColor=white)

Esta é uma API REST desenvolvida em Java 17 com Spring Boot 3, focada em auditoria de eventos e persistência de logs distribuídos. O projeto atua como o serviço de suporte para o ecossistema de microsserviços, garantindo o rastreamento de todas as operações de negócio.

---

## 🛠️ Tecnologias e Ferramentas
Linguagem: Java 17

Framework: Spring Boot 3.2.5

Persistência: Spring Data JPA & Hibernate

Banco de Dados: PostgreSQL 15

Documentação: SpringDoc OpenAPI (Swagger)

Build Tool: Maven

Mensageria: Spring Kafka (consumidor do tópico `audit-log-topic`)

Testes: JUnit 5 & Mockito

CI: GitHub Actions (build e testes a cada push e pull request)

Infraestrutura: Docker & Docker Compose

---

## 🏗️ Arquitetura do Projeto
O projeto segue a estrutura padrão de camadas do Spring, garantindo separação de responsabilidades e alta manutenibilidade:

model: Entidades JPA que definem a estrutura dos logs de auditoria.

repository: Interfaces de comunicação com o banco de dados PostgreSQL.

service: Lógica para processamento e filtragem de eventos recebidos.

controller: Endpoints REST otimizados para recebimento de logs e consultas.

exception: Exceções de domínio e tratamento global de erros (`@RestControllerAdvice`).

config: Configurações de infraestrutura, CORS e personalização do OpenAPI.

---

## 🚀 Como Rodar o Projeto

Pré-requisitos
JDK 17+

Docker & Docker Compose

1. Subir o Banco de Dados (PostgreSQL)
O Postgres sobe na porta 5433 para evitar conflito com o banco da user-management-service (5434):

docker-compose up -d

O container cria automaticamente o banco microservicesdb, e as tabelas são geradas pelo Hibernate.

2. Compilar e Executar

# Limpar e compilar
./mvnw clean install

# Executar a aplicação
./mvnw spring-boot:run

A aplicação estará disponível em http://localhost:8083.

---

## 📖 Documentação da API
Com a aplicação rodando, você pode acessar a interface interativa do Swagger para testar os endpoints e visualizar os schemas:

🔗 Swagger UI: http://localhost:8083/swagger-ui/index.html

📄 OpenAPI JSON: http://localhost:8083/v3/api-docs

---


## 🧪 Endpoints Principais

| Método | Endpoint | Descrição |
|---|---|---|
| GET | `/audit` | Lista todos os eventos de auditoria registrados. |
| GET | `/audit/{id}` | Busca um evento de auditoria pelo ID. |
| POST | `/audit/log` | Recebe e armazena um novo evento (userId, operação, etc). |
| GET | `/hello` | Endpoint de health check para teste de conectividade. |

---

## ⚠️ Tratamento de Erros

Os erros são tratados por um `@RestControllerAdvice` global e retornam sempre o mesmo formato JSON:

```json
{
  "timestamp": "2026-12-07T10:15:30",
  "status": 404,
  "error": "Not Found",
  "message": "Log de auditoria não encontrado com id 99",
  "path": "/audit/99"
}
```

| Situação | Status |
|---|---|
| ID inexistente (`GET /audit/99`) | 404 Not Found |
| ID em formato inválido (`GET /audit/abc`) | 400 Bad Request |

---

## 📨 Integração com Kafka

O `KafkaConsumerService` escuta o tópico `audit-log-topic` (`group-id: audit-group`), onde a [user-management-service](https://github.com/Vinicius-Infra/user-management-service) (Kotlin) publica os eventos de criação de usuário:

```
Usuário criado: João Silva | ID: 42
```

Cada mensagem válida é convertida em um registro de auditoria com a operação `CREATE` e persistida no PostgreSQL. Mensagens em formato desconhecido são registradas em log como `WARN` e ignoradas, sem interromper o consumo.

A user-management-service ainda chama `POST /audit/log` via HTTP para todas as operações (`CREATE`, `UPDATE` e `DELETE`). Por isso, hoje as criações são registradas duas vezes (HTTP e Kafka). A correção está nos próximos passos.

### Próximos passos
- Migrar `UPDATE` e `DELETE` para eventos Kafka e remover a chamada HTTP da user-management-service, eliminando o registro duplicado.
- Publicar os eventos em JSON em vez de texto.
- Adicionar retry e Dead Letter Topic para mensagens com falha.

---

## ✅ Testes e CI

Os testes unitários usam JUnit 5 e Mockito, sem subir o contexto do Spring:

- `KafkaConsumerServiceTest`: mensagem válida é persistida; mensagem inválida é ignorada.
- `AuditLogServiceTest`: listagem, busca por ID, ID inexistente e persistência.

A cada push e pull request, o pipeline do GitHub Actions compila o projeto e executa os testes.

```bash
./mvnw test -Dtest='*ServiceTest'
```

---

Autor: Marcos Vinícius da Silva Barreto

LinkedIn: [vinicius-barreto-tec](https://www.linkedin.com/in/vinicius-barreto-tec/)

GitHub: Vinicius-Infra

Developed with ❤️ and Java.
