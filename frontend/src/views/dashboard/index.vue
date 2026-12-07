<template>
  <div class="page dashboard" v-loading="loading">
    <div class="kpi-grid">
      <div class="stat-card" style="--tone: linear-gradient(135deg, #6366f1, #4f46e5); --tone-shadow: rgba(79, 70, 229, 0.65); --glow: radial-gradient(circle, rgba(99, 102, 241, 0.14), transparent 68%);">
        <div class="stat-icon"><el-icon :size="21"><User /></el-icon></div>
        <div class="stat-body">
          <div class="stat-label">客户总数</div>
          <div class="stat-value">{{ kpi.customerTotal || 0 }}</div>
          <div class="stat-foot">
            <span class="trend-up">+{{ kpi.customerNewMonth || 0 }}</span> 本月新增
          </div>
        </div>
      </div>
      <div class="stat-card" style="--tone: linear-gradient(135deg, #0ea5e9, #06b6d4); --tone-shadow: rgba(8, 145, 178, 0.6); --glow: radial-gradient(circle, rgba(6, 182, 212, 0.14), transparent 68%);">
        <div class="stat-icon"><el-icon :size="21"><Aim /></el-icon></div>
        <div class="stat-body">
          <div class="stat-label">线索池</div>
          <div class="stat-value">{{ kpi.leadTotal || 0 }}</div>
          <div class="stat-foot"><span class="trend-up">{{ kpi.leadFollowing || 0 }}</span> 条线索跟进中</div>
        </div>
      </div>
      <div class="stat-card" style="--tone: linear-gradient(135deg, #8b5cf6, #6366f1); --tone-shadow: rgba(124, 58, 237, 0.6); --glow: radial-gradient(circle, rgba(139, 92, 246, 0.14), transparent 68%);">
        <div class="stat-icon"><el-icon :size="21"><DataLine /></el-icon></div>
        <div class="stat-body">
          <div class="stat-label">在途商机金额</div>
          <div class="stat-value">¥ {{ wan(kpi.opportunityOpenAmount) }}</div>
          <div class="stat-foot">赢单率 <span class="trend-up">{{ kpi.winRate || 0 }}%</span> · 赢单 {{ kpi.wonCount || 0 }} 个</div>
        </div>
      </div>
      <div class="stat-card" style="--tone: linear-gradient(135deg, #10b981, #059669); --tone-shadow: rgba(5, 150, 105, 0.6); --glow: radial-gradient(circle, rgba(16, 185, 129, 0.14), transparent 68%);">
        <div class="stat-icon"><el-icon :size="21"><Wallet /></el-icon></div>
        <div class="stat-body">
          <div class="stat-label">本月回款</div>
          <div class="stat-value">¥ {{ wan(kpi.paymentReceivedMonth) }}</div>
          <div class="stat-foot">
            待回款 {{ wan(kpi.paymentPendingAmount) }} ·
            <span :class="(kpi.paymentOverdueCount || 0) > 0 ? 'trend-down' : ''">逾期 {{ kpi.paymentOverdueCount || 0 }} 笔</span>
          </div>
        </div>
      </div>
    </div>

    <div class="chart-grid">
      <div class="card card-pad">
        <div class="section-title">
          <h3>商机阶段分布</h3>
          <span class="sub">按阶段金额与数量</span>
        </div>
        <BaseChart :option="stageOption" height="300px" />
      </div>
      <div class="card card-pad">
        <div class="section-title">
          <h3>客户来源</h3>
          <span class="sub">全部客户</span>
        </div>
        <BaseChart :option="sourceOption" height="300px" />
      </div>
    </div>

    <div class="chart-grid">
      <div class="card card-pad">
        <div class="section-title">
          <h3>销售与回款趋势</h3>
          <span class="sub">近 6 个月 · 万元</span>
        </div>
        <BaseChart :option="trendOption" height="290px" />
      </div>
      <div class="card card-pad">
        <div class="section-title">
          <h3>销售排行榜</h3>
          <span class="sub">赢单金额</span>
        </div>
        <div class="rank-list" v-if="ranking.length">
          <div v-for="(item, index) in ranking" :key="item.ownerId" class="rank-item">
            <span class="rank-no" :class="'rank-' + (index + 1)">{{ index + 1 }}</span>
            <span class="avatar sm">{{ initials(item.ownerName) }}</span>
            <div class="rank-info">
              <div class="rank-name">{{ item.ownerName }}</div>
              <div class="rank-sub">{{ item.dealCount }} 个赢单</div>
            </div>
            <div class="rank-amount">¥ {{ wan(item.wonAmount) }}</div>
          </div>
        </div>
        <el-empty v-else description="暂无赢单数据" :image-size="90" />
      </div>
    </div>

    <div class="chart-grid bottom-grid">
      <div class="card card-pad">
        <div class="section-title">
          <h3>待办跟进</h3>
          <el-button link type="primary" @click="$router.push('/followups')">全部</el-button>
        </div>
        <div v-if="todos.length" class="todo-list">
          <div v-for="item in todos" :key="item.id" class="todo-item">
            <div class="todo-date" :style="{ color: dateColor(item.nextTime) }">
              <span class="todo-day">{{ item.nextTime?.slice(5, 10) }}</span>
              <span class="todo-time">{{ item.nextTime?.slice(11, 16) }}</span>
            </div>
            <div class="todo-body">
              <div class="todo-top">
                <span class="todo-name">{{ item.customerName || item.leadName || '—' }}</span>
                <span class="pill" :style="{ background: typeOf(item.type).color + '14', color: typeOf(item.type).color }">
                  {{ typeOf(item.type).label }}
                </span>
              </div>
              <div class="todo-content">{{ item.content }}</div>
            </div>
            <span class="todo-owner">{{ item.ownerName }}</span>
          </div>
        </div>
        <el-empty v-else description="近 7 天暂无跟进计划" :image-size="90" />
      </div>

      <div class="card card-pad">
        <div class="section-title">
          <h3>最新动态</h3>
          <span class="sub">团队跟进流水</span>
        </div>
        <div v-if="recentFollowups.length" class="feed">
          <div v-for="item in recentFollowups" :key="item.id" class="feed-item">
            <span class="avatar sm" :style="{ background: typeOf(item.type).color }">{{ initials(item.ownerName) }}</span>
            <div class="feed-body">
              <div class="feed-top">
                <strong>{{ item.ownerName }}</strong>
                <span class="muted">跟进</span>
                <span class="feed-target">{{ item.customerName || item.leadName || '—' }}</span>
                <span class="feed-time">{{ relative(item.createTime) }}</span>
              </div>
              <div class="feed-content">{{ item.content }}</div>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无跟进动态" :image-size="90" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { dashboardApi } from '@/api'
import BaseChart from '@/components/BaseChart.vue'
import { STAGES, FOLLOWUP_TYPES } from '@/utils/constants'
import { dateColor, followupTypeOf, initials, relative, wan } from '@/utils/format'

const loading = ref(false)
const kpi = ref<any>({})
const funnel = ref<any[]>([])
const trend = ref<any[]>([])
const sourceDist = ref<any[]>([])
const ranking = ref<any[]>([])
const todos = ref<any[]>([])
const recentFollowups = ref<any[]>([])

const palette = ['#6366f1', '#22d3ee', '#a78bfa', '#f59e0b', '#10b981', '#f472b6', '#38bdf8', '#94a3b8']

const typeOf = (type: number) => followupTypeOf(type)

function monthLabel(value: string) {
  const parts = String(value || '').split('-')
  return parts.length > 1 ? Number(parts[1]) + '月' : value
}

const stageOption = computed(() => {
  const rows = STAGES.filter((s) => s.value <= 5).map((stage) => {
    const row = funnel.value.find((f) => f.stage === stage.value)
    return {
      name: stage.label,
      amount: Number(row?.amount || 0),
      count: Number(row?.count || 0),
      color: stage.color
    }
  })
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (items: any[]) => {
        const row = rows[items[0].dataIndex]
        return `${row.name}<br/>商机 ${row.count} 个 · ¥ ${wan(row.amount)}`
      }
    },
    grid: { left: 6, right: 74, top: 8, bottom: 4, containLabel: true },
    xAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: '#f1f5f9' } },
      axisLabel: { color: '#94a3b8', formatter: (v: number) => (v ? v + ' 万' : '0') }
    },
    yAxis: {
      type: 'category',
      inverse: true,
      data: rows.map((r) => r.name),
      axisTick: { show: false },
      axisLine: { show: false },
      axisLabel: { color: '#475569', fontSize: 12.5, fontWeight: 500 }
    },
    series: [
      {
        type: 'bar',
        barWidth: 22,
        showBackground: true,
        backgroundStyle: { color: '#f8fafc', borderRadius: 8 },
        itemStyle: { borderRadius: [0, 8, 8, 0] },
        label: {
          show: true,
          position: 'right',
          color: '#64748b',
          fontSize: 11.5,
          formatter: (p: any) => `${rows[p.dataIndex].count} 个`
        },
        data: rows.map((r) => ({
          value: Number((r.amount / 10000).toFixed(1)),
          itemStyle: {
            color: {
              type: 'linear',
              x: 0, y: 0, x2: 1, y2: 0,
              colorStops: [
                { offset: 0, color: r.color },
                { offset: 1, color: r.color + 'aa' }
              ]
            }
          }
        }))
      }
    ]
  }
})

const sourceOption = computed(() => ({
  color: palette,
  tooltip: { trigger: 'item', formatter: '{b}<br/>{c} 家（{d}%）' },
  legend: {
    orient: 'vertical',
    right: 4,
    top: 'middle',
    icon: 'circle',
    itemWidth: 8,
    itemHeight: 8,
    textStyle: { color: '#64748b', fontSize: 11.5 }
  },
  series: [
    {
      type: 'pie',
      radius: ['48%', '72%'],
      center: ['36%', '52%'],
      avoidLabelOverlap: true,
      itemStyle: { borderColor: '#fff', borderWidth: 3, borderRadius: 6 },
      label: { show: false },
      data: sourceDist.value
    }
  ]
}))

const trendOption = computed(() => ({
  color: ['#6366f1', '#06b6d4'],
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' },
    formatter: (items: any[]) => {
      const title = items[0]?.axisValue || ''
      const lines = items.map((i) => `${i.marker}${i.seriesName}：¥ ${wan(Number(i.value) * 10000)}`)
      return [title, ...lines].join('<br/>')
    }
  },
  legend: { right: 0, top: 0, icon: 'roundRect', itemWidth: 10, itemHeight: 10, textStyle: { color: '#64748b' } },
  grid: { left: 8, right: 8, top: 38, bottom: 4, containLabel: true },
  xAxis: {
    type: 'category',
    data: trend.value.map((t) => monthLabel(t.month)),
    axisLine: { lineStyle: { color: '#e2e8f0' } },
    axisTick: { show: false },
    axisLabel: { color: '#94a3b8' }
  },
  yAxis: {
    type: 'value',
    name: '万元',
    nameTextStyle: { color: '#94a3b8', fontSize: 10 },
    splitLine: { lineStyle: { color: '#f1f5f9' } },
    axisLabel: { color: '#94a3b8' }
  },
  series: [
    {
      name: '赢单金额',
      type: 'bar',
      barWidth: 18,
      itemStyle: {
        borderRadius: [6, 6, 0, 0],
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: '#818cf8' },
            { offset: 1, color: '#4f46e5' }
          ]
        }
      },
      data: trend.value.map((t) => Number(t.wonAmount || 0) / 10000)
    },
    {
      name: '实收回款',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 7,
      lineStyle: { width: 3, color: '#06b6d4' },
      itemStyle: { color: '#06b6d4', borderColor: '#fff', borderWidth: 2 },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(6, 182, 212, 0.18)' },
            { offset: 1, color: 'rgba(6, 182, 212, 0)' }
          ]
        }
      },
      data: trend.value.map((t) => Number(t.receivedAmount || 0) / 10000)
    }
  ]
}))

async function load() {
  loading.value = true
  try {
    const res: any = await dashboardApi.overview()
    const data = res.data || {}
    kpi.value = data.kpi || {}
    funnel.value = data.funnel || []
    trend.value = data.trend || []
    sourceDist.value = data.sourceDist || []
    ranking.value = data.ranking || []
    todos.value = data.todos || []
    recentFollowups.value = data.recentFollowups || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.chart-grid {
  display: grid;
  grid-template-columns: 1.7fr 1fr;
  gap: 16px;
}

.bottom-grid {
  grid-template-columns: 1.35fr 1fr;
  align-items: stretch;
}

.rank-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-top: 4px;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 10px;
  border-radius: 12px;
  transition: background 0.18s ease;
}

.rank-item:hover {
  background: #f8faff;
}

.rank-no {
  width: 22px;
  height: 22px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 7px;
  font-size: 11px;
  font-weight: 700;
  color: #64748b;
  background: #f1f5f9;
}

.rank-1 {
  color: #92400e;
  background: linear-gradient(135deg, #fde68a, #fbbf24);
}

.rank-2 {
  color: #334155;
  background: linear-gradient(135deg, #e2e8f0, #cbd5e1);
}

.rank-3 {
  color: #9a3412;
  background: linear-gradient(135deg, #fed7aa, #fdba74);
}

.rank-info {
  flex: 1;
  min-width: 0;
}

.rank-name {
  font-size: 13px;
  font-weight: 650;
  color: #334155;
}

.rank-sub {
  font-size: 10.5px;
  color: var(--muted-2);
}

.rank-amount {
  font-size: 13px;
  font-weight: 700;
  color: var(--brand-2);
}

.todo-list {
  display: flex;
  flex-direction: column;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  border-bottom: 1px dashed #eef1f7;
}

.todo-item:last-child {
  border-bottom: none;
}

.todo-date {
  width: 46px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 1px;
  padding: 5px 0;
  border-radius: 9px;
  background: #f8fafc;
}

.todo-day {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.2px;
}

.todo-time {
  font-size: 9.5px;
  color: var(--muted-2);
}

.todo-body {
  flex: 1;
  min-width: 0;
}

.todo-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.todo-name {
  font-size: 13px;
  font-weight: 650;
  color: #334155;
}

.todo-content {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.todo-owner {
  flex-shrink: 0;
  font-size: 11px;
  color: var(--muted-2);
}

.feed {
  display: flex;
  flex-direction: column;
  gap: 14px;
  padding-top: 2px;
}

.feed-item {
  display: flex;
  gap: 11px;
}

.feed-body {
  flex: 1;
  min-width: 0;
  padding-bottom: 12px;
  border-bottom: 1px dashed #eef1f7;
}

.feed-item:last-child .feed-body {
  border-bottom: none;
  padding-bottom: 0;
}

.feed-top {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #334155;
  flex-wrap: wrap;
}

.feed-top strong {
  font-weight: 650;
}

.feed-target {
  color: var(--brand-2);
  font-weight: 550;
}

.feed-time {
  margin-left: auto;
  font-size: 10.5px;
  color: var(--muted-2);
}

.feed-content {
  margin-top: 3px;
  font-size: 11.5px;
  line-height: 1.6;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

@media (max-width: 1240px) {
  .kpi-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 680px) {
  .kpi-grid {
    grid-template-columns: 1fr;
  }
}
</style>