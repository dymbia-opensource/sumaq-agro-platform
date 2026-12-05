package com.dymbia.sumaqagro.platform.certification.application.queryservices;

import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalFarmingService;
import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.HarvestBatch;
import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.QualityCertificate;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetAllHarvestBatchesByCooperativeIdAndMemberIdsQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetAllHarvestBatchesByCooperativeIdAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetAllHarvestBatchesByCooperativeIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetHarvestBatchByIdAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetHarvestBatchByIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByHarvestBatchIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByIdAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByNumberAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateDocumentQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByNumberQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByPublicHashQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.CertificateStatus;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.CropType;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.QualityCategory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Read use cases for harvest batches, quality certificates and public traceability.
 *
 * @since 1.0
 */
public interface HarvestCertificationQueryService {

    /**
     * Finds a harvest batch by its id.
     *
     * @param query batch id
     * @return the batch, or empty when it does not exist
     */
    Optional<HarvestBatch> handle(GetHarvestBatchByIdQuery query);

    /**
     * Finds a quality certificate by its public number.
     *
     * @param query certificate number
     * @return the certificate, or empty when it does not exist
     */
    Optional<QualityCertificate> handle(GetQualityCertificateByNumberQuery query);

    /**
     * Verifies a certificate with its public number and hash and loads the traceability view.
     *
     * @param query certificate number and presented hash
     * @return the public view, or empty when the certificate or its batch does not exist
     */
    Optional<PublicTraceability> handle(GetQualityCertificateByPublicHashQuery query);

    /**
     * Finds every harvest batch received by a cooperative.
     *
     * @param query cooperative id
     * @return the batches, or an empty list
     * @since 1.1
     */
    List<HarvestBatch> handle(GetAllHarvestBatchesByCooperativeIdQuery query);

    /**
     * Finds the harvest batches that some members delivered to a cooperative.
     *
     * @param query cooperative id and member ids
     * @return the batches, or an empty list
     * @since 1.1
     */
    List<HarvestBatch> handle(GetAllHarvestBatchesByCooperativeIdAndMemberIdsQuery query);

    /**
     * Finds a quality certificate by its id.
     *
     * @param query certificate id
     * @return the certificate, or empty when it does not exist
     * @since 1.1
     */
    Optional<QualityCertificate> handle(GetQualityCertificateByIdQuery query);

    /**
     * Finds the quality certificate of a harvest batch.
     *
     * @param query batch id
     * @return the certificate, or empty when the batch is not certified
     * @since 1.1
     */
    Optional<QualityCertificate> handle(GetQualityCertificateByHarvestBatchIdQuery query);

    /**
     * Finds a harvest batch that the user may see.
     *
     * @param query batch and reader
     * @return the batch, empty when it does not exist or the user may not see it
     */
    Optional<HarvestBatch> handle(GetHarvestBatchByIdAndUserIdQuery query);

    /**
     * Lists the harvest batches of a cooperative that the user may see.
     *
     * @param query cooperative and reader
     * @return every batch for the director, the batches of his members for a producer, otherwise none
     */
    List<HarvestBatch> handle(GetAllHarvestBatchesByCooperativeIdAndUserIdQuery query);

    /**
     * Finds a quality certificate by number when the user may see its batch.
     *
     * @param query certificate number and reader
     * @return the certificate, empty when it does not exist or the user may not see it
     */
    Optional<QualityCertificate> handle(GetQualityCertificateByNumberAndUserIdQuery query);

    /**
     * Finds a quality certificate by id when the user may see its batch.
     *
     * @param query certificate id and reader
     * @return the certificate, empty when it does not exist or the user may not see it
     */
    Optional<QualityCertificate> handle(GetQualityCertificateByIdAndUserIdQuery query);

    /**
     * Renders the PDF document of a quality certificate with its verification QR code.
     *
     * @param query certificate id
     * @return the PDF bytes, empty when the certificate or its batch does not exist
     */
    Optional<byte[]> handle(GetQualityCertificateDocumentQuery query);

    /**
     * Public traceability of one certificate. {@code authentic} is false when the hash does not match or the certificate was revoked.
     *
     * @param certificateNumber public certificate number
     * @param status            certificate lifecycle state
     * @param authentic         whether the presented hash matches an active certificate
     * @param batchCode         source batch code
     * @param cropType          evaluated crop
     * @param qualityCategory   sealed quality category
     * @param qualityScore      assigned quality score
     * @param origin            plot origin, null when field management has no plot
     */
    record PublicTraceability(
            String certificateNumber,
            CertificateStatus status,
            boolean authentic,
            String batchCode,
            CropType cropType,
            QualityCategory qualityCategory,
            BigDecimal qualityScore,
            ExternalFarmingService.FieldOrigin origin
    ) {
    }
}