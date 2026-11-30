package com.dymbia.sumaqagro.platform.certification.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.dymbia.sumaqagro.platform.certification.domain.model.aggregates.HarvestBatch;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.CertificateStatus;
import com.dymbia.sumaqagro.platform.certification.application.queryservices.HarvestCertificationQueryService;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetAllHarvestBatchesByCooperativeIdAndMemberIdsQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetAllHarvestBatchesByCooperativeIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetHarvestBatchByIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByHarvestBatchIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByIdQuery;
import com.dymbia.sumaqagro.platform.certification.application.internal.outboundservices.documents.CertificateDocumentRenderer;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.HarvestBatchResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.QualityCertificateResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.HarvestBatchResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.QualityCertificateResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.iam.infrastructure.authorization.sfs.model.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for the certification workspace of a cooperative.
 * <p>
 * It lists the harvest batches visible to the signed-in user, with their quality certificate, and
 * downloads the PDF document of an active quality certificate.
 * </p>
 */
@RestController
@RequestMapping("/api/v1")
public class CertificationWorkspaceController {
    private final HarvestCertificationQueryService queries;
    private final CertificationAccess access;
    private final CertificateDocumentRenderer documentRenderer;
    private final String publicBaseUrl;

    public CertificationWorkspaceController(
            HarvestCertificationQueryService queries,
            CertificationAccess access,
            CertificateDocumentRenderer documentRenderer,
            @Value("${sumaqagro.certification.public-base-url}") String publicBaseUrl) {
        this.queries = queries;
        this.access = access;
        this.documentRenderer = documentRenderer;
        this.publicBaseUrl = publicBaseUrl;
    }

    @Tag(name = "Harvest Batches")
    @Operation(summary = "Get the harvest batches of a cooperative",
            description = "Batches of the cooperative with their grading and certificate state, for the certification workspace.")
    @GetMapping(value = "/harvest-batches", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<BatchEntry>> list(@RequestParam Long cooperativeId,
                                                  @AuthenticationPrincipal UserDetailsImpl principal) {
        if (cooperativeId <= 0) return ResponseEntity.badRequest().build();
        if (principal == null) return ResponseEntity.status(401).build();
        List<HarvestBatch> visible;
        if (access.directs(principal, cooperativeId)) {
            visible = queries.handle(new GetAllHarvestBatchesByCooperativeIdQuery(cooperativeId));
        } else {
            var memberIds = access.memberIds(principal, cooperativeId);
            if (memberIds.isEmpty()) return ResponseEntity.status(403).build();
            visible = queries.handle(new GetAllHarvestBatchesByCooperativeIdAndMemberIdsQuery(cooperativeId, memberIds));
        }
        return ResponseEntity.ok(visible.stream().map(batch -> new BatchEntry(
                HarvestBatchResourceFromEntityAssembler.toResourceFromEntity(batch),
                queries.handle(new GetQualityCertificateByHarvestBatchIdQuery(batch.getId()))
                        .map(QualityCertificateResourceFromEntityAssembler::toResourceFromEntity)
                        .orElse(null))).toList());
    }

    // The PDF is a sub-resource of one certificate, so it hangs from the certificate id
    @Tag(name = "Quality Certificates")
    @Operation(summary = "Download a quality certificate",
            description = "Returns the PDF of the certificate with its verification QR code.")
    @GetMapping(value = "/quality-certificates/{qualityCertificateId}/document",
            produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> download(@PathVariable Long qualityCertificateId,
                                           @AuthenticationPrincipal UserDetailsImpl principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        if (qualityCertificateId == null || qualityCertificateId <= 0) return ResponseEntity.notFound().build();
        var certificate = queries.handle(new GetQualityCertificateByIdQuery(qualityCertificateId)).orElse(null);
        if (certificate == null) return ResponseEntity.notFound().build();
        var batch = queries.handle(new GetHarvestBatchByIdQuery(certificate.getHarvestBatchId())).orElse(null);
        if (batch == null || !access.canRead(principal, batch)) {
            return ResponseEntity.notFound().build();
        }
        if (certificate.getStatus() != CertificateStatus.ACTIVE) return ResponseEntity.status(409).build();

        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(
                documentRenderer.renderIssued(batch, certificate.getCertificateNumber(),
                        certificate.getIssuedByUserId(), certificate.getIssuedAt(),
                        certificate.getCertificateHash(), publicBaseUrl));
    }

    public record BatchEntry(HarvestBatchResource batch, QualityCertificateResource certificate) {}
}
