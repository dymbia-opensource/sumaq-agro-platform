package com.dymbia.sumaqagro.platform.subscriptions.domain.model.queries;

import com.dymbia.sumaqagro.platform.subscriptions.domain.model.valueobjects.PlanCode;

/** Selects an active plan while holding a lock on its subscription. */
public record GetActivePlanForUpdateQuery(long userId, PlanCode planCode) {
}
