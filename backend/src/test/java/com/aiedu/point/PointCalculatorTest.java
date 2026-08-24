package com.aiedu.point;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PointCalculatorTest {
    @Test
    void schoolAwardIncreasesGrowthAndAvailableSchoolPoints() {
        PointCalculationResult result = PointCalculator.apply(
                new PointAccountSnapshot(10, 3, 0),
                "school",
                "award",
                5
        );

        assertThat(result.schoolGrowthValue()).isEqualTo(15);
        assertThat(result.availableSchoolPoints()).isEqualTo(8);
        assertThat(result.availableHomePoints()).isEqualTo(0);
        assertThat(result.appliedValue()).isEqualTo(5);
    }

    @Test
    void schoolDeductionDoesNotReduceGrowthAndDoesNotGoBelowZero() {
        PointCalculationResult result = PointCalculator.apply(
                new PointAccountSnapshot(10, 3, 0),
                "school",
                "deduct",
                5
        );

        assertThat(result.schoolGrowthValue()).isEqualTo(10);
        assertThat(result.availableSchoolPoints()).isEqualTo(0);
        assertThat(result.appliedValue()).isEqualTo(3);
    }

    @Test
    void homeAwardDoesNotAffectSchoolGrowth() {
        PointCalculationResult result = PointCalculator.apply(
                new PointAccountSnapshot(10, 0, 2),
                "home",
                "award",
                7
        );

        assertThat(result.schoolGrowthValue()).isEqualTo(10);
        assertThat(result.availableHomePoints()).isEqualTo(9);
    }
}
