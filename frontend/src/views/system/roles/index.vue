<template>
  <div class="page">
    <div class="card card-pad">
      <div class="toolbar">
        <span class="muted">角色决定用户可访问的菜单、按钮与数据范围</span>
        <span class="spacer"></span>
        <el-button v-perm="'system:role:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增角色
        </el-button>
      </div>

      <el-table :data="rows" v-loading="loading">
        <el-table-column label="角色" min-width="190">
          <template #default="{ row }">
            <div class="role-cell">
              <span class="role-icon" :class="row.code">
                <el-icon><component :is="row.code === 'admin' ? 'Medal' : row.code === 'manager' ? 'OfficeBuilding' : 'User'" /></el-icon>
              </span>
              <div>
                <div class="role-name">{{ row.name }}</div>
                <div class="mono muted" style="font-size: 11px">{{ row.code }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="数据范围" width="120">
          <template #default="{ row }">
            <el-tag effect="light" :type="row.dataScope === 1 ? 'success' : 'info'">
              {{ row.dataScope === 1 ? '全部数据' : '仅本人数据' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="权限点" width="90">
          <template #default="{ row }">
            <span class="count-chip">{{ row.code === 'admin' ? '全部' : permCount(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="成员" width="80">
          <template #default="{ row }">
            <span class="count-chip">{{ row.userCount || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="说明" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.id !== 1" v-perm="'system:role:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.id !== 1" v-perm="'system:role:delete'" link type="danger" @click="remove(row)">删除</el-button>
            <span v-if="row.id === 1" class="muted" style="font-size: 12px">内置角色</span>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无角色" :image-size="100" />
        </template>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑角色' : '新增角色'" width="720px" destroy-on-close>
      <el-form label-width="82px">
        <div class="role-form-grid">
          <el-form-item label="角色名称" required>
            <el-input v-model="form.name" />
          </el-form-item>
          <el-form-item label="角色编码" required>
            <el-input v-model="form.code" :disabled="!!editing" placeholder="如：sales" />
          </el-form-item>
          <el-form-item label="数据范围">
            <el-radio-group v-model="form.dataScope">
              <el-radio :value="1">全部数据</el-radio>
              <el-radio :value="4">仅本人数据</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">启用</el-radio>
              <el-radio :value="0">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
        <el-form-item label="说明">
          <el-input v-model="form.remark" maxlength="255" />
        </el-form-item>
      </el-form>

      <div class="perm-title">
        <span>功能权限</span>
        <span class="muted">已选 {{ selectedPerms.length }} 项</span>
      </div>
      <div class="perm-scroll">
        <div v-for="group in permGroups" :key="group.group" class="perm-group">
          <div class="perm-group-head">
            <span class="perm-group-name">{{ group.group }}</span>
            <el-button link type="primary" size="small" @click="toggleGroup(group)">
              {{ groupAllChecked(group) ? '取消全选' : '全选' }}
            </el-button>
          </div>
          <el-checkbox-group v-model="selectedPerms">
            <el-checkbox v-for="item in group.items" :key="item.code" :value="item.code" class="perm-item">
              {{ item.name }}
            </el-checkbox>
          </el-checkbox-group>
        </div>
      </div>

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
import { roleApi } from '@/api'

const loading = ref(false)
const saving = ref(false)
const rows = ref<any[]>([])
const permGroups = ref<any[]>([])
const dialogVisible = ref(false)
const editing = ref<any>(null)
const selectedPerms = ref<string[]>([])
const form = reactive<any>({})

function permCount(row: any) {
  return (row.perms || '').split(/\s+/).filter(Boolean).length
}

async function load() {
  loading.value = true
  try {
    const res: any = await roleApi.list()
    rows.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editing.value = null
  Object.assign(form, { name: '', code: '', dataScope: 4, status: 1, remark: '' })
  selectedPerms.value = []
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    name: row.name, code: row.code, dataScope: row.dataScope, status: row.status, remark: row.remark
  })
  selectedPerms.value = (row.perms || '').split(/\s+/).filter(Boolean)
  dialogVisible.value = true
}

function groupAllChecked(group: any) {
  return group.items.every((i: any) => selectedPerms.value.includes(i.code))
}

function toggleGroup(group: any) {
  const codes = group.items.map((i: any) => i.code)
  if (groupAllChecked(group)) {
    selectedPerms.value = selectedPerms.value.filter((c) => !codes.includes(c))
  } else {
    const merged = new Set([...selectedPerms.value, ...codes])
    selectedPerms.value = Array.from(merged)
  }
}

async function save() {
  if (!form.name || !form.code) {
    ElMessage.warning('请填写角色名称与编码')
    return
  }
  saving.value = true
  try {
    const payload = { ...form, perms: selectedPerms.value.join(' ') }
    if (editing.value) {
      await roleApi.update(editing.value.id, payload)
      ElMessage.success('角色已更新')
    } else {
      await roleApi.create(payload)
      ElMessage.success('角色已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除角色「${row.name}」吗？`, '删除角色', { type: 'warning' })
  await roleApi.remove(row.id)
  ElMessage.success('角色已删除')
  load()
}

onMounted(async () => {
  load()
  try {
    const res: any = await roleApi.perms()
    permGroups.value = res.data || []
  } catch {
    permGroups.value = []
  }
})
</script>

<style scoped>
.role-cell {
  display: flex;
  align-items: center;
  gap: 11px;
}

.role-icon {
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 11px;
  color: #fff;
  background: linear-gradient(135deg, #94a3b8, #64748b);
}

.role-icon.admin {
  background: linear-gradient(135deg, #f97316, #dc2626);
}

.role-icon.manager {
  background: linear-gradient(135deg, #6366f1, #4f46e5);
}

.role-icon.sales {
  background: linear-gradient(135deg, #06b6d4, #0891b2);
}

.role-name {
  font-weight: 650;
  color: #334155;
}

.count-chip {
  display: inline-flex;
  min-width: 30px;
  justify-content: center;
  padding: 1px 9px;
  border-radius: 999px;
  background: #eef2ff;
  color: var(--brand-2);
  font-size: 11.5px;
  font-weight: 600;
}

.role-form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.perm-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 4px 0 10px;
  font-size: 13px;
  font-weight: 650;
  color: #334155;
}

.perm-scroll {
  max-height: 330px;
  overflow-y: auto;
  padding: 4px 2px;
  border-top: 1px dashed var(--line);
}

.perm-group {
  padding: 10px 0;
  border-bottom: 1px dashed #f1f5f9;
}

.perm-group:last-child {
  border-bottom: none;
}

.perm-group-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.perm-group-name {
  font-size: 12px;
  font-weight: 650;
  color: #64748b;
}

.perm-item {
  min-width: 138px;
  margin-right: 10px;
}
</style>