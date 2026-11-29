package com.dymbia.sumaqagro.platform.farming.domain.model.queries;

/**
 * Query to get a field plot by its identifier.
 *
 * @param fieldPlotId the field plot identifier
 */
public record GetFieldPlotByIdQuery(Long fieldPlotId) {
    public GetFieldPlotByIdQuery {
        if (fieldPlotId == null || fieldPlotId <= 0) {
            throw new IllegalArgumentException("field.plot.error.id.invalid");
        }
    }
}
