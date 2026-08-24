import type { RouteRecordRaw } from "vue-router";

const LoginPage = () => import("../features/auth/LoginPage.vue");
const AdminHome = () => import("../features/admin/AdminHome.vue");
const ClassDashboard = () => import("../features/dashboard/ClassDashboard.vue");
const TeacherHome = () => import("../features/teacher/TeacherHome.vue");
const TeacherClassPage = () => import("../features/teacher/TeacherClassPage.vue");
const ParentHome = () => import("../features/parent/ParentHome.vue");

export const routes: RouteRecordRaw[] = [
  { path: "/", redirect: "/login" },
  { path: "/login", component: LoginPage },
  { path: "/admin", component: AdminHome },
  { path: "/dashboard/classes/:classId", component: ClassDashboard },
  { path: "/teacher", component: TeacherHome },
  { path: "/teacher/classes/:classId", component: TeacherClassPage },
  { path: "/parent", component: ParentHome }
];
