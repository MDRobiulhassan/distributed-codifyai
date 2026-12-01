package com.codifyai.distributed.account_service.mapper;

import com.codifyai.distributed.account_service.dto.response.subscription.SubscriptionResponse;
import com.codifyai.distributed.account_service.entity.Plan;
import com.codifyai.distributed.account_service.entity.Subscription;
import com.codifyai.distributed.common_lib.dto.PlanDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {
    SubscriptionResponse toSubscriptionResponse(Subscription subscription);
    PlanDto toPlanResponse(Plan plan);
}
