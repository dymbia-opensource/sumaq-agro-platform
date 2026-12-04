package com.dymbia.sumaqagro.platform.certification.domain.model.commands;

/**
 * Command to revoke an active quality certificate.
 *
 * @param qualityCertificateId identity of the certificate
 * @param directorUserId user id of the authenticated director who sends the request
 * @since 1.0
 */
public record RevokeQualityCertificateCommand(Long qualityCertificateId, Long directorUserId) {

    public RevokeQualityCertificateCommand {
        if (qualityCertificateId == null || qualityCertificateId <= 0) {
            throw new IllegalArgumentException("Quality certificate id must be greater than zero");
        }
        if (directorUserId == null || directorUserId <= 0) {
            throw new IllegalArgumentException("Director user id must be greater than zero");
        }
    }
}