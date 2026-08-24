package com.aiedu.point;

import com.aiedu.common.BusinessException;

public final class PointCalculator {
    private PointCalculator() {
    }

    public static PointCalculationResult apply(
            PointAccountSnapshot account,
            String scope,
            String direction,
            int value
    ) {
        if (value <= 0) {
            throw new BusinessException("积分值必须大于 0");
        }

        if ("school".equals(scope) && "award".equals(direction)) {
            return new PointCalculationResult(
                    account.schoolGrowthValue() + value,
                    account.availableSchoolPoints() + value,
                    account.availableHomePoints(),
                    value
            );
        }

        if ("school".equals(scope) && "deduct".equals(direction)) {
            int applied = Math.min(account.availableSchoolPoints(), value);
            return new PointCalculationResult(
                    account.schoolGrowthValue(),
                    account.availableSchoolPoints() - applied,
                    account.availableHomePoints(),
                    applied
            );
        }

        if ("home".equals(scope) && "award".equals(direction)) {
            return new PointCalculationResult(
                    account.schoolGrowthValue(),
                    account.availableSchoolPoints(),
                    account.availableHomePoints() + value,
                    value
            );
        }

        if ("home".equals(scope) && "deduct".equals(direction)) {
            int applied = Math.min(account.availableHomePoints(), value);
            return new PointCalculationResult(
                    account.schoolGrowthValue(),
                    account.availableSchoolPoints(),
                    account.availableHomePoints() - applied,
                    applied
            );
        }

        throw new BusinessException("不支持的积分类型或方向");
    }
}
