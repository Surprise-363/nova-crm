<template>
  <div class="page follow-layout">
    <div class="card card-pad main-card">
      <div class="toolbar">
        <el-select v-model="filters.type" placeholder="跟进方式" clearable style="width: 140px" @change="search">
          <el-option v-for="t in FOLLOWUP_TYPES" :key="t.value" :label="t.label" :value="t.value" />
        </el-select>
        <el-tag v-if="!allScope" effect="plain" type="info">仅显示我的跟进记录</el-tag>
        <span class="spacer"></span>
        <el-button v-perm="'crm:followup:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 记录跟进
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="跟进对象" min-width="180">
          <template #default="{ row }">
            <div class="target-cell">
              <span class="target-icon" :style="{ background: typeOf(row.type).color + '16', color: typeOf(row.type).color }">
                <el-icon><component :is="typeOf(row.type).icon" /></el-icon>
              </span>
              <div>
                <div class="target-name">
                  <span v-if="row.customerId" class="name-link" @click="$router.push(`/customers/${row.customerId}`)">
                    {{ row.customerName }}
                  </span>
                  <span v-else>线索 · {{ row.leadName }}</span>
                </div>
                <div class="muted" style="font-size: 11px">{{ typeOf(row.type).label }}跟进 · {{ relative(row.createTime) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="跟进内容" min-width="260" show-overflow-tooltip />
        <el-table-column label="下次跟进" width="135">
          <template #default="{ row }">
            <span v-if="row.nextTime" :style="{ color: dateColor(row.nextTime) }">{{ dt(row.nextTime) }}</span>
            <span v-else class="muted">未设置</span>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="跟进人" width="82" />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'crm:followup:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'crm:followup:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无跟进记录" :image-size="100" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <div class="card card-pad agenda-card">
      <div class="section-title">
        <h3>待办日程</h3>
        <span class="sub">未来 14 天</span>
      </div>
      <div v-if="agenda.length" class="agenda-list">
        <div v-for="item in agenda" :key="item.id" class="agenda-item">
          <div class="agenda-date" :style="{ borderColor: dateColor(item.nextTime) }">
            <span class="agenda-day" :style="{ color: dateColor(item.nextTime) }">{{ agendaDay(item.nextTime) }}</span>
            <span class="agenda-time">{{ item.nextTime?.slice(11, 16) }}</span>
          </div>
          <div class="agenda-body">
            <div class="agenda-top">
              <span class="agenda-target">{{ item.customerName || item.leadName }}</span>
              <span class="pill" :style="{ background: typeOf(item.type).color + '14', color: typeOf(item.type).color }">
                {{ typeOf(item.type).label }}
              </span>
            </div>
            <div class="agenda-content">{{ item.content }}</div>
            <div class="agenda-owner">{{ item.ownerName }}</div>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无待办日程" :image-size="90" />
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑跟进' : '记录跟进'" width="560px" destroy-on-close>
      <el-form label-width="82px">
        <el-form-item label="跟进对象">
          <el-radio-group v-model="targetType" :disabled="!!editing">
            <el-radio-button value="customer">客户</el-radio-button>
            <el-radio-button value="lead">线索</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="targetType === 'customer'" label="选择客户" required>
          <el-select v-model="form.customerId" placeholder="搜索客户" filterable style="width: 100%">
            <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-else label="选择线索" required>
          <el-select v-model="form.leadId" placeholder="搜索线索" filterable style="width: 100%">
            <el-option v-for="l in leadOptions" :key="l.id"
                       :label="`${l.name}${l.company ? ' · ' + l.company : ''}`" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="跟进方式">
          <el-radio-group v-model="form.type">
            <el-radio-button v-for="t in FOLLOWUP_TYPES" :key="t.value" :value="t.value">{{ t.label }}</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="跟进内容" required>
          <el-input v-model="form.content" type="textarea" :rows="4" maxlength="1000" show-word-limit
                    placeholder="沟通要点、客户反馈、下一步计划..." />
        </el-form-item>
        <el-form-item label="下次跟进">
          <el-date-picker v-model="form.nextTime" type="datetime" placeholder="可选"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { customerApi, followupApi, leadApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { FOLLOWUP_TYPES } from '@/utils/constants'
import { dateColor, dt, followupTypeOf, relative } from '@/utils/format'

const store = useUserStore()
const allScope = computed(() => store.role?.dataScope === 1)

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const agenda = ref<any[]>([])
const customerOptions = ref<any[]>([])
const leadOptions = ref<any[]>([])
const filters = reactive({ type: undefined as number | undefined })
const query = reactive({ page: 1, size: 10 })

const dialogVisible = ref(false)
const editing = ref<any>(null)
const targetType = ref<'customer' | 'lead'>('customer')
const form = reactive<any>({})

const typeOf = (type: number) => followupTypeOf(type)

function agendaDay(value?: string) {
  if (!value) return '—'
  const date = value.slice(5, 10)
  return date
}

async function load() {
  loading.value = true
  try {
    const res: any = await followupApi.page({ ...query, ...filters })
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadAgenda() {
  const res: any = await followupApi.agenda(14)
  agenda.value = res.data || []
}

function search() {
  query.page = 1
  load()
}

function openCreate() {
  editing.value = null
  targetType.value = 'customer'
  Object.assign(form, { customerId: undefined, leadId: undefined, type: 1, content: '', nextTime: null })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  targetType.value = row.customerId ? 'customer' : 'lead'
  Object.assign(form, {
    customerId: row.customerId, leadId: row.leadId, type: row.type,
    content: row.content, nextTime: row.nextTime
  })
  dialogVisible.value = true
}

async function save() {
  const targetId = targetType.value === 'customer' ? form.customerId : form.leadId
  if (!targetId) {
    ElMessage.warning(targetType.value === 'customer' ? '请选择客户' : '请选择线索')
    return
  }
  if (!form.content) {
    ElMessage.warning('请填写跟进内容')
    return
  }
  const payload = {
    customerId: targetType.value === 'customer' ? form.customerId : null,
    leadId: targetType.value === 'lead' ? form.leadId : null,
    type: form.type,
    content: form.content,
    nextTime: form.nextTime
  }
  saving.value = true
  try {
    if (editing.value) {
      await followupApi.update(editing.value.id, payload)
      ElMessage.success('跟进已更新')
    } else {
      await followupApi.create(payload)
      ElMessage.success('跟进已记录')
    }
    dialogVisible.value = false
    load()
    loadAgenda()
  } finally {
    saving.value = false
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除这条跟进记录吗？', '删除跟进', { type: 'warning' })
  await followupApi.remove(row.id)
  ElMessage.success('已删除')
  load()
  loadAgenda()
}

onMounted(async () => {
  load()
  loadAgenda()
  try {
    const [customerRes, leadRes]: any[] = await Promise.all([
      customerApi.options(),
      leadApi.page({ page: 1, size: 500 })
    ])
    customerOptions.value = customerRes.data || []
    leadOptions.value = leadRes.data.records || []
  } catch {
    // options are optional for the page
  }
})
</script>

<style scoped>
.follow-layout {
  display: grid;
  grid-template-columns: 1.8fr 1fr;
  gap: 16px;
  align-items: start;
}

.target-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.target-icon {
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
}

.target-name {
  font-weight: 600;
  color: #334155;
  font-size: 13px;
}

.agenda-card {
  position: sticky;
  top: 0;
}

.agenda-list {
  display: flex;
  flex-direction: column;
  max-height: 640px;
  overflow-y: auto;
  padding-right: 2px;
}

.agenda-item {
  display: flex;
  gap: 12px;
  padding: 11px 2px;
  border-bottom: 1px dashed #eef1f7;
}

.agenda-item:last-child {
  border-bottom: none;
}

.agenda-date {
  width: 52px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  padding: 4px 0;
  border-left: 3px solid;
  border-radius: 4px;
  background: #f8fafc;
}

.agenda-day {
  font-size: 12px;
  font-weight: 700;
}

.agenda-time {
  font-size: 9.5px;
  color: var(--muted-2);
}

.agenda-body {
  min-width: 0;
  flex: 1;
}

.agenda-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.agenda-target {
  font-size: 12.5px;
  font-weight: 650;
  color: #334155;
}

.agenda-content {
  margin-top: 3px;
  font-size: 11.5px;
  line-height: 1.6;
  color: var(--muted);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.agenda-owner {
  margin-top: 3px;
  font-size: 10.5px;
  color: var(--muted-2);
}

@media (max-width: 1180px) {
  .follow-layout {
    grid-template-columns: 1fr;
  }

  .agenda-card {
    position: static;
  }
}
</style>