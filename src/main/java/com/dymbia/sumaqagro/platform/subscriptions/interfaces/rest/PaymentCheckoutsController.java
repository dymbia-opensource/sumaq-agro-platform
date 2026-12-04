package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest;

import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import com.dymbia.sumaqagro.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands.ConfirmPaymentCommand;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands.ReconcileCheckoutCommand;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands.StartPaymentCheckoutCommand;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.ConfirmPaymentResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.PaymentCheckoutResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.PaymentResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.ReconcileCheckoutResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.StartPaymentCheckoutResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.PaymentCheckoutResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.PaymentResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * REST controller that pays the plan of the authenticated account with Mercado Pago Checkout Pro.
 */
@RestController
@RequestMapping(value = "/api/v1/subscriptions/me", produces = APPLICATION_JSON_VALUE)
@Tag(name = "Subscriptions", description = "Subscription and payment endpoints")
public class PaymentCheckoutsController {

    private final SubscriptionCommandService subscriptionCommandService;
    private final IamContextFacade iamContextFacade;

    public PaymentCheckoutsController(SubscriptionCommandService subscriptionCommandService,
                                      IamContextFacade iamContextFacade) {
        this.subscriptionCommandService = subscriptionCommandService;
        this.iamContextFacade = iamContextFacade;
    }

    /**
     * Starts paying a plan with Mercado Pago.
     *
     * @param resource the plan and billing cycle
     * @return the Mercado Pago checkout
     */
    @PostMapping(value = "/checkout-sessions", consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Start paying a plan with Mercado Pago",
            description = "Records a pending payment and creates a Mercado Pago Checkout Pro preference. "
                    + "Redirect the producer to checkoutUrl; with test credentials pay with the test buyer account.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Checkout created",
                    content = @Content(schema = @Schema(implementation = PaymentCheckoutResource.class))),
            @ApiResponse(responseCode = "403", description = "The plan does not match the role of the producer"),
            @ApiResponse(responseCode = "409", description = "The plan does not match the existing subscription"),
            @ApiResponse(responseCode = "500", description = "Mercado Pago is not configured or not available")
    })
    public ResponseEntity<?> startPaymentCheckout(@Valid @RequestBody StartPaymentCheckoutResource resource) {
        var command = new StartPaymentCheckoutCommand(
                iamContextFacade.fetchAuthenticatedUserId(), resource.planCode(), resource.billingCycle());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                subscriptionCommandService.handle(command),
                PaymentCheckoutResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.CREATED);
    }

    /**
     * Reconciles a checkout against Mercado Pago.
     *
     * @param resource the external reference of the checkout
     * @return the payment with its outcome
     */
    @PostMapping(value = "/payment-reconciliations", consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Reconcile a checkout against Mercado Pago",
            description = "Reads the payment of the checkout reference from Mercado Pago and activates the "
                    + "subscription after verifying ownership, amount and currency.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment with its outcome",
                    content = @Content(schema = @Schema(implementation = PaymentResource.class))),
            @ApiResponse(responseCode = "404", description = "Checkout not found or not yours"),
            @ApiResponse(responseCode = "409", description = "The charged amount does not match the plan")
    })
    public ResponseEntity<?> reconcilePayment(@Valid @RequestBody ReconcileCheckoutResource resource) {
        var command = new ReconcileCheckoutCommand(resource.reference(), iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                subscriptionCommandService.handle(command),
                PaymentResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }

    /**
     * Confirms a Mercado Pago payment.
     *
     * @param resource the payment id that Mercado Pago adds to the return URL
     * @return the payment with its outcome
     */
    @PostMapping(value = "/payment-confirmations", consumes = APPLICATION_JSON_VALUE)
    @Operation(summary = "Confirm a Mercado Pago payment",
            description = "Send the payment_id that Mercado Pago adds to the return URL. The back reads the payment "
                    + "from Mercado Pago, checks that it is yours and that the amount matches, and activates or "
                    + "renews the subscription when it is approved. Confirming twice changes nothing.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment with its outcome (COMPLETED, REJECTED or PENDING)",
                    content = @Content(schema = @Schema(implementation = PaymentResource.class))),
            @ApiResponse(responseCode = "404", description = "Payment not found or not yours"),
            @ApiResponse(responseCode = "409", description = "The charged amount does not match the plan")
    })
    public ResponseEntity<?> confirmPayment(@Valid @RequestBody ConfirmPaymentResource resource) {
        var command = new ConfirmPaymentCommand(resource.paymentId(), iamContextFacade.fetchAuthenticatedUserId());
        return ResponseEntityAssembler.toResponseEntityFromResult(
                subscriptionCommandService.handle(command),
                PaymentResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK);
    }
}