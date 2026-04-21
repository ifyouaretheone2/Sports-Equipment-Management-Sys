export type EquipmentCategory = 'BALL' | 'RACKET' | 'FITNESS' | 'PROTECTION' | 'OTHER'

export type EquipmentStatus = 'AVAILABLE' | 'BORROWED' | 'MAINTENANCE' | 'LOST'

export interface EquipmentItem {
  id: number
  name: string
  category: EquipmentCategory
  quantity: number
  location?: string | null
  status?: EquipmentStatus | null
  borrower?: string | null
  borrowedAt?: string | null
  dueAt?: string | null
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
  status?: EquipmentStatus | null
}

export interface UpdateEquipmentRequest {
  name?: string
  category?: EquipmentCategory
  quantity?: number
  location?: string | null
  status?: EquipmentStatus | null
}

export interface BorrowRequest {
  borrower: string
  dueAt: string
}

export interface ReturnRequest {
  notes?: string
}
