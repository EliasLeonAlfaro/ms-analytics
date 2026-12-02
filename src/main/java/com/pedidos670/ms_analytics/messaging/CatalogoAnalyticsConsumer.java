package com.pedidos670.ms_analytics.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pedidos670.ms_analytics.event.StockAnalyticsEvent;
import com.pedidos670.ms_analytics.service.AnalyticsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogoAnalyticsConsumer {

    private final ObjectMapper objectMapper;

    private final AnalyticsService analyticsService;

    @KafkaListener(
            topics = KafkaNames.CATALOGO_ANALYTICS_TOPIC,
            groupId = KafkaNames.CATALOGO_ANALYTICS_GROUP
    )
    public void consumir(
            ConsumerRecord<String, String> record
    ) throws JsonProcessingException {

        log.info(
                "Evento de catalogo recibido | topic={} | partition={} | offset={} | key={}",
                record.topic(),
                record.partition(),
                record.offset(),
                record.key()
        );

        if (record.value() == null) {

            throw new IllegalArgumentException(
                    "El mensaje Kafka no contiene datos"
            );
        }

        StockAnalyticsEvent evento =
                objectMapper.readValue(
                        record.value(),
                        StockAnalyticsEvent.class
                );

        analyticsService.procesarStock(evento);
    }
}