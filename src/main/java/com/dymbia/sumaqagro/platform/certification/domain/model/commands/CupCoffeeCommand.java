package com.dymbia.sumaqagro.platform.certification.domain.model.commands;

import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.CoffeeCuppingScores;

/**
 * Command to record the specialty coffee cupping of a harvest batch.
 *
 * @param harvestBatchId identity of the batch
 * @param scores          coffee cupping scores
 * @param fermentDefect   whether a ferment defect was found
 * @param directorUserId user id of the authenticated director who sends the request
 * @since 1.0
 */
public record CupCoffeeCommand(
        Long harvestBatchId,
        CoffeeCuppingScores scores,
        boolean fermentDefect,
        Long directorUserId
) {
    public CupCoffeeCommand {
        if (harvestBatchId == null || harvestBatchId <= 0) {
            throw new IllegalArgumentException("Harvest batch id must be greater than zero");
        }
        if (scores == null) {
            throw new IllegalArgumentException("Coffee cupping scores are required");
        }
        if (directorUserId == null || directorUserId <= 0) {
            throw new IllegalArgumentException("Director user id must be greater than zero");
        }
    }
}