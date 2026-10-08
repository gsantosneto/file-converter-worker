package dev.gneto.file_converter_worker.service;

import dev.gneto.file_converter_worker.config.FileStorageConfig;
import dev.gneto.file_converter_worker.consumer.ConversionConsumer;
import dev.gneto.file_converter_worker.enums.FileFormat;
import dev.gneto.file_converter_worker.exception.FileStorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path inputDir;
    private final Path outputDir;

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);


    public FileStorageService(FileStorageConfig fileStorageConfig) {
        String inputDirName = fileStorageConfig.getInputDir();
        String outputDirName = fileStorageConfig.getOutputDir();

        if(inputDirName == null || inputDirName.isBlank() && outputDirName == null || outputDirName.isBlank()){
            throw new FileStorageException("File upload location cannot be empty.");
        }

        this.inputDir = Paths.get(inputDirName).toAbsolutePath().normalize();
        this.outputDir = Paths.get(outputDirName).toAbsolutePath().normalize();
    }

    public byte[] loadInputFile(String storedFilePath) {
        try {
            Path filePath = validatePath(storedFilePath);

            return Files.readAllBytes(filePath);
        } catch (IOException e) {
            throw new FileStorageException("Failed to read file contents from file storage path.", e);
        }
    }

    public Path storeOutputFile(byte [] outputContent, FileFormat fileFormat) {
        try {
            UUID randomId = UUID.randomUUID();

            String outputFileName = randomId + "." + fileFormat.getExtension();

            Path outputPath = outputDir.resolve(outputFileName).toAbsolutePath().normalize();

            Files.write(outputPath, outputContent);

            return outputPath;
        } catch (IOException e) {
            throw new FileStorageException("Failed to store file contents in file storage path.", e);
        }
    }

    private Path validatePath(String storedFilePath) {
        if (storedFilePath == null || storedFilePath.isBlank()) {
            throw new FileStorageException("File path cannot be empty.");
        }

        Path path = Paths.get(storedFilePath).toAbsolutePath().normalize();

        if (!path.getParent().equals(inputDir)) {
            throw new FileStorageException("Invalid file path.");
        }

        if (!Files.isRegularFile(path)) {
            throw new FileStorageException("File does not exist or is not a regular file.");
        }

        String extension = extractFileExtension(String.valueOf(path.getFileName()));

        if (!validateFileExtension(extension)) {
            throw new FileStorageException("Unsupported file format: " + extension + ".");
        }

        return path;
    }

    private boolean validateFileExtension(String extension) {
        return FileFormat.fromExtension(extension).isPresent();
    }

    private String extractFileExtension(String filename) {
        int index = filename.lastIndexOf('.');

        if (index == -1 || index == filename.length() - 1) {
            throw new FileStorageException("Unable to identify the file format.");
        }

        return filename.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
