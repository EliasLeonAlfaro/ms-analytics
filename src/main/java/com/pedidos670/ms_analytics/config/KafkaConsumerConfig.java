package com.pedidos670.ms_analytics.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.pedidos670.ms_analytics.service.AnalyticsService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Slf4j
@Configuration
public class KafkaConsumerConfig {

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(
            AnalyticsService analyticsService
    ) {

        DefaultErrorHandler errorHandler =
                new DefaultErrorHandler(

                        (record, exception) -> {

                            analyticsService
                                    .registrarEventoRechazado();

                            log.error(
                                    "Evento Kafka rechazado definitivamente | topic={} | partition={} | offset={} | key={}",
                                    record.topic(),
                                    record.partition(),
                                    record.offset(),
                                    record.key(),
                                    exception
                            );
                        },

                        new FixedBackOff(
                                1000L,
                                2L
                        )
                );

        errorHandler.addNotRetryableExceptions(
                IllegalArgumentException.class,
                JsonProcessingException.class
        );

        errorHandler.setAckAfterHandle(true);

        return errorHandler;
    }
}