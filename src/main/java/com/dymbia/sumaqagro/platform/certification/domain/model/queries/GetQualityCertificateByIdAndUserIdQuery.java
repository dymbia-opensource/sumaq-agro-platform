package com.dymbia.sumaqagro.platform.certification.domain.model.queries;

/**
 * Query to retrieve a quality certificate by its id when the user may see its batch.
 *
 * @param qualityCertificateId quality certificate id
 * @param userId               IAM user id of the reader
 * @since 1.3
 */
public record GetQualityCertificateByIdAndUserIdQuery(Long qualityCertificateId, Long userId) {
}