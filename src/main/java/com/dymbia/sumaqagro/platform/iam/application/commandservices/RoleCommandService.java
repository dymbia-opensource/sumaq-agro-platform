package com.dymbia.sumaqagro.platform.iam.application.commandservices;

import com.dymbia.sumaqagro.platform.iam.domain.model.commands.SeedRolesCommand;

/**
 * Command service for the IAM roles.
 */
public interface RoleCommandService {
    void handle(SeedRolesCommand command);
}
