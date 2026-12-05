package com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Harvest batch of the certification workspace with its quality certificate, if it has one.
 *
 * @param batch       the harvest batch
 * @param certificate the quality certificate of the batch, {@code null} when it has none
 */
@Schema(name = "HarvestBatchEntryResponse", description = "Harvest batch with its grading and certificate state")
public record HarvestBatchEntryResource(HarvestBatchResource batch, QualityCertificateResource certificate) {
}