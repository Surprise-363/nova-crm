<template>
  <div class="page" v-loading="loading">
    <div class="back-row">
      <el-button link @click="$router.push('/customers')">
        <el-icon><ArrowLeft /></el-icon> 返回客户列表
      </el-button>
    </div>

    <div class="card hero-card" v-if="customer.id">
      <div class="hero-main">
        <span class="hero-avatar">{{ initials(customer.name) }}</span>
        <div class="hero-info">
          <div class="hero-title-row">
            <h2>{{ customer.name }}</h2>
            <span class="pill" :style="{ background: levelOf(customer.level).soft, color: levelOf(customer.level).color }">
              {{ levelOf(customer.level).label }}
            </span>
            <span class="pill" :class="customer.status === 1 ? 'pill-green' : 'pill-gray'">
              {{ customer.status === 1 ? '合作中' : '已流失' }}
            </span>
          </div>
          <div class="hero-tags">
            <span v-for="tag in tagList(customer.tags)" :key="tag" class="tag-chip">{{ tag }}</span>
            <span class="muted">{{ customer.industry || '未填写行业' }} · {{ customer.region || '未知区域' }} · 来源 {{ customer.source || '—' }}</span>
          </div>
        </div>
        <div class="hero-actions">
          <el-button v-perm="'crm:customer:edit'" @click="openEdit">
            <el-icon><Edit /></el-icon> 编辑
          </el-button>
          <el-button v-perm="'crm:followup:add'" type="primary" @click="openFollowup">
            <el-icon><Plus /></el-icon> 新增跟进
          </el-button>
        </div>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">联系电话</span>
          <span class="info-value">{{ customer.phone || '—' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">官方网站</span>
          <a v-if="customer.website" class="info-value link" :href="customer.website" target="_blank">{{ customer.website }}</a>
          <span v-else class="info-value">—</span>
        </div>
        <div class="info-item">
          <span class="info-label">负责人</span>
          <span class="info-value">{{ customer.ownerName || '—' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">最近跟进</span>
          <span class="info-value">{{ dt(customer.lastFollowTime) }}</span>
        </div>
        <div class="info-item span-2">
          <span class="info-label">详细地址</span>
          <span class="info-value">{{ customer.address || '—' }}</span>
        </div>
        <div class="info-item span-2">
          <span class="info-label">备注</span>
          <span class="info-value">{{ customer.remark || '暂无备注' }}</span>
        </div>
      </div>
    </div>

    <div class="card card-pad" v-if="customer.id">
      <el-tabs v-model="tab">
        <el-tab-pane name="followups">
          <template #label>跟进记录 <span class="tab-count">{{ followups.length }}</span></template>
          <div class="tab-toolbar">
            <el-button v-perm="'crm:followup:add'" size="small" type="primary" plain @click="openFollowup">
              记录一次跟进
            </el-button>
          </div>
          <div v-if="followups.length" class="timeline">
            <div v-for="item in followups" :key="item.id" class="timeline-item">
              <span class="timeline-icon" :style="{ background: typeOf(item.type).color + '18', color: typeOf(item.type).color }">
                <el-icon><component :is="typeOf(item.type).icon" /></el-icon>
              </span>
              <div class="timeline-body">
                <div class="timeline-top">
                  <span class="pill" :style="{ background: typeOf(item.type).color + '14', color: typeOf(item.type).color }">
                    {{ typeOf(item.type).label }}
                  </span>
                  <strong>{{ item.ownerName }}</strong>
                  <span class="muted">{{ dt(item.createTime) }}</span>
                  <el-button v-perm="'crm:followup:delete'" link type="danger" class="del-btn" @click="removeFollowup(item)">删除</el-button>
                </div>
                <p class="timeline-content">{{ item.content }}</p>
                <div v-if="item.nextTime" class="timeline-next">
                  <el-icon><AlarmClock /></el-icon> 下次跟进：{{ dt(item.nextTime) }}
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="还没有跟进记录" :image-size="90" />
        </el-tab-pane>

        <el-tab-pane name="contacts">
          <template #label>联系人 <span class="tab-count">{{ contacts.length }}</span></template>
          <div class="tab-toolbar">
            <el-button v-perm="'crm:contact:add'" size="small" type="primary" plain @click="openContact()">新增联系人</el-button>
          </div>
          <el-table :data="contacts" size="small">
            <el-table-column label="姓名" min-width="150">
              <template #default="{ row }">
                <div class="contact-name">
                  <span class="avatar sm">{{ initials(row.name) }}</span>
                  <span>{{ row.name }}</span>
                  <el-tag v-if="row.isPrimary === 1" size="small" effect="light">主联系人</el-tag>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="职位" width="140" />
            <el-table-column prop="phone" label="电话" width="140" />
            <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
            <el-table-column prop="wechat" label="微信" width="120" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button v-perm="'crm:contact:edit'" link type="primary" @click="openContact(row)">编辑</el-button>
                <el-button v-perm="'crm:contact:delete'" link type="danger" @click="removeContact(row)">删除</el-button>
              </template>
            </el-table-column>
            <template #empty>
              <el-empty description="暂无联系人" :image-size="80" />
            </template>
          </el-table>
        </el-tab-pane>

        <el-tab-pane name="opportunities">
          <template #label>商机 <span class="tab-count">{{ opportunities.length }}</span></template>
          <div class="tab-toolbar">
            <span class="muted">在商机管道中管理阶段与赢率</span>
            <el-button size="small" link type="primary" @click="$router.push('/opportunities')">前往商机管道 →</el-button>
          </div>
          <el-table :data="opportunities" size="small">
            <el-table-column prop="name" label="商机名称" min-width="220" show-overflow-tooltip />
            <el-table-column label="阶段" width="110">
              <template #default="{ row }">
                <span class="pill" :style="{ background: stageOf(row.stage).soft, color: stageOf(row.stage).color }">
                  {{ stageOf(row.stage).label }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="金额" width="130">
              <template #default="{ row }">¥ {{ money(row.amount) }}</template>
            </el-table-column>
            <el-table-column label="预计成交" width="120">
              <template #default="{ row }">{{ day(row.expectedCloseDate) }}</template>
            </el-table-column>
            <el-table-column prop="ownerName" label="负责人" width="100" />
            <template #empty>
              <el-empty description="暂无关联商机" :image-size="80" />
            </template>
          </el-table>
        </el-tab-pane>

        <el-tab-pane name="contracts">
          <template #label>合同 <span class="tab-count">{{ contracts.length }}</span></template>
          <div class="tab-toolbar">
            <span class="muted">合同及回款请在合同管理中维护</span>
            <el-button size="small" link type="primary" @click="$router.push('/contracts')">前往合同管理 →</el-button>
          </div>
          <el-table :data="contracts" size="small">
            <el-table-column prop="contractNo" label="合同编号" width="170" />
            <el-table-column prop="name" label="合同名称" min-width="220" show-overflow-tooltip />
            <el-table-column label="金额" width="130">
              <template #default="{ row }">¥ {{ money(row.amount) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <span class="pill" :style="{ background: contractStatusOf(row.status).soft, color: contractStatusOf(row.status).color }">
                  {{ contractStatusOf(row.status).label }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="签约日期" width="120">
              <template #default="{ row }">{{ day(row.signDate) }}</template>
            </el-table-column>
            <template #empty>
              <el-empty description="暂无关联合同" :image-size="80" />
            </template>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="followupVisible" title="新增跟进" width="520px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="跟进方式">
          <el-radio-group v-model="followupForm.type">
            <el-radio-button v-for="t in FOLLOWUP_TYPES" :key="t.value" :value="t.value">{{ t.label }}</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="跟进内容">
          <el-input v-model="followupForm.content" type="textarea" :rows="4" maxlength="1000" show-word-limit
                    placeholder="记录沟通要点、客户反馈与下一步计划" />
        </el-form-item>
        <el-form-item label="下次跟进">
          <el-date-picker v-model="followupForm.nextTime" type="datetime" placeholder="可选，设置下次提醒时间"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="followupVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveFollowup">保存跟进</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="contactVisible" :title="editingContact ? '编辑联系人' : '新增联系人'" width="520px" destroy-on-close>
      <el-form label-width="80px">
        <el-form-item label="姓名" required>
          <el-input v-model="contactForm.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="contactForm.title" maxlength="64" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="contactForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="contactForm.email" />
        </el-form-item>
        <el-form-item label="微信">
          <el-input v-model="contactForm.wechat" />
        </el-form-item>
        <el-form-item label="主联系人">
          <el-switch v-model="contactForm.isPrimary" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="contactForm.remark" maxlength="255" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="contactVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveContact">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editVisible" title="编辑客户" width="640px" destroy-on-close>
      <el-form label-width="82px">
        <div class="edit-grid">
          <el-form-item label="客户名称" class="span-2"><el-input v-model="editForm.name" /></el-form-item>
          <el-form-item label="级别">
            <el-radio-group v-model="editForm.level">
              <el-radio-button v-for="l in CUSTOMER_LEVELS" :key="l.value" :value="l.value">{{ l.label }}</el-radio-button>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="editForm.status">
              <el-radio :value="1">合作中</el-radio>
              <el-radio :value="2">已流失</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="行业"><el-input v-model="editForm.industry" /></el-form-item>
          <el-form-item label="来源"><el-input v-model="editForm.source" /></el-form-item>
          <el-form-item label="电话"><el-input v-model="editForm.phone" /></el-form-item>
          <el-form-item label="区域"><el-input v-model="editForm.region" /></el-form-item>
          <el-form-item label="网址" class="span-2"><el-input v-model="editForm.website" /></el-form-item>
          <el-form-item label="地址" class="span-2"><el-input v-model="editForm.address" /></el-form-item>
          <el-form-item label="标签" class="span-2"><el-input v-model="editForm.tags" /></el-form-item>
          <el-form-item label="备注" class="span-2"><el-input v-model="editForm.remark" type="textarea" :rows="2" /></el-form-item>
        </div>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveCustomer">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { contactApi, contractApi, customerApi, followupApi, opportunityApi } from '@/api'
import { CUSTOMER_LEVELS, FOLLOWUP_TYPES } from '@/utils/constants'
import { contractStatusOf, day, dt, followupTypeOf, initials, levelOf, money, stageOf } from '@/utils/format'

const route = useRoute()
const id = Number(route.params.id)
const loading = ref(false)
const saving = ref(false)
const tab = ref('followups')
const customer = ref<any>({})
const contacts = ref<any[]>([])
const followups = ref<any[]>([])
const opportunities = ref<any[]>([])
const contracts = ref<any[]>([])

const followupVisible = ref(false)
const followupForm = reactive<any>({ type: 1, content: '', nextTime: null })

const contactVisible = ref(false)
const editingContact = ref<any>(null)
const contactForm = reactive<any>({})

const editVisible = ref(false)
const editForm = reactive<any>({})

const typeOf = (type: number) => followupTypeOf(type)

function tagList(tags?: string) {
  return (tags || '').split(/[,，]/).map((t) => t.trim()).filter(Boolean)
}

async function load() {
  loading.value = true
  try {
    const res: any = await customerApi.detail(id)
    customer.value = res.data || {}
  } finally {
    loading.value = false
  }
}

async function loadRelations() {
  const [contactRes, followupRes, oppRes, contractRes]: any[] = await Promise.all([
    contactApi.page({ customerId: id, page: 1, size: 100 }),
    followupApi.page({ customerId: id, page: 1, size: 50 }),
    opportunityApi.page({ customerId: id, page: 1, size: 100 }),
    contractApi.page({ customerId: id, page: 1, size: 100 })
  ])
  contacts.value = contactRes.data.records || []
  followups.value = followupRes.data.records || []
  opportunities.value = oppRes.data.records || []
  contracts.value = contractRes.data.records || []
}

function openFollowup() {
  followupForm.type = 1
  followupForm.content = ''
  followupForm.nextTime = null
  followupVisible.value = true
}

async function saveFollowup() {
  if (!followupForm.content) {
    ElMessage.warning('请填写跟进内容')
    return
  }
  saving.value = true
  try {
    await followupApi.create({ customerId: id, ...followupForm })
    ElMessage.success('跟进已记录')
    followupVisible.value = false
    load()
    loadRelations()
  } finally {
    saving.value = false
  }
}

async function removeFollowup(item: any) {
  await ElMessageBox.confirm('确认删除这条跟进记录吗？', '删除跟进', { type: 'warning' })
  await followupApi.remove(item.id)
  ElMessage.success('已删除')
  loadRelations()
}

function openContact(row?: any) {
  editingContact.value = row || null
  Object.assign(contactForm, row ? {
    name: row.name, title: row.title, phone: row.phone, email: row.email,
    wechat: row.wechat, isPrimary: row.isPrimary, remark: row.remark
  } : { name: '', title: '', phone: '', email: '', wechat: '', isPrimary: 0, remark: '' })
  contactVisible.value = true
}

async function saveContact() {
  if (!contactForm.name) {
    ElMessage.warning('请填写联系人姓名')
    return
  }
  saving.value = true
  try {
    if (editingContact.value) {
      await contactApi.update(editingContact.value.id, { customerId: id, ...contactForm })
    } else {
      await contactApi.create({ customerId: id, ...contactForm })
    }
    ElMessage.success('联系人已保存')
    contactVisible.value = false
    loadRelations()
  } finally {
    saving.value = false
  }
}

async function removeContact(row: any) {
  await ElMessageBox.confirm(`确认删除联系人「${row.name}」吗？`, '删除联系人', { type: 'warning' })
  await contactApi.remove(row.id)
  ElMessage.success('已删除')
  loadRelations()
}

function openEdit() {
  Object.assign(editForm, {
    name: customer.value.name, level: customer.value.level, status: customer.value.status,
    industry: customer.value.industry, source: customer.value.source, phone: customer.value.phone,
    region: customer.value.region, website: customer.value.website, address: customer.value.address,
    tags: customer.value.tags, remark: customer.value.remark
  })
  editVisible.value = true
}

async function saveCustomer() {
  if (!editForm.name) {
    ElMessage.warning('客户名称不能为空')
    return
  }
  saving.value = true
  try {
    await customerApi.update(id, { ...editForm })
    ElMessage.success('客户已更新')
    editVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  load()
  loadRelations()
})
</script>

<style scoped>
.back-row {
  margin-bottom: 10px;
}

.hero-card {
  padding: 22px 24px;
  background:
    radial-gradient(600px 220px at 96% -30%, rgba(99, 102, 241, 0.1), transparent 70%),
    #fff;
  margin-bottom: 16px;
}

.hero-main {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.hero-avatar {
  width: 62px;
  height: 62px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 18px;
  font-size: 25px;
  font-weight: 750;
  color: #fff;
  background: var(--gradient-brand);
  box-shadow: 0 16px 30px -14px rgba(79, 70, 229, 0.8);
}

.hero-info {
  flex: 1;
  min-width: 0;
}

.hero-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.hero-title-row h2 {
  margin: 0;
  font-size: 21px;
  font-weight: 750;
  letter-spacing: 0.2px;
}

.pill-green {
  background: #ecfdf5;
  color: #059669;
}

.pill-gray {
  background: #f1f5f9;
  color: #64748b;
}

.hero-tags {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
  margin-top: 8px;
  font-size: 12px;
}

.tag-chip {
  padding: 2px 9px;
  border-radius: 6px;
  background: var(--brand-soft);
  color: var(--brand-2);
  font-size: 11px;
  font-weight: 550;
}

.hero-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 14px 26px;
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-item.span-2 {
  grid-column: span 2;
}

.info-label {
  font-size: 11px;
  color: var(--muted-2);
  letter-spacing: 0.4px;
}

.info-value {
  font-size: 13px;
  color: #334155;
  line-height: 1.6;
}

.info-value.link {
  color: var(--brand-2);
  text-decoration: none;
}

.tab-count {
  display: inline-flex;
  margin-left: 3px;
  padding: 0 7px;
  border-radius: 999px;
  background: #eef2ff;
  color: var(--brand-2);
  font-size: 10.5px;
  line-height: 17px;
}

.tab-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin: 2px 0 14px;
}

.timeline {
  display: flex;
  flex-direction: column;
}

.timeline-item {
  display: flex;
  gap: 13px;
  padding: 12px 0;
  border-bottom: 1px dashed #eef1f7;
}

.timeline-item:last-child {
  border-bottom: none;
}

.timeline-icon {
  width: 34px;
  height: 34px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
}

.timeline-body {
  flex: 1;
  min-width: 0;
}

.timeline-top {
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 12.5px;
  color: #334155;
}

.timeline-top .muted {
  font-size: 11.5px;
}

.del-btn {
  margin-left: auto;
}

.timeline-content {
  margin: 7px 0 0;
  font-size: 13px;
  line-height: 1.75;
  color: #334155;
  white-space: pre-wrap;
}

.timeline-next {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  margin-top: 8px;
  padding: 3px 10px;
  border-radius: 8px;
  font-size: 11.5px;
  color: #b45309;
  background: #fffbeb;
}

.contact-name {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 550;
}

.edit-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  column-gap: 16px;
}

.edit-grid .span-2 {
  grid-column: span 2;
}

@media (max-width: 900px) {
  .info-grid {
    grid-template-columns: 1fr 1fr;
  }

  .hero-actions {
    flex-direction: column;
  }
}
</style>