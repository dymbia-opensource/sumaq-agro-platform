package com.dymbia.sumaqagro.platform.profiles.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.profiles.domain.model.commands.AssignAgronomistToPlotCommand;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources.AssignAgronomistToPlotResource;

/**
 * Assembler that converts an assign agronomist resource into an {@code AssignAgronomistToPlotCommand}.
 */
public final class AssignAgronomistToPlotCommandFromResourceAssembler {

    private AssignAgronomistToPlotCommandFromResourceAssembler() {
    }

    public static AssignAgronomistToPlotCommand toCommandFromResource(AssignAgronomistToPlotResource resource,
                                                                      Long directorUserId) {
        return new AssignAgronomistToPlotCommand(
                resource.cooperativeId(),
                resource.agronomistUserId(),
                resource.plotId(),
                directorUserId);
    }
}