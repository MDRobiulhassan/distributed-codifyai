package com.codifyai.distributed.account_service.service;

import com.codifyai.distributed.account_service.dto.response.subscription.SubscriptionResponse;
import com.codifyai.distributed.common_lib.dto.PlanDto;
import com.codifyai.distributed.common_lib.enums.SubscriptionStatus;

import java.time.Instant;

public interface SubscriptionService {

    SubscriptionResponse getMySubscription();

    void activateSubscription(Long userId, Long planId, String subscriptionId,
                              SubscriptionStatus status, Instant periodStart, Instant periodEnd);

    void updateSubscription(String gatewaySubscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd, Boolean cancelAtPeriodEnd, Long planId);

    void cancelSubscription(String gatewaySubscriptionId);

    void renewSubscriptionPeriod(String subscriptionId, Instant periodStart, Instant periodEnd);

    void markSubscriptionPastDue(String subId);

    PlanDto getCurrentSubscriptionPlanByUser();
}
