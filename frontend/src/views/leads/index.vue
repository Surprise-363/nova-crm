<template>
  <div class="page">
    <div class="lead-strip">
      <div v-for="s in LEAD_STATUS" :key="s.value" class="lead-stat clickable"
           :class="{ active: filters.status === s.value }"
           @click="setStatus(s.value)">
        <span class="lead-stat-dot" :style="{ background: s.color }"></span>
        <div>
          <div class="lead-stat-label">{{ s.label }}</div>
          <div class="lead-stat-value">{{ statusCount(s.value) }}</div>
        </div>
      </div>
    </div>

    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="filters.keyword" placeholder="搜索联系人 / 公司 / 电话" clearable style="width: 250px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.status" placeholder="状态" clearable style="width: 120px" @change="search">
          <el-option v-for="s in LEAD_STATUS" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-select v-model="filters.source" placeholder="来源" clearable style="width: 140px" @change="search">
          <el-option v-for="s in SOURCES" :key="s" :label="s" :value="s" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'crm:lead:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增线索
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="线索联系人" min-width="200">
          <template #default="{ row }">
            <div class="lead-cell">
              <span class="avatar sm">{{ initials(row.name) }}</span>
              <div>
                <div class="lead-name">{{ row.name }}</div>
                <div class="muted" style="font-size: 11.5px">
                  {{ row.company || '未填写公司' }}
                  <template v-if="row.convertedCustomerName">
                    · 已转化
                    <span class="name-link" @click="$router.push(`/customers/${row.convertedCustomerId}`)">
                      {{ row.convertedCustomerName }}
                    </span>
                  </template>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="125" />
        <el-table-column prop="source" label="来源" width="105" />
        <el-table-column label="状态" width="95">
          <template #default="{ row }">
            <span class="pill" :style="{ background: leadStatusOf(row.status).soft, color: leadStatusOf(row.status).color }">
              {{ leadStatusOf(row.status).label }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="ownerName" label="负责人" width="85" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'crm:lead:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 3 && row.status !== 4" v-perm="'crm:lead:convert'"
                       link type="success" @click="openConvert(row)">转化</el-button>
            <el-button v-perm="'crm:lead:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="线索池是空的，去收集一些线索吧" :image-size="100" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑线索' : '新增线索'" width="560px" destroy-on-close>
      <el-form label-width="82px">
        <el-form-item label="联系人" required>
          <el-input v-model="form.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="公司名称">
          <el-input v-model="form.company" maxlength="128" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="来源">
          <el-select v-model="form.source" placeholder="选择来源" clearable allow-create filterable style="width: 100%">
            <el-option v-for="s in SOURCES" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="新建" :value="1" />
            <el-option label="跟进中" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="allScope" label="负责人">
          <el-select v-model="form.ownerId" placeholder="默认本人" clearable style="width: 100%">
            <el-option v-for="u in owners" :key="u.id" :label="u.nickname" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="convertVisible" title="转化线索" width="500px" destroy-on-close>
      <div class="convert-tip">
        将线索「<strong>{{ converting?.name }}</strong>」转化为客户，可选择新建客户档案或关联已有客户。
      </div>
      <el-radio-group v-model="convertMode" class="convert-mode">
        <el-radio-button value="new">新建客户</el-radio-button>
        <el-radio-button value="existing">关联已有客户</el-radio-button>
      </el-radio-group>
      <el-select v-if="convertMode === 'existing'" v-model="convertCustomerId" placeholder="选择已有客户"
                 filterable style="width: 100%; margin-top: 14px">
        <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <template #footer>
        <el-button @click="convertVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" :disabled="convertMode === 'existing' && !convertCustomerId"
                   @click="doConvert">确认转化</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { customerApi, leadApi, userApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { LEAD_STATUS, SOURCES } from '@/utils/constants'
import { leadStatusOf, initials } from '@/utils/format'

const router = useRouter()
const store = useUserStore()
const allScope = computed(() => store.role?.dataScope === 1)

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const owners = ref<any[]>([])
const customerOptions = ref<any[]>([])
const filters = reactive({ keyword: '', status: undefined as number | undefined, source: '' })
const query = reactive({ page: 1, size: 10 })
const counts = ref<Record<number, number>>({})

const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive<any>({})

const convertVisible = ref(false)
const converting = ref<any>(null)
const convertMode = ref<'new' | 'existing'>('new')
const convertCustomerId = ref<number | undefined>()

function statusCount(status: number) {
  return counts.value[status] || 0
}

function setStatus(status: number) {
  filters.status = filters.status === status ? undefined : status
  search()
}

async function loadCounts() {
  const results: any[] = await Promise.all(
    LEAD_STATUS.map((s) => leadApi.page({ page: 1, size: 1, status: s.value }))
  )
  const map: Record<number, number> = {}
  LEAD_STATUS.forEach((s, i) => {
    map[s.value] = results[i].data.total || 0
  })
  counts.value = map
}

async function load() {
  loading.value = true
  try {
    const res: any = await leadApi.page({ ...query, ...filters })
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
  filters.source = ''
  search()
}

function openCreate() {
  editing.value = null
  Object.assign(form, { name: '', company: '', phone: '', email: '', source: '', status: 1, ownerId: undefined, remark: '' })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    name: row.name, company: row.company, phone: row.phone, email: row.email,
    source: row.source, status: row.status === 3 || row.status === 4 ? 2 : row.status,
    ownerId: row.ownerId, remark: row.remark
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写联系人姓名')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await leadApi.update(editing.value.id, { ...form })
      ElMessage.success('线索已更新')
    } else {
      await leadApi.create({ ...form })
      ElMessage.success('线索已创建')
    }
    dialogVisible.value = false
    load()
    loadCounts()
  } finally {
    saving.value = false
  }
}

function openConvert(row: any) {
  converting.value = row
  convertMode.value = 'new'
  convertCustomerId.value = undefined
  convertVisible.value = true
}

async function doConvert() {
  saving.value = true
  try {
    const res: any = await leadApi.convert(converting.value.id, convertMode.value === 'existing' ? convertCustomerId.value : null)
    ElMessage.success('线索已成功转化为客户')
    convertVisible.value = false
    load()
    loadCounts()
    const customerId = res.data?.customerId
    if (customerId) {
      setTimeout(() => router.push(`/customers/${customerId}`), 400)
    }
  } finally {
    saving.value = false
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除线索「${row.name}」吗？`, '删除线索', { type: 'warning' })
  await leadApi.remove(row.id)
  ElMessage.success('已删除')
  load()
  loadCounts()
}

onMounted(async () => {
  load()
  loadCounts()
  try {
    const [ownerRes, customerRes]: any[] = await Promise.all([userApi.options(), customerApi.options()])
    owners.value = ownerRes.data || []
    customerOptions.value = customerRes.data || []
  } catch {
    // options are optional for the page
  }
})
</script>

<style scoped>
.lead-strip {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.lead-stat {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  background: #fff;
  border: 1px solid var(--line);
  border-radius: 14px;
  box-shadow: var(--shadow-card);
  transition: all 0.2s ease;
}

.lead-stat:hover {
  transform: translateY(-1px);
  box-shadow: var(--shadow-float);
}

.lead-stat.active {
  border-color: #c7d2fe;
  background: #f7f8ff;
}

.lead-stat-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
}

.lead-stat-label {
  font-size: 11.5px;
  color: var(--muted);
}

.lead-stat-value {
  font-size: 20px;
  font-weight: 750;
  color: #1e293b;
}

.lead-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.lead-name {
  font-weight: 600;
  color: #334155;
}

.convert-tip {
  padding: 12px 14px;
  margin-bottom: 16px;
  border-radius: 10px;
  background: #f8faff;
  border: 1px dashed #dbe3f1;
  font-size: 12.5px;
  line-height: 1.7;
  color: #475569;
}

.convert-mode {
  width: 100%;
}

.convert-mode :deep(.el-radio-button) {
  flex: 1;
}

.convert-mode :deep(.el-radio-button__inner) {
  width: 100%;
}

@media (max-width: 900px) {
  .lead-strip {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>