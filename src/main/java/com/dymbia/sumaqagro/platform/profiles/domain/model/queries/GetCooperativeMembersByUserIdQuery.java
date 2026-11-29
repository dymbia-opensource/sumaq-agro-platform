package com.dymbia.sumaqagro.platform.profiles.domain.model.queries;

/**
 * Query to get the cooperative memberships of a user.
 *
 * @param userId the IAM user identifier
 */
public record GetCooperativeMembersByUserIdQuery(Long userId) {
    public GetCooperativeMembersByUserIdQuery {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("User id must be a positive number");
        }
    }
}
