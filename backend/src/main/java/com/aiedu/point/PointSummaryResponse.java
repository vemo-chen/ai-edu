package com.aiedu.point;

public record PointSummaryResponse(
        Long transactionId,
        Long reviewId,
        String reviewStatus,
        int schoolGrowthValue,
        int availableSchoolPoints,
        int availableHomePoints
) {
}
