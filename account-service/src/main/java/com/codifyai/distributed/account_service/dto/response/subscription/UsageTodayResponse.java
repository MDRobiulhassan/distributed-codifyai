package com.codifyai.distributed.account_service.dto.response.subscription;

public record UsageTodayResponse(
        Integer tokenUsed,
        Integer tokenLimits,
        Integer previewsRunning,
        Integer previewsLimit
) {
}
