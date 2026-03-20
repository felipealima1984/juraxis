package br.com.juraxis.honorario.service;

import br.com.juraxis.honorario.dto.HonorarioResponse;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class PdfPropostaService {
    public byte[] gerarPdf(HonorarioResponse dados) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        try {
            PdfWriter.getInstance(document, out);
            document.open();
            NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

            Font fontT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph p1 = new Paragraph("PROPOSTA DE HONORÁRIOS", fontT);
            p1.setAlignment(Element.ALIGN_CENTER);
            document.add(p1);

            document.add(new Paragraph("\nServiço: " + dados.tipoAcao()));
            document.add(new Paragraph("Valor da Causa: " + nf.format(dados.valorCausa())));
            document.add(new Paragraph("Mínimo Sugerido: " + nf.format(dados.valorMinimo())));
            document.add(new Paragraph("Máximo Calculado: " + nf.format(dados.valorMaximo())));
            document.add(new Paragraph("\nBaseado na Tabela OAB " + dados.seccional() + " (" + dados.anoVigencia() + ")"));

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF");
        }
        return out.toByteArray();
    }
}