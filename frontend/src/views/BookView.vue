<template>
  <div class="book-page">
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-icon primary">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ bookList.length }}</span>
              <span class="stat-label">图书总数</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-icon success">
              <el-icon :size="28"><FolderOpened /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ categoryList.length }}</span>
              <span class="stat-label">分类数量</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-icon warning">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">¥{{ totalPrice }}</span>
              <span class="stat-label">总价值</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="never">
          <div class="stat-content">
            <div class="stat-icon info">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ lastUpdate }}</span>
              <span class="stat-label">最后更新</span>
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
                <el-icon :size="20" color="#67c23a"><Document /></el-icon>
                <span class="header-title">图书列表</span>
              </div>
              <div class="header-right">
                <el-button type="primary" @click="handleAdd">
                  <el-icon><Plus /></el-icon>
                  新增图书
                </el-button>
              </div>
            </div>
          </template>

          <div class="search-section">
            <el-form :inline="true" :model="searchForm" class="search-form">
              <el-form-item label="分类筛选">
                <el-select 
                  v-model="searchForm.categoryId" 
                  placeholder="全部分类" 
                  clearable 
                  style="width: 200px"
                >
                  <el-option label="全部分类" :value="null" />
                  <el-option 
                    v-for="cat in categoryList" 
                    :key="cat.id" 
                    :label="cat.name" 
                    :value="cat.id" 
                  />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSearch">
                  <el-icon><Search /></el-icon>
                  查询
                </el-button>
                <el-button @click="handleReset">
                  <el-icon><RefreshRight /></el-icon>
                  重置
                </el-button>
              </el-form-item>
            </el-form>
          </div>

          <el-table 
            :data="bookList" 
            v-loading="loading" 
            style="width: 100%"
            :row-class-name="tableRowClassName"
            stripe
          >
            <el-table-column type="index" label="序号" width="60" align="center" />
            <el-table-column prop="title" label="书名" min-width="200">
              <template #default="scope">
                <div class="title-cell">
                  <div class="book-icon">
                    <el-icon :size="24" color="#409eff"><Document /></el-icon>
                  </div>
                  <div class="book-info">
                    <span class="book-title">{{ scope.row.title }}</span>
                    <span class="book-author">作者: {{ scope.row.author || '未知' }}</span>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="isbn" label="ISBN" width="160">
              <template #default="scope">
                <span v-if="scope.row.isbn" class="isbn-text">
                  {{ scope.row.isbn }}
                </span>
                <span v-else class="empty-isbn">
                  <el-icon><InfoFilled /></el-icon>
                  未填写
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="price" label="价格" width="120" align="center">
              <template #default="scope">
                <span class="price-text">
                  ¥{{ scope.row.price?.toFixed(2) || '0.00' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="category.name" label="分类" width="120" align="center">
              <template #default="scope">
                <el-tag v-if="scope.row.category" type="primary" effect="light" size="small">
                  {{ scope.row.category.name }}
                </el-tag>
                <el-tag v-else type="info" size="small">未分类</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="170">
              <template #default="scope">
                <div class="time-cell">
                  <el-icon color="#909399"><Calendar /></el-icon>
                  <span>{{ formatDate(scope.row.createdAt) }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right" align="center">
              <template #default="scope">
                <div class="action-btns">
                  <el-tooltip content="编辑" placement="top">
                    <el-button 
                      type="primary" 
                      size="small" 
                      :icon="Edit"
                      @click="handleEdit(scope.row)"
                      circle
                    />
                  </el-tooltip>
                  <el-tooltip content="删除" placement="top">
                    <el-button 
                      type="danger" 
                      size="small" 
                      :icon="Delete"
                      @click="handleDelete(scope.row)"
                      circle
                    />
                  </el-tooltip>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-if="bookList.length === 0 && !loading" description="暂无图书数据">
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              添加第一本图书
            </el-button>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="600px"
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
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="书名" prop="title">
              <el-input 
                v-model="form.title" 
                placeholder="请输入书名"
                size="large"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="作者" prop="author">
              <el-input 
                v-model="form.author" 
                placeholder="请输入作者"
                size="large"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="ISBN" prop="isbn">
              <el-input 
                v-model="form.isbn" 
                placeholder="请输入ISBN"
                size="large"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number 
                v-model="form.price" 
                :precision="2" 
                :min="0"
                :step="0.01"
                size="large"
                style="width: 100%"
                placeholder="请输入价格"
              />
            </el-form-item>
          </el-col>
        </el-row>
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
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入图书描述（可选）"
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
            {{ isEdit ? '保存修改' : '确认新增' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, 
  Edit, 
  Delete, 
  Document,
  FolderOpened,
  TrendCharts,
  Clock,
  Calendar,
  InfoFilled,
  Close,
  Check,
  Search,
  RefreshRight
} from '@element-plus/icons-vue'
import { getBooks, getBooksByCategoryId, createBook, updateBook, deleteBook } from '../api/book'
import { getCategories } from '../api/category'

const loading = ref(false)
const bookList = ref([])
const categoryList = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref(null)

const searchForm = reactive({
  categoryId: null
})

const form = reactive({
  id: null,
  title: '',
  author: '',
  isbn: '',
  price: null,
  categoryId: null,
  description: ''
})

const rules = {
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

const totalPrice = computed(() => {
  const total = bookList.value.reduce((sum, book) => sum + (book.price || 0), 0)
  return total.toFixed(2)
})

const lastUpdate = computed(() => {
  if (bookList.value.length === 0) return '-'
  const latest = bookList.value.reduce((a, b) => 
    new Date(a.createdAt) > new Date(b.createdAt) ? a : b
  )
  return formatDate(latest.createdAt)
})

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const tableRowClassName = ({ rowIndex }) => {
  if (rowIndex % 2 === 1) return 'stripe-row'
  return ''
}

const fetchCategories = async () => {
  try {
    const res = await getCategories()
    categoryList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取分类列表失败')
  }
}

const fetchBooks = async () => {
  loading.value = true
  try {
    let res
    if (searchForm.categoryId) {
      res = await getBooksByCategoryId(searchForm.categoryId)
    } else {
      res = await getBooks()
    }
    bookList.value = res.data || []
  } catch (error) {
    ElMessage.error('获取图书列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchBooks()
}

const handleReset = () => {
  searchForm.categoryId = null
  fetchBooks()
}

const resetForm = () => {
  form.id = null
  form.title = ''
  form.author = ''
  form.isbn = ''
  form.price = null
  form.categoryId = null
  form.description = ''
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增图书'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  dialogTitle.value = '编辑图书'
  form.id = row.id
  form.title = row.title
  form.author = row.author
  form.isbn = row.isbn
  form.price = row.price
  form.categoryId = row.category?.id
  form.description = row.description
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      const submitData = {
        title: form.title,
        author: form.author,
        isbn: form.isbn,
        price: form.price,
        description: form.description,
        category: { id: form.categoryId }
      }
      
      try {
        if (isEdit.value) {
          await updateBook(form.id, submitData)
          ElMessage.success('更新成功')
        } else {
          await createBook(submitData)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        fetchBooks()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除图书"${row.title}"吗？`,
    '删除确认',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      icon: 'WarningFilled'
    }
  ).then(async () => {
    try {
      await deleteBook(row.id)
      ElMessage.success('删除成功')
      fetchBooks()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchCategories()
  fetchBooks()
})
</script>

<style scoped>
.book-page {
  max-width: 100%;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  border: none;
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

.stat-icon.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.stat-icon.success {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: #fff;
}

.stat-icon.warning {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.stat-icon.info {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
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

.search-section {
  margin-bottom: 16px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
}

.search-form {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.title-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.book-icon {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.book-info {
  display: flex;
  flex-direction: column;
}

.book-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.book-author {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.isbn-text {
  font-family: 'Consolas', monospace;
  font-size: 13px;
  color: #606266;
}

.empty-isbn {
  color: #c0c4cc;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.price-text {
  font-size: 15px;
  font-weight: 700;
  color: #f56c6c;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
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

.custom-form .el-textarea__inner {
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