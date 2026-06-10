package com.portfolio.aidocumentassistant.document;

import com.portfolio.aidocumentassistant.exception.DocumentProcessingException;
import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfTextExtractor {
    public String extract(byte[] pdfBytes) {
        try (var document = Loader.loadPDF(pdfBytes)) {
            if (document.isEncrypted()) {
                throw new DocumentProcessingException("Encrypted PDFs are not supported");
            }
            String text = new PDFTextStripper().getText(document)
                    .replace("\u0000", "")
                    .replaceAll("[\\t\\x0B\\f\\r ]+", " ")
                    .replaceAll("\\n{3,}", "\n\n")
                    .trim();
            if (text.isBlank()) {
                throw new DocumentProcessingException("The PDF does not contain extractable text");
            }
            return text;
        } catch (IOException ex) {
            throw new DocumentProcessingException("Unable to read the uploaded PDF", ex);
        }
    }
}
