package com.dymbia.sumaqagro.platform.certification.domain.model.queries;

/**
 * Query to retrieve a quality certificate by its number when the user may see its batch.
 *
 * @param certificateNumber public certificate number
 * @param userId            IAM user id of the reader
 * @since 1.3
 */
public record GetQualityCertificateByNumberAndUserIdQuery(String certificateNumber, Long userId) {
}