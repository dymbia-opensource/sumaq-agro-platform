package com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.certification.domain.model.commands.IssueQualityCertificateCommand;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.IssueQualityCertificateResource;

import java.util.Objects;

/**
 * Assembler that converts an issue certificate resource into an {@code IssueQualityCertificateCommand}.
 */
public final class IssueQualityCertificateCommandFromResourceAssembler {

    private IssueQualityCertificateCommandFromResourceAssembler() {
    }

    /**
     * Converts the request body into the command.
     *
     * @param resource        the request body
     * @param requesterUserId user id of the authenticated user who sends the request
     * @return the issue command
     */
    public static IssueQualityCertificateCommand toCommandFromResource(
            IssueQualityCertificateResource resource,
            Long requesterUserId) {
        Objects.requireNonNull(resource, "Issue quality certificate request body is required.");
        return new IssueQualityCertificateCommand(
                resource.certificateNumber(),
                resource.harvestBatchId(),
                resource.issuedByUserId(),
                requesterUserId);
    }
}