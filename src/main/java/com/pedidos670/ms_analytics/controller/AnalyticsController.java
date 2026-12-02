package com.pedidos670.ms_analytics.controller;

import com.pedidos670.ms_analytics.dto.AnalyticsResumenDTO;
import com.pedidos670.ms_analytics.dto.ProductoAnalyticsDTO;
import com.pedidos670.ms_analytics.service.AnalyticsService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/resumen")
    public ResponseEntity<AnalyticsResumenDTO>
    obtenerResumen() {

        return ResponseEntity.ok(
                analyticsService.obtenerResumen()
        );
    }

    @GetMapping("/productos")
    public ResponseEntity<List<ProductoAnalyticsDTO>>
    obtenerProductos() {

        return ResponseEntity.ok(
                analyticsService.obtenerProductos()
        );
    }

    @GetMapping("/productos/{id}")
    public ResponseEntity<ProductoAnalyticsDTO>
    obtenerProducto(
            @PathVariable Long id
    ) {

        return analyticsService.obtenerProducto(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }
}