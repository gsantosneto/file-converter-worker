package dev.gneto.file_converter_worker.converter;

import dev.gneto.file_converter_worker.enums.FileFormat;
import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.document.DefaultDocumentFormatRegistry;
import org.jodconverter.core.office.OfficeException;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Component
public class WordToPdf implements FileConverter{
    private final DocumentConverter documentConverter;

    public WordToPdf(DocumentConverter documentConverter) {
        this.documentConverter = documentConverter;
    }

    @Override
    public byte[] convert(byte [] inputContent) throws IOException, OfficeException {
        try(ByteArrayInputStream inputStream = new ByteArrayInputStream(inputContent);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream()
        ) {
            documentConverter.convert(inputStream)
                    .as(DefaultDocumentFormatRegistry.DOCX)
                    .to(outputStream)
                    .as(DefaultDocumentFormatRegistry.PDF)
                    .execute();

            return outputStream.toByteArray();
        }
    }

    @Override
    public boolean supports(FileFormat inputType, FileFormat outputType) {
        return inputType == FileFormat.DOCX && outputType == FileFormat.PDF;
    }
}
