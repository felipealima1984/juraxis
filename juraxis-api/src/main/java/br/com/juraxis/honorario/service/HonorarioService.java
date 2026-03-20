package br.com.juraxis.honorario.service;

import br.com.juraxis.honorario.domain.TabelaHonorario;
import br.com.juraxis.honorario.domain.TabelaHonorarioItem;
import br.com.juraxis.honorario.dto.HonorarioRequest;
import br.com.juraxis.honorario.dto.HonorarioResponse;
import br.com.juraxis.honorario.repository.TabelaHonorarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class HonorarioService {

    private final TabelaHonorarioRepository tabelaRepository;

    public HonorarioResponse calcular(HonorarioRequest request) {
        TabelaHonorario tabela = tabelaRepository
            .findByTenantIdAndAtivoTrue(request.tenantId())
            .orElseThrow(() -> new IllegalStateException(
                "Nenhuma tabela de honorários cadastrada. Importe o PDF da sua seccional primeiro."
            ));

        TabelaHonorarioItem item = tabela.getItens().stream()
            .filter(i -> i.getTipoAcao().equalsIgnoreCase(request.tipoAcao()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Tipo de ação não encontrado na tabela: " + request.tipoAcao()
            ));

        BigDecimal valorMin = calcularValorMinimo(item, request.valorCausa());
        BigDecimal valorMax = calcularValorMaximo(item, request.valorCausa());

        return new HonorarioResponse(
            item.getTipoAcao(),
            item.getDescricao(),
            request.valorCausa(),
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