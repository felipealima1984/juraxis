package br.com.juraxis.honorario.service;

import br.com.juraxis.honorario.domain.TabelaHonorario;
import br.com.juraxis.honorario.domain.TabelaHonorarioItem;
import br.com.juraxis.honorario.dto.HonorarioRequest;
import br.com.juraxis.honorario.dto.HonorarioResponse;
import br.com.juraxis.honorario.dto.TabelaItemDTO;
import br.com.juraxis.honorario.repository.TabelaHonorarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class HonorarioService {

    private final TabelaHonorarioRepository tabelaRepository;

    @Transactional(readOnly = true)
    public List<TabelaItemDTO> listarItens(UUID tenantId) {
        TabelaHonorario tabela = tabelaRepository
            .findFirstByTenantIdAndAtivoTrueOrderByAnoVigenciaDesc(tenantId)
            .orElseThrow(() -> new IllegalStateException(
                "Nenhuma tabela cadastrada. Importe o PDF da sua seccional primeiro."
            ));

        return tabela.getItens().stream()
            .sorted(Comparator.comparing(TabelaHonorarioItem::getOrdem))
            .map(i -> new TabelaItemDTO(
                i.getTipoAcao(),
                i.getDescricao(),
                i.getPercentualMinimo(),
                i.getPercentualMaximo(),
                i.getValorMinimoFixo(),
                i.getValorMaximoFixo(),
                i.getInstancia(),
                i.getOrdem()
            ))
            .toList();
    }

    @Transactional(readOnly = true)
    public HonorarioResponse calcular(HonorarioRequest request) {

        TabelaHonorario tabela = tabelaRepository
            .findFirstByTenantIdAndAtivoTrueOrderByAnoVigenciaDesc(request.tenantId())
            .orElseThrow(() -> new IllegalStateException(
                "Nenhuma tabela de honorários cadastrada. Importe o PDF da sua seccional primeiro."
            ));

        TabelaHonorarioItem item = tabela.getItens().stream()
            .filter(i -> i.getTipoAcao().equalsIgnoreCase(request.tipoAcao()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Tipo de ação não encontrado na tabela: " + request.tipoAcao()
            ));

        BigDecimal valorCausa = request.valorCausa() != null ? request.valorCausa() : BigDecimal.ZERO;
        BigDecimal valorMin = calcularValorMinimo(item, valorCausa);
        BigDecimal valorMax = calcularValorMaximo(item, valorCausa);

        return new HonorarioResponse(
            item.getTipoAcao(),
            item.getDescricao(),
            valorCausa,
            valorMin,
            valorMax,
            item.getInstancia(),
            formatarPercentual(item.getPercentualMinimo()),
            formatarPercentual(item.getPercentualMaximo()),
            tabela.getSeccional(),
            tabela.getAnoVigencia()
        );
    }

    private BigDecimal calcularValorMinimo(TabelaHonorarioItem item, BigDecimal valorCausa) {
        BigDecimal calculado = BigDecimal.ZERO;

        if (item.getPercentualMinimo() != null && item.getPercentualMinimo().compareTo(BigDecimal.ZERO) > 0) {
            calculado = valorCausa
                .multiply(item.getPercentualMinimo())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        if (item.getValorMinimoFixo() != null && item.getValorMinimoFixo().compareTo(BigDecimal.ZERO) > 0) {
            calculado = calculado.max(item.getValorMinimoFixo());
        }

        return calculado;
    }

    private BigDecimal calcularValorMaximo(TabelaHonorarioItem item, BigDecimal valorCausa) {
        if (item.getPercentualMaximo() != null && item.getPercentualMaximo().compareTo(BigDecimal.ZERO) > 0) {
            return valorCausa
                .multiply(item.getPercentualMaximo())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        if (item.getValorMaximoFixo() != null) {
            return item.getValorMaximoFixo();
        }

        return BigDecimal.ZERO;
    }

    private String formatarPercentual(BigDecimal percentual) {
        if (percentual == null) return "—";
        return percentual.stripTrailingZeros().toPlainString() + "%";
    }
}