<template>
  <div class="shell-wrap">
    <aside class="side-bar glass-card" :class="{ show: drawerOpen }">
      <div class="pipe-track"></div>
      <div class="brand-box">
        <div class="dot">L</div>
        <div>
          <strong>石灰乳制备与投加全流程管理平台</strong>
          <span>{{ auth.profile?.displayName }} · {{ roleText }}</span>
          <p class="brand-flow">制备流程 · 储罐管理 · 投加执行</p>
        </div>
      </div>
      <nav class="nav-box">
        <router-link
          v-for="item in menus"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          active-class="active"
          @click="drawerOpen = false"
        >
          <span class="nav-dot"></span>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>
      <el-button plain class="quit-btn" @click="auth.logout">退出登录</el-button>
    </aside>

    <main class="main-panel">
      <header class="top-bar">
        <div class="head-left">
          <el-button class="menu-btn" @click="drawerOpen = !drawerOpen">导航</el-button>
          <div class="top-title">{{ route.meta.title || "总览看板" }}</div>
        </div>
        <div class="head-right">
          <div class="run-pill">
            <span class="run-dot"></span>
            运行中
          </div>
          <div class="user-pill">{{ auth.profile?.displayName }}</div>
        </div>
      </header>
      <section class="content-area">
        <router-view />
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, ref } from "vue";
import { useRoute } from "vue-router";
import { useAuthStore } from "../stores/auth";
import { roleLabel } from "../utils/format";

const route = useRoute();
const auth = useAuthStore();
const drawerOpen = ref(false);

const roleText = computed(() => roleLabel(auth.profile?.role));
const menus = computed(() =>
  [
    { path: "/dashboard", label: "总览看板" },
    { path: "/materials", label: "原料管理" },
    { path: "/prepare", label: "制备管理" },
    { path: "/tanks", label: "储罐管理" },
    { path: "/addition", label: "投加管理" },
    { path: "/report", label: "报表查询" },
    auth.isAdmin ? { path: "/users", label: "用户权限" } : null
  ].filter(Boolean)
);
</script>

<style scoped lang="scss">
.shell-wrap {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 296px 1fr;
  gap: 16px;
  padding: 16px;
}

.side-bar {
  border-radius: 24px;
  padding: 20px 16px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  position: sticky;
  top: 16px;
  height: calc(100vh - 32px);
  background: linear-gradient(180deg, rgba(236, 242, 232, 0.96), rgba(225, 233, 220, 0.92));
}

.pipe-track {
  position: absolute;
  left: 8px;
  top: 14px;
  bottom: 14px;
  width: 6px;
  border-radius: 999px;
  background: linear-gradient(180deg, rgba(94, 113, 91, 0.86), rgba(77, 96, 75, 0.2));
  box-shadow: inset 1px 0 0 rgba(255, 255, 255, 0.4);
}

.brand-box {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 14px 14px 13px;
  border-radius: 18px;
  border: 1px solid rgba(85, 103, 81, 0.24);
  background: linear-gradient(145deg, rgba(206, 222, 192, 0.76), rgba(226, 233, 210, 0.72));
}

.dot {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: grid;
  place-items: center;
  font-weight: 700;
  color: #f6f8ef;
  font-size: 14px;
  background: linear-gradient(135deg, var(--rz-main), var(--rz-warm));
  box-shadow: 0 6px 14px rgba(58, 82, 44, 0.25);
}

strong {
  display: block;
  font-size: 17px;
  line-height: 1.35;
}

span {
  display: block;
  margin-top: 4px;
  color: var(--rz-sub);
  font-size: 13px;
}

.brand-flow {
  margin: 4px 0 0;
  font-size: 12px;
  color: #5f6f53;
}

.nav-box {
  display: grid;
  gap: 8px;
}

.nav-item {
  padding: 12px 14px;
  border-radius: 14px;
  color: var(--rz-sub);
  border: 1px solid rgba(83, 99, 80, 0.16);
  background: rgba(242, 246, 236, 0.56);
  transition: all 0.22s ease;
  display: flex;
  align-items: center;
  gap: 10px;
}

.nav-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: rgba(93, 115, 82, 0.55);
}

.nav-item:hover,
.nav-item.active {
  color: #213816;
  background: linear-gradient(135deg, rgba(175, 197, 145, 0.28), rgba(221, 232, 201, 0.42));
  border-color: rgba(69, 96, 42, 0.28);
  transform: translateX(4px);
}

.nav-item.active .nav-dot {
  background: #486f2e;
  box-shadow: 0 0 0 4px rgba(84, 120, 52, 0.18);
}

.quit-btn {
  margin-top: auto;
  border-radius: 14px;
}

.main-panel {
  min-width: 0;
  padding: 4px 0 0;
}

.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 12px;
  padding: 14px 16px;
  border-radius: 16px;
  border: 1px solid rgba(91, 106, 86, 0.28);
  background: linear-gradient(180deg, rgba(243, 247, 236, 0.74), rgba(230, 236, 224, 0.74));
}

.head-left,
.head-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.menu-btn {
  display: none;
  border-radius: 12px;
}

.top-title {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: 1px;
}

.run-pill {
  padding: 8px 12px;
  border-radius: 999px;
  border: 1px solid rgba(57, 114, 63, 0.3);
  color: #2f5f31;
  background: rgba(219, 238, 217, 0.72);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.run-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #3d9a44;
  box-shadow: 0 0 0 4px rgba(80, 150, 68, 0.22);
}

.user-pill {
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(245, 248, 239, 0.88);
  border: 1px solid rgba(91, 106, 86, 0.32);
}

.content-area {
  display: grid;
  gap: 18px;
}

@media (max-width: 960px) {
  .shell-wrap {
    grid-template-columns: 1fr;
    padding: 12px;
  }

  .menu-btn {
    display: inline-flex;
  }

  .side-bar {
    position: fixed;
    inset: 16px auto 16px 16px;
    width: min(296px, calc(100vw - 32px));
    z-index: 20;
    transform: translateX(-120%);
    transition: transform 0.25s ease;
    height: auto;
  }

  .side-bar.show {
    transform: translateX(0);
  }

  .top-bar {
    flex-direction: column;
    align-items: flex-start;
  }

  .head-right {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
