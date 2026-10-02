package dev.gneto.file_converter_worker.dto;

import dev.gneto.file_converter_worker.enums.FileFormat;

import java.nio.file.Path;

public record ConversionMessage(
    Long conversionId,
    FileFormat inputFormat,
    FileFormat outputFormat,
    Path path
) { }
