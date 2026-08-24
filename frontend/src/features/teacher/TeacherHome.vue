<script setup lang="ts">
import { onMounted, ref } from "vue";
import { apiGet } from "../../api/http";

type ClassItem = { id: number; name: string; grade_name: string };
type ReviewItem = { review_id: number };

const classes = ref<ClassItem[]>([]);
const reviews = ref<ReviewItem[]>([]);
const loading = ref(true);

onMounted(async () => {
  const [classData, reviewData] = await Promise.all([
    apiGet<ClassItem[]>("/classes"),
    apiGet<ReviewItem[]>("/points/reviews/pending")
  ]);
  classes.value = classData;
  reviews.value = reviewData;
  loading.value = false;
});
</script>

<template>
  <main class="mobile-shell">
    <section class="mobile-hero">
      <p class="eyebrow">Teacher H5</p>
      <h1>老师端</h1>
      <p>快速评价学生，处理跨班扣分审核。</p>
      <strong class="mobile-chip">待审核 {{ reviews.length }}</strong>
    </section>
    <section class="surface-panel">
      <h2>我的班级</h2>
      <p v-if="loading" class="muted">正在加载...</p>
      <RouterLink v-for="item in classes" :key="item.id" class="class-card" :to="`/teacher/classes/${item.id}`">
        <strong>{{ item.name }}</strong>
        <span>{{ item.grade_name }}</span>
      </RouterLink>
    </section>
  </main>
</template>
