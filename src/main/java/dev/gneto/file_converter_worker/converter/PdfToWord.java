package dev.gneto.file_converter_worker.converter;

import dev.gneto.file_converter_worker.enums.FileFormat;
import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.document.DefaultDocumentFormatRegistry;
import org.jodconverter.core.document.DocumentFamily;
import org.jodconverter.core.document.DocumentFormat;
import org.jodconverter.core.office.OfficeException;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Component
public class PdfToWord implements FileConverter {

    private final DocumentConverter documentConverter;

    private static final DocumentFormat PDF_AS_WRITER = DocumentFormat.builder()
            .name("PDF (Writer import)")
            .extension("pdf")
            .mediaType("application/pdf")
            .inputFamily(DocumentFamily.TEXT)
            .loadProperty("FilterName", "writer_pdf_import")
            .build();

    public PdfToWord(DocumentConverter documentConverter) {
        this.documentConverter = documentConverter;
    }

    @Override
    public byte[] convert(byte [] inputContent) throws IOException, OfficeException {
        try(ByteArrayInputStream inputStream = new ByteArrayInputStream(inputContent);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream()
        ) {
            documentConverter.convert(inputStream)
                    .as(PDF_AS_WRITER)
                    .to(outputStream)
                    .as(DefaultDocumentFormatRegistry.DOCX)
                    .execute();

            return outputStream.toByteArray();
        }
    }

    @Override
    public boolean supports(FileFormat inputType, FileFormat outputType) {
        return inputType == FileFormat.PDF && outputType == FileFormat.DOCX;
    }
}
