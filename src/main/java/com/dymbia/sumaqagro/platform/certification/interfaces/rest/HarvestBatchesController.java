package com.dymbia.sumaqagro.platform.certification.interfaces.rest;

import com.dymbia.sumaqagro.platform.certification.application.commandservices.HarvestBatchCommandService;
import com.dymbia.sumaqagro.platform.certification.application.queryservices.HarvestCertificationQueryService;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetAllHarvestBatchesByCooperativeIdAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetHarvestBatchByIdAndUserIdQuery;
import com.dymbia.sumaqagro.platform.certification.domain.model.queries.GetQualityCertificateByHarvestBatchIdQuery;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.CupCoffeeResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.ExtractRepresentativeSampleResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.GradePotatoCalibersResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.HarvestBatchEntryResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.HarvestBatchResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.RegisterHarvestBatchResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.resources.WeighHarvestBatchResource;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.CupCoffeeCommandFromResourceAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.ExtractRepresentativeSampleCommandFromResourceAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.GradePotatoCalibersCommandFromResourceAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.HarvestBatchEntryResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.HarvestBatchResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.RegisterHarvestBatchCommandFromResourceAssembler;
import com.dymbia.sumaqagro.platform.certification.interfaces.rest.transform.WeighHarvestBatchCommandFromResourceAssembler;
import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ProblemDetailFromApplicationErrorAssembler;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * REST controller that exposes harvest batch registration, weighing, sampling and grading.
 */
@RestController
@RequestMapping(value = "/api/v1/harvest-batches", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Harvest Batches", description = "Harvest batch registration, weighing, sampling and grading")
public class HarvestBatchesController {

    private final HarvestBatchCommandService harvestBatchCommandService;
    private final HarvestCertificationQueryService harvestCertificationQueryService;
    private final IamContextFacade iamContextFacade;

    public HarvestBatchesController(HarvestBatchCommandService harvestBatchCommandService,
                                    HarvestCertificationQueryService harvestCertificationQueryService,
                                    IamContextFacade iamContextFacade) {
        this.harvestBatchCommandService = harvestBatchCommandService;
        this.harvestCertificationQueryService = harvestCertificationQueryService;
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Registers a harvest batch.
     *
     * @param resource the batch data
     * @return the registered batch
     */
    @PostMapping
    @Operation(summary = "Register a harvest batch",
            description = "The director of the cooperative registers a batch delivered by one of its members.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Batch registered",
                    content = @Content(schema = @Schema(implementation = HarvestBatchResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input data"),
            @ApiResponse(responseCode = "403", description = "The user does not direct the cooperative"),
            @ApiResponse(responseCode = "409", description = "Batch code already registered"),
            @ApiResponse(responseCode = "422", description = "The plot or the member does not belong to the cooperative")
    })
    public ResponseEntity<?> registerHarvestBatch(@RequestBody RegisterHarvestBatchResource resource) {
        var command = RegisterHarvestBatchCommandFromResourceAssembler.toCommandFromResource(
                resource, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                harvestBatchCommandService.handle(command),
                HarvestBatchResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    /**
     * Lists the harvest batches of a cooperative with their certificate.
     *
     * @param cooperativeId the cooperative id
     * @return the batches the user may see
     */
    @GetMapping
    @Operation(summary = "Get the harvest batches of a cooperative",
            description = "Batches of the cooperative with their grading and certificate state. "
                    + "The director sees every batch; a producer only sees the batches of his members.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batches retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = HarvestBatchEntryResource.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid cooperative id")
    })
    public ResponseEntity<List<HarvestBatchEntryResource>> getHarvestBatchesByCooperativeId(
            @RequestParam
            @Parameter(description = "Cooperative unique identifier", example = "1", required = true)
            Long cooperativeId) {
        var query = new GetAllHarvestBatchesByCooperativeIdAndUserIdQuery(
                cooperativeId, iamContextFacade.fetchAuthenticatedUserId());
        var entries = harvestCertificationQueryService.handle(query).stream()
                .map(batch -> HarvestBatchEntryResourceFromEntityAssembler.toResourceFromEntity(batch,
                        harvestCertificationQueryService.handle(new GetQualityCertificateByHarvestBatchIdQuery(batch.getId()))))
                .toList();
        return ResponseEntity.ok(entries);
    }

    /**
     * Retrieves a harvest batch by id.
     *
     * @param harvestBatchId the batch id
     * @return the batch when the user may see it
     */
    @GetMapping("/{harvestBatchId}")
    @Operation(summary = "Get a harvest batch by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batch found",
                    content = @Content(schema = @Schema(implementation = HarvestBatchResource.class))),
            @ApiResponse(responseCode = "404", description = "Batch not found")
    })
    public ResponseEntity<?> getHarvestBatchById(@PathVariable Long harvestBatchId) {
        var query = new GetHarvestBatchByIdAndUserIdQuery(harvestBatchId, iamContextFacade.fetchAuthenticatedUserId());
        return harvestCertificationQueryService.handle(query)
                .<ResponseEntity<?>>map(batch -> ResponseEntity.ok(HarvestBatchResourceFromEntityAssembler.toResourceFromEntity(batch)))
                .orElseGet(() -> ProblemDetailFromApplicationErrorAssembler.toResponseFromApplicationError(
                        ApplicationError.notFound("HarvestBatch", harvestBatchId.toString())));
    }

    /**
     * Records the weight of a harvest batch.
     *
     * @param harvestBatchId the batch id
     * @param resource       the gross weight and tare
     * @return the weighed batch
     */
    @PostMapping("/{harvestBatchId}/weight")
    @Operation(summary = "Weigh a harvest batch")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batch weighed",
                    content = @Content(schema = @Schema(implementation = HarvestBatchResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid weights"),
            @ApiResponse(responseCode = "404", description = "Batch not found"),
            @ApiResponse(responseCode = "422", description = "The batch cannot be weighed in its current state")
    })
    public ResponseEntity<?> weighHarvestBatch(@PathVariable Long harvestBatchId,
                                               @RequestBody WeighHarvestBatchResource resource) {
        var command = WeighHarvestBatchCommandFromResourceAssembler.toCommandFromResource(
                harvestBatchId, resource, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                harvestBatchCommandService.handle(command),
                HarvestBatchResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    /**
     * Records the representative sample of a harvest batch.
     *
     * @param harvestBatchId the batch id
     * @param resource       the sample data
     * @return the sampled batch
     */
    @PostMapping("/{harvestBatchId}/sample")
    @Operation(summary = "Extract a representative sample")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sample recorded",
                    content = @Content(schema = @Schema(implementation = HarvestBatchResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid sample data"),
            @ApiResponse(responseCode = "404", description = "Batch not found"),
            @ApiResponse(responseCode = "422", description = "The batch cannot be sampled in its current state")
    })
    public ResponseEntity<?> extractRepresentativeSample(@PathVariable Long harvestBatchId,
                                                         @RequestBody ExtractRepresentativeSampleResource resource) {
        var command = ExtractRepresentativeSampleCommandFromResourceAssembler.toCommandFromResource(
                harvestBatchId, resource, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                harvestBatchCommandService.handle(command),
                HarvestBatchResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    /**
     * Grades the calibers of a potato batch.
     *
     * @param harvestBatchId the batch id
     * @param resource       the caliber distribution
     * @return the graded batch
     */
    @PostMapping("/{harvestBatchId}/potato-calibers")
    @Operation(summary = "Grade potato calibers")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batch graded",
                    content = @Content(schema = @Schema(implementation = HarvestBatchResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid caliber distribution"),
            @ApiResponse(responseCode = "404", description = "Batch not found"),
            @ApiResponse(responseCode = "422", description = "The batch cannot be graded in its current state")
    })
    public ResponseEntity<?> gradePotatoCalibers(@PathVariable Long harvestBatchId,
                                                 @RequestBody GradePotatoCalibersResource resource) {
        var command = GradePotatoCalibersCommandFromResourceAssembler.toCommandFromResource(
                harvestBatchId, resource, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                harvestBatchCommandService.handle(command),
                HarvestBatchResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    /**
     * Records the coffee cupping of a coffee batch.
     *
     * @param harvestBatchId the batch id
     * @param resource       the cupping scores
     * @return the graded batch
     */
    @PostMapping("/{harvestBatchId}/coffee-cupping")
    @Operation(summary = "Record a coffee cupping")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Batch graded",
                    content = @Content(schema = @Schema(implementation = HarvestBatchResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid cupping scores"),
            @ApiResponse(responseCode = "404", description = "Batch not found"),
            @ApiResponse(responseCode = "422", description = "The batch cannot be graded in its current state")
    })
    public ResponseEntity<?> cupCoffee(@PathVariable Long harvestBatchId, @RequestBody CupCoffeeResource resource) {
        var command = CupCoffeeCommandFromResourceAssembler.toCommandFromResource(
                harvestBatchId, resource, iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                harvestBatchCommandService.handle(command),
                HarvestBatchResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }
}