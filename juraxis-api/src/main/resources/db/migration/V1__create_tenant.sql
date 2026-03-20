-- Tenant: cada advogado ou escritório é um tenant isolado
CREATE TABLE tenant (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    plano       VARCHAR(50)  NOT NULL DEFAULT 'GRATUITO',
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMP  NOT NULL DEFAULT NOW()
);

-- Usuário vinculado ao tenant
CREATE TABLE usuario (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id   UUID         NOT NULL REFERENCES tenant(id),
    nome        VARCHAR(255) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    senha       VARCHAR(255) NOT NULL,
    role        VARCHAR(50)  NOT NULL DEFAULT 'ADVOGADO',
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMP  NOT NULL DEFAULT NOW()
);

-- Cliente vinculado ao tenant
CREATE TABLE cliente (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id   UUID         NOT NULL REFERENCES tenant(id),
    nome        VARCHAR(255) NOT NULL,
    cpf_cnpj    VARCHAR(18),
    email       VARCHAR(255),
    telefone    VARCHAR(20),
    endereco    TEXT,
    criado_em   TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em TIMESTAMP  NOT NULL DEFAULT NOW()
);

-- Índices
CREATE INDEX idx_usuario_tenant    ON usuario(tenant_id);
CREATE INDEX idx_usuario_email     ON usuario(email);
CREATE INDEX idx_cliente_tenant    ON cliente(tenant_id);
CREATE INDEX idx_cliente_cpf_cnpj  ON cliente(cpf_cnpj);