package com.dymbia.sumaqagro.platform.farming.application.internal.eventhandlers;

import com.dymbia.sumaqagro.platform.farming.domain.model.events.FieldPlotPolygonLinkedEvent;
import com.dymbia.sumaqagro.platform.farming.interfaces.events.FieldPlotPolygonLinkedIntegrationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Translates the internal {@link FieldPlotPolygonLinkedEvent} of the farming domain model into
 * the public {@link FieldPlotPolygonLinkedIntegrationEvent}.
 * <p>
 * It runs in the same transaction as the linkage, so listeners of the integration event that
 * wait for the commit still run only when the linkage is saved.
 * </p>
 *
 * @since 1.2.0
 */
@Service("farmingFieldPlotPolygonLinkedEventHandler")
public class FieldPlotPolygonLinkedEventHandler {

    private final ApplicationEventPublisher eventPublisher;

    public FieldPlotPolygonLinkedEventHandler(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publishes the integration event for other bounded contexts.
     *
     * @param event the domain event of the linked field plot
     */
    @EventListener
    public void on(FieldPlotPolygonLinkedEvent event) {
        eventPublisher.publishEvent(
                new FieldPlotPolygonLinkedIntegrationEvent(event.fieldPlotId(), event.polygonId()));
    }
}
