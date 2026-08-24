import { createApp } from "vue";
import { createRouter, createWebHistory } from "vue-router";
import "./styles/global.css";
import App from "./app/App.vue";
import { routes } from "./app/routes";

const router = createRouter({
  history: createWebHistory(),
  routes
});

createApp(App).use(router).mount("#app");
