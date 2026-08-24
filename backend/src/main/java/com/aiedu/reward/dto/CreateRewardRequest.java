package com.aiedu.reward.dto;

public record CreateRewardRequest(
        Long requesterUserId,
        Long studentId,
        String scope,
        String name,
        int cost
) {
}
