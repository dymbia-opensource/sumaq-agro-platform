package com.dymbia.sumaqagro.platform.profiles.domain.model.queries;

/**
 * Query to get the members of a cooperative.
 *
 * @param cooperativeId the cooperative identifier
 */
public record GetCooperativeMembersByCooperativeIdQuery(Long cooperativeId) {
    public GetCooperativeMembersByCooperativeIdQuery {
        if (cooperativeId == null || cooperativeId <= 0) {
            throw new IllegalArgumentException("Cooperative id must be a positive number");
        }
    }
}
