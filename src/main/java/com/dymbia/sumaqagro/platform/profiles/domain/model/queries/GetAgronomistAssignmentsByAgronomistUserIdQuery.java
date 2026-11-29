package com.dymbia.sumaqagro.platform.profiles.domain.model.queries;

/**
 * Query to get the plot assignments of an agronomist.
 *
 * @param agronomistUserId the user identifier of the agronomist
 */
public record GetAgronomistAssignmentsByAgronomistUserIdQuery(Long agronomistUserId) {
    public GetAgronomistAssignmentsByAgronomistUserIdQuery {
        if (agronomistUserId == null || agronomistUserId <= 0) {
            throw new IllegalArgumentException("Agronomist user id must be a positive number");
        }
    }
}
