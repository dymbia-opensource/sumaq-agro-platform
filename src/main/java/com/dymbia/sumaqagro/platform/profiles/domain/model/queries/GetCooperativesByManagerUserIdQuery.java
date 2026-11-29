package com.dymbia.sumaqagro.platform.profiles.domain.model.queries;

/**
 * Query to get the cooperatives managed by a director.
 *
 * @param managerUserId the user identifier of the cooperative director
 */
public record GetCooperativesByManagerUserIdQuery(Long managerUserId) {
    public GetCooperativesByManagerUserIdQuery {
        if (managerUserId == null || managerUserId <= 0) {
            throw new IllegalArgumentException("Manager user id must be a positive number");
        }
    }
}
