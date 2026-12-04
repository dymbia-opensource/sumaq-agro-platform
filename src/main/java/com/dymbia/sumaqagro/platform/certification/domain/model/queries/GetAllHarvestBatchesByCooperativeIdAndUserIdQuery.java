package com.dymbia.sumaqagro.platform.certification.domain.model.queries;

/**
 * Query to retrieve the harvest batches of a cooperative that a user may see.
 *
 * @param cooperativeId cooperative id
 * @param userId        IAM user id of the reader
 * @since 1.3
 */
public record GetAllHarvestBatchesByCooperativeIdAndUserIdQuery(Long cooperativeId, Long userId) {
    public GetAllHarvestBatchesByCooperativeIdAndUserIdQuery {
        if (cooperativeId == null || cooperativeId <= 0) {
            throw new IllegalArgumentException("Cooperative id must be greater than zero");
        }
    }
}