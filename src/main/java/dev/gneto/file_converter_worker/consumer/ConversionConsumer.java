package dev.gneto.file_converter_worker.consumer;

import dev.gneto.file_converter_worker.config.RabbitMqConfig;
import dev.gneto.file_converter_worker.dto.ConversionMessage;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ConversionConsumer {

    @RabbitListener(queues = RabbitMqConfig.QUEUE)
    public void consume(ConversionMessage conversionMessage) {
        System.out.println(conversionMessage.toString());
    }
}
