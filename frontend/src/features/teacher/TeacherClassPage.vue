<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { apiGet } from "../../api/http";
import PointEntryPanel from "./PointEntryPanel.vue";
import ReviewList from "./ReviewList.vue";

type ClassDetail = {
  name: string;
  students: Array<{ id: number; name: string; student_no: string }>;
};
type ReviewItem = { review_id: number; student_name: string; value: number; reason: string };

const route = useRoute();
const detail = ref<ClassDetail | null>(null);
const reviews = ref<ReviewItem[]>([]);
const selectedStudent = ref<ClassDetail["students"][number] | null>(null);
const classId = computed(() => String(route.params.classId));

onMounted(async () => {
  const [classData, reviewData] = await Promise.all([
    apiGet<ClassDetail>(`/classes/${classId.value}`),
    apiGet<ReviewItem[]>("/points/reviews/pending")
  ]);
  detail.value = classData;
  reviews.value = reviewData;
});
</script>

<template>
  <main class="mobile-shell">
    <section class="mobile-hero">
      <p class="eyebrow">Point Entry</p>
      <h1>{{ detail?.name ?? "班级评价" }}</h1>
      <p>选择学生后进行加分、扣分或查看审核。</p>
    </section>
    <section class="surface-panel student-list">
      <button
        v-for="student in detail?.students ?? []"
        :key="student.id"
        class="student-row"
        type="button"
        @click="selectedStudent = student"
      >
        <span>{{ student.name }}</span>
        <small>{{ student.student_no }}</small>
      </button>
    </section>
    <PointEntryPanel
      v-if="selectedStudent"
      :student-id="selectedStudent.id"
      :student-name="selectedStudent.name"
      :operator-user-id="2"
      @submitted="selectedStudent = null"
    />
    <ReviewList :reviews="reviews" :reviewer-user-id="2" />
  </main>
</template>
