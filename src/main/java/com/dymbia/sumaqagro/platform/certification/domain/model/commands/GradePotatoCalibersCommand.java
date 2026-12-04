package com.dymbia.sumaqagro.platform.certification.domain.model.commands;

import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.PotatoCaliberDistribution;

/**
 * Command to record the potato caliber distribution of a harvest batch.
 *
 * @param harvestBatchId        identity of the batch
 * @param distribution          caliber and pest-damage percentages
 * @param directorUserId user id of the authenticated director who sends the request
 * @since 1.0
 */
public record GradePotatoCalibersCommand(
        Long harvestBatchId,
        PotatoCaliberDistribution distribution,
        Long directorUserId
) {
    public GradePotatoCalibersCommand {
        if (harvestBatchId == null || harvestBatchId <= 0) {
            throw new IllegalArgumentException("Harvest batch id must be greater than zero");
        }
        if (distribution == null) {
            throw new IllegalArgumentException("Potato caliber distribution is required");
        }
        if (directorUserId == null || directorUserId <= 0) {
            throw new IllegalArgumentException("Director user id must be greater than zero");
        }
    }
}