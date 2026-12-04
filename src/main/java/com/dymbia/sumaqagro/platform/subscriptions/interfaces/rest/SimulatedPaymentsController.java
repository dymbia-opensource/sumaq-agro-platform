package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest;

import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.dymbia.sumaqagro.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands.PaymentCommand;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.valueobjects.PaymentStatus;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.CheckoutResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.PaymentResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.PaymentResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * REST controller of the demo payments of the authenticated account.
 * <p>
 * It only exists when {@code subscriptions.demo-payments.enabled} is {@code true} (dev profile).
 * </p>
 */
@RestController
@RequestMapping(value = "/api/v1/subscriptions/me/simulated-payments", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Subscription and payments of the authenticated account")
@ConditionalOnProperty(name = "subscriptions.demo-payments.enabled", havingValue = "true")
public class SimulatedPaymentsController {

    private final SubscriptionCommandService subscriptionCommandService;
    private final IamContextFacade iamContextFacade;

    public SimulatedPaymentsController(SubscriptionCommandService subscriptionCommandService,
                                       IamContextFacade iamContextFacade) {
        this.subscriptionCommandService = subscriptionCommandService;
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Pays a plan with the demo checkout.
     *
     * @param resource the plan, billing cycle and simulated outcome
     * @return the recorded payment
     */
    @PostMapping
    @Operation(summary = "Pay a plan with the demo checkout",
            description = "simulatedOutcome chooses a completed or rejected payment.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Payment recorded",
                    content = @Content(schema = @Schema(implementation = PaymentResource.class))),
            @ApiResponse(responseCode = "400", description = "Invalid simulated outcome"),
            @ApiResponse(responseCode = "403", description = "The plan does not match the role of the account")
    })
    public ResponseEntity<?> createSimulatedPayment(@Valid @RequestBody CheckoutResource resource) {
        var outcome = resource.simulatedOutcome() == null ? PaymentStatus.COMPLETED : resource.simulatedOutcome();
        var command = new PaymentCommand(
                iamContextFacade.fetchAuthenticatedUserId(), resource.planCode(), resource.billingCycle(), outcome);
        return ResponseEntityAssembler.toResponseEntityFromResult(
                subscriptionCommandService.handle(command),
                PaymentResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }
}