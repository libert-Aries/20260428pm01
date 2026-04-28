<template>
  <div class="order-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never" @click="filterByStatus('PENDING')">
          <div class="stat-content">
            <div class="stat-icon warning">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.pending }}</span>
              <span class="stat-label">待审批</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never" @click="filterByStatus('WAITING')">
          <div class="stat-content">
            <div class="stat-icon info">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.waiting }}</span>
              <span class="stat-label">待到货</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never" @click="filterByStatus('RECEIVED')">
          <div class="stat-content">
            <div class="stat-icon success">
              <el-icon :size="28"><CircleCheckFilled /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.received }}</span>
              <span class="stat-label">已到货</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never" @click="filterByStatus('CANCELLED')">
          <div class="stat-content">
            <div class="stat-icon danger">
              <el-icon :size="28"><CircleCloseFilled /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.cancelled }}</span>
              <span class="stat-label">已取消</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="content-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon :size="20" color="#e6a23c"><Document /></el-icon>
                <span class="header-title">订购单管理</span>
                <el-tag v-if="currentStatus" :type="getStatusType(currentStatus)" size="large">
                  当前筛选: {{ getStatusLabel(currentStatus) }}
                </el-tag>
              </div>
              <div class="header-right">
                <el-button v-if="currentStatus" @click="resetFilter">
                  <el-icon><RefreshRight /></el-icon>
                  显示全部
                </el-button>
                <el-button type="primary" @click="handleAdd">
                  <el-icon><Plus /></el-icon>
                  新建订购单
                </el-button>
              </div>
            </div>
          </template>

          <el-table 
            :data="orderList" 
            v-loading="loading" 
            style="width: 100%"
            :row-class-name="tableRowClassName"
            stripe
          >
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="orderNo" label="订单编号" width="180">
              <template #default="scope">
                <span class="order-no">{{ scope.row.orderNo }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="bookTitle" label="图书名称" min-width="180">
              <template #default="scope">
                <div class="book-info-cell">
                  <div class="book-icon">
                    <el-icon :size="20" color="#409eff"><Document /></el-icon>
                  </div>
                  <div class="book-details">
                    <span class="book-title">{{ scope.row.bookTitle }}</span>
                    <span class="book-author" v-if="scope.row.bookAuthor">
                      作者: {{ scope.row.bookAuthor }}
                    </span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="订购数量" width="100" align="center">
              <template #default="scope">
                <span class="quantity">{{ scope.row.quantity }} 本</span>
              </template>
            </el-table-column>
            <el-table-column prop="totalAmount" label="总金额" width="120" align="center">
              <template #default="scope">
                <span class="price">
                  ¥{{ scope.row.totalAmount?.toFixed(2) || '0.00' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="light">
                  {{ getStatusLabel(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="orderDate" label="订购日期" width="120" align="center">
              <template #default="scope">
                <span class="date">{{ scope.row.orderDate || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right" align="center">
              <template #default="scope">
                <div class="action-btns">
                  <el-tooltip content="查看详情" placement="top">
                    <el-button 
                      type="primary" 
                      size="small" 
                      :icon="View"
                      @click="handleView(scope.row)"
                      circle
                    />
                  </el-tooltip>
                  <el-tooltip 
                    v-if="scope.row.status === 'PENDING'" 
                    content="审批" 
                    placement="top"
                  >
                    <el-button 
                      type="success" 
                      size="small" 
                      :icon="CircleCheckFilled"
                      @click="handleApprove(scope.row)"
                      circle
                    />
                  </el-tooltip>
                  <el-tooltip 
                    v-if="scope.row.status === 'WAITING'" 
                    content="确认到货" 
                    placement="top"
                  >
                    <el-button 
                      type="warning" 
                      size="small" 
                      :icon="FolderChecked"
                      @click="handleReceive(scope.row)"
                      circle
                    />
                  </el-tooltip>
                  <el-tooltip 
                    v-if="scope.row.status === 'PENDING' || scope.row.status === 'WAITING'" 
                    content="取消订单" 
                    placement="top"
                  >
                    <el-button 
                      type="danger" 
                      size="small" 
                      :icon="CircleCloseFilled"
                      @click="handleCancel(scope.row)"
                      circle
                    />
                  </el-tooltip>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-if="orderList.length === 0 && !loading" description="暂无订购单数据">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新建第一份订购单
            </el-button>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="650px"
      :close-on-click-modal="false"
      class="custom-dialog"
    >
      <el-form 
        :model="form" 
        :rules="rules" 
        ref="formRef" 
        label-width="100px"
        class="custom-form"
      >
        <el-form-item label="订购类型" required>
          <el-radio-group v-model="orderType" @change="handleOrderTypeChange">
            <el-radio value="existing">订购现有图书</el-radio>
            <el-radio value="new">订购新图书</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item 
          v-if="orderType === 'existing'" 
          label="选择图书" 
          prop="bookId"
        >
          <el-select 
            v-model="form.bookId" 
            placeholder="请选择要订购的图书"
            size="large"
            style="width: 100%"
            filterable
            @change="handleBookSelect"
          >
            <el-option-group 
              v-for="cat in groupedBooks" 
              :key="cat.categoryId"
              :label="cat.categoryName"
            >
              <el-option 
                v-for="book in cat.books" 
                :key="book.id"
                :label="book.title + (book.stock > 0 ? ` (库存: ${book.stock})` : ' (库存不足)')"
                :value="book.id"
              />
            </el-option-group>
          </el-select>
        </el-form-item>

        <template v-if="orderType === 'new'">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="图书名称" prop="bookTitle">
                <el-input 
                  v-model="form.bookTitle" 
                  placeholder="请输入图书名称"
                  size="large"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="作者" prop="bookAuthor">
                <el-input 
                  v-model="form.bookAuthor" 
                  placeholder="请输入作者"
                  size="large"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="ISBN" prop="bookIsbn">
                <el-input 
                  v-model="form.bookIsbn" 
                  placeholder="请输入ISBN"
                  size="large"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="分类" prop="categoryId">
                <el-select 
                  v-model="form.categoryId" 
                  placeholder="请选择分类"
                  size="large"
                  style="width: 100%"
                >
                  <el-option 
                    v-for="cat in categoryList" 
                    :key="cat.id" 
                    :label="cat.name" 
                    :value="cat.id" 
                  />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </template>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="订购数量" prop="quantity">
              <el-input-number 
                v-model="form.quantity" 
                :min="1"
                size="large"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单价(元)" prop="unitPrice">
              <el-input-number 
                v-model="form.unitPrice" 
                :precision="2" 
                :min="0"
                :step="0.01"
                size="large"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="供应商" prop="supplierName">
              <el-input 
                v-model="form.supplierName" 
                placeholder="请输入供应商名称"
                size="large"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系方式" prop="supplierContact">
              <el-input 
                v-model="form.supplierContact" 
                placeholder="请输入联系方式"
                size="large"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="预计到货" prop="expectedArrivalDate">
          <el-date-picker
            v-model="form.expectedArrivalDate"
            type="date"
            placeholder="选择预计到货日期"
            size="large"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息（可选）"
            resize="none"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="large" @click="dialogVisible = false">
            <el-icon><Close /></el-icon>
            取消
          </el-button>
          <el-button type="primary" size="large" @click="handleSubmit">
            <el-icon><Check /></el-icon>
            提交订购单
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog 
      v-model="detailVisible" 
      title="订单详情" 
      width="550px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="订单编号">
          <span class="order-no">{{ currentOrder.orderNo }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)" effect="light">
            {{ getStatusLabel(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="图书名称">
          {{ currentOrder.bookTitle }}
        </el-descriptions-item>
        <el-descriptions-item label="作者" v-if="currentOrder.bookAuthor">
          {{ currentOrder.bookAuthor }}
        </el-descriptions-item>
        <el-descriptions-item label="ISBN" v-if="currentOrder.bookIsbn">
          {{ currentOrder.bookIsbn }}
        </el-descriptions-item>
        <el-descriptions-item label="订购数量">
          {{ currentOrder.quantity }} 本
        </el-descriptions-item>
        <el-descriptions-item label="单价">
          ¥{{ currentOrder.unitPrice?.toFixed(2) || '0.00' }}
        </el-descriptions-item>
        <el-descriptions-item label="总金额">
          <span class="price">¥{{ currentOrder.totalAmount?.toFixed(2) || '0.00' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="供应商" v-if="currentOrder.supplierName">
          {{ currentOrder.supplierName }}
        </el-descriptions-item>
        <el-descriptions-item label="订购日期">
          {{ currentOrder.orderDate || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="预计到货日期" v-if="currentOrder.expectedArrivalDate">
          {{ currentOrder.expectedArrivalDate }}
        </el-descriptions-item>
        <el-descriptions-item label="实际到货日期" v-if="currentOrder.actualArrivalDate">
          {{ currentOrder.actualArrivalDate }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" v-if="currentOrder.remark">
          {{ currentOrder.remark }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, 
  Close, 
  Check, 
  Document,
  Clock,
  TrendCharts,
  CircleCheckFilled,
  CircleCloseFilled,
  FolderChecked,
  RefreshRight,
  View
} from '@element-plus/icons-vue'
import { 
  getAllOrders, 
  getOrdersByStatus, 
  createOrder,
  approveOrder,
  receiveOrder,
  cancelOrder,
  countOrdersByStatus
} from '../api/order'
import { getBooks } from '../api/book'
import { getCategories } from '../api/category'

const loading = ref(false)
const orderList = ref([])
const categoryList = ref([])
const bookList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新建订购单')
const formRef = ref(null)
const orderType = ref('new')
const currentStatus = ref(null)
const detailVisible = ref(false)
const currentOrder = ref({})

const stats = reactive({
  pending: 0,
  waiting: 0,
  received: 0,
  cancelled: 0
})

const form = reactive({
  bookId: null,
  bookTitle: '',
  bookAuthor: '',
  bookIsbn: '',
  categoryId: null,
  quantity: 1,
  unitPrice: 0,
  supplierName: '',
  supplierContact: '',
  expectedArrivalDate: null,
  remark: ''
})

const rules = {
  quantity: [
    { required: true, message: '请输入订购数量', trigger: 'blur' }
  ],
  unitPrice: [
    { required: true, message: '请输入单价', trigger: 'blur' }
  ],
  bookTitle: [
    { required: true, message: '请输入图书名称', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  bookId: [
    { required: true, message: '请选择图书', trigger: 'change' }
  ]
}

const groupedBooks = computed(() => {
  const groups = {}
  bookList.value.forEach(book => {
    const catId = book.category?.id || 0
    const catName = book.category?.name || '未分类'
    if (!groups[catId]) {
      groups[catId] = {
        categoryId: catId,
        categoryName: catName,
        books: []
      }
    }
    groups[catId].books.push(book)
  })
  return Object.values(groups)
})

const getStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'APPROVED': 'info',
    'WAITING': 'primary',
    'RECEIVED': 'success',
    'CANCELLED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    'PENDING': '待审批',
    'APPROVED': '已审批',
    'WAITING': '待到货',
    'RECEIVED': '已到货',
    'CANCELLED': '已取消'
  }
  return labels[status] || status
}

const tableRowClassName = ({ rowIndex }) => {
  if (rowIndex % 2 === 1) return 'stripe-row'
  return ''
}

const fetchOrders = async () => {
  loading.value = true
  try {
    let res
    if (currentStatus.value) {
      res = await getOrdersByStatus(currentStatus.value)
    } else {
      res = await getAllOrders()
    }
    orderList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取订购单列表失败')
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const [pendingRes, waitingRes, receivedRes, cancelledRes] = await Promise.all([
      countOrdersByStatus('PENDING'),
      countOrdersByStatus('WAITING'),
      countOrdersByStatus('RECEIVED'),
      countOrdersByStatus('CANCELLED')
    ])
    stats.pending = pendingRes.data || 0
    stats.waiting = waitingRes.data || 0
    stats.received = receivedRes.data || 0
    stats.cancelled = cancelledRes.data || 0
  } catch (error) {
    console.error('获取统计数据失败', error)
  }
}

const fetchBooks = async () => {
  try {
    const res = await getBooks()
    bookList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取图书列表失败')
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categoryList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取分类列表失败')
  }
}

const filterByStatus = (status) => {
  currentStatus.value = status
  fetchOrders()
}

const resetFilter = () => {
  currentStatus.value = null
  fetchOrders()
}

const handleAdd = () => {
  orderType.value = 'new'
  resetForm()
  dialogTitle.value = '新建订购单'
  dialogVisible.value = true
}

const resetForm = () => {
  form.bookId = null
  form.bookTitle = ''
  form.bookAuthor = ''
  form.bookIsbn = ''
  form.categoryId = null
  form.quantity = 1
  form.unitPrice = 0
  form.supplierName = ''
  form.supplierContact = ''
  form.expectedArrivalDate = null
  form.remark = ''
}

const handleOrderTypeChange = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const handleBookSelect = (bookId) => {
  const book = bookList.value.find(b => b.id === bookId)
  if (book) {
    form.bookTitle = book.title
    form.bookAuthor = book.author
    form.bookIsbn = book.isbn
    form.categoryId = book.category?.id
    form.unitPrice = book.price || 0
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      const submitData = {
        bookTitle: form.bookTitle,
        bookAuthor: form.bookAuthor,
        bookIsbn: form.bookIsbn,
        quantity: form.quantity,
        unitPrice: form.unitPrice,
        supplierName: form.supplierName,
        supplierContact: form.supplierContact,
        expectedArrivalDate: form.expectedArrivalDate,
        remark: form.remark
      }
      
      if (orderType.value === 'existing' && form.bookId) {
        submitData.book = { id: form.bookId }
        const book = bookList.value.find(b => b.id === form.bookId)
        if (book?.category?.id) {
          submitData.category = { id: book.category.id }
        }
      } else if (form.categoryId) {
        submitData.category = { id: form.categoryId }
      }
      
      try {
        await createOrder(submitData)
        ElMessage.success('订购单创建成功')
        dialogVisible.value = false
        fetchOrders()
        fetchStats()
      } catch (error) {
        ElMessage.error('创建订购单失败')
      }
    }
  })
}

const handleView = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handleApprove = (row) => {
  ElMessageBox.confirm(
    `确定要审批订单"${row.orderNo}"吗？`,
    '审批确认',
    {
      confirmButtonText: '确认审批',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await approveOrder(row.id)
      ElMessage.success('审批成功')
      fetchOrders()
      fetchStats()
    } catch (error) {
      ElMessage.error('审批失败')
    }
  }).catch(() => {})
}

const handleReceive = (row) => {
  ElMessageBox.confirm(
    `确定要确认订单"${row.orderNo}"已到货吗？\n确认后将自动更新库存或创建新图书记录。`,
    '到货确认',
    {
      confirmButtonText: '确认到货',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await receiveOrder(row.id)
      ElMessage.success('已确认到货，库存已更新')
      fetchOrders()
      fetchStats()
      fetchBooks()
    } catch (error) {
      ElMessage.error('确认到货失败')
    }
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm(
    `确定要取消订单"${row.orderNo}"吗？`,
    '取消确认',
    {
      confirmButtonText: '确认取消',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await cancelOrder(row.id)
      ElMessage.success('订单已取消')
      fetchOrders()
      fetchStats()
    } catch (error) {
      ElMessage.error('取消订单失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchOrders()
  fetchStats()
  fetchBooks()
  fetchCategories()
})
</script>

<style scoped>
.order-page {
  max-width: 100%;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  border: none;
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon.warning {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.stat-icon.info {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
}

.stat-icon.success {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: #fff;
}

.stat-icon.danger {
  background: linear-gradient(135deg, #ff416c 0%, #ff4b2b 100%);
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.content-card {
  border-radius: 12px;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.order-no {
  font-family: 'Consolas', monospace;
  font-size: 13px;
  color: #409eff;
  font-weight: 500;
}

.book-info-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.book-icon {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.book-details {
  display: flex;
  flex-direction: column;
}

.book-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.book-author {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.quantity {
  font-weight: 500;
  color: #e6a23c;
}

.price {
  font-size: 15px;
  font-weight: 700;
  color: #f56c6c;
}

.date {
  font-size: 13px;
  color: #606266;
}

.action-btns {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.custom-form {
  padding: 10px 0;
}

.custom-form .el-input__inner {
  border-radius: 8px;
}

.custom-form .el-input-number {
  border-radius: 8px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.dialog-footer .el-button {
  border-radius: 8px;
  padding: 12px 24px;
}

.stripe-row {
  background: #fafafa;
}

:deep(.el-table th) {
  background: linear-gradient(180deg, #f5f7fa 0%, #e4e7ed 100%);
  font-weight: 600;
  color: #303133;
}

:deep(.el-table td) {
  padding: 14px 0;
}

:deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #ebeef5;
}

:deep(.el-dialog__title) {
  font-weight: 600;
  font-size: 18px;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

:deep(.el-dialog__footer) {
  padding: 16px 24px;
  border-top: 1px solid #ebeef5;
}
</style>