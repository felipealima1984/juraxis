package br.com.juraxis.honorario.service;

import br.com.juraxis.honorario.domain.TabelaHonorario;
import br.com.juraxis.honorario.domain.TabelaHonorarioImportacao;
import br.com.juraxis.honorario.domain.TabelaHonorarioItem;
import br.com.juraxis.honorario.dto.ImportacaoResponse;
import br.com.juraxis.honorario.dto.TabelaItemDTO;
import br.com.juraxis.honorario.repository.TabelaHonorarioImportacaoRepository;
import br.com.juraxis.honorario.repository.TabelaHonorarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TabelaImportacaoService {

    private final PdfParserService pdfParserService;
    private final TabelaHonorarioRepository tabelaRepository;
    private final TabelaHonorarioImportacaoRepository importacaoRepository;

    @Transactional
    public ImportacaoResponse importarPdf(UUID tenantId, String seccional,
                                          Integer anoVigencia, MultipartFile arquivo) {
        TabelaHonorarioImportacao importacao = TabelaHonorarioImportacao.builder()
            .tenantId(tenantId)
            .nomeArquivo(arquivo.getOriginalFilename())
            .status("PROCESSANDO")
            .build();
        importacao = importacaoRepository.save(importacao);

        try {
            String texto = pdfParserService.extrairTexto(arquivo);
            List<TabelaItemDTO> itens = pdfParserService.extrairItens(texto);

            importacao.setItensExtraidos(itens.size());
            importacao.setStatus("AGUARDANDO_REVISAO");
            importacaoRepository.save(importacao);

            return new ImportacaoResponse(
                importacao.getId(),
                importacao.getStatus(),
                importacao.getNomeArquivo(),
                itens.size(),
                itens,
                null
            );

        } catch (Exception e) {
            log.error("Erro ao importar PDF: {}", e.getMessage(), e);
            importacao.setStatus("ERRO");
            importacao.setErroMensagem(e.getMessage());
            importacaoRepository.save(importacao);

            return new ImportacaoResponse(
                importacao.getId(),
                "ERRO",
                importacao.getNomeArquivo(),
                0,
                List.of(),
                e.getMessage()
            );
        }
    }

    @Transactional
    public void confirmarImportacao(UUID tenantId, UUID importacaoId,
                                    String seccional, Integer anoVigencia,
                                    List<TabelaItemDTO> itensRevisados) {
        tabelaRepository.findFirstByTenantIdAndAtivoTrueOrderByAnoVigenciaDesc(tenantId)
            .ifPresent(tabelaAntiga -> {
                tabelaAntiga.setAtivo(false);
                tabelaRepository.save(tabelaAntiga);
            });

        TabelaHonorario novaTabela = TabelaHonorario.builder()
            .tenantId(tenantId)
            .seccional(seccional)
            .anoVigencia(anoVigencia)
            .ativo(true)
            .build();

        List<TabelaHonorarioItem> itensDomain = itensRevisados.stream()
            .map(dto -> TabelaHonorarioItem.builder()
                .tabela(novaTabela)
                .tipoAcao(dto.tipoAcao())
                .descricao(dto.descricao())
                .percentualMinimo(dto.percentualMinimo())
                .percentualMaximo(dto.percentualMaximo())
                .valorMinimoFixo(dto.valorMinimoFixo())
                .valorMaximoFixo(dto.valorMaximoFixo())
                .instancia(dto.instancia() != null ? dto.instancia() : "TODAS")
                .ordem(dto.ordem() != null ? dto.ordem() : 0)
                .build())
            .toList();

        novaTabela.setItens(itensDomain);
        tabelaRepository.save(novaTabela);

        importacaoRepository.findById(importacaoId).ifPresent(imp -> {
            imp.setStatus("CONFIRMADO");
            imp.setTabelaId(novaTabela.getId());
            importacaoRepository.save(imp);
        });

        log.info("Tabela confirmada para tenant {} com {} itens", tenantId, itensDomain.size());
    }
}