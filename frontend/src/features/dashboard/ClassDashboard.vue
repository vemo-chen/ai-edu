<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { logout } from "../../api/auth";
import { apiGet } from "../../api/http";
import mascotUrl from "../../assets/jiujiu-mascot.png";
import ActivityPanel from "./ActivityPanel.vue";
import SeatMap, { type SeatItem } from "./SeatMap.vue";

type ClassDetail = {
  id: number;
  name: string;
  grade_name: string;
  school_name: string;
  seatLayout: { rows_count: number; columns_count: number } | null;
  seats: SeatItem[];
};

const route = useRoute();
const router = useRouter();
const detail = ref<ClassDetail | null>(null);
const selectedSeat = ref<SeatItem | null>(null);
const ranking = ref<Array<{ student_id: number; student_name: string; behavior_score: number }>>([]);
const pendingReviews = ref<Array<Record<string, unknown>>>([]);
const loading = ref(true);
const error = ref("");
const classId = computed(() => String(route.params.classId));
const presentCount = computed(() => detail.value?.seats.length ?? 0);

onMounted(async () => {
  try {
    const [classData, rankingData, reviewData] = await Promise.all([
      apiGet<ClassDetail>(`/classes/${classId.value}`),
      apiGet<Array<{ student_id: number; student_name: string; behavior_score: number }>>(
        `/points/classes/${classId.value}/ranking`
      ),
      apiGet<Array<Record<string, unknown>>>("/points/reviews/pending")
    ]);
    detail.value = {
      ...classData,
      seats: classData.seats.map((seat) => {
        const score = rankingData.find((item) => item.student_id === seat.student_id)?.behavior_score ?? 0;
        return {
          ...seat,
          behavior_score: score,
          growth_status: score >= 20 ? "宠物资格预热" : "形象/宠物预留"
        };
      })
    };
    ranking.value = rankingData;
    pendingReviews.value = reviewData;
  } catch (caught) {
    error.value = caught instanceof Error ? caught.message : "加载失败";
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <main class="page-shell dashboard-shell">
    <div class="dashboard-pattern" aria-hidden="true"></div>
    <section class="hero-band">
      <div class="dashboard-identity">
        <img :src="mascotUrl" alt="" />
        <div>
          <h1>{{ detail?.name ?? "班级大屏" }}</h1>
          <p>
            <span class="dashboard-mood">☺</span>
            {{ detail ? `${presentCount} 名学生今日在班 · ${detail.school_name} · ${detail.grade_name}` : "座位图、积分动态与成长状态" }}
          </p>
        </div>
      </div>
      <div class="hero-actions">
        <RouterLink class="pill-action" to="/admin">进入后台</RouterLink>
        <button class="tool-action" type="button" aria-label="筛选">≡</button>
        <button class="tool-action" type="button" aria-label="搜索">⌕</button>
        <button class="pill-action ghost-action logout-action" type="button" @click="logout(router)">退出登录</button>
      </div>
    </section>

    <section v-if="loading" class="surface-panel">
      <p class="muted">正在加载座位图...</p>
    </section>
    <section v-else-if="error" class="surface-panel">
      <p class="error-text">{{ error }}</p>
    </section>
    <section v-else class="dashboard-grid">
      <div class="surface-panel seat-panel">
        <div class="dashboard-section-head">
          <h2><span class="section-symbol">▦</span>座位分布</h2>
          <span class="period-pill">晨读时光</span>
        </div>
        <SeatMap
          :rows="detail?.seatLayout?.rows_count ?? 0"
          :columns="detail?.seatLayout?.columns_count ?? 0"
          :seats="detail?.seats ?? []"
          @select="selectedSeat = $event"
        />
      </div>
      <ActivityPanel :pending-count="pendingReviews.length" :ranking="ranking" />
    </section>

    <div v-if="selectedSeat" class="drawer-backdrop" @click="selectedSeat = null">
      <aside class="student-drawer" @click.stop>
        <header class="drawer-header">
          <div class="avatar-orb">{{ selectedSeat.student_name.slice(0, 1) }}</div>
          <div>
            <h2>{{ selectedSeat.student_name }}</h2>
            <p class="muted">座位 {{ selectedSeat.seat_row }}-{{ selectedSeat.seat_column }}</p>
          </div>
          <button class="drawer-close" type="button" @click="selectedSeat = null">×</button>
        </header>
        <section class="drawer-score">
          <div>
            <span>行为净分</span>
            <strong>{{ selectedSeat.behavior_score ?? 0 }}</strong>
          </div>
          <div>
            <span>成长状态</span>
            <strong>{{ selectedSeat.growth_status ?? "形象/宠物预留" }}</strong>
          </div>
        </section>
      </aside>
    </div>
  </main>
</template>
