package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest;

import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.dymbia.sumaqagro.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.dymbia.sumaqagro.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetPaymentsByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetSubscriptionByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.PaymentResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.SubscriptionResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.PaymentResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.SubscriptionResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * REST controller that exposes the subscription and the payments of the authenticated account.
 */
@RestController
@RequestMapping(value = "/api/v1/subscriptions", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Subscription and payments of the authenticated account")
public class SubscriptionsController {

    private final SubscriptionQueryService subscriptionQueryService;
    private final SubscriptionCommandService subscriptionCommandService;
    private final IamContextFacade iamContextFacade;

    public SubscriptionsController(SubscriptionQueryService subscriptionQueryService,
                                   SubscriptionCommandService subscriptionCommandService,
                                   IamContextFacade iamContextFacade) {
        this.subscriptionQueryService = subscriptionQueryService;
        this.subscriptionCommandService = subscriptionCommandService;
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Cancels the renewal of the subscription of the authenticated account.
     *
     * @return the cancelled subscription
     */
    @PostMapping("/me/cancellation")
    @Operation(summary = "Cancel the renewal of my subscription",
            description = "The access is kept until the end of the paid period.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Renewal cancelled",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "404", description = "The account has no subscription")
    })
    public ResponseEntity<?> cancelMySubscription() {
        var command = new CancelSubscriptionCommand(iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                subscriptionCommandService.handle(command),
                SubscriptionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    /**
     * Retrieves the subscription of the authenticated account.
     *
     * @return the subscription, or 204 when the account has none yet
     */
    @GetMapping("/me")
    @Operation(summary = "Get my subscription",
            description = "Returns the subscription of the authenticated account, or 204 when it has none yet.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Subscription found",
                    content = @Content(schema = @Schema(implementation = SubscriptionResource.class))),
            @ApiResponse(responseCode = "204", description = "The account has no subscription yet")
    })
    public ResponseEntity<SubscriptionResource> getMySubscription() {
        var query = new GetSubscriptionByUserIdQuery(iamContextFacade.fetchAuthenticatedUserId());
        return subscriptionQueryService.handle(query)
                .map(SubscriptionResourceFromEntityAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Retrieves the payment history of the authenticated account.
     *
     * @return the payments, newest first
     */
    @GetMapping("/me/payments")
    @Operation(summary = "Get my payments", description = "Payment history of the authenticated account, newest first.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payments retrieved",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = PaymentResource.class))))
    })
    public ResponseEntity<List<PaymentResource>> getMyPayments() {
        var query = new GetPaymentsByUserIdQuery(iamContextFacade.fetchAuthenticatedUserId());
        var payments = subscriptionQueryService.handle(query).stream()
                .map(PaymentResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(payments);
    }
}