<script setup lang="ts">
defineProps<{
  pendingCount: number;
  ranking: Array<{ student_id: number; student_name: string; behavior_score: number }>;
}>();
</script>

<template>
  <aside class="dashboard-side">
    <section class="surface-panel activity-feed">
      <h2><span class="section-symbol">☰</span>动态消息</h2>
      <div class="feed-list">
        <article class="feed-bubble">
          <span class="feed-icon reward">★</span>
          <div>
            <strong>{{ ranking[0]?.student_name ?? "同学" }} 获得一枚晨读徽章</strong>
            <p>刚刚</p>
          </div>
        </article>
        <article class="feed-bubble">
          <span class="feed-icon warn">!</span>
          <div>
            <strong>还有 {{ pendingCount }} 条跨班记录待确认</strong>
            <p>5 分钟前</p>
          </div>
        </article>
        <article class="feed-bubble">
          <span class="feed-icon group">◎</span>
          <div>
            <strong>第二小组完成课堂任务</strong>
            <p>15 分钟前</p>
          </div>
        </article>
      </div>
    </section>

    <section class="surface-panel leaderboard-panel">
      <h2><span class="section-symbol">🏅</span>星光榜</h2>
      <ol class="ranking-list">
        <li v-for="(student, index) in ranking.slice(0, 3)" :key="student.student_id">
          <span class="rank-index">{{ index + 1 }}.</span>
          <span class="rank-avatar">{{ student.student_name.slice(0, 1) }}</span>
          <span>{{ student.student_name }}</span>
          <strong>★ {{ student.behavior_score }}</strong>
        </li>
      </ol>
    </section>
  </aside>
</template>
