package com.dymbia.sumaqagro.platform.profiles.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.profiles.domain.model.commands.InviteAgronomistCommand;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources.InviteAgronomistResource;

/**
 * Assembler that converts an invite agronomist resource into an {@code InviteAgronomistCommand}.
 */
public final class InviteAgronomistCommandFromResourceAssembler {

    private InviteAgronomistCommandFromResourceAssembler() {
    }

    public static InviteAgronomistCommand toCommandFromResource(Long cooperativeId,
                                                                long directorUserId,
                                                                InviteAgronomistResource resource) {
        return new InviteAgronomistCommand(cooperativeId, directorUserId, resource.email());
    }
}
