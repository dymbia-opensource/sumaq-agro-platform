package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest;

import com.dymbia.sumaqagro.platform.iam.interfaces.acl.IamContextFacade;
import com.dymbia.sumaqagro.platform.shared.application.result.ApplicationError;
import com.dymbia.sumaqagro.platform.shared.application.result.Result;
import com.dymbia.sumaqagro.platform.subscriptions.application.commandservices.SubscriptionCommandService;
import com.dymbia.sumaqagro.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands.*;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.entities.Payment;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetPaymentsByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetSubscriptionByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.valueobjects.BillingCycle;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.valueobjects.PaymentStatus;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.valueobjects.PlanCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Checks that the subscription controllers always act for the authenticated user given by the IAM facade,
 * whatever user id the request sends, and that they translate the results of the services.
 */
class SubscriptionsPrincipalTests {
    private static final long USER_ID = 42L;
    private final SubscriptionCommandService commands = mock(SubscriptionCommandService.class);
    private final SubscriptionQueryService queries = mock(SubscriptionQueryService.class);
    private final IamContextFacade iamContextFacade = mock(IamContextFacade.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        when(iamContextFacade.fetchAuthenticatedUserId()).thenReturn(USER_ID);
        mvc = MockMvcBuilders.standaloneSetup(
                        new SimulatedPaymentsController(commands, iamContextFacade),
                        new PaymentCheckoutsController(commands, iamContextFacade),
                        new SubscriptionsController(queries, commands, iamContextFacade))
                .build();
    }

    @Test
    void checkoutUsesSessionId() throws Exception {
        var checkout = new SubscriptionCommandService.PaymentCheckout(
                "mp-12345678-1234-1234-1234-123456789abc", new BigDecimal("49.00"), "PEN",
                URI.create("https://example.test/checkout"), null);
        when(commands.handle(any(StartPaymentCheckoutCommand.class))).thenReturn(Result.success(checkout));

        mvc.perform(post("/api/v1/subscriptions/me/checkout-sessions")
                        .contentType("application/json").content(selection(PlanCode.SEED)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference").value("mp-12345678-1234-1234-1234-123456789abc"));

        verify(commands).handle(new StartPaymentCheckoutCommand(USER_ID, PlanCode.SEED, BillingCycle.MONTHLY));
    }

    @Test
    void checkoutAnswersForbiddenWhenTheServiceDeniesThePlan() throws Exception {
        var denied = ApplicationError.accessDenied("Plan", "The plan does not match the role of the account");
        when(commands.handle(any(StartPaymentCheckoutCommand.class))).thenReturn(Result.failure(denied));
        when(commands.handle(any(PaymentCommand.class))).thenReturn(Result.failure(denied));

        for (String route : List.of("checkout-sessions", "simulated-payments")) {
            mvc.perform(post("/api/v1/subscriptions/me/" + route)
                            .contentType("application/json").content(selection(PlanCode.COOPERATIVE_PRO)))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void demoPaymentPreservesDefaultOutcome() throws Exception {
        when(commands.handle(any(PaymentCommand.class))).thenReturn(Result.success(payment()));

        mvc.perform(post("/api/v1/subscriptions/me/simulated-payments")
                        .contentType("application/json").content(selection(PlanCode.SEED)))
                .andExpect(status().isCreated());

        verify(commands).handle(new PaymentCommand(
                USER_ID, PlanCode.SEED, BillingCycle.MONTHLY, PaymentStatus.COMPLETED));
    }

    @Test
    void demoPreservesExplicitRejectedOutcome() throws Exception {
        when(commands.handle(any(PaymentCommand.class))).thenReturn(Result.success(payment()));

        mvc.perform(post("/api/v1/subscriptions/me/simulated-payments")
                        .contentType("application/json")
                        .content("""
                                {"planCode":"SEED","billingCycle":"MONTHLY","simulatedOutcome":"REJECTED"}
                                """))
                .andExpect(status().isCreated());

        verify(commands).handle(new PaymentCommand(
                USER_ID, PlanCode.SEED, BillingCycle.MONTHLY, PaymentStatus.REJECTED));
    }

    @Test
    void confirmationAndReconciliationUseSessionOwner() throws Exception {
        when(commands.handle(any(ConfirmPaymentCommand.class))).thenReturn(Result.success(payment()));
        when(commands.handle(any(ReconcileCheckoutCommand.class))).thenReturn(Result.success(payment()));

        mvc.perform(post("/api/v1/subscriptions/me/payment-confirmations")
                        .contentType("application/json").content("{\"paymentId\":\"1234\",\"userId\":999}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/subscriptions/me/payment-reconciliations")
                        .contentType("application/json").content("{\"reference\":\"mp-12345678-1234-1234-1234-123456789abc\",\"userId\":999}"))
                .andExpect(status().isOk());

        verify(commands).handle(new ConfirmPaymentCommand("1234", USER_ID));
        verify(commands).handle(new ReconcileCheckoutCommand("mp-12345678-1234-1234-1234-123456789abc", USER_ID));
    }

    @Test
    void queriesUseSessionOwner() throws Exception {
        when(queries.handle(any(GetSubscriptionByUserIdQuery.class))).thenReturn(Optional.empty());
        when(queries.handle(any(GetPaymentsByUserIdQuery.class))).thenReturn(List.of(payment()));

        mvc.perform(get("/api/v1/subscriptions/me").param("userId", "999"))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/subscriptions/me/payments").param("userId", "999"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].reference").value("mp-12345678-1234-1234-1234-123456789abc"));

        verify(queries).handle(new GetSubscriptionByUserIdQuery(USER_ID));
        verify(queries).handle(new GetPaymentsByUserIdQuery(USER_ID));
    }

    @Test
    void cancellationUsesSessionOwnerAndPreservesServiceError() throws Exception {
        when(commands.handle(any(CancelSubscriptionCommand.class)))
                .thenReturn(Result.failure(ApplicationError.notFound("Subscription", "42")));

        mvc.perform(post("/api/v1/subscriptions/me/cancellation").param("userId", "999"))
                .andExpect(status().isNotFound());

        verify(commands).handle(new CancelSubscriptionCommand(USER_ID));
    }

    private static String selection(PlanCode plan) {
        return "{\"planCode\":\"" + plan.name() + "\",\"billingCycle\":\"MONTHLY\"}";
    }

    private static Payment payment() {
        return Payment.pending("mp-12345678-1234-1234-1234-123456789abc", USER_ID, PlanCode.SEED, BillingCycle.MONTHLY,
                new BigDecimal("49.00"), Instant.parse("2026-12-02T12:00:00Z"));
    }
}