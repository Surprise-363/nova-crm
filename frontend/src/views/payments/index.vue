<template>
  <div class="page">
    <div class="pay-strip">
      <div class="pay-stat">
        <span class="pay-icon tone-indigo"><el-icon><Wallet /></el-icon></span>
        <div>
          <div class="pay-label">待回款金额</div>
          <div class="pay-value">¥ {{ wan(stats.pendingAmount) }}</div>
        </div>
      </div>
      <div class="pay-stat">
        <span class="pay-icon tone-red"><el-icon><AlarmClock /></el-icon></span>
        <div>
          <div class="pay-label">逾期金额</div>
          <div class="pay-value red">¥ {{ wan(stats.overdueAmount) }}</div>
        </div>
      </div>
      <div class="pay-stat">
        <span class="pay-icon tone-green"><el-icon><CircleCheck /></el-icon></span>
        <div>
          <div class="pay-label">本月实收</div>
          <div class="pay-value green">¥ {{ wan(stats.receivedMonth) }}</div>
        </div>
      </div>
      <div class="pay-stat">
        <span class="pay-icon tone-amber"><el-icon><Warning /></el-icon></span>
        <div>
          <div class="pay-label">逾期笔数</div>
          <div class="pay-value">{{ stats.overdueCount || 0 }} <span class="unit">笔</span></div>
        </div>
      </div>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-select v-model="statusFilter" placeholder="回款状态" clearable style="width: 150px" @change="search">
          <el-option label="待回款" value="pending" />
          <el-option label="已回款" value="paid" />
          <el-option label="已逾期" value="overdue" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'crm:payment:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增回款计划
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="关联合同" min-width="260">
          <template #default="{ row }">
            <div class="contract-cell">
              <div class="contract-line">
                <span class="mono contract-no">{{ row.contractNo }}</span>
                <span class="name-link" @click="$router.push(`/customers/${row.customerId}`)">{{ row.customerName }}</span>
              </div>
              <span class="contract-name">{{ row.contractName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="计划回款" width="110">
          <template #default="{ row }">
            <span :style="{ color: row.overdue ? '#dc2626' : '#334155' }">{{ day(row.planDate) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="125">
          <template #default="{ row }"><strong class="amount">¥ {{ money(row.amount) }}</strong></template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <div class="pay-status">
              <span v-if="row.overdue" class="pill pill-red">已逾期</span>
              <span v-else-if="row.status === 2" class="pill pill-green">已回款</span>
              <span v-else class="pill pill-amber">待回款</span>
              <span v-if="row.status === 2" class="pay-date">{{ day(row.payDate) }} 到账</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 1" v-perm="'crm:payment:edit'" link type="success"
                       @click="openPaid(row)">回款</el-button>
            <el-button v-perm="'crm:payment:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'crm:payment:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无回款计划" :image-size="100" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑回款计划' : '新增回款计划'" width="540px" destroy-on-close>
      <el-form label-width="92px">
        <el-form-item label="关联合同" required>
          <el-select v-model="form.contractId" placeholder="搜索合同编号或名称" filterable style="width: 100%">
            <el-option v-for="c in contractOptions" :key="c.id"
                       :label="`${c.contractNo} · ${c.name}`" :value="c.id">
              <div class="option-row">
                <span>{{ c.contractNo }} · {{ c.name }}</span>
                <span class="muted">¥ {{ money(c.amount) }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <div class="dialog-grid">
          <el-form-item label="计划日期" required>
            <el-date-picker v-model="form.planDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="回款金额" required>
            <el-input-number v-model="form.amount" :min="0" :step="10000" controls-position="right" style="width: 100%" />
          </el-form-item>
          <el-form-item label="回款状态">
            <el-select v-model="form.status" style="width: 100%">
              <el-option label="待回款" :value="1" />
              <el-option label="已回款" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item label="回款方式">
            <el-select v-model="form.method" placeholder="可选" clearable style="width: 100%">
              <el-option v-for="m in PAYMENT_METHODS" :key="m.value" :label="m.label" :value="m.value" />
            </el-select>
          </el-form-item>
          <el-form-item v-if="form.status === 2" label="实际回款">
            <el-date-picker v-model="form.payDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="备注">
          <el-input v-model="form.remark" maxlength="255" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="paidVisible" title="标记回款" width="440px" destroy-on-close>
      <div class="paid-summary" v-if="paidRow">
        <span>{{ paidRow.contractNo }} · {{ paidRow.customerName }}</span>
        <strong>¥ {{ money(paidRow.amount) }}</strong>
      </div>
      <el-form label-width="88px" style="margin-top: 14px">
        <el-form-item label="回款日期">
          <el-date-picker v-model="paidForm.payDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="回款方式">
          <el-select v-model="paidForm.method" style="width: 100%">
            <el-option v-for="m in PAYMENT_METHODS" :key="m.value" :label="m.label" :value="m.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="paidVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="doPaid">确认回款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { contractApi, paymentApi } from '@/api'
import { PAYMENT_METHODS } from '@/utils/constants'
import { day, money, wan } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const stats = ref<any>({})
const contractOptions = ref<any[]>([])
const statusFilter = ref('')
const query = reactive({ page: 1, size: 10 })

const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive<any>({})

const paidVisible = ref(false)
const paidRow = ref<any>(null)
const paidForm = reactive<any>({})

function params() {
  const p: any = { ...query }
  if (statusFilter.value === 'pending') p.status = 1
  if (statusFilter.value === 'paid') p.status = 2
  if (statusFilter.value === 'overdue') p.overdue = true
  return p
}

async function load() {
  loading.value = true
  try {
    const res: any = await paymentApi.page(params())
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadStats() {
  const res: any = await paymentApi.stats()
  stats.value = res.data || {}
}

function search() {
  query.page = 1
  load()
}

function reset() {
  statusFilter.value = ''
  search()
}

function openCreate() {
  editing.value = null
  Object.assign(form, {
    contractId: undefined, planDate: null, amount: 0, status: 1, method: 1,
    payDate: null, remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    contractId: row.contractId, planDate: row.planDate, amount: Number(row.amount || 0),
    status: row.status, method: row.method, payDate: row.payDate, remark: row.remark
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.contractId) {
    ElMessage.warning('请选择关联合同')
    return
  }
  if (!form.planDate) {
    ElMessage.warning('请选择计划回款日期')
    return
  }
  if (!form.amount || form.amount <= 0) {
    ElMessage.warning('回款金额必须大于 0')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await paymentApi.update(editing.value.id, { ...form })
      ElMessage.success('回款计划已更新')
    } else {
      await paymentApi.create({ ...form })
      ElMessage.success('回款计划已创建')
    }
    dialogVisible.value = false
    load()
    loadStats()
  } finally {
    saving.value = false
  }
}

function openPaid(row: any) {
  paidRow.value = row
  paidForm.payDate = new Date().toISOString().slice(0, 10)
  paidForm.method = row.method || 1
  paidVisible.value = true
}

async function doPaid() {
  saving.value = true
  try {
    await paymentApi.markPaid(paidRow.value.id, { ...paidForm })
    ElMessage.success('已标记为回款')
    paidVisible.value = false
    load()
    loadStats()
  } finally {
    saving.value = false
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm('确认删除这条回款计划吗？', '删除回款计划', { type: 'warning' })
  await paymentApi.remove(row.id)
  ElMessage.success('已删除')
  load()
  loadStats()
}

onMounted(async () => {
  load()
  loadStats()
  try {
    const res: any = await contractApi.options()
    contractOptions.value = res.data || []
  } catch {
    contractOptions.value = []
  }
})
</script>

<style scoped>
.pay-strip {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.pay-stat {
  display: flex;
  align-items: center;
  gap: 13px;
  padding: 15px 18px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
  box-shadow: var(--shadow-card);
}

.pay-icon {
  width: 42px;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: #fff;
}

.tone-indigo {
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  box-shadow: 0 10px 20px -12px rgba(79, 70, 229, 0.7);
}

.tone-red {
  background: linear-gradient(135deg, #f87171, #dc2626);
  box-shadow: 0 10px 20px -12px rgba(220, 38, 38, 0.65);
}

.tone-green {
  background: linear-gradient(135deg, #34d399, #059669);
  box-shadow: 0 10px 20px -12px rgba(5, 150, 105, 0.65);
}

.tone-amber {
  background: linear-gradient(135deg, #fbbf24, #d97706);
  box-shadow: 0 10px 20px -12px rgba(217, 119, 6, 0.65);
}

.pay-label {
  font-size: 11.5px;
  color: var(--muted);
}

.pay-value {
  margin-top: 4px;
  font-size: 19px;
  font-weight: 750;
  color: #1e293b;
}

.pay-value.red {
  color: #dc2626;
}

.pay-value.green {
  color: #059669;
}

.unit {
  font-size: 12px;
  font-weight: 500;
  color: var(--muted-2);
}

.contract-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.contract-line {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.contract-line .name-link {
  flex: 1;
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.contract-no {
  font-size: 11px;
  color: #94a3b8;
  flex-shrink: 0;
}

.contract-name {
  font-size: 11.5px;
  color: var(--muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pay-status {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
}

.pay-date {
  font-size: 10px;
  color: var(--muted-2);
}

.amount {
  color: var(--brand-2);
}

.dialog-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.option-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.paid-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f8faff;
  font-size: 12.5px;
  color: #475569;
}

.paid-summary strong {
  color: var(--brand-2);
  font-size: 15px;
}

.pill-green {
  background: #ecfdf5;
  color: #059669;
}

.pill-red {
  background: #fef2f2;
  color: #dc2626;
}

.pill-amber {
  background: #fffbeb;
  color: #b45309;
}

@media (max-width: 1100px) {
  .pay-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>