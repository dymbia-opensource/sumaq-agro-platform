package com.dymbia.sumaqagro.platform.farming.domain.model.queries;

/**
 * Query to get the field plots of a producer.
 *
 * @param ownerUserId the user identifier of the plot owner
 */
public record GetAllFieldPlotsByOwnerUserIdQuery(Long ownerUserId) {
    public GetAllFieldPlotsByOwnerUserIdQuery {
        if (ownerUserId == null || ownerUserId <= 0) {
            throw new IllegalArgumentException("field.plot.error.ownerUserId.invalid");
        }
    }
}
