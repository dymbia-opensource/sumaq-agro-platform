package com.dymbia.sumaqagro.platform.subscriptions.domain.model.commands;

/** Reconciles a checkout recorded for the authenticated user. */
public record ReconcileCheckoutCommand(String reference, long userId) {
}
