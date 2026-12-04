package com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.HarvestBatch;
import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.QualityCertificate;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.HarvestBatchEntryResource;

import java.util.Optional;

/**
 * Assembler that converts a harvest batch and its certificate into a {@link HarvestBatchEntryResource}.
 */
public final class HarvestBatchEntryResourceFromEntityAssembler {

    private HarvestBatchEntryResourceFromEntityAssembler() {
    }

    /**
     * Converts a batch and its optional certificate into the workspace entry.
     *
     * @param batch       the harvest batch
     * @param certificate the certificate of the batch, if any
     * @return the workspace entry resource
     */
    public static HarvestBatchEntryResource toResourceFromEntity(HarvestBatch batch,
                                                                 Optional<QualityCertificate> certificate) {
        return new HarvestBatchEntryResource(
                HarvestBatchResourceFromEntityAssembler.toResourceFromEntity(batch),
                certificate.map(QualityCertificateResourceFromEntityAssembler::toResourceFromEntity).orElse(null));
    }
}