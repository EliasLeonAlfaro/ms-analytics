package com.pedidos670.ms_analytics.service;

import com.pedidos670.ms_analytics.dto.AnalyticsResumenDTO;
import com.pedidos670.ms_analytics.event.PedidoAnalyticsEvent;
import com.pedidos670.ms_analytics.event.StockAnalyticsEvent;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceTest {

    private ValidatorFactory validatorFactory;

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {

        validatorFactory =
                Validation.buildDefaultValidatorFactory();

        analyticsService =
                new AnalyticsService(
                        validatorFactory.getValidator()
                );

        ReflectionTestUtils.setField(
                analyticsService,
                "demoPedidoId",
                9999L
        );
    }

    @AfterEach
    void tearDown() {

        validatorFactory.close();
    }

    @Test
    void debeProcesarPedidoCorrectamente() {

        analyticsService.procesarPedido(
                crearPedido(
                        UUID.randomUUID(),
                        28L,
                        10L,
                        2
                )
        );

        AnalyticsResumenDTO resumen =
                analyticsService.obtenerResumen();

        assertEquals(1, resumen.pedidosAceptados());

        assertEquals(
                2,
                resumen.unidadesSolicitadas()
        );
    }

    @Test
    void noDebeProcesarEventoDuplicado() {

        PedidoAnalyticsEvent evento =
                crearPedido(
                        UUID.randomUUID(),
                        28L,
                        10L,
                        2
                );

        analyticsService.procesarPedido(evento);

        analyticsService.procesarPedido(evento);

        AnalyticsResumenDTO resumen =
                analyticsService.obtenerResumen();

        assertEquals(
                2,
                resumen.unidadesSolicitadas()
        );

        assertEquals(
                1,
                resumen.eventosDuplicados()
        );
    }

    @Test
    void debeContarUnPedidoConVariosProductos() {

        analyticsService.procesarPedido(
                crearPedido(
                        UUID.randomUUID(),
                        28L,
                        10L,
                        2
                )
        );

        analyticsService.procesarPedido(
                crearPedido(
                        UUID.randomUUID(),
                        28L,
                        2L,
                        3
                )
        );

        AnalyticsResumenDTO resumen =
                analyticsService.obtenerResumen();

        assertEquals(
                1,
                resumen.pedidosAceptados()
        );

        assertEquals(
                2,
                resumen.eventosPedidosProcesados()
        );

        assertEquals(
                5,
                resumen.unidadesSolicitadas()
        );
    }

    @Test
    void debeProcesarStockActualizado() {

        analyticsService.procesarStock(
                new StockAnalyticsEvent(
                        UUID.randomUUID(),
                        "STOCK_ACTUALIZADO",
                        28L,
                        10L,
                        2,
                        LocalDateTime.now()
                )
        );

        assertEquals(
                2,
                analyticsService.obtenerResumen()
                        .unidadesDescontadas()
        );
    }

    @Test
    void debeIgnorarPedidoDemo() {

        analyticsService.procesarPedido(
                crearPedido(
                        UUID.randomUUID(),
                        9999L,
                        1L,
                        2
                )
        );

        AnalyticsResumenDTO resumen =
                analyticsService.obtenerResumen();

        assertEquals(
                0,
                resumen.pedidosAceptados()
        );

        assertEquals(
                1,
                resumen.eventosDemoIgnorados()
        );
    }

    @Test
    void debeRechazarCantidadNegativa() {

        PedidoAnalyticsEvent evento =
                crearPedido(
                        UUID.randomUUID(),
                        28L,
                        10L,
                        -5
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> analyticsService.procesarPedido(evento)
        );

        assertEquals(
                0,
                analyticsService.obtenerResumen()
                        .unidadesSolicitadas()
        );
    }

    private PedidoAnalyticsEvent crearPedido(
            UUID eventId,
            Long pedidoId,
            Long productoId,
            Integer cantidad
    ) {

        return new PedidoAnalyticsEvent(
                eventId,
                "PEDIDO_ACEPTADO",
                pedidoId,
                productoId,
                cantidad,
                LocalDateTime.now()
        );
    }
}