<template>
  <div class="page">
    <div class="card card-pad">
      <div class="toolbar">
        <el-radio-group v-model="viewMode" @change="onViewChange">
          <el-radio-button value="board">
            <el-icon style="vertical-align: -2px"><Grid /></el-icon> 看板
          </el-radio-button>
          <el-radio-button value="table">
            <el-icon style="vertical-align: -2px"><List /></el-icon> 列表
          </el-radio-button>
        </el-radio-group>
        <el-input v-model="filters.keyword" placeholder="搜索商机名称" clearable style="width: 230px"
                  @keyup.enter="reload" @clear="reload">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-select v-if="viewMode === 'table'" v-model="filters.stage" placeholder="阶段" clearable style="width: 130px" @change="search">
          <el-option v-for="s in STAGES" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-select v-if="allScope" v-model="filters.ownerId" placeholder="负责人" clearable style="width: 140px" @change="reload">
          <el-option v-for="u in owners" :key="u.id" :label="u.nickname" :value="u.id" />
        </el-select>
        <el-button type="primary" plain @click="reload">查询</el-button>
        <span class="spacer"></span>
        <el-button v-perm="'crm:opportunity:add'" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon> 新增商机
        </el-button>
      </div>

      <div v-if="viewMode === 'board'" class="board-wrap" v-loading="loading">
        <div class="board">
          <div v-for="stage in STAGES" :key="stage.value" class="board-col"
               @dragover.prevent @drop="onDrop(stage.value)">
            <div class="board-col-head">
              <div class="board-col-title">
                <span class="stage-dot" :style="{ background: stage.color }"></span>
                <span>{{ stage.label }}</span>
                <span class="board-count">{{ grouped[stage.value]?.length || 0 }}</span>
              </div>
              <span class="board-sum">¥ {{ wan(grouped[stage.value]?.reduce((sum: number, o: any) => sum + Number(o.amount || 0), 0) || 0) }}</span>
            </div>
            <div class="board-cards">
              <div v-for="card in grouped[stage.value] || []" :key="card.id" class="opp-card"
                   draggable="true" @dragstart="dragId = card.id" @click="openEdit(card)">
                <div class="opp-top">
                  <span class="opp-name">{{ card.name }}</span>
                  <el-dropdown trigger="click" @click.stop @command="(cmd: string) => cardCommand(cmd, card)">
                    <el-icon class="opp-more" @click.stop><MoreFilled /></el-icon>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="edit">编辑</el-dropdown-item>
                        <el-dropdown-item v-if="card.stage !== 5" command="win">标记赢单</el-dropdown-item>
                        <el-dropdown-item v-if="card.stage !== 6" command="lose">标记输单</el-dropdown-item>
                        <el-dropdown-item v-perm="'crm:opportunity:delete'" command="delete" divided>删除</el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
                <div class="opp-customer">{{ card.customerName }}</div>
                <div class="opp-amount">¥ {{ money(card.amount) }}</div>
                <div class="opp-prob">
                  <div class="opp-prob-bar">
                    <i :style="{ width: (card.probability || 0) + '%', background: stage.color }"></i>
                  </div>
                  <span>{{ card.probability || 0 }}%</span>
                </div>
                <div class="opp-foot">
                  <span class="opp-owner">
                    <span class="avatar sm" :style="{ width: '22px', height: '22px', fontSize: '10px' }">{{ initials(card.ownerName) }}</span>
                    {{ card.ownerName }}
                  </span>
                  <span class="opp-date" :style="{ color: dateColor(card.expectedCloseDate) }">
                    {{ day(card.expectedCloseDate) }}
                  </span>
                </div>
              </div>
              <div v-if="!(grouped[stage.value] || []).length" class="board-empty">
                拖拽商机到此处
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-else>
        <el-table :data="rows" v-loading="loading">
          <el-table-column prop="name" label="商机名称" min-width="230" show-overflow-tooltip />
          <el-table-column label="客户" min-width="170">
            <template #default="{ row }">
              <span class="name-link" @click="$router.push(`/customers/${row.customerId}`)">{{ row.customerName }}</span>
            </template>
          </el-table-column>
          <el-table-column label="阶段" width="95">
            <template #default="{ row }">
              <span class="pill" :style="{ background: stageOf(row.stage).soft, color: stageOf(row.stage).color }">
                {{ stageOf(row.stage).label }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="125">
            <template #default="{ row }"><strong class="amount">¥ {{ money(row.amount) }}</strong></template>
          </el-table-column>
          <el-table-column prop="ownerName" label="负责人" width="85" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button v-perm="'crm:opportunity:edit'" link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-perm="'crm:opportunity:delete'" link type="danger" @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
          <template #empty>
            <el-empty description="暂无商机" :image-size="100" />
          </template>
        </el-table>
        <div class="pager">
          <el-pagination background layout="total, sizes, prev, pager, next" :total="total"
                         :page-size="query.size" :current-page="query.page" :page-sizes="[10, 20, 50]"
                         @current-change="(p: number) => { query.page = p; loadTable() }"
                         @size-change="(s: number) => { query.size = s; query.page = 1; loadTable() }" />
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑商机' : '新增商机'" width="600px" destroy-on-close>
      <el-form label-width="88px">
        <el-form-item label="商机名称" required>
          <el-input v-model="form.name" maxlength="128" placeholder="如：华腾科技数字化办公平台" />
        </el-form-item>
        <el-form-item label="所属客户" required>
          <el-select v-model="form.customerId" placeholder="选择客户" filterable style="width: 100%">
            <el-option v-for="c in customerOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <div class="dialog-grid">
          <el-form-item label="商机金额">
            <el-input-number v-model="form.amount" :min="0" :step="10000" controls-position="right" style="width: 100%" />
          </el-form-item>
          <el-form-item label="预计成交">
            <el-date-picker v-model="form.expectedCloseDate" type="date" value-format="YYYY-MM-DD"
                            placeholder="选择日期" style="width: 100%" />
          </el-form-item>
        </div>
        <el-form-item label="销售阶段">
          <el-radio-group v-model="form.stage">
            <el-radio-button v-for="s in STAGES" :key="s.value" :value="s.value">{{ s.label }}</el-radio-button>
          </el-radio-group>
        </el-form-item>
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
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { customerApi, opportunityApi, userApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { STAGES } from '@/utils/constants'
import { dateColor, day, initials, money, stageOf, wan } from '@/utils/format'

const store = useUserStore()
const allScope = computed(() => store.role?.dataScope === 1)

const viewMode = ref<'board' | 'table'>('board')
const loading = ref(false)
const saving = ref(false)
const boardList = ref<any[]>([])
const rows = ref<any[]>([])
const total = ref(0)
const owners = ref<any[]>([])
const customerOptions = ref<any[]>([])
const filters = reactive({ keyword: '', stage: undefined as number | undefined, ownerId: undefined as number | undefined })
const query = reactive({ page: 1, size: 10 })
const dragId = ref<number | null>(null)

const dialogVisible = ref(false)
const editing = ref<any>(null)
const form = reactive<any>({})

const grouped = computed(() => {
  const map: Record<number, any[]> = {}
  STAGES.forEach((s) => (map[s.value] = []))
  boardList.value.forEach((o) => {
    if (map[o.stage]) map[o.stage].push(o)
  })
  return map
})

async function loadBoard() {
  loading.value = true
  try {
    const res: any = await opportunityApi.board({ keyword: filters.keyword, ownerId: filters.ownerId })
    boardList.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function loadTable() {
  loading.value = true
  try {
    const res: any = await opportunityApi.page({ ...query, ...filters })
    rows.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function reload() {
  if (viewMode.value === 'board') loadBoard()
  else {
    query.page = 1
    loadTable()
  }
}

function search() {
  query.page = 1
  loadTable()
}

function onViewChange() {
  reload()
}

function openCreate() {
  editing.value = null
  Object.assign(form, {
    name: '', customerId: undefined, amount: 100000, stage: 1,
    expectedCloseDate: null, ownerId: undefined, remark: ''
  })
  dialogVisible.value = true
}

function openEdit(row: any) {
  editing.value = row
  Object.assign(form, {
    name: row.name, customerId: row.customerId, amount: Number(row.amount || 0), stage: row.stage,
    expectedCloseDate: row.expectedCloseDate, ownerId: row.ownerId, remark: row.remark
  })
  dialogVisible.value = true
}

async function save() {
  if (!form.name) {
    ElMessage.warning('请填写商机名称')
    return
  }
  if (!form.customerId) {
    ElMessage.warning('请选择所属客户')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await opportunityApi.update(editing.value.id, { ...form })
      ElMessage.success('商机已更新')
    } else {
      await opportunityApi.create({ ...form })
      ElMessage.success('商机已创建')
    }
    dialogVisible.value = false
    reload()
  } finally {
    saving.value = false
  }
}

async function changeStage(card: any, stage: number) {
  if (!card || card.stage === stage) return
  await opportunityApi.changeStage(card.id, stage)
  const label = stageOf(stage).label
  ElMessage.success(`商机已推进到「${label}」`)
  loadBoard()
}

async function onDrop(stage: number) {
  if (!dragId.value) return
  const card = boardList.value.find((o) => o.id === dragId.value)
  dragId.value = null
  if (card) await changeStage(card, stage)
}

async function cardCommand(command: string, card: any) {
  if (command === 'edit') {
    openEdit(card)
  } else if (command === 'win') {
    await changeStage(card, 5)
  } else if (command === 'lose') {
    await changeStage(card, 6)
  } else if (command === 'delete') {
    await remove(card)
  }
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确认删除商机「${row.name}」吗？`, '删除商机', { type: 'warning' })
  await opportunityApi.remove(row.id)
  ElMessage.success('已删除')
  reload()
}

onMounted(async () => {
  loadBoard()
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
.board-wrap {
  overflow-x: auto;
  padding-bottom: 6px;
}

.board {
  display: grid;
  grid-template-columns: repeat(6, minmax(214px, 1fr));
  gap: 12px;
  min-width: 1350px;
}

.board-col {
  display: flex;
  flex-direction: column;
  border-radius: 14px;
  background: #f8fafc;
  border: 1px solid #eef1f7;
  min-height: 520px;
}

.board-col-head {
  padding: 12px 13px 8px;
  border-bottom: 1px solid #eef1f7;
}

.board-col-title {
  display: flex;
  align-items: center;
  gap: 7px;
  font-size: 13px;
  font-weight: 650;
  color: #334155;
}

.stage-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.board-count {
  padding: 0 7px;
  border-radius: 999px;
  font-size: 10.5px;
  line-height: 17px;
  background: #eef2ff;
  color: var(--brand-2);
  font-weight: 600;
}

.board-sum {
  display: block;
  margin-top: 5px;
  font-size: 11px;
  color: var(--muted-2);
}

.board-cards {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 9px;
  padding: 10px;
  overflow-y: auto;
  max-height: 62vh;
}

.opp-card {
  padding: 12px 13px;
  border-radius: 12px;
  background: #fff;
  border: 1px solid var(--line);
  box-shadow: 0 8px 20px -18px rgba(15, 23, 42, 0.4);
  cursor: grab;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
}

.opp-card:hover {
  transform: translateY(-2px);
  border-color: #c7d2fe;
  box-shadow: 0 16px 30px -18px rgba(79, 70, 229, 0.45);
}

.opp-card:active {
  cursor: grabbing;
}

.opp-top {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 6px;
}

.opp-name {
  font-size: 13px;
  font-weight: 650;
  color: #1e293b;
  line-height: 1.45;
}

.opp-more {
  color: #94a3b8;
  cursor: pointer;
  padding: 2px;
}

.opp-more:hover {
  color: var(--brand-2);
}

.opp-customer {
  margin-top: 4px;
  font-size: 11.5px;
  color: var(--muted);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.opp-amount {
  margin-top: 8px;
  font-size: 16px;
  font-weight: 750;
  color: var(--brand-2);
  letter-spacing: 0.2px;
}

.opp-prob {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  font-size: 10.5px;
  color: var(--muted-2);
}

.opp-prob-bar {
  flex: 1;
  height: 4px;
  border-radius: 4px;
  background: #eef2f7;
  overflow: hidden;
}

.opp-prob-bar i {
  display: block;
  height: 100%;
  border-radius: 4px;
}

.opp-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
  padding-top: 9px;
  border-top: 1px dashed #eef1f7;
}

.opp-owner {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #475569;
}

.opp-date {
  font-size: 10.5px;
}

.board-empty {
  padding: 22px 8px;
  text-align: center;
  font-size: 11px;
  color: #b6c2d6;
  border: 1px dashed #e2e8f0;
  border-radius: 10px;
}

.dialog-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.amount {
  color: var(--brand-2);
}

@media (max-width: 1400px) {
  .board {
    grid-template-columns: repeat(6, 214px);
  }
}
</style>