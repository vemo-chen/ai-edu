<script setup lang="ts">
import { onMounted, ref } from "vue";
import { apiGet, apiPost } from "../../api/http";

type PointSummary = {
  schoolGrowthValue: number;
  availableSchoolPoints: number;
  availableHomePoints: number;
};

type PointTransaction = {
  id: number;
  point_scope: "school" | "home";
  direction: "award" | "deduct";
  value: number;
  reason: string;
};

type Reward = {
  id: number;
  name: string;
  cost: number;
  reward_scope: "school" | "home";
};

const demoStudentId = 1;
const demoParentUserId = 3;

const summary = ref<PointSummary | null>(null);
const transactions = ref<PointTransaction[]>([]);
const rewards = ref<Reward[]>([]);
const loading = ref(true);
const homeDirection = ref<"award" | "deduct">("award");
const homeValue = ref(5);
const homeReason = ref("家庭阅读");
const error = ref("");

async function loadData() {
  const [summaryData, transactionData, rewardData] = await Promise.all([
    apiGet<PointSummary>(`/points/students/${demoStudentId}/summary`),
    apiGet<PointTransaction[]>(`/points/students/${demoStudentId}/transactions`),
    apiGet<Reward[]>("/rewards?scope=home")
  ]);
  summary.value = summaryData;
  transactions.value = transactionData;
  rewards.value = rewardData;
}

async function submitHomePoint() {
  error.value = "";
  if (!homeReason.value.trim()) {
    error.value = "请填写家庭分理由";
    return;
  }
  await apiPost("/points/transactions", {
    operatorUserId: demoParentUserId,
    studentId: demoStudentId,
    scope: "home",
    direction: homeDirection.value,
    value: homeValue.value,
    reason: homeReason.value,
    ruleId: null
  });
  await loadData();
}

async function redeemReward(rewardId: number) {
  await apiPost(`/rewards/${rewardId}/redeem`, {
    studentId: demoStudentId,
    requesterUserId: demoParentUserId
  });
  await loadData();
}

onMounted(async () => {
  try {
    await loadData();
  } catch (caught) {
    error.value = caught instanceof Error ? caught.message : "加载失败";
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <main class="mobile-shell parent-shell">
    <section class="mobile-hero parent-hero">
      <p class="eyebrow">Parent H5</p>
      <h1>陈晨的成长</h1>
      <p>学校评价透明可见，家庭分独立管理。</p>
      <strong class="mobile-chip">宠物系统预留</strong>
    </section>

    <section v-if="loading" class="surface-panel">
      <p class="muted">正在加载孩子成长数据...</p>
    </section>

    <template v-else>
      <section class="score-grid">
        <article class="score-card primary-score">
          <span>学校成长值</span>
          <strong>{{ summary?.schoolGrowthValue ?? 0 }}</strong>
          <small>只累计学校正向加分</small>
        </article>
        <article class="score-card">
          <span>学校可用分</span>
          <strong>{{ summary?.availableSchoolPoints ?? 0 }}</strong>
          <small>扣分和学校奖励消耗</small>
        </article>
        <article class="score-card">
          <span>家庭分</span>
          <strong>{{ summary?.availableHomePoints ?? 0 }}</strong>
          <small>不计入学校成长值</small>
        </article>
      </section>

      <section class="surface-panel journey-panel">
        <div class="panel-title">
          <span class="icon-badge">宠</span>
          <h2>成长旅程</h2>
        </div>
        <div class="journey-track">
          <div class="journey-progress" :style="{ width: `${Math.min(((summary?.schoolGrowthValue ?? 0) / 200) * 100, 100)}%` }" />
        </div>
        <div class="journey-labels">
          <span>形象资格 100</span>
          <span>宠物资格 200</span>
        </div>
      </section>

      <section class="point-panel">
        <div class="panel-title">
          <span class="icon-badge">家</span>
          <h2>家庭分</h2>
        </div>
        <div class="segmented">
          <button type="button" :class="{ active: homeDirection === 'award' }" @click="homeDirection = 'award'">加分</button>
          <button type="button" :class="{ active: homeDirection === 'deduct' }" @click="homeDirection = 'deduct'">减分</button>
        </div>
        <label>
          分值
          <input v-model.number="homeValue" min="1" type="number" />
        </label>
        <label>
          理由
          <textarea v-model="homeReason" rows="3" />
        </label>
        <p v-if="error" class="error-text">{{ error }}</p>
        <button class="pill-action full-action home-point-submit" type="button" @click="submitHomePoint">记录家庭分</button>
      </section>

      <section class="surface-panel">
        <div class="panel-title">
          <span class="icon-badge">因</span>
          <h2>老师评价原因</h2>
        </div>
        <article v-for="item in transactions" :key="item.id" class="timeline-card">
          <strong>{{ item.direction === "award" ? "+" : "-" }}{{ item.value }}</strong>
          <span>{{ item.reason }}</span>
        </article>
      </section>

      <section class="surface-panel reward-panel">
        <div class="panel-title">
          <span class="icon-badge">礼</span>
          <h2>家庭奖励</h2>
        </div>
        <article v-for="reward in rewards" :key="reward.id" class="reward-row">
          <div>
            <strong>{{ reward.name }}</strong>
            <span>{{ reward.cost }} 家庭分</span>
          </div>
          <button type="button" @click="redeemReward(reward.id)">兑换</button>
        </article>
      </section>
    </template>
  </main>
</template>
