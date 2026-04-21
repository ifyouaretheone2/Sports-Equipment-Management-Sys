export type EquipmentCategory = 'BALL' | 'RACKET' | 'FITNESS' | 'PROTECTION' | 'OTHER'

export interface EquipmentItem {
  id: number
  name: string
  category: EquipmentCategory
  quantity: number
  location?: string | null
  status?: string | null
  createdAt: string
  updatedAt: string
}

export interface PageResponse<T> {
  items: T[]
  total: number
}

export interface CreateEquipmentRequest {
  name: string
  category: EquipmentCategory
  quantity: number
  location?: string | null
  status?: string | null
}

export interface UpdateEquipmentRequest {
  name?: string
  category?: EquipmentCategory
  quantity?: number
  location?: string | null
  status?: string | null
}

