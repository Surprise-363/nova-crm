<template>
  <div class="page">
    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="filters.keyword" placeholder="搜索姓名 / 电话 / 邮箱" clearable style="width: 250px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-model="filters.customerId" placeholder="按客户筛选" clearable filterable style="width: 220px" @change="search">
          <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-button type="primary" plain @click="search">查询</el-button>
        <el-button @click="reset">重置</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'crm:contact:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增联系人
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="联系人" min-width="170">
          <template #default="{ row }">
            <div class="contact-cell">
              <span class="avatar sm">{{ initials(row.name) }}</span>
              <div>
                <div class="contact-name">
                  {{ row.name }}
                  <el-tag v-if="row.isPrimary === 1" size="small" effect="light">主联系人</el-tag>
                </div>
                <div class="muted" style="font-size: 11px">{{ row.title || '未填写职位' }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="所属客户" min-width="160">
          <template #default="{ row }">
            <span class="name-link" @click="$router.push(`/customers/${row.customerId}`)">{{ row.customerName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="125" />
        <el-table-column prop="email" label="邮箱" min-width="150" show-overflow-tooltip />
        <el-table-column prop="ownerName" label="负责人" width="82" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'crm:contact:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'crm:contact:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无联系人" :image-size="100" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑联系人' : '新增联系人'" width="540px" destroy-on-close>
      <el-form label-width="82px">
        <el-form-item label="所属客户" required>
          <el-select v-model="form.customerId" placeholder="选择客户" filterable style="width: 100%">
            <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="form.title" maxlength="64" placeholder="如：技术总监" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="微信">
          <el-input v-model="form.wechat" />
        </el-form-item>
        <el-form-item label="主联系人">
          <el-switch v-model="form.isPrimary" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" maxlength="255" />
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { contactApi, customerApi } from '@/api'
import { initials } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const customerOptions = ref<any[]>([])
const filters = reactive({ keyword: '', customerId: undefined as number | undefined })
const query = reactive({ page: 1, size: 10 })

const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await contactApi.page({ ...query, ...filters })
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
  filters.customerId = undefined
  search()
}

function openCreate() {
  editing.value = null
  Object.assign(form, {
    customerId: undefined, name: '', title: '', phone: '', email: '',
    wechat: '', isPrimary: 0, remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    customerId: row.customerId, name: row.name, title: row.title, phone: row.phone,
    email: row.email, wechat: row.wechat, isPrimary: row.isPrimary, remark: row.remark
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.customerId) {
    ElMessage.warning('请选择所属客户')
    return
  }
  if (!form.name) {
    ElMessage.warning('请填写联系人姓名')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await contactApi.update(editing.value.id, { ...form })
      ElMessage.success('联系人已更新')
    } else {
      await contactApi.create({ ...form })
      ElMessage.success('联系人已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除联系人「${row.name}」吗？`, '删除联系人', { type: 'warning' })
  await contactApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  load()
  try {
    const res: any = await customerApi.options()
    customerOptions.value = res.data || []
  } catch {
    customerOptions.value = []
  }
})
</script>

<style scoped>
.contact-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.contact-name {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 550;
  color: #334155;
}
</style>