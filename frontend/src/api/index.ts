import service, { downloadFile } from './request'

export const authApi = {
  login: (data: any) => service.post('/auth/login', data),
  me: () => service.get('/auth/me'),
  logout: () => service.post('/auth/logout'),
  changePassword: (data: any) => service.put('/auth/password', data)
}

export const userApi = {
  page: (params: any) => service.get('/system/users', { params }),
  options: () => service.get('/system/users/options'),
  create: (data: any) => service.post('/system/users', data),
  update: (id: number, data: any) => service.put(`/system/users/${id}`, data),
  remove: (id: number) => service.delete(`/system/users/${id}`),
  resetPassword: (id: number, password: string) => service.put(`/system/users/${id}/password`, { password })
}

export const roleApi = {
  list: () => service.get('/system/roles'),
  perms: () => service.get('/system/roles/perms'),
  create: (data: any) => service.post('/system/roles', data),
  update: (id: number, data: any) => service.put(`/system/roles/${id}`, data),
  remove: (id: number) => service.delete(`/system/roles/${id}`)
}

export const customerApi = {
  page: (params: any) => service.get('/customers', { params }),
  detail: (id: number) => service.get(`/customers/${id}`),
  options: () => service.get('/customers/options'),
  create: (data: any) => service.post('/customers', data),
  update: (id: number, data: any) => service.put(`/customers/${id}`, data),
  remove: (id: number) => service.delete(`/customers/${id}`),
  importExcel: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return service.post('/customers/import', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  export: (params: any) => downloadFile('/customers/export', '客户列表.xlsx', params)
}

export const contactApi = {
  page: (params: any) => service.get('/contacts', { params }),
  create: (data: any) => service.post('/contacts', data),
  update: (id: number, data: any) => service.put(`/contacts/${id}`, data),
  remove: (id: number) => service.delete(`/contacts/${id}`)
}

export const leadApi = {
  page: (params: any) => service.get('/leads', { params }),
  create: (data: any) => service.post('/leads', data),
  update: (id: number, data: any) => service.put(`/leads/${id}`, data),
  remove: (id: number) => service.delete(`/leads/${id}`),
  convert: (id: number, customerId?: number | null) =>
    service.post(`/leads/${id}/convert`, { customerId: customerId ?? null })
}

export const opportunityApi = {
  page: (params: any) => service.get('/opportunities', { params }),
  board: (params: any) => service.get('/opportunities/board', { params }),
  create: (data: any) => service.post('/opportunities', data),
  update: (id: number, data: any) => service.put(`/opportunities/${id}`, data),
  changeStage: (id: number, stage: number) => service.patch(`/opportunities/${id}/stage`, { stage }),
  remove: (id: number) => service.delete(`/opportunities/${id}`)
}

export const followupApi = {
  page: (params: any) => service.get('/followups', { params }),
  agenda: (days = 7) => service.get('/followups/agenda', { params: { days } }),
  create: (data: any) => service.post('/followups', data),
  update: (id: number, data: any) => service.put(`/followups/${id}`, data),
  remove: (id: number) => service.delete(`/followups/${id}`)
}

export const contractApi = {
  page: (params: any) => service.get('/contracts', { params }),
  options: () => service.get('/contracts/options'),
  detail: (id: number) => service.get(`/contracts/${id}`),
  create: (data: any) => service.post('/contracts', data),
  update: (id: number, data: any) => service.put(`/contracts/${id}`, data),
  remove: (id: number) => service.delete(`/contracts/${id}`)
}

export const paymentApi = {
  page: (params: any) => service.get('/payments', { params }),
  stats: () => service.get('/payments/stats'),
  create: (data: any) => service.post('/payments', data),
  update: (id: number, data: any) => service.put(`/payments/${id}`, data),
  remove: (id: number) => service.delete(`/payments/${id}`),
  markPaid: (id: number, data?: any) => service.post(`/payments/${id}/paid`, data || {})
}

export const dashboardApi = {
  overview: () => service.get('/dashboard/overview')
}