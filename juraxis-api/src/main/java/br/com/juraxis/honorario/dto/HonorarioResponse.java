package br.com.juraxis.honorario.dto;

import java.math.BigDecimal;

public record HonorarioResponse(

    String tipoAcao,
    String descricao,
    BigDecimal valorCausa,
    BigDecimal valorMinimo,
    BigDecimal valorMaximo,
    String instancia,
    String percentualMinimo,
    String percentualMaximo,
    String seccional,
    Integer anoVigencia
) {}