package com.dymbia.sumaqagro.platform.certification.interfaces.rest;

import com.dymbia.sumaqagro.platform.certification.application.commandservices.QualityCertificateCommandService;
import com.dymbia.sumaqagro.platform.certification.application.queryservices.HarvestCertificationQueryService;
import com.dymbia.sumaqagro.platform.certification.domain.model.commands.RevokeQualityCertificateCommand;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByIdAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByNumberAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateDocumentQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.valueobjects.CertificateStatus;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.IssueQualityCertificateResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.QualityCertificateResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.IssueQualityCertificateCommandFromResourceAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.QualityCertificateResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * REST controller that exposes quality certificate issuance, lookup, download and revocation.
 */
@RestController
@RequestMapping(value = "/api/v1/quality-certificates", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Quality Certificates", description = "Quality certificate issuance, lookup and revocation")
public class QualityCertificatesController {

    private final QualityCertificateCommandService qualityCertificateCommandService;
    private final HarvestCertificationQueryService harvestCertificationQueryService;
    private final IamContextFacade iamContextFacade;

    public QualityCertificatesController(QualityCertificateCommandService qualityCertificateCommandService,
                                         HarvestCertificationQueryService harvestCertificationQueryService,
                                         IamContextFacade iamContextFacade) {
        this.qualityCertificateCommandService = qualityCertificateCommandService;
        this.harvestCertificationQueryService = harvestCertificationQueryService;
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Issues the quality certificate of a graded batch.
     *
     * @param resource the certificate number, batch and issuer
     * @return the issued certificate
     */
    @PostMapping
    @Operation(summary = "Issue a quality certificate",
            description = "The director of the cooperative seals a graded batch with a certificate and its QR code.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Certificate issued",
                    content = @Content(schema = @Schema(implementation = QualityCertificateResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "The user does not direct the cooperative of the batch"),
            @ApiResponse(responseCode = "409", description = "Certificate number or batch already certified"),
            @ApiResponse(responseCode = "422", description = "The batch has no quality score yet")
    })
    public ResponseEntity<?> issueQualityCertificate(@RequestBody IssueQualityCertificateResource resource) {
        var command = IssueQualityCertificateCommandFromResourceAssembler.toCommandFromResource(
                resource, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                qualityCertificateCommandService.handle(command),
                QualityCertificateResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    /**
     * Retrieves a quality certificate by its number.
     *
     * @param certificateNumber the public certificate number
     * @return the certificate when the user may see its batch
     */
    @GetMapping
    @Operation(summary = "Get a quality certificate by number")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Certificate found",
                    content = @Content(schema = @Schema(implementation = QualityCertificateResource.class))),
            @ApiResponse(responseCode = "404", description = "Certificate not found")
    })
    public ResponseEntity<?> getQualityCertificateByNumber(
            @RequestParam
            @Parameter(description = "Public certificate number", example = "SQA-2026-0001", required = true)
            String certificateNumber) {
        var query = new GetQualityCertificateByNumberAndUserIdQuery(
                certificateNumber, iamContextFacade.fetchAuthenticatedUserId());
        return harvestCertificationQueryService.handle(query)
                .<ResponseEntity<?>>map(certificate -> ResponseEntity.ok(
                        QualityCertificateResourceFromEntityAssembler.toResourceFromEntity(certificate)))
                .orElseGet(() -> ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                        ApplicationError.notFound("QualityCertificate", certificateNumber)));
    }

    /**
     * Downloads the PDF document of a quality certificate.
     *
     * @param qualityCertificateId the certificate id
     * @return the PDF with the verification QR code
     */
    @GetMapping(value = "/{qualityCertificateId}/document", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Download a quality certificate",
            description = "Returns the PDF of the certificate with its verification QR code.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF document",
                    content = @Content(mediaType = MediaType.APPLICATION_PDF_VALUE)),
            @ApiResponse(responseCode = "404", description = "Certificate not found"),
            @ApiResponse(responseCode = "409", description = "The certificate is not active")
    })
    public ResponseEntity<?> getQualityCertificateDocument(@PathVariable Long qualityCertificateId) {
        var certificate = harvestCertificationQueryService.handle(new GetQualityCertificateByIdAndUserIdQuery(
                qualityCertificateId, iamContextFacade.fetchAuthenticatedUserId()));
        if (certificate.isEmpty()) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                    ApplicationError.notFound("QualityCertificate", String.valueOf(qualityCertificateId)));
        }
        if (certificate.get().getStatus() != CertificateStatus.ACTIVE) {
            return ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                    ApplicationError.conflict("QualityCertificate", "Only an active certificate can be downloaded."));
        }
        return harvestCertificationQueryService.handle(new GetQualityCertificateDocumentQuery(qualityCertificateId))
                .<ResponseEntity<?>>map(pdf -> ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).body(pdf))
                .orElseGet(() -> ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                        ApplicationError.notFound("QualityCertificate", String.valueOf(qualityCertificateId))));
    }

    /**
     * Revokes a quality certificate.
     *
     * @param qualityCertificateId the certificate id
     * @return the revoked certificate
     */
    @PostMapping("/{qualityCertificateId}/revocation")
    @Operation(summary = "Revoke a quality certificate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Certificate revoked",
                    content = @Content(schema = @Schema(implementation = QualityCertificateResource.class))),
            @ApiResponse(responseCode = "404", description = "Certificate not found"),
            @ApiResponse(responseCode = "422", description = "The certificate is already revoked")
    })
    public ResponseEntity<?> revokeQualityCertificate(@PathVariable Long qualityCertificateId) {
        var command = new RevokeQualityCertificateCommand(
                qualityCertificateId, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                qualityCertificateCommandService.handle(command),
                QualityCertificateResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }
}