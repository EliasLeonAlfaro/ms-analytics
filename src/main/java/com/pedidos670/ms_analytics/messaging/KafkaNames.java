package com.pedidos670.ms_analytics.messaging;

public final class KafkaNames {

    private KafkaNames() {
    }

    // Topics

    public static final String PEDIDOS_ANALYTICS_TOPIC =
            "pedidos.analytics.v1";

    public static final String CATALOGO_ANALYTICS_TOPIC =
            "catalogo.analytics.v1";

    // Consumer Groups

    public static final String PEDIDOS_ANALYTICS_GROUP =
            "pedidos-analytics-group";

    public static final String CATALOGO_ANALYTICS_GROUP =
            "catalogo-analytics-group";

    // Event Types

    public static final String PEDIDO_ACEPTADO_EVENT =
            "PEDIDO_ACEPTADO";

    public static final String STOCK_ACTUALIZADO_EVENT =
            "STOCK_ACTUALIZADO";
}