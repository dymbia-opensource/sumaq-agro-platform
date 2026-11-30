package com.dymbia.sumaqagro.platform.subscriptions.application.acl;

import com.dymbia.sumaqagro.platform.subscriptions.application.queryservices.SubscriptionQueryService;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.entities.Plan;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries.GetActivePlanForUpdateQuery;
import com.dymbia.sumaqagro.platform.subscriptions.domain.model.valueobjects.PlanCode;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.acl.SubscriptionsContextFacade;
import org.springframework.stereotype.Service;
import java.util.Optional;

/** Resolves limits from paid subscriptions and the plan catalog. */
@Service
public class SubscriptionsContextFacadeImpl implements SubscriptionsContextFacade {
    private final SubscriptionQueryService queries;

    public SubscriptionsContextFacadeImpl(SubscriptionQueryService queries) {
        this.queries = queries;
    }

    @Override
    public Optional<Integer> lockSeedPlotLimit(long userId) {
        return findCurrentPlanForUpdate(userId, PlanCode.SEED).map(Plan::getRegisteredPlotLimit);
    }

    @Override
    public Optional<Integer> lockCooperativeMemberLimit(long userId) {
        return findCurrentPlanForUpdate(userId, PlanCode.COOPERATIVE_PRO).map(Plan::getProducerLimit);
    }

    @Override
    public Optional<Integer> lockCooperativePlotLimit(long userId) {
        return findCurrentPlanForUpdate(userId, PlanCode.COOPERATIVE_PRO).map(Plan::getRegisteredPlotLimit);
    }

    @Override
    public Optional<Integer> lockAdvisorPlotLimit(long userId) {
        return findCurrentPlanForUpdate(userId, PlanCode.TECHNICAL_ADVISOR)
                .map(Plan::getSupervisedPlotLimit);
    }

    private Optional<Plan> findCurrentPlanForUpdate(long userId, PlanCode code) {
        return queries.handle(new GetActivePlanForUpdateQuery(userId, code));
    }
}
