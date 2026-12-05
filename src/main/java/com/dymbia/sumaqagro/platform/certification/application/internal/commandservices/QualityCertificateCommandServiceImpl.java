package com.dymbia.sumaqagro.platform.certification.application.internal.commandservices;

import com.dymbia.sumaqagro.platform.certification.application.commandservices.QualityCertificateCommandService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalIamService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.acl.ExternalProfilesService;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.documents.CertificateDocumentRenderer;
import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.QualityCertificate;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.IssueQualityCertificateCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.RevokeQualityCertificateCommand;
import com.dymbia.sumaqagro.platform.certification.domain.repositories.HarvestBatchRepository;
import com.dymbia.sumaqagro.platform.certification.domain.repositories.QualityCertificateRepository;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.application.result.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Issues and revokes quality certificates.
 * Issuing seals the batch with the hash produced by the PDF and QR generator.
 * Only the director of the cooperative of the batch issues or revokes its certificate.
 *
 * @since 1.0
 */
@Service
public class QualityCertificateCommandServiceImpl implements QualityCertificateCommandService {

    private static final String DUPLICATE_CERTIFICATE = "A certificate with this number or batch already exists.";

    private final QualityCertificateRepository qualityCertificateRepository;
    private final HarvestBatchRepository harvestBatchRepository;
    private final CertificateDocumentRenderer documentRenderer;
    private final ExternalProfilesService externalProfilesService;
    private final ExternalIamService externalIamService;
    private final String publicBaseUrl;

    public QualityCertificateCommandServiceImpl(
            QualityCertificateRepository qualityCertificateRepository,
            HarvestBatchRepository harvestBatchRepository,
            CertificateDocumentRenderer documentRenderer,
            ExternalProfilesService externalProfilesService,
            ExternalIamService externalIamService,
            @Value("${sumaqagro.certification.public-base-url}") String publicBaseUrl) {
        this.qualityCertificateRepository = qualityCertificateRepository;
        this.harvestBatchRepository = harvestBatchRepository;
        this.documentRenderer = documentRenderer;
        this.externalProfilesService = externalProfilesService;
        this.externalIamService = externalIamService;
        this.publicBaseUrl = publicBaseUrl;
    }

    @Override
    @Transactional
    public Result<QualityCertificate, ApplicationError> handle(IssueQualityCertificateCommand command) {
        // The director issues the certificate in his own name and only for a batch of his cooperative
        var batch = harvestBatchRepository.findById(command.harvestBatchId())
                .filter(found -> directs(command.requesterUserId(), found.getCooperativeId()));
        if (!command.issuedByUserId().equals(command.requesterUserId()) || batch.isEmpty()) {
            return Result.failure(ApplicationError.accessDenied(
                    "QualityCertificate", "Only the director of the cooperative issues its certificates."));
        }
        if (!batch.get().isReadyForCertification() || batch.get().getQualityCategory() == null) {
            return Result.failure(ApplicationError.businessRuleViolation(
                    "batch-ready-for-certification", "The batch needs an assigned quality score before it can be certified."));
        }
        if (qualityCertificateRepository.existsByCertificateNumber(command.certificateNumber())
                || qualityCertificateRepository.existsByHarvestBatchId(command.harvestBatchId())) {
            return Result.failure(ApplicationError.conflict("QualityCertificate", DUPLICATE_CERTIFICATE));
        }
        try {
            var issuedAt = Instant.now();
            var document = documentRenderer.generate(
                    batch.get(),
                    command.certificateNumber(),
                    command.issuedByUserId(),
                    issuedAt,
                    publicBaseUrl);
            batch.get().markCertified();
            harvestBatchRepository.save(batch.get());
            QualityCertificate certificate = qualityCertificateRepository.save(new QualityCertificate(
                    command.certificateNumber(),
                    command.harvestBatchId(),
                    batch.get().getQualityCategory(),
                    document.sha256Hash(),
                    command.issuedByUserId(),
                    issuedAt));
            return Result.success(certificate);
        } catch (IllegalStateException | IllegalArgumentException exception) {
            return Result.failure(ApplicationError.businessRuleViolation("quality-certificate", exception.getMessage()));
        } catch (DataIntegrityViolationException exception) {
            return Result.failure(ApplicationError.conflict("QualityCertificate", DUPLICATE_CERTIFICATE));
        }
    }

    @Override
    @Transactional
    public Result<QualityCertificate, ApplicationError> handle(RevokeQualityCertificateCommand command) {
        // A certificate of another cooperative is answered as not found
        return qualityCertificateRepository.findById(command.qualityCertificateId())
                .filter(certificate -> harvestBatchRepository.findById(certificate.getHarvestBatchId())
                        .filter(batch -> directs(command.directorUserId(), batch.getCooperativeId()))
                        .isPresent())
                .map(this::revokeAndSave)
                .orElseGet(() -> Result.failure(ApplicationError.notFound(
                        "QualityCertificate", String.valueOf(command.qualityCertificateId()))));
    }

    /**
     * A director acts on the batches of the cooperative he manages.
     */
    private boolean directs(Long userId, Long cooperativeId) {
        return externalIamService.isCooperativeDirector(userId)
                && externalProfilesService.managesCooperative(userId, cooperativeId);
    }

    private Result<QualityCertificate, ApplicationError> revokeAndSave(QualityCertificate certificate) {
        try {
            certificate.revoke();
            return Result.success(qualityCertificateRepository.save(certificate));
        } catch (IllegalStateException exception) {
            return Result.failure(ApplicationError.businessRuleViolation("quality-certificate", exception.getMessage()));
        }
    }
}