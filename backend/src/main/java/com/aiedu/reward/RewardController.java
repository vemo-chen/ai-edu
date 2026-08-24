package com.aiedu.reward;

import com.aiedu.common.ApiResponse;
import com.aiedu.reward.dto.CreateRewardRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RewardController {
    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/rewards")
    public ApiResponse<List<Map<String, Object>>> listRewards(@RequestParam(required = false) String scope) {
        return ApiResponse.ok(rewardService.listRewards(scope));
    }

    @PostMapping("/rewards")
    public ApiResponse<Map<String, Long>> createReward(@RequestBody CreateRewardRequest request) {
        return ApiResponse.ok(Map.of("rewardId", rewardService.createReward(request)));
    }

    @PostMapping("/rewards/{rewardId}/redeem")
    public ApiResponse<RewardRedemptionResponse> redeemReward(
            @PathVariable Long rewardId,
            @RequestBody RedeemRewardRequest request
    ) {
        return ApiResponse.ok(rewardService.redeemReward(rewardId, request.studentId(), request.requesterUserId()));
    }

    @PostMapping("/redemptions/{redemptionId}/complete")
    public ApiResponse<RewardRedemptionResponse> completeRedemption(@PathVariable Long redemptionId) {
        return ApiResponse.ok(rewardService.completeRedemption(redemptionId));
    }

    @PostMapping("/redemptions/{redemptionId}/cancel")
    public ApiResponse<RewardRedemptionResponse> cancelRedemption(@PathVariable Long redemptionId) {
        return ApiResponse.ok(rewardService.cancelRedemption(redemptionId));
    }

    public record RedeemRewardRequest(Long studentId, Long requesterUserId) {
    }
}
