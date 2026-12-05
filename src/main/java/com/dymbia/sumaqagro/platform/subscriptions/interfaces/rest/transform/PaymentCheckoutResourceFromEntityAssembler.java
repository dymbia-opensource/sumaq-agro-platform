package com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.transform;

import com.dymbia.sumaqagro.platform.subscriptions.application.commandservices.SubscriptionCommandService.PaymentCheckout;
import com.dymbia.sumaqagro.platform.subscriptions.interfaces.rest.resources.PaymentCheckoutResource;

/**
 * Assembler that converts a Mercado Pago checkout into a {@link PaymentCheckoutResource}.
 */
public final class PaymentCheckoutResourceFromEntityAssembler {

    private PaymentCheckoutResourceFromEntityAssembler() {
    }

    /**
     * Converts the checkout of a pending payment into its REST representation.
     *
     * @param checkout the checkout created by the payment gateway
     * @return the checkout resource
     */
    public static PaymentCheckoutResource toResourceFromEntity(PaymentCheckout checkout) {
        return new PaymentCheckoutResource(checkout.reference(), checkout.amount(), checkout.currency(),
                checkout.checkoutUrl(), checkout.sandboxCheckoutUrl());
    }
}