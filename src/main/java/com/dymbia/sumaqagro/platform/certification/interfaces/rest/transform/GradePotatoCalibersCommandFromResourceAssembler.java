package com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.certification.domain.model.commands.GradePotatoCalibersCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.PotatoCaliberDistribution;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.GradePotatoCalibersResource;

import java.util.Objects;

/**
 * Assembler that converts a potato caliber grading resource into a {@code GradePotatoCalibersCommand}.
 */
public final class GradePotatoCalibersCommandFromResourceAssembler {

    private GradePotatoCalibersCommandFromResourceAssembler() {
    }

    public static GradePotatoCalibersCommand toCommandFromResource(Long harvestBatchId, GradePotatoCalibersResource resource,
                                                                   Long directorUserId) {
        Objects.requireNonNull(resource, "Grade potato calibers request body is required.");
        return new GradePotatoCalibersCommand(
                harvestBatchId,
                PotatoCaliberDistribution.from(
                        resource.firstPercentage(),
                        resource.secondPercentage(),
                        resource.thirdPercentage(),
                        resource.pestDamagePercentage()),
                directorUserId);
    }
}