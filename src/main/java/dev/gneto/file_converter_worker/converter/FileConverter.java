package dev.gneto.file_converter_worker.converter;

import dev.gneto.file_converter_worker.enums.FileFormat;
import org.jodconverter.core.office.OfficeException;

import java.io.IOException;
import java.io.InputStream;

public interface FileConverter {
    byte[] convert(byte [] inputContent) throws IOException, OfficeException;

    boolean supports(FileFormat inputType, FileFormat outputType);
}
