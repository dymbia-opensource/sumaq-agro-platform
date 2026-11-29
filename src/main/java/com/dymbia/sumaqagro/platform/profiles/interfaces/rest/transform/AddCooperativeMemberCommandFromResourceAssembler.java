package com.dymbia.sumaqagro.platform.profiles.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.profiles.domain.model.commands.AddCooperativeMemberCommand;
import com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources.AddCooperativeMemberResource;

/**
 * Assembler that converts an add member resource into an {@code AddCooperativeMemberCommand}.
 */
public final class AddCooperativeMemberCommandFromResourceAssembler {

    private AddCooperativeMemberCommandFromResourceAssembler() {
    }

    public static AddCooperativeMemberCommand toCommandFromResource(Long cooperativeId,
                                                                    long directorUserId,
                                                                    AddCooperativeMemberResource resource) {
        return new AddCooperativeMemberCommand(
                cooperativeId,
                directorUserId,
                resource.dni(),
                resource.firstName(),
                resource.lastName(),
                resource.community(),
                resource.joinedAt(),
                resource.userId(),
                resource.email());
    }
}
