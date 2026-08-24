<script setup lang="ts">
import { apiPost } from "../../api/http";

const props = defineProps<{
  reviews: Array<{
    review_id: number;
    student_name: string;
    value: number;
    reason: string;
  }>;
  reviewerUserId: number;
}>();

const emit = defineEmits<{
  changed: [];
}>();

async function approve(reviewId: number) {
  await apiPost(`/points/reviews/${reviewId}/approve`, { reviewerUserId: props.reviewerUserId });
  emit("changed");
}

async function reject(reviewId: number) {
  await apiPost(`/points/reviews/${reviewId}/reject`, {
    reviewerUserId: props.reviewerUserId,
    rejectionReason: "老师驳回"
  });
  emit("changed");
}
</script>

<template>
  <section class="surface-panel review-list">
    <div class="panel-title">
      <span class="icon-badge">审</span>
      <h2>待审核</h2>
    </div>
    <p v-if="reviews.length === 0" class="muted">暂无跨班扣分审核</p>
    <article v-for="review in reviews" :key="review.review_id" class="review-card">
      <strong>{{ review.student_name }} -{{ review.value }}</strong>
      <p>{{ review.reason }}</p>
      <div class="review-actions">
        <button type="button" @click="approve(review.review_id)">通过</button>
        <button type="button" @click="reject(review.review_id)">驳回</button>
      </div>
    </article>
  </section>
</template>
