package com.aiedu.point;

import com.aiedu.common.ApiResponse;
import com.aiedu.point.dto.CreatePointRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
public class PointController {
    private final PointService pointService;

    public PointController(PointService pointService) {
        this.pointService = pointService;
    }

    @PostMapping("/transactions")
    public ApiResponse<PointSummaryResponse> createTransaction(@RequestBody CreatePointRequest request) {
        return ApiResponse.ok(pointService.createTransaction(request));
    }

    @GetMapping("/students/{studentId}/summary")
    public ApiResponse<PointSummaryResponse> studentSummary(@PathVariable Long studentId) {
        return ApiResponse.ok(pointService.studentSummary(studentId));
    }

    @GetMapping("/students/{studentId}/transactions")
    public ApiResponse<List<Map<String, Object>>> studentTransactions(@PathVariable Long studentId) {
        return ApiResponse.ok(pointService.studentTransactions(studentId));
    }

    @GetMapping("/reviews/pending")
    public ApiResponse<List<Map<String, Object>>> pendingReviews() {
        return ApiResponse.ok(pointService.pendingReviews());
    }

    @PostMapping("/reviews/{reviewId}/approve")
    public ApiResponse<PointSummaryResponse> approveReview(
            @PathVariable Long reviewId,
            @RequestBody ReviewActionRequest request
    ) {
        return ApiResponse.ok(pointService.approveReview(reviewId, request.reviewerUserId()));
    }

    @PostMapping("/reviews/{reviewId}/reject")
    public ApiResponse<PointSummaryResponse> rejectReview(
            @PathVariable Long reviewId,
            @RequestBody ReviewActionRequest request
    ) {
        return ApiResponse.ok(pointService.rejectReview(reviewId, request.reviewerUserId(), request.rejectionReason()));
    }

    @GetMapping("/classes/{classId}/ranking")
    public ApiResponse<List<Map<String, Object>>> classRanking(@PathVariable Long classId) {
        return ApiResponse.ok(pointService.classRanking(classId));
    }

    public record ReviewActionRequest(Long reviewerUserId, String rejectionReason) {
    }
}
