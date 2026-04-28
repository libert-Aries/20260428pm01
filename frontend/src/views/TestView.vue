<template>
  <div class="test-page">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="test-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon :size="22" color="#409eff"><Connection /></el-icon>
                <span class="header-title">前后端连接测试</span>
              </div>
              <el-tag :type="serverStatus === 'online' ? 'success' : 'info'">
                <el-icon class="status-icon" v-if="serverStatus === 'online'"><CircleCheckFilled /></el-icon>
                <el-icon class="status-icon" v-else><CircleCloseFilled /></el-icon>
                {{ serverStatus === 'online' ? '服务已连接' : '等待测试' }}
              </el-tag>
            </div>
          </template>

          <div class="test-section">
            <h4 class="section-label">
              <el-icon><Pointer /></el-icon>
              测试接口
            </h4>
            
            <div class="test-buttons">
              <el-button type="primary" size="large" @click="handleTestHello" :loading="helloLoading">
                <el-icon><ChatDotRound /></el-icon>
                测试 Hello 接口
              </el-button>
              <el-button type="success" size="large" @click="handleTestConnection" :loading="connLoading">
                <el-icon><Link /></el-icon>
                测试连接接口
              </el-button>
            </div>
          </div>

          <el-divider content-position="left">
            <span class="divider-text">
              <el-icon><Document /></el-icon>
              响应结果
            </span>
          </el-divider>

          <div v-if="responseData" class="response-section">
            <div class="response-header">
              <div class="response-title">
                <el-icon :size="20" :color="responseData.code === 200 ? '#67c23a' : '#f56c6c'">
                  <component :is="responseData.code === 200 ? 'CircleCheckFilled' : 'CircleCloseFilled'" />
                </el-icon>
                <span>请求 {{ responseData.code === 200 ? '成功' : '失败' }}</span>
              </div>
              <el-tag :type="responseData.code === 200 ? 'success' : 'danger'" size="large">
                状态码: {{ responseData.code }}
              </el-tag>
            </div>

            <el-descriptions :column="1" border class="response-desc">
              <el-descriptions-item label="消息">
                <span class="message-text">{{ responseData.message }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="响应数据">
                <div class="json-container">
                  <div class="json-header">
                    <el-icon><DocumentCopy /></el-icon>
                    <span>JSON 数据</span>
                    <el-button type="primary" link size="small" @click="copyJson">
                      <el-icon><CopyDocument /></el-icon>
                      复制
                    </el-button>
                  </div>
                  <pre class="json-data" v-highlight="JSON.stringify(responseData.data, null, 2)">
                    {{ JSON.stringify(responseData.data, null, 2) }}
                  </pre>
                </div>
              </el-descriptions-item>
            </el-descriptions>
          </div>

          <el-empty v-else description="点击上方按钮测试接口连接" class="empty-state">
            <template #image>
              <el-icon :size="80" color="#c0c4cc"><Connection /></el-icon>
            </template>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon :size="20" color="#409eff"><InfoFilled /></el-icon>
              <span>接口信息</span>
            </div>
          </template>
          <el-table :data="apiList" style="width: 100%" :show-header="false">
            <el-table-column prop="method" width="80">
              <template #default="scope">
                <el-tag :type="getMethodType(scope.row.method)" size="small">
                  {{ scope.row.method }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="path">
              <template #default="scope">
                <code class="api-path">{{ scope.row.path }}</code>
              </template>
            </el-table-column>
            <el-table-column prop="desc" width="120">
              <template #default="scope">
                <span class="api-desc">{{ scope.row.desc }}</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="info-card" shadow="never">
          <template #header>
            <div class="card-header">
              <el-icon :size="20" color="#67c23a"><Tools /></el-icon>
              <span>连接配置</span>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="前端地址">
              <el-tag type="primary">http://localhost:3000</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="后端地址">
              <el-tag type="success">http://localhost:8080</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="代理配置">
              <span class="proxy-info">/api → http://localhost:8080/api</span>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Connection, 
  Pointer, 
  ChatDotRound, 
  Link,
  Document,
  CircleCheckFilled,
  CircleCloseFilled,
  InfoFilled,
  Tools,
  DocumentCopy,
  CopyDocument
} from '@element-plus/icons-vue'
import { testHello as apiTestHello, testConnection as apiTestConnection } from '../api/test'

const responseData = ref(null)
const serverStatus = ref('idle')
const helloLoading = ref(false)
const connLoading = ref(false)

const apiList = [
  { method: 'GET', path: '/api/test/hello', desc: 'Hello 测试' },
  { method: 'GET', path: '/api/test/connection', desc: '连接测试' },
  { method: 'GET', path: '/api/categories', desc: '获取分类' },
  { method: 'GET', path: '/api/books', desc: '获取图书' }
]

const getMethodType = (method) => {
  const types = {
    'GET': 'success',
    'POST': 'primary',
    'PUT': 'warning',
    'DELETE': 'danger'
  }
  return types[method] || 'info'
}

const handleTestHello = async () => {
  helloLoading.value = true
  try {
    const res = await apiTestHello()
    responseData.value = res
    serverStatus.value = 'online'
    ElMessage.success('Hello 接口测试成功！')
  } catch (error) {
    serverStatus.value = 'offline'
    ElMessage.error('Hello 接口测试失败：' + error.message)
  } finally {
    helloLoading.value = false
  }
}

const handleTestConnection = async () => {
  connLoading.value = true
  try {
    const res = await apiTestConnection()
    responseData.value = res
    serverStatus.value = 'online'
    ElMessage.success('连接接口测试成功！')
  } catch (error) {
    serverStatus.value = 'offline'
    ElMessage.error('连接接口测试失败：' + error.message)
  } finally {
    connLoading.value = false
  }
}

const copyJson = async () => {
  try {
    await navigator.clipboard.writeText(JSON.stringify(responseData.value?.data, null, 2))
    ElMessage.success('已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败')
  }
}
</script>

<style scoped>
.test-page {
  max-width: 100%;
}

.test-card {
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

.status-icon {
  margin-right: 4px;
}

.test-section {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 12px;
  padding: 24px;
}

.section-label {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.test-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
}

.test-buttons .el-button {
  border-radius: 8px;
  padding: 16px 32px;
}

.divider-text {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
  color: #606266;
}

.response-section {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.response-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
}

.response-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
}

.message-text {
  color: #409eff;
  font-weight: 500;
}

.json-container {
  width: 100%;
}

.json-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: #f5f7fa;
  border-radius: 6px 6px 0 0;
  border: 1px solid #ebeef5;
  border-bottom: none;
}

.json-header > div {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #909399;
}

.json-data {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 16px;
  border-radius: 0 0 6px 6px;
  margin: 0;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
  overflow-x: auto;
  border: 1px solid #ebeef5;
  border-top: none;
}

.empty-state {
  padding: 40px 0;
}

.info-card {
  border-radius: 12px;
  border: none;
  height: 100%;
}

.api-path {
  background: #f5f7fa;
  padding: 4px 8px;
  border-radius: 4px;
  font-family: 'Consolas', monospace;
  font-size: 13px;
  color: #409eff;
}

.api-desc {
  color: #909399;
  font-size: 13px;
}

.proxy-info {
  color: #606266;
  font-size: 13px;
}
</style>