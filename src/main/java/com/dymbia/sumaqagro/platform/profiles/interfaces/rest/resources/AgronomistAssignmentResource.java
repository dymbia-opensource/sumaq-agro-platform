package com.dymbia.sumaqagro.platform.profiles.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * Agronomist assignment of a plot, with its history.
 *
 * @param id               the identifier
 * @param cooperativeId    the cooperative identifier
 * @param agronomistUserId the user identifier of the agronomist
 * @param plotId           the field plot identifier
 * @param producerUserId   the user identifier of the producer
 * @param assignedAt       when the agronomist was assigned
 * @param active           whether it is active
 * @param status           the current status
 * @param history          the previous agronomists of the plot
 */
@Schema(name = "AgronomistAssignmentResponse", description = "Agronomist assigned to a plot")
public record AgronomistAssignmentResource(
        @Schema(description = "Assignment unique identifier", example = "1")
        Long id,
        @Schema(description = "Cooperative that made the assignment", example = "1")
        Long cooperativeId,
        @Schema(description = "Agronomist user id (frontend: advisorUserId)", example = "4")
        Long agronomistUserId,
        @Schema(description = "Plot id (Field Management)", example = "1")
        Long plotId,
        @Schema(description = "Owner of the plot", example = "1")
        Long producerUserId,
        @Schema(description = "When the current agronomist was assigned", example = "2026-10-15T14:00:00Z")
        Instant assignedAt,
        @Schema(description = "Whether the assignment is active", example = "true")
        boolean active,
        @Schema(description = "Same as 'active', in the format the frontend uses", example = "ACTIVE", allowableValues = {"ACTIVE", "INACTIVE"})
        String status,
        @Schema(description = "Previous agronomists of the plot")
        List<AssignmentHistoryEntryResource> history
) {
}
