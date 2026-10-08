package dev.gneto.file_converter_worker.service;

import dev.gneto.file_converter_worker.converter.FileConverter;
import dev.gneto.file_converter_worker.enums.FileFormat;
import dev.gneto.file_converter_worker.exception.ConversionException;
import org.jodconverter.core.office.OfficeException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class ConversionService {

    private final List<FileConverter> converters;

    public ConversionService(List<FileConverter> converters) {
        this.converters = converters;
    }

    public byte[] convert(byte [] inputContent, FileFormat inputFileFormat, FileFormat outputFileFormat) throws OfficeException, IOException {
        return converters.stream()
                .filter(converter -> converter.supports(inputFileFormat, outputFileFormat))
                .findFirst()
                .orElseThrow(
                        () -> new ConversionException("Conversion not supported: " + outputFileFormat.getExtension())
                )
                .convert(inputContent);
    }
}
