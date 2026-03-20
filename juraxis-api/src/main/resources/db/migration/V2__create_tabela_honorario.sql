-- Tabela de honorários importada pelo advogado via PDF
CREATE TABLE tabela_honorario (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID         NOT NULL REFERENCES tenant(id),
    seccional       VARCHAR(10)  NOT NULL,
    ano_vigencia    INTEGER      NOT NULL,
    ativo           BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW(),
    atualizado_em   TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Itens da tabela — cada linha é um tipo de ação
CREATE TABLE tabela_honorario_item (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tabela_id           UUID            NOT NULL REFERENCES tabela_honorario(id) ON DELETE CASCADE,
    tipo_acao           VARCHAR(255)    NOT NULL,
    descricao           VARCHAR(500),
    percentual_minimo   DECIMAL(5,2),
    percentual_maximo   DECIMAL(5,2),
    valor_minimo_fixo   DECIMAL(12,2),
    valor_maximo_fixo   DECIMAL(12,2),
    instancia           VARCHAR(50)     NOT NULL DEFAULT 'TODAS',
    ordem               INTEGER         NOT NULL DEFAULT 0,
    criado_em           TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- Histórico de importações
CREATE TABLE tabela_honorario_importacao (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID         NOT NULL REFERENCES tenant(id),
    tabela_id       UUID         REFERENCES tabela_honorario(id),
    nome_arquivo    VARCHAR(255) NOT NULL,
    status          VARCHAR(50)  NOT NULL DEFAULT 'PENDENTE',
    itens_extraidos INTEGER      NOT NULL DEFAULT 0,
    erro_mensagem   TEXT,
    criado_em       TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Índices
CREATE INDEX idx_tabela_honorario_tenant     ON tabela_honorario(tenant_id);
CREATE INDEX idx_tabela_honorario_seccional  ON tabela_honorario(seccional);
CREATE INDEX idx_tabela_item_tabela          ON tabela_honorario_item(tabela_id);
CREATE INDEX idx_tabela_importacao_tenant    ON tabela_honorario_importacao(tenant_id);