package com.dymbia.sumaqagro.platform.certification.domain.model.commands;

/**
 * Command to issue a quality certificate for one harvest batch.
 * <p>
 * The quality category, the issuance time and the SHA-256 hash are set by the application service
 * from the graded batch and the generated document.
 * </p>
 *
 * @param certificateNumber public certificate number
 * @param harvestBatchId    certified batch
 * @param issuedByUserId    user who issues the certificate
 * @param requesterUserId   user id of the authenticated user who sends the request
 * @since 1.0
 */
public record IssueQualityCertificateCommand(
        String certificateNumber,
        Long harvestBatchId,
        Long issuedByUserId,
        Long requesterUserId
) {
    public IssueQualityCertificateCommand {
        if (certificateNumber == null || certificateNumber.isBlank()) {
            throw new IllegalArgumentException("Certificate number is required");
        }
        if (harvestBatchId == null || harvestBatchId <= 0) {
            throw new IllegalArgumentException("Harvest batch id must be greater than zero");
        }
        if (issuedByUserId == null || issuedByUserId <= 0) {
            throw new IllegalArgumentException("Issuer id must be greater than zero");
        }
        if (requesterUserId == null || requesterUserId <= 0) {
            throw new IllegalArgumentException("Requester user id must be greater than zero");
        }
    }
}