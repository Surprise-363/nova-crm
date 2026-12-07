const BASE = process.env.API_BASE || 'http://127.0.0.1:8082/api'

const results = []
let token = ''

function check(name, ok, detail = '') {
  results.push({ name, ok, detail })
  console.log(`${ok ? 'PASS' : 'FAIL'}  ${name}${detail ? '  -> ' + detail : ''}`)
}

async function call(path, { method = 'GET', body, raw = false, form } = {}) {
  const headers = {}
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  const res = await fetch(`${BASE}${path}`, {
    method,
    headers,
    body: form || (body !== undefined ? JSON.stringify(body) : undefined)
  })
  if (raw) return res
  let json = null
  try {
    json = await res.json()
  } catch {
    // ignore
  }
  return { status: res.status, json }
}

async function login(username, password = 'admin123') {
  token = ''
  const { json } = await call('/auth/login', { method: 'POST', body: { username, password } })
  token = json?.data?.accessToken || ''
  return token
}

const run = async () => {
  // ---- auth ----
  check('登录 admin', !!(await login('admin')), 'token acquired')
  let res = await call('/auth/me')
  check('获取当前用户', res.json?.code === 200 && res.json.data.user.username === 'admin')
  check('管理员拥有全部权限点', (res.json?.data?.perms || []).length >= 40, `${res.json?.data?.perms?.length} perms`)

  // wrong password
  res = await call('/auth/login', { method: 'POST', body: { username: 'admin', password: 'bad' } })
  check('错误密码被拒绝', res.json?.code !== 200)
  await login('admin')

  // ---- dashboard ----
  res = await call('/dashboard/overview')
  const dash = res.json?.data
  check('工作台概览', res.json?.code === 200 && dash?.kpi?.customerTotal >= 14, `customers=${dash?.kpi?.customerTotal}`)
  check('销售漏斗数据', Array.isArray(dash?.funnel) && dash.funnel.length >= 3)
  check('6 个月趋势', Array.isArray(dash?.trend) && dash.trend.length === 6)
  check('待办/动态', Array.isArray(dash?.todos) && Array.isArray(dash?.recentFollowups))

  // ---- customers ----
  res = await call('/customers?page=1&size=10')
  const customerTotal = res.json?.data?.total
  check('客户分页', res.json?.code === 200 && customerTotal >= 14, `total=${customerTotal}`)
  check('客户负责人回填', !!res.json?.data?.records?.[0]?.ownerName)

  res = await call('/customers/options')
  check('客户下拉选项', Array.isArray(res.json?.data) && res.json.data.length >= 14)

  const created = await call('/customers', {
    method: 'POST',
    body: { name: '冒烟测试客户(' + Date.now() + ')', level: 'B', industry: '互联网/软件', source: '官网表单', status: 1 }
  })
  const testCustomerId = created.json?.data
  check('新增客户', created.json?.code === 200 && !!testCustomerId)

  res = await call(`/customers/${testCustomerId}`)
  check('客户详情', res.json?.code === 200 && res.json.data.id === testCustomerId)

  res = await call(`/customers/${testCustomerId}`, { method: 'PUT', body: { name: '冒烟测试客户(已编辑)', level: 'A', status: 1 } })
  check('编辑客户', res.json?.code === 200)
  res = await call(`/customers/${testCustomerId}`)
  check('编辑生效', res.json?.data?.level === 'A')

  // export / import round-trip
  let exportRes = await call('/customers/export', { raw: true })
  const contentType = exportRes.headers.get('content-type') || ''
  const buf = await exportRes.arrayBuffer()
  check('导出客户 Excel', exportRes.status === 200 && buf.byteLength > 1000 && contentType.includes('spreadsheet'), `${buf.byteLength} bytes`)

  const form = new FormData()
  form.append('file', new Blob([buf], { type: contentType }), 'customers.xlsx')
  res = await call('/customers/import', { method: 'POST', form })
  check('导入客户（重复数据被识别）', res.json?.code === 200 && res.json.data.fail > 0, `fail=${res.json?.data?.fail}`)

  // ---- contacts ----
  res = await call('/contacts?page=1&size=5')
  check('联系人分页', res.json?.code === 200 && res.json.data.total >= 16)
  const contact = await call('/contacts', {
    method: 'POST',
    body: { customerId: testCustomerId, name: '测试联系人', phone: '13900000000', isPrimary: 1 }
  })
  check('新增联系人', contact.json?.code === 200)
  const contactId = contact.json?.data
  res = await call(`/contacts/${contactId}`, { method: 'DELETE' })
  check('删除联系人', res.json?.code === 200)

  // ---- leads ----
  res = await call('/leads?page=1&size=5')
  check('线索分页', res.json?.code === 200 && res.json.data.total >= 10)
  const lead = await call('/leads', {
    method: 'POST',
    body: { name: '测试线索', company: '冒烟测试公司', phone: '13900001111', source: '官网表单', status: 1 }
  })
  const leadId = lead.json?.data
  check('新增线索', lead.json?.code === 200)
  res = await call(`/leads/${leadId}/convert`, { method: 'POST', body: {} })
  const convertedCustomerId = res.json?.data?.customerId
  check('线索转化客户', res.json?.code === 200 && !!convertedCustomerId)
  res = await call(`/leads/${leadId}`)
  check('转化后线索状态', res.json?.data?.status === 3)

  // ---- opportunities ----
  res = await call('/opportunities/board')
  const board = res.json?.data || []
  check('商机看板', res.json?.code === 200 && board.length >= 14)
  const stageOne = board.find((o) => o.stage === 1)
  if (stageOne) {
    res = await call(`/opportunities/${stageOne.id}/stage`, { method: 'PATCH', body: { stage: 2 } })
    check('商机阶段推进', res.json?.code === 200)
    res = await call('/opportunities/board')
    check('阶段推进生效', res.json.data.find((o) => o.id === stageOne.id)?.stage === 2)
    await call(`/opportunities/${stageOne.id}/stage`, { method: 'PATCH', body: { stage: 1 } })
  } else {
    check('商机阶段推进', false, 'no stage-1 opportunity')
  }

  // ---- followups ----
  res = await call('/followups/agenda?days=14')
  check('待办日程', res.json?.code === 200 && Array.isArray(res.json.data) && res.json.data.length > 0)
  const note = await call('/followups', {
    method: 'POST',
    body: { customerId: testCustomerId, type: 1, content: '冒烟测试跟进', nextTime: null }
  })
  check('新增跟进', note.json?.code === 200)
  res = await call(`/followups/${note.json?.data}`, { method: 'DELETE' })
  check('删除跟进', res.json?.code === 200)

  // ---- contracts / payments ----
  res = await call('/contracts?page=1&size=5')
  check('合同分页', res.json?.code === 200 && res.json.data.total >= 6)
  const contract = await call('/contracts', {
    method: 'POST',
    body: { name: '冒烟测试合同', customerId: 1, amount: 1000, status: 1 }
  })
  const contractId = contract.json?.data
  check('新增合同（编号自动生成）', contract.json?.code === 200)
  res = await call('/contracts/options')
  check('合同下拉选项', Array.isArray(res.json?.data) && res.json.data.length >= 6)

  res = await call('/payments/stats')
  check('回款统计', res.json?.code === 200 && res.json.data.pendingAmount !== undefined)
  const payment = await call('/payments', {
    method: 'POST',
    body: { contractId, planDate: new Date().toISOString().slice(0, 10), amount: 1000, status: 1, method: 1 }
  })
  const paymentId = payment.json?.data
  check('新增回款计划', payment.json?.code === 200)
  res = await call(`/payments/${paymentId}/paid`, { method: 'POST', body: { method: 1 } })
  check('标记回款', res.json?.code === 200)
  res = await call('/payments?page=1&size=100')
  check('回款状态已更新', res.json?.data?.records?.find((p) => p.id === paymentId)?.status === 2)
  await call(`/payments/${paymentId}`, { method: 'DELETE' })
  res = await call(`/contracts/${contractId}`, { method: 'DELETE' })
  check('删除合同', res.json?.code === 200)

  // cleanup customer / converted data
  await call(`/customers/${testCustomerId}`, { method: 'DELETE' })
  const contactsOfConverted = await call(`/contacts?customerId=${convertedCustomerId}&page=1&size=100`)
  for (const c of contactsOfConverted.json?.data?.records || []) {
    await call(`/contacts/${c.id}`, { method: 'DELETE' })
  }
  await call(`/customers/${convertedCustomerId}`, { method: 'DELETE' })
  await call(`/leads/${leadId}`, { method: 'DELETE' })

  // ---- system ----
  res = await call('/system/users?page=1&size=10')
  check('用户列表', res.json?.code === 200 && res.json.data.total >= 4)
  res = await call('/system/roles')
  check('角色列表', res.json?.code === 200 && res.json.data.length >= 3)
  res = await call('/system/roles/perms')
  check('权限点目录', res.json?.code === 200 && res.json.data.length >= 8)

  const tempUser = await call('/system/users', {
    method: 'POST',
    body: { username: 'smoke_' + Date.now(), nickname: '冒烟用户', password: 'test123456', roleId: 3, status: 1 }
  })
  check('新增用户', tempUser.json?.code === 200)
  const tempUserId = tempUser.json?.data
  res = await call('/system/users?keyword=smoke_&page=1&size=10')
  const createdUser = res.json?.data?.records?.[0]
  if (createdUser) {
    res = await call(`/system/users/${createdUser.id}`, { method: 'DELETE' })
    check('删除用户', res.json?.code === 200)
  } else {
    check('删除用户', false, 'user not found')
  }
  const tempRole = await call('/system/roles', {
    method: 'POST',
    body: { name: '冒烟角色', code: 'smoke_' + Date.now(), dataScope: 4, status: 1, perms: 'crm:dashboard:view' }
  })
  check('新增角色', tempRole.json?.code === 200)
  res = await call('/system/roles')
  const smokeRole = res.json?.data?.find((r) => r.name === '冒烟角色')
  if (smokeRole) {
    res = await call(`/system/roles/${smokeRole.id}`, { method: 'DELETE' })
    check('删除角色', res.json?.code === 200)
  } else {
    check('删除角色', false, 'role not found')
  }

  // ---- data scope & permission ----
  await login('suwanqing')
  res = await call('/auth/me')
  const salesId = res.json?.data?.user?.id
  check('销售账号登录', res.json?.code === 200 && salesId > 0)
  check('销售无系统管理权限', !(res.json?.data?.perms || []).some((p) => p.startsWith('system:')))
  res = await call('/customers?page=1&size=100')
  const ownOnly = (res.json?.data?.records || []).every((c) => c.ownerId === salesId)
  check('数据隔离：仅本人客户', ownOnly && res.json.data.total < customerTotal, `sales=${res.json?.data?.total} / all=${customerTotal}`)
  res = await call('/system/users?page=1&size=10')
  check('销售访问系统接口被拒绝', res.json?.code === 403)

  // ---- summary ----
  const failed = results.filter((r) => !r.ok)
  console.log('\n========================================')
  console.log(`TOTAL ${results.length}  PASS ${results.length - failed.length}  FAIL ${failed.length}`)
  if (failed.length) {
    console.log('FAILED:')
    failed.forEach((f) => console.log(' - ' + f.name + ' ' + f.detail))
    process.exit(1)
  }
}

run().catch((e) => {
  console.error('SMOKE ERROR', e)
  process.exit(1)
})