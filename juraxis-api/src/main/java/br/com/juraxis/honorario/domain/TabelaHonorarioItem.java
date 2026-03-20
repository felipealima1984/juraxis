package br.com.juraxis.honorario.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tabela_honorario_item")
public class TabelaHonorarioItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tabela_id", nullable = false)
    private TabelaHonorario tabela;

    @Column(name = "tipo_acao", nullable = false)
    private String tipoAcao;

    @Column(length = 500)
    private String descricao;

    @Column(name = "percentual_minimo", precision = 5, scale = 2)
    private BigDecimal percentualMinimo;

    @Column(name = "percentual_maximo", precision = 5, scale = 2)
    private BigDecimal percentualMaximo;

    @Column(name = "valor_minimo_fixo", precision = 12, scale = 2)
    private BigDecimal valorMinimoFixo;

    @Column(name = "valor_maximo_fixo", precision = 12, scale = 2)
    private BigDecimal valorMaximoFixo;

    @Column(nullable = false, length = 50)
    private String instancia = "TODAS";

    @Column(nullable = false)
    private Integer ordem = 0;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void onCreate() {
        criadoEm = LocalDateTime.now();
    }
}