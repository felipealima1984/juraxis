package br.com.juraxis.honorario.dto;

import java.math.BigDecimal;

public record TabelaItemDTO(

    String tipoAcao,
    String descricao,
    BigDecimal percentualMinimo,
    BigDecimal percentualMaximo,
    BigDecimal valorMinimoFixo,
    BigDecimal valorMaximoFixo,
    String instancia,
    Integer ordem
) {}