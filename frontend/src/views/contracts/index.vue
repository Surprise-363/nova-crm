<template>
  <div class="page">
    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="filters.keyword" placeholder="搜索合同名称 / 编号" clearable style="width: 250px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.status" placeholder="合同状态" clearable style="width: 130px" @change="search">
          <el-option v-for="s in CONTRACT_STATUS" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-select v-model="filters.customerId" placeholder="按客户筛选" clearable filterable style="width: 210px" @change="search">
          <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'crm:contract:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增合同
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="合同" min-width="260">
          <template #default="{ row }">
            <div class="contract-cell">
              <span class="contract-icon"><el-icon><Document /></el-icon></span>
              <div class="contract-text">
                <div class="name-link" @click="openDetail(row)">{{ row.name }}</div>
                <div class="contract-sub">
                  <span class="mono">{{ row.contractNo }}</span>
                  <span class="contract-customer" @click="$router.push(`/customers/${row.customerId}`)">{{ row.customerName }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="合同金额" width="130">
          <template #default="{ row }"><strong class="amount">¥ {{ money(row.amount) }}</strong></template>
        </el-table-column>
        <el-table-column label="签约日期" width="105">
          <template #default="{ row }">{{ day(row.signDate) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="92">
          <template #default="{ row }">
            <span class="pill" :style="{ background: contractStatusOf(row.status).soft, color: contractStatusOf(row.status).color }">
              {{ contractStatusOf(row.status).label }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-perm="'crm:contract:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'crm:contract:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无合同" :image-size="100" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑合同' : '新增合同'" width="640px" destroy-on-close>
      <el-form label-width="88px">
        <el-form-item label="合同名称" required>
          <el-input v-model="form.name" maxlength="128" placeholder="如：华腾科技数字化办公平台建设合同" />
        </el-form-item>
        <el-form-item label="签约客户" required>
          <el-select v-model="form.customerId" placeholder="选择客户" filterable style="width: 100%">
            <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <div class="dialog-grid">
          <el-form-item label="合同编号">
            <el-input v-model="form.contractNo" placeholder="留空自动生成" />
          </el-form-item>
          <el-form-item label="合同金额">
            <el-input-number v-model="form.amount" :min="0" :step="10000" controls-position="right" style="width: 100%" />
          </el-form-item>
          <el-form-item label="签约日期">
            <el-date-picker v-model="form.signDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="合同状态">
            <el-select v-model="form.status" style="width: 100%">
              <el-option v-for="s in CONTRACT_STATUS" :key="s.value" :label="s.label" :value="s.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="开始日期">
            <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item v-if="allScope" label="负责人">
          <el-select v-model="form.ownerId" placeholder="默认本人" clearable style="width: 100%">
            <el-option v-for="u in owners" :key="u.id" :label="u.nickname" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="drawerVisible" :title="detail.name || '合同详情'" size="520px" destroy-on-close>
      <div v-if="detail.id" class="drawer-body">
        <div class="drawer-hero">
          <div class="drawer-amount">¥ {{ money(detail.amount) }}</div>
          <span class="pill" :style="{ background: contractStatusOf(detail.status).soft, color: contractStatusOf(detail.status).color }">
            {{ contractStatusOf(detail.status).label }}
          </span>
        </div>
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="合同编号"><span class="mono">{{ detail.contractNo }}</span></el-descriptions-item>
          <el-descriptions-item label="签约客户">{{ detail.customerName }}</el-descriptions-item>
          <el-descriptions-item label="负责人">{{ detail.ownerName }}</el-descriptions-item>
          <el-descriptions-item label="签约日期">{{ day(detail.signDate) }}</el-descriptions-item>
          <el-descriptions-item label="合同周期">{{ day(detail.startDate) }} ~ {{ day(detail.endDate) }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ detail.remark || '—' }}</el-descriptions-item>
        </el-descriptions>

        <div class="progress-block">
          <div class="progress-head">
            <span>回款进度</span>
            <span class="muted">已回款 ¥ {{ money(paidAmount) }} / {{ money(detail.amount) }}</span>
          </div>
          <el-progress :percentage="paidPercent" :stroke-width="10" :show-text="false" />
        </div>

        <div class="section-title" style="margin-top: 20px">
          <h3>回款计划</h3>
          <el-button v-perm="'crm:payment:add'" size="small" type="primary" plain @click="openPayment">新增计划</el-button>
        </div>
        <el-table :data="payments" size="small">
          <el-table-column label="计划日期" width="105">
            <template #default="{ row }">{{ day(row.planDate) }}</template>
          </el-table-column>
          <el-table-column label="金额" width="110">
            <template #default="{ row }">¥ {{ money(row.amount) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <span v-if="row.overdue" class="pill pill-red">逾期</span>
              <span v-else-if="row.status === 2" class="pill pill-green">已回款</span>
              <span v-else class="pill pill-gray">待回款</span>
            </template>
          </el-table-column>
          <el-table-column label="实际回款" width="105">
            <template #default="{ row }">{{ day(row.payDate) }}</template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无回款计划" :image-size="70" />
          </template>
        </el-table>
        <el-button link type="primary" style="margin-top: 10px" @click="$router.push('/payments')">
          前往回款管理 →
        </el-button>
      </div>
    </el-drawer>

    <el-dialog v-model="paymentVisible" title="新增回款计划" width="480px" destroy-on-close>
      <el-form label-width="90px">
        <el-form-item label="计划日期" required>
          <el-date-picker v-model="paymentForm.planDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="回款金额" required>
          <el-input-number v-model="paymentForm.amount" :min="0" :step="10000" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="回款方式">
          <el-select v-model="paymentForm.method" placeholder="可选" clearable style="width: 100%">
            <el-option v-for="m in PAYMENT_METHODS" :key="m.value" :label="m.label" :value="m.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="paymentForm.remark" maxlength="255" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="paymentVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="savePayment">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { contractApi, customerApi, paymentApi, userApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { CONTRACT_STATUS, PAYMENT_METHODS } from '@/utils/constants'
import { contractStatusOf, day, money } from '@/utils/format'

const store = useUserStore()
const allScope = computed(() => store.role?.dataScope === 1)

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const customerOptions = ref<any[]>([])
const owners = ref<any[]>([])
const filters = reactive({ keyword: '', status: undefined as number | undefined, customerId: undefined as number | undefined })
const query = reactive({ page: 1, size: 10 })

const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive<any>({})

const drawerVisible = ref(false)
const detail = ref<any>({})
const payments = ref<any[]>([])
const paymentVisible = ref(false)
const paymentForm = reactive<any>({})

const paidAmount = computed(() =>
  payments.value.filter((p) => p.status === 2).reduce((sum, p) => sum + Number(p.amount || 0), 0)
)
const paidPercent = computed(() => {
  const amount = Number(detail.value.amount || 0)
  return amount ? Math.min(100, Math.round((paidAmount.value / amount) * 100)) : 0
})

async function load() {
  loading.value = true
  try {
    const res: any = await contractApi.page({ ...query, ...filters })
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function reset() {
  filters.keyword = ''
  filters.status = undefined
  filters.customerId = undefined
  search()
}

function openCreate() {
  editing.value = null
  Object.assign(form, {
    name: '', customerId: undefined, contractNo: '', amount: 100000, signDate: null,
    startDate: null, endDate: null, status: 1, ownerId: undefined, remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    name: row.name, customerId: row.customerId, contractNo: row.contractNo, amount: Number(row.amount || 0),
    signDate: row.signDate, startDate: row.startDate, endDate: row.endDate, status: row.status,
    ownerId: row.ownerId, remark: row.remark
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写合同名称')
    return
  }
  if (!form.customerId) {
    ElMessage.warning('请选择签约客户')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await contractApi.update(editing.value.id, { ...form })
      ElMessage.success('合同已更新')
    } else {
      await contractApi.create({ ...form })
      ElMessage.success('合同已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function openDetail(row: any) {
  detail.value = row
  drawerVisible.value = true
  await loadPayments(row.id)
}

async function loadPayments(contractId: number) {
  const res: any = await paymentApi.page({ contractId, page: 1, size: 100 })
  payments.value = res.data.records || []
}

function openPayment() {
  Object.assign(paymentForm, { planDate: null, amount: Math.max(0, Number(detail.value.amount || 0) - paidAmount.value), method: 1, remark: '' })
  paymentVisible.value = true
}

async function savePayment() {
  if (!paymentForm.planDate) {
    ElMessage.warning('请选择计划回款日期')
    return
  }
  if (!paymentForm.amount || paymentForm.amount <= 0) {
    ElMessage.warning('回款金额必须大于 0')
    return
  }
  saving.value = true
  try {
    await paymentApi.create({ contractId: detail.value.id, status: 1, ...paymentForm })
    ElMessage.success('回款计划已创建')
    paymentVisible.value = false
    loadPayments(detail.value.id)
  } finally {
    saving.value = false
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除合同「${row.name}」吗？`, '删除合同', { type: 'warning' })
  await contractApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  try {
    const [customerRes, ownerRes]: any[] = await Promise.all([customerApi.options(), userApi.options()])
    customerOptions.value = customerRes.data || []
    owners.value = ownerRes.data || []
  } catch {
    // options are optional for the page
  }
})
</script>

<style scoped>
.contract-cell {
  display: flex;
  align-items: center;
  gap: 11px;
}

.contract-text {
  min-width: 0;
}

.contract-sub {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 2px;
  font-size: 11px;
  color: #94a3b8;
}

.contract-customer {
  color: var(--brand-2);
  cursor: pointer;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.contract-icon {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  color: var(--brand-2);
  background: var(--brand-soft);
}

.amount {
  color: var(--brand-2);
}

.dialog-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.drawer-body {
  padding: 0 4px;
}

.drawer-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 18px;
  margin-bottom: 16px;
  border-radius: 14px;
  background: linear-gradient(135deg, #f5f7ff, #f8fbff);
  border: 1px solid #e4e9fa;
}

.drawer-amount {
  font-size: 24px;
  font-weight: 780;
  color: var(--brand-2);
  letter-spacing: 0.3px;
}

.progress-block {
  margin-top: 18px;
}

.progress-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 12.5px;
  font-weight: 600;
  color: #334155;
}

.pill-green {
  background: #ecfdf5;
  color: #059669;
}

.pill-red {
  background: #fef2f2;
  color: #dc2626;
}

.pill-gray {
  background: #f1f5f9;
  color: #64748b;
}
</style>