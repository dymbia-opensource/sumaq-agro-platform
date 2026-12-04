package com.dymbia.sumaqagro.platform.certification.application.internal.queryservices;

import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalFarmingService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalIamService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalProfilesService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.documents.CertificateDocumentRenderer;
import com.dymbia.sumaqagro.platform.certification.application.queryservices.HarvestCertificationQueryService;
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
import com.dymbia.sumaqagro.platform.certification.domain.repositories.HarvestBatchRepository;
import com.dymbia.sumaqagro.platform.certification.domain.repositories.QualityCertificateRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Reads harvest batches and quality certificates.
 * Public verification also asks field management for the plot origin.
 *
 * @since 1.0
 */
@Service
@Transactional(readOnly = true)
public class HarvestCertificationQueryServiceImpl implements HarvestCertificationQueryService {

    private final HarvestBatchRepository harvestBatchRepository;
    private final QualityCertificateRepository qualityCertificateRepository;
    private final ExternalFarmingService externalFarmingService;
    private final ExternalProfilesService externalProfilesService;
    private final ExternalIamService externalIamService;
    private final CertificateDocumentRenderer documentRenderer;
    private final String publicBaseUrl;

    public HarvestCertificationQueryServiceImpl(HarvestBatchRepository harvestBatchRepository,
                                                QualityCertificateRepository qualityCertificateRepository,
                                                ExternalFarmingService externalFarmingService,
                                                ExternalProfilesService externalProfilesService,
                                                ExternalIamService externalIamService,
                                                CertificateDocumentRenderer documentRenderer,
                                                @Value("${sumaqagro.certification.public-base-url}") String publicBaseUrl) {
        this.harvestBatchRepository = harvestBatchRepository;
        this.qualityCertificateRepository = qualityCertificateRepository;
        this.externalFarmingService = externalFarmingService;
        this.externalProfilesService = externalProfilesService;
        this.externalIamService = externalIamService;
        this.documentRenderer = documentRenderer;
        this.publicBaseUrl = publicBaseUrl;
    }

    @Override
    public Optional<HarvestBatch> handle(GetHarvestBatchByIdQuery query) {
        return harvestBatchRepository.findById(query.harvestBatchId());
    }

    @Override
    public Optional<QualityCertificate> handle(GetQualityCertificateByNumberQuery query) {
        return qualityCertificateRepository.findByCertificateNumber(query.certificateNumber());
    }

    @Override
    public Optional<PublicTraceability> handle(GetQualityCertificateByPublicHashQuery query) {
        return qualityCertificateRepository.findByCertificateNumber(query.certificateNumber())
                .flatMap(certificate -> harvestBatchRepository.findById(certificate.getHarvestBatchId())
                        .map(batch -> toPublicTraceability(certificate, batch, query.certificateHash())));
    }

    @Override
    public List<HarvestBatch> handle(GetAllHarvestBatchesByCooperativeIdQuery query) {
        return harvestBatchRepository.findByCooperativeId(query.cooperativeId());
    }

    @Override
    public List<HarvestBatch> handle(GetAllHarvestBatchesByCooperativeIdAndMemberIdsQuery query) {
        if (query.memberIds().isEmpty()) return List.of();
        return harvestBatchRepository.findByCooperativeIdAndMemberIdIn(query.cooperativeId(), query.memberIds());
    }

    @Override
    public Optional<QualityCertificate> handle(GetQualityCertificateByIdQuery query) {
        return qualityCertificateRepository.findById(query.qualityCertificateId());
    }

    @Override
    public Optional<QualityCertificate> handle(GetQualityCertificateByHarvestBatchIdQuery query) {
        return qualityCertificateRepository.findByHarvestBatchId(query.harvestBatchId());
    }

    @Override
    public Optional<HarvestBatch> handle(GetHarvestBatchByIdAndUserIdQuery query) {
        if (query.harvestBatchId() == null || query.harvestBatchId() <= 0) return Optional.empty();
        return harvestBatchRepository.findById(query.harvestBatchId())
                .filter(batch -> canRead(query.userId(), batch));
    }

    @Override
    public List<HarvestBatch> handle(GetAllHarvestBatchesByCooperativeIdAndUserIdQuery query) {
        if (directs(query.userId(), query.cooperativeId())) {
            return harvestBatchRepository.findByCooperativeId(query.cooperativeId());
        }
        var memberIds = memberIds(query.userId(), query.cooperativeId());
        if (memberIds.isEmpty()) return List.of();
        return harvestBatchRepository.findByCooperativeIdAndMemberIdIn(query.cooperativeId(), memberIds);
    }

    @Override
    public Optional<QualityCertificate> handle(GetQualityCertificateByNumberAndUserIdQuery query) {
        return qualityCertificateRepository.findByCertificateNumber(query.certificateNumber())
                .filter(certificate -> canReadBatch(query.userId(), certificate.getHarvestBatchId()));
    }

    @Override
    public Optional<QualityCertificate> handle(GetQualityCertificateByIdAndUserIdQuery query) {
        if (query.qualityCertificateId() == null || query.qualityCertificateId() <= 0) return Optional.empty();
        return qualityCertificateRepository.findById(query.qualityCertificateId())
                .filter(certificate -> canReadBatch(query.userId(), certificate.getHarvestBatchId()));
    }

    @Override
    public Optional<byte[]> handle(GetQualityCertificateDocumentQuery query) {
        return qualityCertificateRepository.findById(query.qualityCertificateId())
                .flatMap(certificate -> harvestBatchRepository.findById(certificate.getHarvestBatchId())
                        .map(batch -> documentRenderer.renderIssued(batch, certificate.getCertificateNumber(),
                                certificate.getIssuedByUserId(), certificate.getIssuedAt(),
                                certificate.getCertificateHash(), publicBaseUrl)));
    }

    /**
     * A director sees the batches of the cooperative he manages.
     */
    private boolean directs(Long userId, Long cooperativeId) {
        return cooperativeId != null && externalIamService.isCooperativeDirector(userId)
                && externalProfilesService.managesCooperative(userId, cooperativeId);
    }

    /**
     * A producer sees the batches of the members linked to his account.
     */
    private List<Long> memberIds(Long userId, Long cooperativeId) {
        if (!externalIamService.isFarmer(userId)) return List.of();
        return externalProfilesService.fetchActiveMemberIds(userId, cooperativeId);
    }

    private boolean canRead(Long userId, HarvestBatch batch) {
        return directs(userId, batch.getCooperativeId())
                || memberIds(userId, batch.getCooperativeId()).contains(batch.getMemberId());
    }

    private boolean canReadBatch(Long userId, Long harvestBatchId) {
        return harvestBatchRepository.findById(harvestBatchId).filter(batch -> canRead(userId, batch)).isPresent();
    }

    private PublicTraceability toPublicTraceability(QualityCertificate certificate, HarvestBatch batch, String presentedHash) {
        if (!certificate.verify(presentedHash)) {
            return new PublicTraceability(certificate.getCertificateNumber(), certificate.getStatus(),
                    false, null, null, null, null, null);
        }
        ExternalFarmingService.FieldOrigin origin = externalFarmingService
                .findOriginByPlotId(batch.getPlotId())
                .orElse(null);
        return new PublicTraceability(
                certificate.getCertificateNumber(),
                certificate.getStatus(),
                true,
                batch.getBatchCode(),
                batch.getCropType(),
                certificate.getQualityCategory(),
                batch.getQualityScore(),
                origin);
    }
}