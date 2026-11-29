package com.dymbia.sumaqagro.platform.profiles.domain.model.queries;

/**
 * Query to get a cooperative by its identifier.
 *
 * @param cooperativeId the cooperative identifier
 */
public record GetCooperativeByIdQuery(Long cooperativeId) {
    public GetCooperativeByIdQuery {
        if (cooperativeId == null || cooperativeId <= 0) {
            throw new IllegalArgumentException("Cooperative id must be a positive number");
        }
    }
}
