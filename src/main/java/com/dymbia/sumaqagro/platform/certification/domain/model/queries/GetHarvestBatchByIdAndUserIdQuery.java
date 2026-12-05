package com.dymbia.sumaqagro.platform.certification.domain.model.queries;

/**
 * Query to retrieve a harvest batch that a user may see.
 * <p>
 * The director of the cooperative sees every batch; a producer only sees the batches of his members.
 * </p>
 *
 * @param harvestBatchId harvest batch id
 * @param userId         IAM user id of the reader
 * @since 1.3
 */
public record GetHarvestBatchByIdAndUserIdQuery(Long harvestBatchId, Long userId) {
}