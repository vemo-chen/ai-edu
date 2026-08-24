<script setup lang="ts">
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { logout } from "../../api/auth";
import { apiGet } from "../../api/http";
import mascotUrl from "../../assets/jiujiu-mascot.png";

type ClassItem = {
  id: number;
  name: string;
  grade_name: string;
  school_name: string;
};

const classes = ref<ClassItem[]>([]);
const router = useRouter();
const loading = ref(true);
const error = ref("");
const teachers = ["王老师", "李老师", "陈老师", "赵老师"];
const roomNames = ["东楼 301", "东楼 302", "西楼 201", "西楼 202"];

function classCode(item: ClassItem, index: number) {
  const grade = item.grade_name.replace(/[^\d一二三四五六]/g, "") || String(index + 1);
  return `${grade}${String.fromCharCode(65 + index)}`;
}

function teacherName(index: number) {
  return teachers[index % teachers.length];
}

function roomName(index: number) {
  return roomNames[index % roomNames.length];
}

onMounted(async () => {
  try {
    classes.value = await apiGet<ClassItem[]>("/classes");
  } catch (caught) {
    error.value = caught instanceof Error ? caught.message : "加载失败";
  } finally {
    loading.value = false;
  }
});
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="admin-brand">
        <div class="admin-mascot">
          <img :src="mascotUrl" alt="" />
        </div>
        <strong>Happy Campus</strong>
        <span>学校管理门户</span>
      </div>

      <nav class="admin-nav">
        <a href="#"><span>⌂</span>首页</a>
        <a class="active" href="#"><span>▣</span>班级管理</a>
        <a href="#"><span>★</span>成长成就</a>
        <a href="#"><span>◷</span>校历通知</a>
        <a href="#"><span>☷</span>教职员工</a>
      </nav>

      <div class="admin-sidebar-foot">
        <button class="admin-primary-btn" type="button"><span>＋</span>新增评价</button>
        <a href="#"><span>?</span>帮助</a>
        <button class="admin-link-button logout-action" type="button" @click="logout(router)"><span>↩</span>退出登录</button>
      </div>
    </aside>

    <header class="admin-mobile-top">
      <button type="button">☰</button>
      <strong>Happy Campus</strong>
      <button type="button">●</button>
    </header>

    <main class="admin-main">
      <section class="admin-page-head">
        <div>
          <div class="admin-title-row">
            <span class="admin-title-icon">▣</span>
            <h1>班级管理</h1>
          </div>
          <p>管理学校班级，分配老师，并查看学生容量与班级状态。</p>
        </div>
        <div class="admin-actions">
          <label class="admin-search">
            <span>⌕</span>
            <input placeholder="搜索班级..." />
          </label>
          <button class="admin-primary-btn" type="button"><span>＋</span>新建班级</button>
          <RouterLink class="admin-outline-btn" to="/dashboard/classes/1">打开班级大屏</RouterLink>
        </div>
      </section>

      <section class="admin-filters" aria-label="年级筛选">
        <button class="active" type="button">全部班级</button>
        <button type="button">一年级</button>
        <button type="button">二年级</button>
        <button type="button">三年级</button>
        <button type="button">四年级</button>
      </section>

      <section class="admin-class-section">
        <p v-if="loading" class="muted">正在加载班级数据...</p>
        <p v-else-if="error" class="error-text">{{ error }}</p>
        <div v-else class="admin-class-list">
          <RouterLink
            v-for="(item, index) in classes"
            :key="item.id"
            class="admin-class-card"
            :to="`/dashboard/classes/${item.id}`"
          >
            <span class="admin-class-stripe" :class="{ warm: index % 2 === 1 }"></span>
            <div class="admin-class-code" :class="{ warm: index % 2 === 1 }">{{ classCode(item, index) }}</div>
            <div class="admin-class-info">
              <h2>
                {{ item.name }}
                <span><i></i>启用中</span>
              </h2>
              <p><span>⌂</span>{{ item.school_name }} · {{ roomName(index) }}</p>
            </div>
            <div class="admin-class-meta">
              <div class="admin-teacher">
                <span class="admin-teacher-avatar">{{ teacherName(index).slice(0, 1) }}</span>
                <div>
                  <strong>{{ teacherName(index) }}</strong>
                  <small>班主任</small>
                </div>
              </div>
              <div class="admin-capacity">
                <strong>{{ 22 + (index % 4) }} / 25</strong>
                <small>学生</small>
              </div>
              <div class="admin-card-actions">
                <button type="button" @click.prevent>✎</button>
                <button type="button" @click.prevent>⋯</button>
              </div>
            </div>
          </RouterLink>
        </div>
      </section>

      <nav class="admin-bottom-nav">
        <a href="#"><span>⌂</span>首页</a>
        <a class="active" href="#"><span>▣</span>班级</a>
        <a href="#"><span>★</span>奖励</a>
        <a href="#"><span>◷</span>校历</a>
      </nav>
    </main>
  </div>
</template>
