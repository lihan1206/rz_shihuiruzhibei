<template>
  <div class="login-wrap">
    <div class="pipe-band band-a"></div>
    <div class="pipe-band band-b"></div>
    <div class="lime-spot spot-a"></div>
    <div class="lime-spot spot-b"></div>
    <section class="login-card glass-card">
      <p class="entry-tag">生产控制入口</p>
      <h1>石灰乳制备与投加全流程管理平台</h1>
      <p class="head-note">统一接入制备、储罐、投加与台账模块</p>
      <el-form label-position="top" :model="form" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入账号" size="large" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" :loading="submitting" class="submit-btn" @click="submitLogin">
          进入系统
        </el-button>
      </el-form>
      <div class="demo-box">
        <span>管理员：admin / 123456</span>
        <span>操作员：operator / 123456</span>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import { useAuthStore } from "../../stores/auth";
import { checkSchema, z } from "../../utils/schema";

const router = useRouter();
const auth = useAuthStore();
const submitting = ref(false);
const form = reactive({
  username: "admin",
  password: "123456"
});

const schema = z.object({
  username: z.string().min(1, "请输入账号"),
  password: z.string().min(1, "请输入密码")
});

async function submitLogin() {
  if (!checkSchema(schema, form)) return;
  submitting.value = true;
  try {
    await auth.login(form);
    ElMessage.success("登录成功");
    router.push("/dashboard");
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped lang="scss">
.login-wrap {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  display: grid;
  place-items: center;
  padding: 24px;
  background: linear-gradient(160deg, rgba(222, 229, 214, 0.6), rgba(210, 216, 202, 0.85));
}

.login-card {
  width: min(500px, 100%);
  padding: 30px 30px 26px;
  border-radius: 24px;
  position: relative;
  z-index: 2;
  border: 1px solid rgba(87, 102, 82, 0.24);
}

.entry-tag {
  margin: 0;
  display: inline-flex;
  padding: 5px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.5px;
  color: #f1f5e8;
  background: linear-gradient(135deg, #4f7d2d, #395b23);
}

h1 {
  margin: 12px 0 12px;
  font-size: 31px;
  line-height: 1.35;
  color: #213617;
}

.head-note {
  margin: 0 0 20px;
  color: #607057;
  font-size: 13px;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
  border-radius: 12px;
}

.demo-box {
  margin-top: 18px;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px dashed rgba(90, 106, 86, 0.34);
  background: rgba(241, 246, 233, 0.62);
  display: grid;
  gap: 6px;
}

.demo-box span {
  color: #5f6e57;
  font-size: 12px;
}

.pipe-band,
.lime-spot {
  position: absolute;
  pointer-events: none;
}

.pipe-band {
  border-radius: 999px;
  background: linear-gradient(90deg, rgba(95, 111, 89, 0.72), rgba(95, 111, 89, 0.18));
  box-shadow: inset 1px 0 0 rgba(255, 255, 255, 0.45);
}

.band-a {
  left: -120px;
  top: 72px;
  width: 340px;
  height: 18px;
  transform: rotate(-18deg);
}

.band-b {
  right: -130px;
  bottom: 80px;
  width: 360px;
  height: 20px;
  transform: rotate(17deg);
}

.lime-spot {
  border-radius: 50%;
  filter: blur(8px);
}

.spot-a {
  width: 260px;
  height: 260px;
  left: -70px;
  top: -50px;
  background: rgba(153, 183, 100, 0.25);
}

.spot-b {
  width: 220px;
  height: 220px;
  right: -30px;
  bottom: -50px;
  background: rgba(198, 212, 152, 0.24);
}
</style>
