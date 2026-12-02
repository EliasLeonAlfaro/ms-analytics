package com.pedidos670.ms_analytics.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.UUID;

public record PedidoAnalyticsEvent(

        @NotNull
        UUID eventId,

        @NotBlank
        String eventType,

        @NotNull
        @Positive
        Long pedidoId,

        @NotNull
        @Positive
        Long productoId,

        @NotNull
        @Positive
        Integer cantidad,

        @NotNull
        LocalDateTime occurredAt

) {
}