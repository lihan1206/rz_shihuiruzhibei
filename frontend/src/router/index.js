import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "../stores/auth";

const routes = [
  {
    path: "/login",
    component: () => import("../views/login/LoginView.vue"),
    meta: { public: true }
  },
  {
    path: "/",
    component: () => import("../layout/ShellLayout.vue"),
    redirect: "/dashboard",
    children: [
      { path: "dashboard", component: () => import("../views/dashboard/DashboardView.vue"), meta: { title: "总览看板" } },
      { path: "materials", component: () => import("../views/materials/MaterialView.vue"), meta: { title: "原料管理" } },
      { path: "prepare", component: () => import("../views/prepare/PrepareView.vue"), meta: { title: "制备管理" } },
      { path: "tanks", component: () => import("../views/tanks/TankView.vue"), meta: { title: "储罐管理" } },
      { path: "addition", component: () => import("../views/addition/AdditionView.vue"), meta: { title: "投加管理" } },
      { path: "report", component: () => import("../views/report/ReportView.vue"), meta: { title: "报表查询" } },
      { path: "users", component: () => import("../views/users/UserView.vue"), meta: { title: "用户权限", adminOnly: true } }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach(async (to) => {
  const auth = useAuthStore();
  if (!to.meta.public && !auth.isLogin) {
    return "/login";
  }
  if (auth.isLogin && !auth.profile) {
    await auth.loadMe();
  }
  if (to.path === "/login" && auth.isLogin) {
    return "/dashboard";
  }
  if (to.meta.adminOnly && !auth.isAdmin) {
    return "/dashboard";
  }
  return true;
});

export default router;

