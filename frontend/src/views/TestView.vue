<template>
  <div class="test">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>前后端连接测试</span>
        </div>
      </template>

      <el-divider>测试接口</el-divider>

      <div class="test-buttons">
        <el-button type="primary" @click="handleTestHello">测试 Hello 接口</el-button>
        <el-button type="success" @click="handleTestConnection">测试连接接口</el-button>
      </div>

      <el-divider>响应结果</el-divider>

      <el-card v-if="responseData" class="response-card">
        <template #header>
          <div class="response-header">
            <span>响应数据</span>
            <el-tag :type="responseData.code === 200 ? 'success' : 'danger'">
              {{ responseData.code === 200 ? '成功' : '失败' }}
            </el-tag>
          </div>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="状态码">{{ responseData.code }}</el-descriptions-item>
          <el-descriptions-item label="消息">{{ responseData.message }}</el-descriptions-item>
          <el-descriptions-item label="数据">
            <pre class="json-data">{{ JSON.stringify(responseData.data, null, 2) }}</pre>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-empty v-else description="点击上方按钮测试接口连接" />
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { testHello as apiTestHello, testConnection as apiTestConnection } from '../api/test'
import { ElMessage } from 'element-plus'

const responseData = ref(null)

const handleTestHello = async () => {
  try {
    const res = await apiTestHello()
    responseData.value = res
    ElMessage.success('Hello 接口测试成功！')
  } catch (error) {
    ElMessage.error('Hello 接口测试失败：' + error.message)
  }
}

const handleTestConnection = async () => {
  try {
    const res = await apiTestConnection()
    responseData.value = res
    ElMessage.success('连接接口测试成功！')
  } catch (error) {
    ElMessage.error('连接接口测试失败：' + error.message)
  }
}
</script>

<style scoped>
.test {
  max-width: 800px;
  margin: 0 auto;
}

.card-header {
  font-size: 16px;
  font-weight: 500;
}

.test-buttons {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.response-card {
  margin-top: 10px;
}

.response-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.json-data {
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
}
</style>