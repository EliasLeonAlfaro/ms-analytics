package com.pedidos670.ms_analytics.service;

import com.pedidos670.ms_analytics.dto.AnalyticsResumenDTO;
import com.pedidos670.ms_analytics.dto.ProductoAnalyticsDTO;
import com.pedidos670.ms_analytics.event.PedidoAnalyticsEvent;
import com.pedidos670.ms_analytics.event.StockAnalyticsEvent;
import com.pedidos670.ms_analytics.messaging.KafkaNames;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final Validator validator;

    @Value("${app.analytics.demo-pedido-id:9999}")
    private long demoPedidoId;

    private final Set<Long> pedidosAceptados =
            new HashSet<>();

    private final Set<UUID> eventosPedidos =
            new HashSet<>();

    private final Set<UUID> eventosCatalogo =
            new HashSet<>();

    private final Map<Long, ProductoAnalyticsDTO> productos =
            new HashMap<>();

    private long unidadesSolicitadas;

    private long unidadesDescontadas;

    private long eventosDuplicados;

    private long eventosDemoIgnorados;

    private long eventosRechazados;

    public synchronized void procesarPedido(
            PedidoAnalyticsEvent evento
    ) {

        validarEvento(evento);

        if (!KafkaNames.PEDIDO_ACEPTADO_EVENT.equals(
                evento.eventType()
        )) {

            throw new IllegalArgumentException(
                    "Tipo de evento de pedido no soportado"
            );
        }

        if (evento.pedidoId() == demoPedidoId) {

            eventosDemoIgnorados++;

            log.info(
                    "Evento demo de pedidos ignorado | eventId={}",
                    evento.eventId()
            );

            return;
        }

        if (eventosPedidos.contains(evento.eventId())) {

            eventosDuplicados++;

            log.warn(
                    "Evento de pedido duplicado | eventId={}",
                    evento.eventId()
            );

            return;
        }

        ProductoAnalyticsDTO actual =
                obtenerProductoInterno(evento.productoId());

        ProductoAnalyticsDTO actualizado =
                new ProductoAnalyticsDTO(
                        evento.productoId(),
                        actual.unidadesSolicitadas() + evento.cantidad(),
                        actual.unidadesDescontadas(),
                        actual.eventosPedidos() + 1,
                        actual.eventosCatalogo()
                );

        productos.put(
                evento.productoId(),
                actualizado
        );

        unidadesSolicitadas += evento.cantidad();

        pedidosAceptados.add(evento.pedidoId());

        eventosPedidos.add(evento.eventId());

        log.info(
                "Evento PEDIDO_ACEPTADO procesado | eventId={} | pedidoId={} | productoId={} | cantidad={}",
                evento.eventId(),
                evento.pedidoId(),
                evento.productoId(),
                evento.cantidad()
        );
    }

    public synchronized void procesarStock(
            StockAnalyticsEvent evento
    ) {

        validarEvento(evento);

        if (!KafkaNames.STOCK_ACTUALIZADO_EVENT.equals(
                evento.eventType()
        )) {

            throw new IllegalArgumentException(
                    "Tipo de evento de catalogo no soportado"
            );
        }

        if (evento.pedidoId() == demoPedidoId) {

            eventosDemoIgnorados++;

            log.info(
                    "Evento demo de catalogo ignorado | eventId={}",
                    evento.eventId()
            );

            return;
        }

        if (eventosCatalogo.contains(evento.eventId())) {

            eventosDuplicados++;

            log.warn(
                    "Evento de catalogo duplicado | eventId={}",
                    evento.eventId()
            );

            return;
        }

        ProductoAnalyticsDTO actual =
                obtenerProductoInterno(evento.productoId());

        ProductoAnalyticsDTO actualizado =
                new ProductoAnalyticsDTO(
                        evento.productoId(),
                        actual.unidadesSolicitadas(),
                        actual.unidadesDescontadas() + evento.cantidad(),
                        actual.eventosPedidos(),
                        actual.eventosCatalogo() + 1
                );

        productos.put(
                evento.productoId(),
                actualizado
        );

        unidadesDescontadas += evento.cantidad();

        eventosCatalogo.add(evento.eventId());

        log.info(
                "Evento STOCK_ACTUALIZADO procesado | eventId={} | pedidoId={} | productoId={} | cantidad={}",
                evento.eventId(),
                evento.pedidoId(),
                evento.productoId(),
                evento.cantidad()
        );
    }

    public synchronized AnalyticsResumenDTO obtenerResumen() {

        return new AnalyticsResumenDTO(
                pedidosAceptados.size(),
                eventosPedidos.size(),
                eventosCatalogo.size(),
                unidadesSolicitadas,
                unidadesDescontadas,
                productos.size(),
                eventosDuplicados,
                eventosDemoIgnorados,
                eventosRechazados
        );
    }

    public synchronized List<ProductoAnalyticsDTO>
    obtenerProductos() {

        return productos.values()
                .stream()
                .sorted(
                        Comparator.comparing(
                                ProductoAnalyticsDTO::productoId
                        )
                )
                .toList();
    }

    public synchronized Optional<ProductoAnalyticsDTO>
    obtenerProducto(Long productoId) {

        return Optional.ofNullable(
                productos.get(productoId)
        );
    }

    public synchronized void registrarEventoRechazado() {

        eventosRechazados++;
    }

    private ProductoAnalyticsDTO obtenerProductoInterno(
            Long productoId
    ) {

        return productos.getOrDefault(
                productoId,
                new ProductoAnalyticsDTO(
                        productoId,
                        0,
                        0,
                        0,
                        0
                )
        );
    }

    private <T> void validarEvento(T evento) {

        if (evento == null) {

            throw new IllegalArgumentException(
                    "El evento no puede ser nulo"
            );
        }

        Set<ConstraintViolation<T>> errores =
                validator.validate(evento);

        if (!errores.isEmpty()) {

            String detalle = errores.stream()
                    .map(error ->
                            error.getPropertyPath()
                                    + ": "
                                    + error.getMessage()
                    )
                    .sorted()
                    .collect(Collectors.joining(", "));

            throw new IllegalArgumentException(
                    "Evento invalido: " + detalle
            );
        }
    }
}