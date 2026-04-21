import type {
  BorrowRequest,
  CreateEquipmentRequest,
  EquipmentCategory,
  EquipmentItem,
  PageResponse,
  ReturnRequest,
  UpdateEquipmentRequest,
} from './types'

const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080'

async function http<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(init?.headers ?? {}),
    },
  })

  if (!res.ok) {
    const txt = await res.text().catch(() => '')
    throw new Error(txt || `HTTP ${res.status}`)
  }
  if (res.status === 204) return undefined as T
  return (await res.json()) as T
}

export const equipmentApi = {
  list(params: { q?: string; category?: EquipmentCategory | ''; page: number; size: number }) {
    const sp = new URLSearchParams()
    if (params.q) sp.set('q', params.q)
    if (params.category) sp.set('category', params.category)
    sp.set('page', String(params.page))
    sp.set('size', String(params.size))
    return http<PageResponse<EquipmentItem>>(`/api/equipment?${sp.toString()}`)
  },
  get(id: number) {
    return http<EquipmentItem>(`/api/equipment/${id}`)
  },
  create(body: CreateEquipmentRequest) {
    return http<EquipmentItem>('/api/equipment', {
      method: 'POST',
      body: JSON.stringify(body),
    })
  },
  update(id: number, body: UpdateEquipmentRequest) {
    return http<EquipmentItem>(`/api/equipment/${id}`, {
      method: 'PUT',
      body: JSON.stringify(body),
    })
  },
  remove(id: number) {
    return http<void>(`/api/equipment/${id}`, { method: 'DELETE' })
  },
  borrow(id: number, body: BorrowRequest) {
    return http<EquipmentItem>(`/api/equipment/${id}/borrow`, {
      method: 'POST',
      body: JSON.stringify(body),
    })
  },
  return(id: number, body?: ReturnRequest) {
    return http<EquipmentItem>(`/api/equipment/${id}/return`, {
      method: 'POST',
      body: body ? JSON.stringify(body) : undefined,
    })
  },
}
