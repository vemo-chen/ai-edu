<script setup lang="ts">
import { computed, ref } from "vue";
import { apiPost } from "../../api/http";

const props = defineProps<{
  studentId: number;
  studentName: string;
  operatorUserId: number;
}>();

const emit = defineEmits<{
  submitted: [];
}>();

const direction = ref<"award" | "deduct">("award");
const value = ref(5);
const reason = ref("上课举手");
const error = ref("");
const submitting = ref(false);

const title = computed(() => `${props.studentName} · ${direction.value === "award" ? "加分" : "扣分"}`);

async function submitPoint() {
  error.value = "";
  if (direction.value === "deduct" && !reason.value.trim()) {
    error.value = "扣分必须填写理由";
    return;
  }
  submitting.value = true;
  try {
    await apiPost("/points/transactions", {
      operatorUserId: props.operatorUserId,
      studentId: props.studentId,
      scope: "school",
      direction: direction.value,
      value: value.value,
      reason: reason.value,
      ruleId: null
    });
    emit("submitted");
  } catch (caught) {
    error.value = caught instanceof Error ? caught.message : "提交失败";
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <section class="point-panel">
    <div class="panel-title">
      <span class="icon-badge">评</span>
      <h2>{{ title }}</h2>
    </div>
    <div class="segmented">
      <button type="button" :class="{ active: direction === 'award' }" @click="direction = 'award'; reason = '上课举手'">
        加分
      </button>
      <button type="button" :class="{ active: direction === 'deduct' }" @click="direction = 'deduct'; reason = ''">
        扣分
      </button>
    </div>
    <label>
      分值
      <input v-model.number="value" min="1" type="number" />
    </label>
    <label>
      理由
      <textarea v-model="reason" rows="3" placeholder="请输入评价理由" />
    </label>
    <p v-if="error" class="error-text">{{ error }}</p>
    <button class="pill-action full-action" type="button" :disabled="submitting" @click="submitPoint">
      {{ submitting ? "提交中..." : "提交评价" }}
    </button>
  </section>
</template>
