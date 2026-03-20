package br.com.juraxis.honorario.dto;

import java.util.List;
import java.util.UUID;

public record ImportacaoResponse(

    UUID importacaoId,
    String status,
    String nomeArquivo,
    Integer itensExtraidos,
    List<TabelaItemDTO> itensPreview,
    String erroMensagem
) {}