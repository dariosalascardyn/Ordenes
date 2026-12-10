
package com.event_pass.ordenes.service;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Service
@RequiredArgsConstructor
public class SqsNotificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(SqsNotificationService.class);

    private final SqsClient sqsClient;

    @Value("${aws.sqs.queue-url:}")
    private String queueUrl;

    public void notificarOrdenConfirmada(
            Long ordenId,
            Long eventoId,
            Integer cantidad) {

        if (queueUrl == null || queueUrl.isBlank()) {
            logger.warn("SQS no está configurado. No se envió la notificación.");
            return;
        }

        try {
            String cuerpo = String.format(
                    Locale.ROOT,
                    "{\"tipo\":\"ORDEN_CONFIRMADA\",\"ordenId\":%d,\"eventoId\":%d,\"cantidad\":%d}",
                    ordenId,
                    eventoId,
                    cantidad
            );

            SendMessageRequest request = SendMessageRequest.builder()
                    .queueUrl(queueUrl)
                    .messageBody(cuerpo)
                    .build();

            sqsClient.sendMessage(request);

            logger.info("Notificación de orden {} enviada a SQS", ordenId);

        } catch (Exception e) {
            logger.error(
                    "No se pudo enviar la notificación de la orden {} a SQS",
                    ordenId,
                    e
            );
        }
    }
}
