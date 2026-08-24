package com.aiedu.point.dto;

public record CreatePointRequest(
        Long operatorUserId,
        Long studentId,
        String scope,
        String direction,
        int value,
        String reason,
        Long ruleId
) {
}
