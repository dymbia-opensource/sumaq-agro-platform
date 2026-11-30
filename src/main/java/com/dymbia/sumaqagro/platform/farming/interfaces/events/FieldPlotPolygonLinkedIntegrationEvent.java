package com.dymbia.sumaqagro.platform.farming.interfaces.events;

/**
 * Integration event published by the Farming context when a field plot is linked to its
 * monitoring polygon.
 * <p>
 * Other bounded contexts subscribe to this event instead of the internal
 * {@code FieldPlotPolygonLinkedEvent} of the farming domain model.
 * </p>
 *
 * @param fieldPlotId the ID of the linked field plot
 * @param polygonId   the ID of the polygon in AgroMonitoring
 * @since 1.2.0
 */
public record FieldPlotPolygonLinkedIntegrationEvent(Long fieldPlotId, String polygonId) {
}
