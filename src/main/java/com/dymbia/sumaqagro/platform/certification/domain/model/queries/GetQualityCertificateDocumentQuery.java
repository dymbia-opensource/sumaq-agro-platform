package com.dymbia.sumaqagro.platform.certification.domain.model.queries;

/**
 * Query to render the PDF document of an issued quality certificate.
 *
 * @param qualityCertificateId quality certificate id
 * @since 1.3
 */
public record GetQualityCertificateDocumentQuery(Long qualityCertificateId) {
}