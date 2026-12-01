package com.codifyai.distributed.account_service.service;

import com.codifyai.distributed.account_service.dto.request.subscription.CheckoutRequest;
import com.codifyai.distributed.account_service.dto.response.subscription.CheckoutResponse;
import com.codifyai.distributed.account_service.dto.response.subscription.PortalResponse;
import com.stripe.model.StripeObject;

import java.util.Map;

public interface PaymentProcessorService {
    CheckoutResponse createCheckoutSessionUrl(CheckoutRequest request);

    PortalResponse openCustomerPortal();

    void handleWebhookEvent(String type, StripeObject stripeObject, Map<String, String> metaData);
}
