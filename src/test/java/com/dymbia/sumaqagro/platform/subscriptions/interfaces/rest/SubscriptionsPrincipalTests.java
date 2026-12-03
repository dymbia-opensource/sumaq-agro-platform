package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest;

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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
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

/** Exercises principal resolution and role checks without depending on IAM implementation classes. */
class SubscriptionsPrincipalTests {
    private static final long USER_ID = 42L;
    private final SubscriptionCommandService commands = mock(SubscriptionCommandService.class);
    private final SubscriptionQueryService queries = mock(SubscriptionQueryService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        mvc = MockMvcBuilders.standaloneSetup(
                        new CheckoutController(commands),
                        new PaymentCheckoutsController(commands),
                        new SubscriptionsController(queries, commands))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @CsvSource({
            "ROLE_FARMER, SEED",
            "ROLE_COOPERATIVE_DIRECTOR, COOPERATIVE_PRO",
            "ROLE_AGRONOMIST, TECHNICAL_ADVISOR"
    })
    void checkoutAcceptsMatchingRoleAndUsesSessionId(String role, PlanCode plan) throws Exception {
        signIn(role);
        var checkout = new SubscriptionCommandService.PaymentCheckout(
                "mp-12345678-1234-1234-1234-123456789abc", new BigDecimal("49.00"), "PEN", URI.create("https://example.test/checkout"), null);
        when(commands.handle(any(StartPaymentCheckoutCommand.class))).thenReturn(Result.success(checkout));

        mvc.perform(post("/api/v1/subscriptions/me/checkout-sessions")
                        .contentType("application/json").content(selection(plan)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reference").value("mp-12345678-1234-1234-1234-123456789abc"));

        verify(commands).handle(new StartPaymentCheckoutCommand(USER_ID, plan, BillingCycle.MONTHLY));
    }

    @ParameterizedTest
    @CsvSource({
            "ROLE_FARMER, COOPERATIVE_PRO",
            "ROLE_FARMER, TECHNICAL_ADVISOR",
            "ROLE_COOPERATIVE_DIRECTOR, SEED",
            "ROLE_COOPERATIVE_DIRECTOR, TECHNICAL_ADVISOR",
            "ROLE_AGRONOMIST, SEED",
            "ROLE_AGRONOMIST, COOPERATIVE_PRO"
    })
    void bothCheckoutsRejectIncompatiblePlan(String role, PlanCode plan) throws Exception {
        signIn(role);
        for (String route : List.of("checkout-sessions", "simulated-payments", "checkout")) {
            mvc.perform(post("/api/v1/subscriptions/me/" + route)
                            .contentType("application/json").content(selection(plan)))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(commands);
    }

    @ParameterizedTest
    @ValueSource(strings = {"simulated-payments", "checkout"})
    void demoAndLegacyRoutesPreserveDefaultOutcome(String route) throws Exception {
        signIn("ROLE_FARMER");
        when(commands.handle(any(PaymentCommand.class))).thenReturn(Result.success(payment()));

        mvc.perform(post("/api/v1/subscriptions/me/" + route)
                        .contentType("application/json").content(selection(PlanCode.SEED)))
                .andExpect(status().isCreated());

        verify(commands).handle(new PaymentCommand(
                USER_ID, PlanCode.SEED, BillingCycle.MONTHLY, PaymentStatus.COMPLETED));
    }

    @Test
    void demoPreservesExplicitRejectedOutcome() throws Exception {
        signIn("ROLE_FARMER");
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
        signIn("ROLE_FARMER");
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
        signIn("ROLE_FARMER");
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
        signIn("ROLE_FARMER");
        when(commands.handle(any(CancelSubscriptionCommand.class)))
                .thenReturn(Result.failure(ApplicationError.notFound("Subscription", "42")));

        mvc.perform(post("/api/v1/subscriptions/me/cancellation").param("userId", "999"))
                .andExpect(status().isNotFound());

        verify(commands).handle(new CancelSubscriptionCommand(USER_ID));
    }

    @Test
    void paymentRoutesRejectMissingPrincipalBeforeCallingServices() throws Exception {
        assertUnauthenticatedPaymentRoutes();
    }

    @Test
    void paymentRoutesHandleAnonymousPrincipalWithoutEvaluatingId() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("anonymousUser", null, List.of()));
        assertUnauthenticatedPaymentRoutes();
    }

    private void assertUnauthenticatedPaymentRoutes() throws Exception {
        for (String route : List.of("checkout-sessions", "payment-confirmations", "payment-reconciliations")) {
            mvc.perform(post("/api/v1/subscriptions/me/" + route)
                            .contentType("application/json")
                            .content("""
                                    {"planCode":"SEED","billingCycle":"MONTHLY","paymentId":"1234","reference":"mp-12345678-1234-1234-1234-123456789abc"}
                                    """))
                    .andExpect(status().isUnauthorized());
        }
        for (String route : List.of("simulated-payments", "checkout")) {
            mvc.perform(post("/api/v1/subscriptions/me/" + route)
                            .contentType("application/json").content(selection(PlanCode.SEED)))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(commands, queries);
    }

    private static void signIn(String role) {
        var principal = new TestAccount(USER_ID, role);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    private static String selection(PlanCode plan) {
        return "{\"planCode\":\"" + plan.name() + "\",\"billingCycle\":\"MONTHLY\"}";
    }

    private static Payment payment() {
        return Payment.pending("mp-12345678-1234-1234-1234-123456789abc", USER_ID, PlanCode.SEED, BillingCycle.MONTHLY,
                new BigDecimal("49.00"), Instant.parse("2026-12-02T12:00:00Z"));
    }

    /** A different UserDetails implementation proves that IAM's concrete principal is not required. */
    public static final class TestAccount extends User {
        private final Long id;

        public TestAccount(Long id, String role) {
            super("farmer@example.test", "unused", List.of(new SimpleGrantedAuthority(role)));
            this.id = id;
        }

        public Long getId() {
            return id;
        }
    }
}
