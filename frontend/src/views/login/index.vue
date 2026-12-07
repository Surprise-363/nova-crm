<template>
  <div class="login-page">
    <section class="hero">
      <div class="hero-grid"></div>
      <div class="hero-glow glow-a"></div>
      <div class="hero-glow glow-b"></div>

      <header class="hero-top">
        <div class="hero-brand">
          <div class="brand-mark">
            <svg viewBox="0 0 64 64" aria-hidden="true">
              <path d="M18 44V20l14 16V20h14v24" fill="none" stroke="currentColor" stroke-width="6"
                    stroke-linecap="round" stroke-linejoin="round" />
            </svg>
          </div>
          <div>
            <div class="brand-name">Nova<span>CRM</span></div>
            <div class="brand-sub">CUSTOMER PLATFORM</div>
          </div>
        </div>
        <span class="hero-badge"><span class="dot"></span> SMART SALES WORKSPACE</span>
      </header>

      <div class="hero-main">
        <div class="eyebrow">NEXT-GEN CUSTOMER RELATIONSHIP</div>
        <h1>让每一段<br />客户关系<em>有迹可循</em></h1>
        <p class="hero-desc">
          从线索到回款，客户 360、销售漏斗、合同履约与团队权限，在一个工作台里完整闭环。
        </p>
        <div class="feature-chips">
          <span>客户档案 360</span>
          <span>商机漏斗</span>
          <span>回款预警</span>
          <span>数据权限</span>
        </div>

        <div class="mock-panel">
          <div class="mock-head">
            <span class="mock-title">Pipeline Overview</span>
            <span class="mock-live"><i></i> 实时</span>
          </div>
          <div class="mock-stats">
            <div>
              <span>在途商机</span>
              <strong>¥ 523 万</strong>
            </div>
            <div>
              <span>本月回款</span>
              <strong>¥ 121 万</strong>
            </div>
            <div>
              <span>赢单率</span>
              <strong>66.7%</strong>
            </div>
          </div>
          <div class="mock-bars">
            <span v-for="(h, i) in bars" :key="i" :style="{ height: h + '%' }"></span>
          </div>
          <div class="mock-axis">
            <span>8月</span><span>9月</span><span>10月</span><span>11月</span><span>12月</span>
          </div>
        </div>
      </div>

      <footer class="hero-foot">SPRING BOOT 3 · VUE 3 · MYSQL 8 · ECHARTS</footer>
    </section>

    <section class="form-side">
      <div class="form-card">
        <div class="form-head">
          <div class="mini-logo">N</div>
          <h2>欢迎回来</h2>
          <p>登录 NovaCRM，继续你的增长工作</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">进入工作台</el-button>
        </el-form>

        <div class="demo">
          <div class="demo-title">演示账号 · 密码均为 admin123</div>
          <div class="demo-grid">
            <button v-for="account in demoAccounts" :key="account.username" type="button" class="demo-item"
                    @click="fill(account.username)">
              <span class="demo-role">{{ account.role }}</span>
              <span class="demo-user">{{ account.username }}</span>
            </button>
          </div>
        </div>

        <div class="form-foot">© 2026 NovaCRM · Modern CRM Platform</div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const store = useUserStore()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: 'admin123' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const demoAccounts = [
  { role: '超级管理员', username: 'admin' },
  { role: '销售经理', username: 'manager' },
  { role: '销售顾问', username: 'suwanqing' },
  { role: '销售顾问', username: 'zhouzimo' }
]
const bars = [42, 58, 50, 76, 92]

function fill(username: string) {
  form.username = username
  form.password = 'admin123'
}

async function submit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await store.login({ ...form })
    ElMessage.success('登录成功，欢迎回来')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  z-index: 1;
  display: flex;
  min-height: 100vh;
  padding: 20px;
  gap: 18px;
}

/* ===== hero ===== */
.hero {
  position: relative;
  flex: 1.15;
  display: flex;
  flex-direction: column;
  padding: 30px 38px 26px;
  border-radius: 26px;
  overflow: hidden;
  color: #e8efff;
  background:
    radial-gradient(680px 420px at 88% -12%, rgba(99, 102, 241, 0.45), transparent 62%),
    radial-gradient(560px 380px at -8% 108%, rgba(6, 182, 212, 0.28), transparent 60%),
    linear-gradient(155deg, #131d36 0%, #0b1222 58%, #080e1b 100%);
  box-shadow: 0 40px 90px -40px rgba(8, 14, 27, 0.85), inset 0 1px 0 rgba(255, 255, 255, 0.07);
}

.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(148, 163, 184, 0.07) 1px, transparent 1px),
    linear-gradient(90deg, rgba(148, 163, 184, 0.07) 1px, transparent 1px);
  background-size: 46px 46px;
  mask-image: radial-gradient(ellipse 80% 68% at 40% 20%, rgba(0, 0, 0, 0.9), transparent 78%);
  -webkit-mask-image: radial-gradient(ellipse 80% 68% at 40% 20%, rgba(0, 0, 0, 0.9), transparent 78%);
}

.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
}

.glow-a {
  width: 380px;
  height: 380px;
  top: -160px;
  right: -100px;
  background: rgba(99, 102, 241, 0.35);
}

.glow-b {
  width: 320px;
  height: 320px;
  bottom: -140px;
  left: -100px;
  background: rgba(6, 182, 212, 0.2);
}

.hero-top {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.hero-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 13px;
  color: #fff;
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 55%, #06b6d4 130%);
  box-shadow: 0 14px 30px -10px rgba(79, 70, 229, 0.9), inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

.brand-mark svg {
  width: 27px;
  height: 27px;
}

.brand-name {
  font-size: 18px;
  font-weight: 800;
  letter-spacing: 0.8px;
}

.brand-name span {
  background: linear-gradient(90deg, #a5b4fc, #67e8f9);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.brand-sub {
  margin-top: 3px;
  font-size: 8.5px;
  letter-spacing: 2.8px;
  color: #617399;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 9px;
  font-weight: 600;
  letter-spacing: 1.8px;
  color: #67e8f9;
  border: 1px solid rgba(34, 211, 238, 0.24);
  background: rgba(34, 211, 238, 0.08);
}

.hero-badge .dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #22d3ee;
  box-shadow: 0 0 10px #22d3ee;
  animation: blink 2s infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.35; }
}

.hero-main {
  position: relative;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 30px 0 18px;
  max-width: 640px;
}

.eyebrow {
  font-size: 10.5px;
  letter-spacing: 4px;
  color: #7c8db3;
}

.hero-main h1 {
  margin: 16px 0 14px;
  font-size: clamp(34px, 3.4vw, 48px);
  line-height: 1.22;
  font-weight: 800;
  letter-spacing: 0.5px;
  color: #f4f7ff;
}

.hero-main h1 em {
  font-style: normal;
  background: linear-gradient(92deg, #a5b4fc 0%, #67e8f9 60%, #34d399 110%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.hero-desc {
  max-width: 460px;
  margin: 0;
  font-size: 13.5px;
  line-height: 1.85;
  color: #93a4c4;
}

.feature-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 18px;
}

.feature-chips span {
  padding: 5px 12px;
  border-radius: 999px;
  font-size: 11.5px;
  color: #b7c5e2;
  border: 1px solid rgba(148, 163, 184, 0.2);
  background: rgba(148, 163, 184, 0.07);
}

/* mock panel */
.mock-panel {
  margin-top: 30px;
  max-width: 470px;
  padding: 18px 20px 14px;
  border-radius: 18px;
  background: linear-gradient(160deg, rgba(30, 41, 66, 0.72), rgba(15, 23, 42, 0.78));
  border: 1px solid rgba(129, 140, 248, 0.2);
  backdrop-filter: blur(14px);
  box-shadow: 0 26px 60px -30px rgba(0, 0, 0, 0.85), inset 0 1px 0 rgba(255, 255, 255, 0.07);
}

.mock-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.mock-title {
  font-size: 11px;
  font-weight: 650;
  letter-spacing: 1.6px;
  text-transform: uppercase;
  color: #c7d2fe;
}

.mock-live {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 10px;
  color: #6ee7b7;
}

.mock-live i {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #34d399;
}

.mock-stats {
  display: flex;
  gap: 26px;
  margin-top: 14px;
}

.mock-stats div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.mock-stats span {
  font-size: 10px;
  color: #7c8db3;
}

.mock-stats strong {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.3px;
  color: #f1f5ff;
}

.mock-bars {
  display: flex;
  align-items: flex-end;
  gap: 14px;
  height: 84px;
  margin-top: 16px;
  padding: 0 4px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.14);
}

.mock-bars span {
  flex: 1;
  border-radius: 7px 7px 3px 3px;
  background: linear-gradient(180deg, rgba(103, 232, 249, 0.9), rgba(99, 102, 241, 0.55));
  box-shadow: 0 0 22px -6px rgba(34, 211, 238, 0.55);
  animation: grow 0.9s cubic-bezier(0.22, 1, 0.36, 1) both;
}

@keyframes grow {
  from {
    transform: scaleY(0);
    transform-origin: bottom;
  }
  to {
    transform: scaleY(1);
  }
}

.mock-axis {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  padding: 0 6px;
  font-size: 9px;
  color: #5c729c;
}

.hero-foot {
  position: relative;
  font-size: 9px;
  letter-spacing: 2.6px;
  color: #40527a;
}

/* ===== form side ===== */
.form-side {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.form-card {
  width: 420px;
  max-width: 100%;
  padding: 34px 36px 26px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid var(--line);
  box-shadow: 0 34px 80px -44px rgba(15, 23, 42, 0.35), inset 0 1px 0 #fff;
  backdrop-filter: blur(20px);
  animation: rise 0.55s cubic-bezier(0.22, 1, 0.36, 1) both;
}

@keyframes rise {
  from {
    opacity: 0;
    transform: translateY(18px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.form-head {
  text-align: left;
  margin-bottom: 24px;
}

.mini-logo {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 13px;
  font-size: 20px;
  font-weight: 800;
  color: #fff;
  background: var(--gradient-brand);
  box-shadow: 0 12px 26px -10px rgba(79, 70, 229, 0.8);
  margin-bottom: 16px;
}

.form-head h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 750;
  letter-spacing: 0.4px;
  color: #0f172a;
}

.form-head p {
  margin: 7px 0 0;
  font-size: 12.5px;
  color: var(--muted);
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 4px;
  border-radius: 12px;
  font-size: 14.5px;
  font-weight: 650;
  letter-spacing: 1px;
}

.demo {
  margin-top: 24px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
}

.demo-title {
  font-size: 11px;
  letter-spacing: 0.6px;
  color: var(--muted-2);
  margin-bottom: 10px;
}

.demo-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.demo-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
  padding: 8px 11px;
  border-radius: 10px;
  border: 1px solid var(--line);
  background: #fafbff;
  cursor: pointer;
  transition: all 0.18s ease;
  text-align: left;
}

.demo-item:hover {
  border-color: #c7d2fe;
  background: #f5f7ff;
  box-shadow: 0 8px 18px -14px rgba(79, 70, 229, 0.7);
}

.demo-role {
  font-size: 10px;
  color: var(--muted-2);
}

.demo-user {
  font-size: 12.5px;
  font-weight: 650;
  color: #334155;
  font-family: 'JetBrains Mono', Consolas, monospace;
}

.form-foot {
  margin-top: 22px;
  text-align: center;
  font-size: 10px;
  letter-spacing: 0.6px;
  color: var(--muted-2);
}

@media (max-width: 980px) {
  .login-page {
    padding: 16px;
  }

  .hero {
    display: none;
  }

  .form-side {
    padding: 0;
  }
}
</style>