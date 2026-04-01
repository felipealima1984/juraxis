# Juraxis — Plataforma SaaS Jurídica

Juraxis é uma plataforma SaaS voltada para advogados brasileiros, com foco em automação de tarefas repetitivas do dia a dia jurídico.

---

## Módulos

| # | Módulo | Status |
|---|--------|--------|
| 1 | Calculadora de Honorários OAB | ✅ Completo |
| 2 | Gerador de Notificações Extrajudiciais | 🔄 Em desenvolvimento |
| 3 | Onboarding de Clientes | 📋 Planejado |
| 4 | Controle de Prazos Processuais | 📋 Planejado |
| 5 | Gestão de Contratos | 📋 Planejado |

---

## Módulo 1 — Calculadora de Honorários OAB

Permite importar a tabela de honorários da OAB em PDF, revisar os itens extraídos e calcular honorários mínimos e máximos por tipo de ação.

### Funcionalidades
- Upload e extração automática do PDF da tabela OAB
- Revisão e edição dos itens extraídos
- Adição manual de itens não extraídos
- Cálculo de honorários por tipo de ação e valor da causa
- Suporte a todas as seccionais da OAB

---

## Stack Técnica

### Backend
- Java 21 (Temurin)
- Spring Boot 4.0.3
- PostgreSQL 18
- Redis 7
- Flyway
- PDFBox 3.x
- Lombok

### Frontend
- Angular 21 (zoneless)
- Angular Material
- TypeScript

### Infraestrutura
- Docker Desktop
- Docker Compose

---

## Pré-requisitos

- Java 21
- Node.js 22+
- Docker Desktop
- Angular CLI 21+

---

## Como rodar localmente

### 1. Subir os containers
```bash
docker-compose up -d
```

### 2. Subir o backend
```bash
cd juraxis-api
./mvnw spring-boot:run
```

### 3. Subir o frontend
```bash
cd juraxis-web
ng serve
```

### URLs

| Serviço | URL |
|---------|-----|
| Frontend | http://localhost:4200 |
| Backend | http://localhost:8080 |
| PostgreSQL | localhost:5432 |
| Redis | localhost:6379 |
| MinIO Console | http://localhost:9001 |

---

## Estrutura do Projeto
```
Juraxis/
├── docker-compose.yml
├── juraxis-api/          # Backend Spring Boot
│   └── src/main/
│       ├── java/br/com/juraxis/
│       │   ├── config/
│       │   └── honorario/
│       │       ├── controller/
│       │       ├── domain/
│       │       ├── dto/
│       │       ├── repository/
│       │       └── service/
│       └── resources/
│           ├── application.yml
│           └── db/migration/
└── juraxis-web/          # Frontend Angular
    └── src/app/
        └── honorario/
            ├── calcular/
            ├── revisao-tabela/
            ├── upload-tabela/
            └── services/
```

---

## Branches

| Branch | Descrição |
|--------|-----------|
| `main` | Código estável de produção |
| `develop` | Branch de integração |
| `feature/modulo-2` | Desenvolvimento do Módulo 2 |

---

## Licença

Projeto privado — todos os direitos reservados.

---

Desenvolvido por **Felipe Andrade Lima**
