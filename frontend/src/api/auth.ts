import type { Router } from "vue-router";

export function logout(router: Router) {
  window.localStorage.removeItem("ai_edu_auth");
  return router.push("/login");
}
