package com.dymbia.sumaqagro.platform.farming.application.internal.eventhandlers;

import com.dymbia.sumaqagro.platform.farming.domain.model.events.FieldPlotPolygonLinkedEvent;
import com.dymbia.sumaqagro.platform.farming.interfaces.events.FieldPlotPolygonLinkedIntegrationEvent;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FieldPlotPolygonLinkedEventHandlerTest {

    private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
    private final FieldPlotPolygonLinkedEventHandler handler = new FieldPlotPolygonLinkedEventHandler(eventPublisher);

    @Test
    void linkingAPolygonPublishesTheIntegrationEventForOtherContexts() {
        handler.on(new FieldPlotPolygonLinkedEvent(7L, "polygon-7"));

        verify(eventPublisher).publishEvent(new FieldPlotPolygonLinkedIntegrationEvent(7L, "polygon-7"));
    }
}
