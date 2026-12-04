package com.dymbia.sumaqagro.platform.profiles.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.profiles.domain.model.commands.RegisterCooperativeCommand;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources.RegisterCooperativeResource;

/**
 * Assembler that converts a cooperative registration resource into a {@code RegisterCooperativeCommand}.
 */
public final class RegisterCooperativeCommandFromResourceAssembler {

    private RegisterCooperativeCommandFromResourceAssembler() {
    }

    public static RegisterCooperativeCommand toCommandFromResource(RegisterCooperativeResource resource,
                                                                   Long requesterUserId) {
        return new RegisterCooperativeCommand(
                resource.ruc(),
                resource.businessName(),
                resource.region(),
                resource.managerUserId(),
                resource.institutionalEmail(),
                resource.legalRepresentative(),
                resource.headquartersAddress(),
                resource.switchboardPhone(),
                requesterUserId);
    }
}