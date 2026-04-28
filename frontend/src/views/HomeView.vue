<template>
  <div class="home">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="nav-card" shadow="hover" @click="$router.push('/categories')">
          <div class="nav-content">
            <el-icon :size="48" color="#409eff">
              <Folder />
            </el-icon>
            <span>分类管理</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="nav-card" shadow="hover" @click="$router.push('/books')">
          <div class="nav-content">
            <el-icon :size="48" color="#67c23a">
              <Document />
            </el-icon>
            <span>图书管理</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="nav-card" shadow="hover" @click="$router.push('/test')">
          <div class="nav-content">
            <el-icon :size="48" color="#e6a23c">
              <Connection />
            </el-icon>
            <span>连接测试</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="info-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>系统介绍</span>
        </div>
      </template>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="技术栈">
          <el-tag>Spring Boot 3.x</el-tag>
          <el-tag style="margin-left: 8px;">Vue 3.x</el-tag>
          <el-tag style="margin-left: 8px;">MySQL</el-tag>
          <el-tag style="margin-left: 8px;">Element Plus</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="后端端口">8080</el-descriptions-item>
        <el-descriptions-item label="前端端口">3000</el-descriptions-item>
        <el-descriptions-item label="功能模块">
          <el-tag type="primary">图书分类管理</el-tag>
          <el-tag type="success" style="margin-left: 8px;">图书信息管理</el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { Folder, Document, Connection } from '@element-plus/icons-vue'
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.nav-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.nav-card:hover {
  transform: translateY(-5px);
}

.nav-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.nav-content span {
  margin-top: 12px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.info-card {
  max-width: 800px;
}

.card-header {
  font-size: 16px;
  font-weight: 500;
}
</style>