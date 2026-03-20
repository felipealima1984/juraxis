package br.com.juraxis.honorario.service;

import br.com.juraxis.honorario.dto.TabelaItemDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class PdfParserService {

    private static final Pattern PERCENTUAL_PATTERN =
        Pattern.compile("(\\d+(?:[,.]\\d+)?)\\s*%\\s*(?:a|até)?\\s*(\\d+(?:[,.]\\d+)?)\\s*%",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern VALOR_FIXO_PATTERN =
        Pattern.compile("R\\$\\s*(\\d+(?:[.,]\\d+)*)",
            Pattern.CASE_INSENSITIVE);

    public String extrairTexto(MultipartFile arquivo) throws IOException {
        try (PDDocument document = Loader.loadPDF(arquivo.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String texto = stripper.getText(document);
            log.debug("PDF extraído com {} caracteres", texto.length());
            return texto;
        }
    }

    public List<TabelaItemDTO> extrairItens(String texto) {
        List<TabelaItemDTO> itens = new ArrayList<>();
        String[] linhas = texto.split("\\r?\\n");
        int ordem = 0;

        for (String linha : linhas) {
            linha = linha.trim();
            if (linha.isEmpty() || linha.length() < 5) continue;

            Matcher percentualMatcher = PERCENTUAL_PATTERN.matcher(linha);
            if (percentualMatcher.find()) {
                BigDecimal percMin = parseBigDecimal(percentualMatcher.group(1));
                BigDecimal percMax = parseBigDecimal(percentualMatcher.group(2));

                String tipoAcao = linha.substring(0, percentualMatcher.start()).trim();
                if (tipoAcao.isEmpty()) tipoAcao = "Tipo " + (ordem + 1);

                BigDecimal valorMinFixo = null;
                Matcher valorMatcher = VALOR_FIXO_PATTERN.matcher(linha);
                if (valorMatcher.find()) {
                    valorMinFixo = parseBigDecimal(
                        valorMatcher.group(1).replace(".", "").replace(",", ".")
                    );
                }

                itens.add(new TabelaItemDTO(
                    tipoAcao,
                    linha,
                    percMin,
                    percMax,
                    valorMinFixo,
                    null,
                    "TODAS",
                    ordem++
                ));
            }
        }

        log.info("Extraídos {} itens do PDF", itens.size());
        return itens;
    }

    private BigDecimal parseBigDecimal(String valor) {
        try {
            return new BigDecimal(valor.replace(",", "."));
        } catch (NumberFormatException e) {
            log.warn("Erro ao parsear valor: {}", valor);
            return BigDecimal.ZERO;
        }
    }
}