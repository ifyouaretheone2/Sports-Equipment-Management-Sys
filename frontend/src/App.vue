<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { equipmentApi } from './api'
import type {
  BorrowRequest,
  CreateEquipmentRequest,
  EquipmentCategory,
  EquipmentItem,
  EquipmentStatus,
  UpdateEquipmentRequest,
} from './types'

const CATEGORY_OPTIONS: { value: EquipmentCategory; label: string }[] = [
  { value: 'BALL', label: '球类' },
  { value: 'RACKET', label: '球拍' },
  { value: 'FITNESS', label: '健身' },
  { value: 'PROTECTION', label: '护具' },
  { value: 'OTHER', label: '其它' },
]

const STATUS_OPTIONS: { value: EquipmentStatus; label: string }[] = [
  { value: 'AVAILABLE', label: '可用' },
  { value: 'BORROWED', label: '借出' },
  { value: 'MAINTENANCE', label: '维修' },
  { value: 'LOST', label: '丢失' },
]

function getStatusLabel(status?: EquipmentStatus | null): string {
  if (!status) return '-'
  const opt = STATUS_OPTIONS.find((o) => o.value === status)
  return opt?.label ?? status
}

function formatDateTime(iso?: string | null): string {
  if (!iso) return '-'
  const d = new Date(iso)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function getDefaultDueDate(): string {
  const d = new Date()
  d.setDate(d.getDate() + 7)
  return d.toISOString().slice(0, 16)
}

const query = reactive({
  q: '',
  category: '' as '' | EquipmentCategory,
  page: 1,
  size: 10,
})

const loading = ref(false)
const errorMsg = ref<string | null>(null)
const rows = ref<EquipmentItem[]>([])
const total = ref(0)

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / query.size)))

async function load() {
  loading.value = true
  errorMsg.value = null
  try {
    const res = await equipmentApi.list(query)
    rows.value = res.items
    total.value = res.total
    if (query.page > totalPages.value) query.page = totalPages.value
  } catch (e: any) {
    errorMsg.value = e?.message ?? String(e)
  } finally {
    loading.value = false
  }
}

watch(
  () => [query.page, query.size] as const,
  () => {
    void load()
  },
)

onMounted(() => {
  void load()
})

function applyFilter() {
  query.page = 1
  void load()
}

function resetFilter() {
  query.q = ''
  query.category = ''
  query.page = 1
  query.size = 10
  void load()
}

const dialogOpen = ref(false)
const dialogMode = ref<'create' | 'edit'>('create')
const editingId = ref<number | null>(null)

const form = reactive<CreateEquipmentRequest>({
  name: '',
  category: 'BALL',
  quantity: 1,
  location: '',
  status: 'AVAILABLE',
})

const formError = ref<string | null>(null)
const saving = ref(false)

function openCreate() {
  dialogMode.value = 'create'
  editingId.value = null
  form.name = ''
  form.category = 'BALL'
  form.quantity = 1
  form.location = ''
  form.status = 'AVAILABLE'
  formError.value = null
  dialogOpen.value = true
}

function openEdit(row: EquipmentItem) {
  dialogMode.value = 'edit'
  editingId.value = row.id
  form.name = row.name
  form.category = row.category
  form.quantity = row.quantity
  form.location = row.location ?? ''
  form.status = row.status ?? 'AVAILABLE'
  formError.value = null
  dialogOpen.value = true
}

function closeDialog() {
  dialogOpen.value = false
}

function validateForm() {
  if (!form.name.trim()) return '请输入器材名称'
  if (form.quantity < 0) return '数量不能小于 0'
  return null
}

async function submit() {
  formError.value = validateForm()
  if (formError.value) return

  saving.value = true
  try {
    if (dialogMode.value === 'create') {
      await equipmentApi.create({
        ...form,
        name: form.name.trim(),
        location: form.location?.trim() || null,
      })
    } else {
      const id = editingId.value
      if (id == null) throw new Error('Missing id')
      const body: UpdateEquipmentRequest = {
        name: form.name.trim(),
        category: form.category,
        quantity: form.quantity,
        location: form.location?.trim() || null,
        status: form.status,
      }
      await equipmentApi.update(id, body)
    }
    dialogOpen.value = false
    void load()
  } catch (e: any) {
    formError.value = e?.message ?? String(e)
  } finally {
    saving.value = false
  }
}

async function removeRow(row: EquipmentItem) {
  if (!confirm(`确定删除：${row.name}？`)) return
  try {
    await equipmentApi.remove(row.id)
    void load()
  } catch (e: any) {
    alert(e?.message ?? String(e))
  }
}

const borrowDialogOpen = ref(false)
const borrowingRow = ref<EquipmentItem | null>(null)
const borrowForm = reactive<BorrowRequest>({
  borrower: '',
  dueAt: getDefaultDueDate(),
})
const borrowError = ref<string | null>(null)
const borrowing = ref(false)

function openBorrow(row: EquipmentItem) {
  borrowingRow.value = row
  borrowForm.borrower = ''
  borrowForm.dueAt = getDefaultDueDate()
  borrowError.value = null
  borrowDialogOpen.value = true
}

function closeBorrowDialog() {
  borrowDialogOpen.value = false
  borrowingRow.value = null
}

function validateBorrowForm() {
  if (!borrowForm.borrower.trim()) return '请输入借用人'
  if (!borrowForm.dueAt) return '请选择归还日期'
  const dueDate = new Date(borrowForm.dueAt)
  if (dueDate <= new Date()) return '归还日期必须在未来'
  return null
}

async function submitBorrow() {
  borrowError.value = validateBorrowForm()
  if (borrowError.value) return
  if (!borrowingRow.value) return

  borrowing.value = true
  try {
    await equipmentApi.borrow(borrowingRow.value.id, {
      borrower: borrowForm.borrower.trim(),
      dueAt: new Date(borrowForm.dueAt).toISOString(),
    })
    closeBorrowDialog()
    void load()
  } catch (e: any) {
    borrowError.value = e?.message ?? String(e)
  } finally {
    borrowing.value = false
  }
}

async function returnItem(row: EquipmentItem) {
  if (!confirm(`确定归还：${row.name}？`)) return
  try {
    await equipmentApi.return(row.id)
    void load()
  } catch (e: any) {
    alert(e?.message ?? String(e))
  }
}
</script>

<template>
  <div class="page">
    <header class="topbar">
      <div class="brand">
        <div class="title">体育器材管理（无数据库）</div>
        <div class="subtitle">Vue3 + Spring Boot，小体量 CRUD</div>
      </div>
      <div class="actions">
        <button class="btn primary" @click="openCreate">新增器材</button>
      </div>
    </header>

    <section class="card">
      <div class="filters">
        <div class="field">
          <label>关键字</label>
          <input v-model="query.q" placeholder="名称 / 位置 / 状态 / 借用人" @keyup.enter="applyFilter" />
        </div>
        <div class="field">
          <label>分类</label>
          <select v-model="query.category">
            <option value="">全部</option>
            <option v-for="c in CATEGORY_OPTIONS" :key="c.value" :value="c.value">{{ c.label }}</option>
          </select>
        </div>
        <div class="filter-actions">
          <button class="btn" :disabled="loading" @click="applyFilter">查询</button>
          <button class="btn ghost" :disabled="loading" @click="resetFilter">重置</button>
        </div>
      </div>

      <div v-if="errorMsg" class="alert error">
        {{ errorMsg }}
      </div>

      <div class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th class="col-id">ID</th>
              <th>名称</th>
              <th class="col-cat">分类</th>
              <th class="col-qty">数量</th>
              <th>存放位置</th>
              <th class="col-status">状态</th>
              <th class="col-borrower">借用人</th>
              <th class="col-date">借用时间</th>
              <th class="col-date">应归还时间</th>
              <th class="col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="loading">
              <td colspan="10" class="muted">加载中...</td>
            </tr>
            <tr v-else-if="rows.length === 0">
              <td colspan="10" class="muted">暂无数据</td>
            </tr>
            <tr v-for="r in rows" :key="r.id" :class="{ 'row-overdue': r.dueAt && new Date(r.dueAt) < new Date() }">
              <td class="mono">{{ r.id }}</td>
              <td>{{ r.name }}</td>
              <td>
                {{ CATEGORY_OPTIONS.find((x) => x.value === r.category)?.label ?? r.category }}
              </td>
              <td class="mono">{{ r.quantity }}</td>
              <td>{{ r.location || '-' }}</td>
              <td>
                <span :class="['status-badge', 'status-' + (r.status || 'AVAILABLE').toLowerCase()]">
                  {{ getStatusLabel(r.status) }}
                </span>
              </td>
              <td>{{ r.borrower || '-' }}</td>
              <td>{{ formatDateTime(r.borrowedAt) }}</td>
              <td>{{ formatDateTime(r.dueAt) }}</td>
              <td class="row-actions">
                <button
                  v-if="r.status === 'AVAILABLE'"
                  class="btn small"
                  style="background: rgba(80, 200, 120, 0.2); border-color: rgba(80, 200, 120, 0.4)"
                  @click="openBorrow(r)"
                >
                  借用
                </button>
                <button
                  v-if="r.status === 'BORROWED'"
                  class="btn small"
                  style="background: rgba(255, 180, 80, 0.2); border-color: rgba(255, 180, 80, 0.4)"
                  @click="returnItem(r)"
                >
                  归还
                </button>
                <button class="btn small" @click="openEdit(r)">编辑</button>
                <button class="btn small danger" @click="removeRow(r)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="pager">
        <div class="meta">共 {{ total }} 条</div>
        <div class="pager-controls">
          <button class="btn small" :disabled="query.page <= 1 || loading" @click="query.page--">上一页</button>
          <span class="mono">{{ query.page }} / {{ totalPages }}</span>
          <button class="btn small" :disabled="query.page >= totalPages || loading" @click="query.page++">
            下一页
          </button>
          <select v-model.number="query.size" :disabled="loading">
            <option :value="5">5 / 页</option>
            <option :value="10">10 / 页</option>
            <option :value="20">20 / 页</option>
            <option :value="50">50 / 页</option>
          </select>
        </div>
      </div>
    </section>

    <div v-if="dialogOpen" class="modal-mask" @click.self="closeDialog">
      <div class="modal">
        <div class="modal-head">
          <div class="modal-title">{{ dialogMode === 'create' ? '新增器材' : '编辑器材' }}</div>
          <button class="icon-btn" @click="closeDialog">×</button>
        </div>
        <div class="modal-body">
          <div v-if="formError" class="alert error">{{ formError }}</div>

          <div class="grid">
            <div class="field">
              <label>名称</label>
              <input v-model="form.name" placeholder="例如：篮球 / 哑铃(10kg)" />
            </div>
            <div class="field">
              <label>分类</label>
              <select v-model="form.category">
                <option v-for="c in CATEGORY_OPTIONS" :key="c.value" :value="c.value">{{ c.label }}</option>
              </select>
            </div>
            <div class="field">
              <label>数量</label>
              <input v-model.number="form.quantity" type="number" min="0" />
            </div>
            <div class="field">
              <label>位置</label>
              <input v-model="form.location" placeholder="例如：器材室-A" />
            </div>
            <div class="field">
              <label>状态</label>
              <select v-model="form.status">
                <option v-for="s in STATUS_OPTIONS" :key="s.value" :value="s.value">{{ s.label }}</option>
              </select>
            </div>
          </div>
        </div>
        <div class="modal-foot">
          <button class="btn ghost" :disabled="saving" @click="closeDialog">取消</button>
          <button class="btn primary" :disabled="saving" @click="submit">
            {{ saving ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="borrowDialogOpen" class="modal-mask" @click.self="closeBorrowDialog">
      <div class="modal" style="max-width: 480px">
        <div class="modal-head">
          <div class="modal-title">借用器材</div>
          <button class="icon-btn" @click="closeBorrowDialog">×</button>
        </div>
        <div class="modal-body">
          <div v-if="borrowError" class="alert error">{{ borrowError }}</div>

          <div class="field" style="margin-bottom: 16px">
            <label>器材</label>
            <div class="muted" style="padding: 8px 0; font-size: 14px">
              {{ borrowingRow?.name }} (#{{ borrowingRow?.id }})
            </div>
          </div>

          <div class="field">
            <label>借用人</label>
            <input v-model="borrowForm.borrower" placeholder="请输入借用人姓名" />
          </div>

          <div class="field">
            <label>应归还日期</label>
            <input v-model="borrowForm.dueAt" type="datetime-local" />
          </div>
        </div>
        <div class="modal-foot">
          <button class="btn ghost" :disabled="borrowing" @click="closeBorrowDialog">取消</button>
          <button class="btn primary" :disabled="borrowing" @click="submitBorrow">
            {{ borrowing ? '处理中...' : '确认借用' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page {
  max-width: 1300px;
  margin: 28px auto;
  padding: 0 16px;
}

.topbar {
  display: flex;
  align-items: end;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.brand .title {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 0.2px;
}

.brand .subtitle {
  margin-top: 4px;
  color: rgba(255, 255, 255, 0.66);
  font-size: 13px;
}

.card {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 14px;
  padding: 14px;
  box-shadow: 0 14px 40px rgba(0, 0, 0, 0.25);
}

.filters {
  display: grid;
  grid-template-columns: 1fr 220px auto;
  gap: 12px;
  align-items: end;
  margin-bottom: 10px;
}

.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.field label {
  display: block;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.66);
  margin-bottom: 6px;
}

input,
select {
  width: 100%;
  padding: 10px 10px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  background: rgba(0, 0, 0, 0.25);
  color: rgba(255, 255, 255, 0.92);
  outline: none;
  box-sizing: border-box;
}

input:focus,
select:focus {
  border-color: rgba(100, 180, 255, 0.8);
}

.filter-actions {
  display: flex;
  gap: 10px;
}

.btn {
  border: 1px solid rgba(255, 255, 255, 0.16);
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.92);
  padding: 10px 12px;
  border-radius: 10px;
  cursor: pointer;
  user-select: none;
}

.btn:hover {
  background: rgba(255, 255, 255, 0.09);
}

.btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.btn.primary {
  background: linear-gradient(135deg, rgba(70, 140, 255, 0.95), rgba(125, 90, 255, 0.95));
  border-color: rgba(100, 180, 255, 0.32);
}

.btn.ghost {
  background: transparent;
}

.btn.danger {
  border-color: rgba(255, 110, 110, 0.35);
  background: rgba(255, 110, 110, 0.12);
}

.btn.small {
  padding: 6px 10px;
  border-radius: 9px;
  font-size: 12px;
}

.table-wrap {
  overflow: auto;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.table {
  width: 100%;
  border-collapse: collapse;
  min-width: 1100px;
}

.table th,
.table td {
  padding: 10px 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  text-align: left;
}

.table th {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.75);
  background: rgba(0, 0, 0, 0.2);
}

.muted {
  color: rgba(255, 255, 255, 0.66);
  text-align: center;
}

.mono {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, 'Liberation Mono', 'Courier New', monospace;
}

.col-id {
  width: 88px;
}

.col-cat {
  width: 96px;
}

.col-qty {
  width: 90px;
}

.col-status {
  width: 100px;
}

.col-borrower {
  width: 110px;
}

.col-date {
  width: 150px;
}

.col-actions {
  width: 280px;
}

.row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.status-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.status-available {
  background: rgba(80, 200, 120, 0.2);
  color: rgba(120, 255, 180, 0.9);
}

.status-borrowed {
  background: rgba(255, 180, 80, 0.2);
  color: rgba(255, 200, 120, 0.9);
}

.status-maintenance {
  background: rgba(100, 140, 255, 0.2);
  color: rgba(140, 180, 255, 0.9);
}

.status-lost {
  background: rgba(255, 100, 100, 0.2);
  color: rgba(255, 140, 140, 0.9);
}

.row-overdue {
  background: rgba(255, 100, 100, 0.05);
}

.row-overdue td {
  color: rgba(255, 180, 180, 0.9);
}

.pager {
  margin-top: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.pager-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.alert {
  margin: 10px 0;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  background: rgba(0, 0, 0, 0.2);
  color: rgba(255, 255, 255, 0.92);
}

.alert.error {
  border-color: rgba(255, 110, 110, 0.35);
  background: rgba(255, 110, 110, 0.12);
}

.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 18px;
  z-index: 1000;
}

.modal {
  width: min(720px, 100%);
  background: rgba(15, 18, 25, 0.96);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 16px;
  box-shadow: 0 20px 70px rgba(0, 0, 0, 0.55);
}

.modal-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.modal-title {
  font-weight: 700;
}

.icon-btn {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  background: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.92);
  cursor: pointer;
  font-size: 18px;
  line-height: 1;
}

.modal-body {
  padding: 14px;
}

.modal-foot {
  padding: 12px 14px;
  display: flex;
  justify-content: end;
  gap: 10px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

@media (max-width: 760px) {
  .filters {
    grid-template-columns: 1fr;
  }
  .grid {
    grid-template-columns: 1fr;
  }
}
</style>
