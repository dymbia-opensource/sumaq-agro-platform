package com.dymbia.sumaqagro.platform.profiles.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.profiles.domain.model.commands.ReassignAgronomistToPlotCommand;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources.ReassignAgronomistResource;

/**
 * Assembler that converts a reassign agronomist resource into a {@code ReassignAgronomistToPlotCommand}.
 */
public final class ReassignAgronomistCommandFromResourceAssembler {

    private ReassignAgronomistCommandFromResourceAssembler() {
    }

    public static ReassignAgronomistToPlotCommand toCommandFromResource(Long assignmentId,
                                                                        ReassignAgronomistResource resource,
                                                                        Long directorUserId) {
        return new ReassignAgronomistToPlotCommand(assignmentId, resource.agronomistUserId(), directorUserId);
    }
}