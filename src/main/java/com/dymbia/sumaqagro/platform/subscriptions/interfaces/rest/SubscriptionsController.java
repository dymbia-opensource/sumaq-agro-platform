package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.dymbia.sumaqagro.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.dymbia.sumaqagro.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands.CancelSubscriptionCommand;
import com.dymbia.sumaqagro.platform.shared.interfaces.rest.transform.ResponseEntityAssembler;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetPaymentsByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetSubscriptionByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.PaymentResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.SubscriptionResource;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.PaymentResourceFromEntityAssembler;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform.SubscriptionResourceFromEntityAssembler;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes subscription operations for the authenticated account.
 */
@RestController
@Tag(name = "Subscriptions", description = "Subscription and payments of the authenticated account")
@RequestMapping("/api/v1/subscriptions")
public class SubscriptionsController {

    private final SubscriptionQueryService subscriptionQueryService;

    private final SubscriptionCommandService subscriptionCommandService;

    public SubscriptionsController(
            SubscriptionQueryService subscriptionQueryService,
            SubscriptionCommandService subscriptionCommandService
    ) {
        this.subscriptionQueryService = subscriptionQueryService;
        this.subscriptionCommandService = subscriptionCommandService;
    }

    /** Cancels renewal for the authenticated account. */
    @Operation(summary = "Cancel the renewal of my subscription",
            description = "The access is kept until the end of the paid period.")
    @PostMapping("/me/cancellation")
    public ResponseEntity<?> cancelMySubscription(@AuthenticationPrincipal(expression = "#this instanceof T(org.springframework.security.core.userdetails.UserDetails) ? id : null") Long userId) {
        var result = subscriptionCommandService.handle(new CancelSubscriptionCommand(userId));
        return ResponseEntityAssembler.toResponseEntityFromResult(
                result,
                SubscriptionResourceFromEntityAssembler::toResourceFromEntity,
                HttpStatus.OK
        );
    }

    /**
     * Returns the caller's subscription, or 204 if no subscription exists.
     */
    @Operation(summary = "Get my subscription",
            description = "Returns the subscription of the authenticated account, or 204 when it has none yet.")
    @GetMapping("/me")
    public ResponseEntity<SubscriptionResource> getMySubscription(
            @AuthenticationPrincipal(expression = "#this instanceof T(org.springframework.security.core.userdetails.UserDetails) ? id : null") Long userId
    ) {
        return subscriptionQueryService.handle(new GetSubscriptionByUserIdQuery(userId))
                .map(SubscriptionResourceFromEntityAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** Returns the authenticated account's checkout history, newest first. */
    @Operation(summary = "Get my payments",
            description = "Payment history of the authenticated account, newest first.")
    @GetMapping("/me/payments")
    public List<PaymentResource> getMyPayments(@AuthenticationPrincipal(expression = "#this instanceof T(org.springframework.security.core.userdetails.UserDetails) ? id : null") Long userId) {
        return subscriptionQueryService.handle(new GetPaymentsByUserIdQuery(userId))
                .stream()
                .map(PaymentResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
    }
}
