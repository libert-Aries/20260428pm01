<template>
  <div class="home-page">
    <el-row :gutter="20" class="welcome-section">
      <el-col :span="16">
        <div class="welcome-card">
          <div class="welcome-content">
            <h2 class="welcome-title">欢迎使用图书分类系统</h2>
            <p class="welcome-desc">
              这是一个基于 Spring Boot + Vue3 + MySQL 开发的现代化图书分类管理系统。
              <br />提供直观的分类管理和图书信息管理功能，帮助您高效组织和管理图书资源。
            </p>
            <div class="welcome-actions">
              <el-button type="primary" size="large" @click="$router.push('/categories')">
                <el-icon><FolderOpened /></el-icon>
                开始管理分类
              </el-button>
              <el-button size="large" @click="$router.push('/books')">
                <el-icon><Reading /></el-icon>
                查看图书列表
              </el-button>
            </div>
          </div>
          <div class="welcome-illustration">
            <el-icon :size="120" color="#409eff">
              <Library />
            </el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="quick-stats">
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon primary">
                <el-icon :size="28"><Folder /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ stats.categories }}</span>
                <span class="stat-label">分类总数</span>
              </div>
            </div>
          </el-card>
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon success">
                <el-icon :size="28"><Document /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ stats.books }}</span>
                <span class="stat-label">图书总数</span>
              </div>
            </div>
          </el-card>
          <el-card class="stat-card" shadow="hover">
            <div class="stat-content">
              <div class="stat-icon warning">
                <el-icon :size="28"><TrendCharts /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">运行中</span>
                <span class="stat-label">系统状态</span>
              </div>
            </div>
          </el-card>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="section-row">
      <el-col :span="24">
        <h3 class="section-title">快捷入口</h3>
      </el-col>
      <el-col :span="8" v-for="item in quickLinks" :key="item.path">
        <el-card 
          class="quick-card" 
          shadow="hover"
          @click="$router.push(item.path)"
          :style="{ background: `linear-gradient(135deg, ${item.gradient.from} 0%, ${item.gradient.to} 100%)` }"
        >
          <div class="quick-card-content">
            <div class="quick-icon">
              <el-icon :size="44">
                <component :is="item.icon" />
              </el-icon>
            </div>
            <div class="quick-info">
              <h4 class="quick-title">{{ item.title }}</h4>
              <p class="quick-desc">{{ item.description }}</p>
            </div>
            <el-icon class="quick-arrow"><ArrowRight /></el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="section-row">
      <el-col :span="16">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <el-icon :size="20" color="#409eff"><InfoFilled /></el-icon>
              <span>系统介绍</span>
            </div>
          </template>
          <el-descriptions :column="2" border size="large">
            <el-descriptions-item label="后端框架">
              <el-tag type="primary" size="large">Spring Boot 3.x</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="前端框架">
              <el-tag type="success" size="large">Vue 3.x</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="数据库">
              <el-tag type="warning" size="large">MySQL</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="UI 组件">
              <el-tag type="info" size="large">Element Plus</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="后端端口" :span="1">
              <el-tag type="danger" size="large">8080</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="前端端口" :span="1">
              <el-tag type="danger" size="large">3000</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <el-icon :size="20" color="#67c23a"><Tools /></el-icon>
              <span>功能模块</span>
            </div>
          </template>
          <div class="feature-list">
            <div class="feature-item">
              <el-icon class="feature-icon" color="#409eff"><FolderChecked /></el-icon>
              <span class="feature-text">图书分类管理</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon" color="#67c23a"><DocumentChecked /></el-icon>
              <span class="feature-text">图书信息管理</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon" color="#e6a23c"><Connection /></el-icon>
              <span class="feature-text">前后端连通测试</span>
            </div>
            <div class="feature-item">
              <el-icon class="feature-icon" color="#909399"><TrendCharts /></el-icon>
              <span class="feature-text">数据统计展示</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { 
  FolderOpened, 
  Reading, 
  Library, 
  Folder, 
  Document, 
  TrendCharts,
  ArrowRight,
  InfoFilled,
  Tools,
  FolderChecked,
  DocumentChecked,
  Connection
} from '@element-plus/icons-vue'

const stats = reactive({
  categories: '-',
  books: '-'
})

const quickLinks = [
  {
    path: '/categories',
    title: '分类管理',
    description: '创建和管理图书分类',
    icon: 'FolderOpened',
    gradient: { from: '#667eea', to: '#764ba2' }
  },
  {
    path: '/books',
    title: '图书管理',
    description: '管理图书信息和详情',
    icon: 'Reading',
    gradient: { from: '#f093fb', to: '#f5576c' }
  },
  {
    path: '/test',
    title: '连接测试',
    description: '测试前后端API连通',
    icon: 'Connection',
    gradient: { from: '#4facfe', to: '#00f2fe' }
  }
]
</script>

<style scoped>
.home-page {
  max-width: 100%;
}

.welcome-section {
  margin-bottom: 24px;
}

.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  position: relative;
  overflow: hidden;
}

.welcome-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.welcome-content {
  flex: 1;
  z-index: 1;
}

.welcome-title {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 16px;
}

.welcome-desc {
  font-size: 14px;
  line-height: 1.8;
  opacity: 0.9;
  margin-bottom: 24px;
}

.welcome-actions {
  display: flex;
  gap: 12px;
}

.welcome-actions .el-button {
  border-radius: 8px;
}

.welcome-illustration {
  padding: 0 32px;
  z-index: 1;
}

.quick-stats {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}

.stat-card {
  border-radius: 12px;
  flex: 1;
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
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.stat-icon.success {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.stat-icon.warning {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.section-row {
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 20px;
  background: linear-gradient(180deg, #409eff 0%, #67c23a 100%);
  border-radius: 2px;
}

.quick-card {
  border-radius: 12px;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
}

.quick-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.quick-card-content {
  display: flex;
  align-items: center;
  color: #fff;
  padding: 8px;
}

.quick-icon {
  width: 64px;
  height: 64px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.quick-info {
  flex: 1;
}

.quick-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 4px;
}

.quick-desc {
  font-size: 13px;
  opacity: 0.85;
  margin: 0;
}

.quick-arrow {
  font-size: 24px;
  opacity: 0.7;
  transition: transform 0.3s;
}

.quick-card:hover .quick-arrow {
  transform: translateX(4px);
}

.info-card {
  border-radius: 12px;
  height: 100%;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.feature-item:hover {
  background: #ecf5ff;
}

.feature-icon {
  font-size: 20px;
}

.feature-text {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}
</style>