package br.com.juraxis.honorario.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record HonorarioRequest(

    @NotNull(message = "O tenant é obrigatório")
    UUID tenantId,

    @NotBlank(message = "O tipo de ação é obrigatório")
    String tipoAcao,

    @NotNull(message = "O valor da causa é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor da causa deve ser maior que zero")
    BigDecimal valorCausa,

    String instancia
) {}