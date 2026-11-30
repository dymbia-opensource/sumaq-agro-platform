package com.dymbia.sumaqagro.platform.subscriptions.application.internal.queryservices;

import com.dymbia.sumaqagro.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.aggregates.Subscription;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.entities.Payment;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.entities.Plan;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetActivePlanForUpdateQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetPaymentsByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetSubscriptionByUserIdQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.repositories.PaymentRepository;
import com.dymbia.sumaqagro.platform.subscriptions.domain.repositories.PlanRepository;
import com.dymbia.sumaqagro.platform.subscriptions.domain.repositories.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;

import java.util.List;
import java.util.Optional;

/** Retrieves subscriptions through the domain repository. */
@Service
public class SubscriptionQueryServiceImpl implements SubscriptionQueryService {

    private static final ZoneId BILLING_ZONE = ZoneId.of("America/Lima");

    private final PlanRepository plans;
    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRepository paymentRepository;

    public SubscriptionQueryServiceImpl(
            SubscriptionRepository subscriptionRepository,
            PaymentRepository paymentRepository,
            PlanRepository plans
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.paymentRepository = paymentRepository;
        this.plans = plans;
    }

    @Override
    public Optional<Subscription> handle(GetSubscriptionByUserIdQuery query) {
        return subscriptionRepository.findByUserId(query.userId());
    }

    @Override
    public List<Payment> handle(GetPaymentsByUserIdQuery query) {
        return paymentRepository.findByUserId(query.userId());
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<Plan> handle(GetActivePlanForUpdateQuery query) {
        return subscriptionRepository.findByUserIdForUpdate(query.userId())
                .filter(subscription -> subscription.getPlanCode() == query.planCode())
                .filter(subscription -> subscription.hasAccessOn(LocalDate.now(BILLING_ZONE)))
                .flatMap(subscription -> plans.findByCode(query.planCode()));
    }
}
