<template>
  <div class="book">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>图书管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增图书
          </el-button>
        </div>
      </template>

      <div class="search-bar">
        <el-select v-model="searchCategoryId" placeholder="选择分类筛选" clearable @change="handleSearch">
          <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
        </el-select>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table :data="bookList" v-loading="loading" style="width: 100%; margin-top: 15px;">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="书名" width="200" />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="isbn" label="ISBN" width="150" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price?.toFixed(2) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="category.name" label="分类" width="100" />
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="form.isbn" placeholder="请输入ISBN" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :precision="2" :min="0" placeholder="请输入价格" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option v-for="cat in categoryList" :key="cat.id" :label="cat.name" :value="cat.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getBooks, getBooksByCategoryId, createBook, updateBook, deleteBook } from '../api/book'
import { getCategories } from '../api/category'

const loading = ref(false)
const bookList = ref([])
const categoryList = ref([])
const searchCategoryId = ref(null)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref(null)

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
    { required: true, message: '请输入书名', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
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
    if (searchCategoryId.value) {
      res = await getBooksByCategoryId(searchCategoryId.value)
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
  searchCategoryId.value = null
  fetchBooks()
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

const resetForm = () => {
  form.id = null
  form.title = ''
  form.author = ''
  form.isbn = ''
  form.price = null
  form.categoryId = null
  form.description = ''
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
  ElMessageBox.confirm(`确定要删除图书"${row.title}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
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
.book {
  max-width: 1400px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 500;
}

.search-bar {
  display: flex;
  gap: 10px;
}
</style>