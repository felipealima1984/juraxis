package br.com.juraxis.honorario.controller;

import br.com.juraxis.honorario.dto.HonorarioRequest;
import br.com.juraxis.honorario.dto.HonorarioResponse;
import br.com.juraxis.honorario.dto.ImportacaoResponse;
import br.com.juraxis.honorario.dto.TabelaItemDTO;
import br.com.juraxis.honorario.service.HonorarioService;
import br.com.juraxis.honorario.service.TabelaImportacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/honorarios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HonorarioController {

    private final HonorarioService honorarioService;
    private final TabelaImportacaoService importacaoService;

    @GetMapping("/itens")
    public ResponseEntity<List<TabelaItemDTO>> listarItens(@RequestParam UUID tenantId) {
        return ResponseEntity.ok(honorarioService.listarItens(tenantId));
    }

    @PostMapping("/calcular")
    public ResponseEntity<HonorarioResponse> calcular(
            @Valid @RequestBody HonorarioRequest request) {
        return ResponseEntity.ok(honorarioService.calcular(request));
    }

    @PostMapping("/importar")
    public ResponseEntity<ImportacaoResponse> importarTabela(
            @RequestParam UUID tenantId,
            @RequestParam String seccional,
            @RequestParam Integer anoVigencia,
            @RequestParam("arquivo") MultipartFile arquivo) {
        return ResponseEntity.ok(
            importacaoService.importarPdf(tenantId, seccional, anoVigencia, arquivo)
        );
    }

    @PostMapping("/importar/{importacaoId}/confirmar")
    public ResponseEntity<Void> confirmarImportacao(
            @PathVariable UUID importacaoId,
            @RequestParam UUID tenantId,
            @RequestParam String seccional,
            @RequestParam Integer anoVigencia,
            @RequestBody List<TabelaItemDTO> itensRevisados) {
        importacaoService.confirmarImportacao(
            tenantId, importacaoId, seccional, anoVigencia, itensRevisados
        );
        return ResponseEntity.ok().build();
    }
}