package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.dymbia.sumaqagro.platform.subscriptions.application.queryservices.PlanQueryService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetAllPlansQuery;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.PlanResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.PlanResourceFromEntityAssembler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/** Exposes the subscription plan catalog. */
@RestController
@Tag(name = "Plans", description = "Subscription plans catalog")
@RequestMapping(value = "/api/v1/plans", produces = APPLICATION_JSON_VALUE)
public class PlansController {

    private final PlanQueryService planQueryService;

    public PlansController(PlanQueryService planQueryService) {
        this.planQueryService = planQueryService;
    }

    /**
     * Returns the persisted catalog for the authenticated checkout flow.
     *
     * @return the list of {@link PlanResource} resources of every plan
     */
    @Operation(summary = "Get the subscription plans",
            description = "Returns the catalog: Semilla for independent farmers, Cooperativa Pro for cooperatives and Asesor Tecnico for agronomists, with their monthly and annual prices and quotas.")
    @GetMapping
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plans retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PlanResource.class))))
    })
    public ResponseEntity<List<PlanResource>> getAllPlans() {
        var plans = planQueryService.handle(new GetAllPlansQuery());
        var planResources = plans.stream()
                .map(PlanResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(planResources);
    }
}