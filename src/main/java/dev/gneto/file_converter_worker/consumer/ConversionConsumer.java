package dev.gneto.file_converter_worker.consumer;

import dev.gneto.file_converter_worker.config.RabbitMqConfig;
import dev.gneto.file_converter_worker.dto.ConversionMessage;
import dev.gneto.file_converter_worker.enums.ConversionStatus;
import dev.gneto.file_converter_worker.exception.ConversionException;
import dev.gneto.file_converter_worker.exception.ConversionJobNotFoundException;
import dev.gneto.file_converter_worker.model.ConversionJob;
import dev.gneto.file_converter_worker.repository.ConversionJobRepository;
import dev.gneto.file_converter_worker.service.ConversionService;
import dev.gneto.file_converter_worker.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Path;
import java.time.Instant;

@Component
public class ConversionConsumer {

    private final ConversionJobRepository conversionJobRepository;
    private final FileStorageService fileStorageService;
    private final ConversionService conversionService;

    private static final Logger logger = LoggerFactory.getLogger(ConversionConsumer.class);

    public ConversionConsumer(
            ConversionJobRepository conversionJobRepository,
            FileStorageService fileStorageService,
            ConversionService conversionService
    ) {
        this.conversionJobRepository = conversionJobRepository;
        this.fileStorageService = fileStorageService;
        this.conversionService = conversionService;
    }

    @RabbitListener(queues = RabbitMqConfig.QUEUE)
    public void consume(ConversionMessage conversionMessage) {
        ConversionJob job = conversionJobRepository.findById(conversionMessage.conversionId())
                .orElseThrow(
                        () -> new ConversionJobNotFoundException(
                                "ConversionJob not found: " + conversionMessage.conversionId()
                        )
                );

        job.setStatus(ConversionStatus.PROCESSING);
        job.setStartedAt(Instant.now());
        conversionJobRepository.save(job);

        try {
            logger.info("Starting file conversion.");
            byte [] inputContent = fileStorageService.loadInputFile(job.getInputPath());
            byte [] outputContent = conversionService.convert(inputContent, job.getInputFormat(), job.getOutputFormat());
            Path outputPath = fileStorageService.storeOutputFile(outputContent, job.getOutputFormat());

            job.setOutputPath(outputPath.toString());
            job.setStatus(ConversionStatus.DONE);
            job.setCompletedAt(Instant.now());
            logger.info("File conversion has been completed successfully.");
        } catch (ConversionException e) {
            job.setStatus(ConversionStatus.FAILED);
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(Instant.now());

            throw new AmqpRejectAndDontRequeueException("Conversion failed, send message to DLQ.", e);
        } catch (Exception e) {
            job.setStatus(ConversionStatus.FAILED);
            job.setErrorMessage("Unexpected error: " + e.getMessage());
            job.setCompletedAt(Instant.now());

            throw new AmqpRejectAndDontRequeueException("Unexpected error, forwarded to DLQ.", e);
        } finally {
            conversionJobRepository.save(job);
        }
    }
}
