<template>
  <div class="page">
    <div class="card card-pad">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索用户名 / 姓名 / 手机" clearable style="width: 260px"
                  @keyup.enter="search" @clear="search">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" plain @click="search">查询</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'system:user:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增用户
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="用户" min-width="220">
          <template #default="{ row }">
            <div class="user-cell">
              <span class="avatar user-avatar">{{ initials(row.nickname) }}</span>
              <div>
                <div class="user-name">{{ row.nickname }}</div>
                <div class="muted" style="font-size: 11px">
                  @{{ row.username }} · {{ row.lastLoginTime ? '上次登录 ' + relative(row.lastLoginTime) : '未登录' }}
                </div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="130">
          <template #default="{ row }">
            <el-tag :type="row.roleCode === 'admin' ? 'danger' : row.roleCode === 'manager' ? 'warning' : 'primary'" effect="light">
              {{ row.roleName || '未分配' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <span class="status-dot" :class="row.status === 1 ? 'active' : 'off'">
              {{ row.status === 1 ? '正常' : '停用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-perm="'system:user:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-perm="'system:user:reset'" link type="warning" @click="resetPassword(row)">重置密码</el-button>
            <el-button v-if="row.id !== 1" v-perm="'system:user:delete'" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无用户" :image-size="100" />
        </template>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                       :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                       @current-change="(p: number) => { query.page = p; load() }"
                       @size-change="(s: number) => { query.size = s; query.page = 1; load() }" />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑用户' : '新增用户'" width="560px" destroy-on-close>
      <el-form label-width="82px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" :disabled="!!editing" placeholder="登录账号，创建后不可修改" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item v-if="!editing" label="初始密码" required>
          <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="form.roleId" placeholder="选择角色" style="width: 100%">
            <el-option v-for="r in roles" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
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
import { roleApi, userApi } from '@/api'
import { initials, relative } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const total = ref(0)
const roles = ref<any[]>([])
const keyword = ref('')
const query = reactive({ page: 1, size: 10 })

const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive<any>({})

async function load() {
  loading.value = true
  try {
    const res: any = await userApi.page({ ...query, keyword: keyword.value })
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

function openCreate() {
  editing.value = null
  Object.assign(form, {
    username: '', nickname: '', password: '', roleId: undefined,
    phone: '', email: '', status: 1, remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    username: row.username, nickname: row.nickname, roleId: row.roleId,
    phone: row.phone, email: row.email, status: row.status, remark: row.remark
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.username || !form.nickname) {
    ElMessage.warning('请填写用户名与姓名')
    return
  }
  if (!form.roleId) {
    ElMessage.warning('请选择角色')
    return
  }
  if (!editing.value && (!form.password || form.password.length < 6)) {
    ElMessage.warning('初始密码至少 6 位')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await userApi.update(editing.value.id, { ...form })
      ElMessage.success('用户已更新')
    } else {
      await userApi.create({ ...form })
      ElMessage.success('用户已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function resetPassword(row: any) {
  const { value } = await ElMessageBox.prompt(`为「${row.nickname}」设置新密码`, '重置密码', {
    inputValue: 'admin123',
    inputValidator: (v: string) => (v && v.length >= 6 ? true : '密码至少 6 位'),
    confirmButtonText: '确认重置',
    cancelButtonText: '取消'
  })
  await userApi.resetPassword(row.id, value)
  ElMessage.success('密码已重置')
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除用户「${row.nickname}」吗？`, '删除用户', { type: 'warning' })
  await userApi.remove(row.id)
  ElMessage.success('用户已删除')
  load()
}

onMounted(async () => {
  load()
  try {
    const res: any = await roleApi.list()
    roles.value = res.data || []
  } catch {
    roles.value = []
  }
})
</script>

<style scoped>
.user-cell {
  display: flex;
  align-items: center;
  gap: 11px;
}

.user-name {
  font-weight: 600;
  color: #334155;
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

.status-dot.off {
  color: #94a3b8;
}
</style>