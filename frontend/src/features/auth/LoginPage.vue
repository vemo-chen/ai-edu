<script setup lang="ts">
import { ref } from "vue";
import { useRouter } from "vue-router";
import flowerMascotUrl from "../../assets/flower-mascot.png";
import jiujiuMascotUrl from "../../assets/jiujiu-mascot.png";
import { apiPost } from "../../api/http";

type LoginResponse = {
  userId: number;
  role: string;
  name: string;
  token: string;
};

const router = useRouter();
const username = ref("admin");
const password = ref("admin");
const showPassword = ref(false);
const remember = ref(true);
const submitting = ref(false);
const error = ref("");

async function submitLogin() {
  error.value = "";
  submitting.value = true;
  try {
    const auth = await apiPost<LoginResponse>("/auth/login", {
      username: username.value,
      password: password.value
    });
    window.localStorage.setItem("ai_edu_auth", JSON.stringify({ ...auth, remember: remember.value }));
    await router.push("/dashboard/classes/1");
  } catch (caught) {
    error.value = caught instanceof Error ? caught.message : "登录失败";
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <main class="login-shell">
    <div class="login-pattern" aria-hidden="true"></div>
    <div class="login-glow login-glow-left" aria-hidden="true"></div>
    <div class="login-glow login-glow-right" aria-hidden="true"></div>

    <section class="login-hero">
      <div class="brand-lockup">
        <div class="brand-mark">⌂</div>
        <strong>Happy Campus</strong>
      </div>
      <span class="floating-symbol floating-symbol-book">◇</span>
      <span class="floating-symbol floating-symbol-star">✦</span>
      <span class="floating-symbol floating-symbol-cap">⌂</span>
      <span class="floating-symbol floating-symbol-medal">◎</span>
      <h1>让每一颗<em>星星</em>被看见</h1>
      <p>面向学校、班级、老师与家长的学生成长评价系统。</p>
      <div class="mascot-card" aria-hidden="true">
        <img class="login-mascot login-mascot-blue" :src="jiujiuMascotUrl" alt="" />
        <img class="login-mascot login-mascot-flower" :src="flowerMascotUrl" alt="" />
      </div>
    </section>

    <section class="login-card">
      <div class="login-card-head">
        <h2>欢迎回来</h2>
        <p>登录后进入班级大屏</p>
      </div>

      <form class="login-form" @submit.prevent="submitLogin">
        <label>
          登录账号
          <span class="input-shell">
            <span>@</span>
            <input v-model="username" name="username" autocomplete="username" placeholder="请输入账号" />
          </span>
        </label>

        <label>
          <span class="label-row">
            登录密码
            <button type="button">忘记密码？</button>
          </span>
          <span class="input-shell">
            <span>▣</span>
            <input
              v-model="password"
              name="password"
              autocomplete="current-password"
              placeholder="admin"
              :type="showPassword ? 'text' : 'password'"
            />
            <button type="button" @click="showPassword = !showPassword">{{ showPassword ? "隐藏" : "显示" }}</button>
          </span>
        </label>

        <label class="remember-row">
          <input v-model="remember" type="checkbox" />
          记住登录状态
        </label>

        <p v-if="error" class="error-text">{{ error }}</p>

        <button class="login-submit" type="submit" :disabled="submitting">
          {{ submitting ? "登录中..." : "登录" }}
          <span>→</span>
        </button>
      </form>
    </section>
  </main>
</template>
