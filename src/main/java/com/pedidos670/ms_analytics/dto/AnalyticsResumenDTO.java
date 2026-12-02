package com.pedidos670.ms_analytics.dto;

public record AnalyticsResumenDTO(

        long pedidosAceptados,

        long eventosPedidosProcesados,

        long eventosCatalogoProcesados,

        long unidadesSolicitadas,

        long unidadesDescontadas,

        long productosRegistrados,

        long eventosDuplicados,

        long eventosDemoIgnorados,

        long eventosRechazados

) {
}