package com.pedidos670.ms_analytics.dto;

public record ProductoAnalyticsDTO(

        Long productoId,

        long unidadesSolicitadas,

        long unidadesDescontadas,

        long eventosPedidos,

        long eventosCatalogo

) {
}