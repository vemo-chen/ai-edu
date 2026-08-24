package com.aiedu.reward;

public record RewardRedemptionResponse(
        Long redemptionId,
        String status,
        int schoolGrowthValue,
        int availableSchoolPoints,
        int availableHomePoints
) {
}
