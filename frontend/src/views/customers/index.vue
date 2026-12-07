<template>
  <div class="page">
    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="filters.keyword" placeholder="搜索客户名称 / 电话 / 标签" clearable style="width: 260px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.level" placeholder="客户级别" clearable style="width: 120px" @change="search">
          <el-option v-for="l in CUSTOMER_LEVELS" :key="l.value" :label="l.label" :value="l.value" />
        </el-select>
        <el-select v-model="filters.status" placeholder="状态" clearable style="width: 120px" @change="search">
          <el-option label="合作中" :value="1" />
          <el-option label="已流失" :value="2" />
        </el-select>
        <el-select v-model="filters.industry" placeholder="行业" clearable filterable style="width: 150px" @change="search">
          <el-option v-for="i in INDUSTRIES" :key="i" :label="i" :value="i" />
        </el-select>
        <el-select v-if="allScope" v-model="filters.ownerId" placeholder="负责人" clearable style="width: 140px" @change="search">
          <el-option v-for="u in owners" :key="u.id" :label="u.nickname" :value="u.id" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'crm:customer:import'" @click="openImport">
          <el-icon><Upload /></el-icon> 导入
        </el-button>
        <el-button v-perm="'crm:customer:export'" @click="exportExcel">
          <el-icon><Download /></el-icon> 导出
        </el-button>
        <el-button v-perm="'crm:customer:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增客户
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading" row-key="id">
        <el-table-column label="客户" min-width="190">
          <template #default="{ row }">
            <div class="customer-cell">
              <span class="avatar">{{ initials(row.name) }}</span>
              <div class="customer-info">
                <span class="name-link" @click="goDetail(row)">{{ row.name }}</span>
                <div class="customer-sub">
                  <span v-for="tag in tagList(row.tags)" :key="tag" class="mini-tag">{{ tag }}</span>
                  <span class="muted">{{ row.source || row.region || '—' }}</span>
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="级别" width="72" align="center">
          <template #default="{ row }">
            <span class="pill" :style="{ background: levelOf(row.level).soft, color: levelOf(row.level).color }">
              {{ levelOf(row.level).label }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="industry" label="行业" width="96" show-overflow-tooltip />
        <el-table-column label="负责人" width="100">
          <template #default="{ row }">
            <span class="owner-cell"><span class="avatar sm">{{ initials(row.ownerName) }}</span>{{ row.ownerName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="最近跟进" width="92">
          <template #default="{ row }">
            <span :class="{ 'muted': !row.lastFollowTime }">{{ relative(row.lastFollowTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="76" align="center">
          <template #default="{ row }">
            <span class="status-dot" :class="row.status === 1 ? 'active' : 'lost'">
              {{ row.status === 1 ? '合作中' : '已流失' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goDetail(row)">查看</el-button>
            <el-button v-perm="'crm:customer:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'crm:customer:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无客户，先添加第一个客户吧" :image-size="100" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page"
                       :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑客户' : '新增客户'" width="680px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="82px">
        <div class="form-grid">
          <el-form-item label="客户名称" prop="name" class="span-2">
            <el-input v-model="form.name" placeholder="请输入客户公司名称" maxlength="128" />
          </el-form-item>
          <el-form-item label="行业">
            <el-select v-model="form.industry" placeholder="选择行业" filterable allow-create style="width: 100%">
              <el-option v-for="i in INDUSTRIES" :key="i" :label="i" :value="i" />
            </el-select>
          </el-form-item>
          <el-form-item label="级别">
            <el-radio-group v-model="form.level">
              <el-radio-button v-for="l in CUSTOMER_LEVELS" :key="l.value" :value="l.value">{{ l.label }}</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="来源">
            <el-select v-model="form.source" placeholder="选择来源" clearable allow-create filterable style="width: 100%">
              <el-option v-for="s in SOURCES" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="区域">
            <el-select v-model="form.region" placeholder="选择区域" clearable style="width: 100%">
              <el-option v-for="r in REGIONS" :key="r" :label="r" :value="r" />
            </el-select>
          </el-form-item>
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" placeholder="010-00000000" />
          </el-form-item>
          <el-form-item label="网址">
            <el-input v-model="form.website" placeholder="https://" />
          </el-form-item>
          <el-form-item v-if="allScope" label="负责人">
            <el-select v-model="form.ownerId" placeholder="默认本人" clearable style="width: 100%">
              <el-option v-for="u in owners" :key="u.id" :label="u.nickname" :value="u.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">合作中</el-radio>
              <el-radio :value="2">已流失</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="详细地址" class="span-2">
            <el-input v-model="form.address" placeholder="省 / 市 / 区 / 街道" maxlength="255" />
          </el-form-item>
          <el-form-item label="标签" class="span-2">
            <el-input v-model="form.tags" placeholder="多个标签用英文逗号分隔，如：重点客户,续约" />
          </el-form-item>
          <el-form-item label="备注" class="span-2">
            <el-input v-model="form.remark" type="textarea" :rows="3" maxlength="500" show-word-limit />
          </el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importVisible" title="导入客户" width="540px" destroy-on-close>
      <div class="import-tip">
        支持 .xlsx / .xls 文件，第一行需为表头：客户名称、行业、级别(A/B/C)、来源、联系电话、网址、区域、详细地址、标签、备注。
      </div>
      <el-upload drag :auto-upload="false" :limit="1" accept=".xlsx,.xls" :file-list="fileList"
                 :on-change="onFileChange" :on-remove="() => (fileList = [])">
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">把 Excel 拖到此处，或<em>点击选择文件</em></div>
        <template #tip>
          <div class="el-upload__tip">单次最多导入 2000 条，客户名称重复的行会自动跳过。</div>
        </template>
      </el-upload>

      <div v-if="importResult" class="import-result">
        <div class="import-summary">
          <span>共 {{ importResult.total }} 条</span>
          <span class="ok">成功 {{ importResult.success }}</span>
          <span class="fail">失败 {{ importResult.fail }}</span>
        </div>
        <ul v-if="importResult.errors?.length" class="import-errors">
          <li v-for="(err, idx) in importResult.errors" :key="idx">{{ err }}</li>
        </ul>
      </div>

      <template #footer>
        <el-button @click="importVisible = false">关闭</el-button>
        <el-button type="primary" :loading="importing" :disabled="!fileList.length" @click="doImport">开始导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { customerApi, userApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { CUSTOMER_LEVELS, INDUSTRIES, REGIONS, SOURCES } from '@/utils/constants'
import { initials, levelOf, relative } from '@/utils/format'

const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const owners = ref<any[]>([])
const allScope = computed(() => store.role?.dataScope === 1)

const filters = reactive({ keyword: '', level: '', status: undefined as number | undefined, industry: '', ownerId: undefined as number | undefined })
const query = reactive({ page: 1, size: 10 })

const dialogVisible = ref(false)
const editing = ref<any>(null)
const formRef = ref()
const form = reactive<any>({})
const rules = { name: [{ required: true, message: '请输入客户名称', trigger: 'blur' }] }

const importVisible = ref(false)
const importing = ref(false)
const fileList = ref<any[]>([])
const importResult = ref<any>(null)

function tagList(tags?: string) {
  return (tags || '').split(/[,，]/).map((t) => t.trim()).filter(Boolean).slice(0, 3)
}

async function load() {
  loading.value = true
  try {
    const res: any = await customerApi.page({ ...query, ...filters })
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
  filters.level = ''
  filters.status = undefined
  filters.industry = ''
  filters.ownerId = undefined
  search()
}

function goDetail(row: any) {
  router.push(`/customers/${row.id}`)
}

function openCreate() {
  editing.value = null
  Object.assign(form, {
    name: '', industry: '', level: 'B', source: '', phone: '', website: '',
    region: '', address: '', ownerId: undefined, tags: '', status: 1, remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    name: row.name, industry: row.industry, level: row.level, source: row.source, phone: row.phone,
    website: row.website, region: row.region, address: row.address, ownerId: row.ownerId,
    tags: row.tags, status: row.status, remark: row.remark
  })
  dialogVisible.value = true
}

async function save() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (editing.value) {
      await customerApi.update(editing.value.id, { ...form })
      ElMessage.success('客户已更新')
    } else {
      await customerApi.create({ ...form })
      ElMessage.success('客户已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除客户「${row.name}」吗？删除后可在数据库中恢复。`, '删除客户', { type: 'warning' })
  await customerApi.remove(row.id)
  ElMessage.success('客户已删除')
  load()
}

function openImport() {
  fileList.value = []
  importResult.value = null
  importVisible.value = true
}

function onFileChange(file: any) {
  fileList.value = [file]
}

async function doImport() {
  const file = fileList.value[0]?.raw
  if (!file) {
    ElMessage.warning('请选择 Excel 文件')
    return
  }
  importing.value = true
  try {
    const res: any = await customerApi.importExcel(file)
    importResult.value = res.data
    if (res.data.success > 0) {
      ElMessage.success(`成功导入 ${res.data.success} 条客户`)
      load()
    }
  } finally {
    importing.value = false
  }
}

async function exportExcel() {
  await customerApi.export({ ...filters })
}

onMounted(async () => {
  load()
  try {
    const res: any = await userApi.options()
    owners.value = res.data || []
  } catch {
    owners.value = []
  }
})
</script>

<style scoped>
.customer-cell {
  display: flex;
  align-items: flex-start;
  gap: 11px;
}

.customer-info {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
  flex: 1;
}

.customer-info .name-link {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 100%;
}

.customer-sub {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
  font-size: 11px;
}

.mini-tag {
  padding: 1px 7px;
  border-radius: 5px;
  background: #f1f5f9;
  color: #64748b;
  font-size: 10.5px;
}

.owner-cell {
  display: inline-flex;
  align-items: center;
  gap: 7px;
  font-size: 12.5px;
  color: #475569;
}

.status-dot {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
}

.status-dot::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

.status-dot.active {
  color: #059669;
}

.status-dot.lost {
  color: #94a3b8;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 18px;
}

.form-grid .span-2 {
  grid-column: span 2;
}

.import-tip {
  padding: 10px 12px;
  margin-bottom: 14px;
  border-radius: 10px;
  font-size: 12px;
  line-height: 1.7;
  color: #475569;
  background: #f8faff;
  border: 1px dashed #dbe3f1;
}

.import-result {
  margin-top: 14px;
  padding: 12px 14px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid var(--line);
}

.import-summary {
  display: flex;
  gap: 16px;
  font-size: 12.5px;
  font-weight: 600;
}

.import-summary .ok {
  color: #059669;
}

.import-summary .fail {
  color: #dc2626;
}

.import-errors {
  margin: 8px 0 0;
  padding-left: 18px;
  font-size: 11.5px;
  line-height: 1.8;
  color: #b91c1c;
}
</style>