<template>
  <div id="app">
    <el-container class="app-container">
      <el-aside class="app-aside" width="220px">
        <div class="logo-section">
          <el-icon :size="36" color="#fff">
            <Tools />
          </el-icon>
          <span class="logo-text">图书分类系统</span>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          class="nav-menu"
          background-color="transparent"
          text-color="#c0c4cc"
          active-text-color="#409eff"
          router
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          
          <el-sub-menu index="category">
            <template #title>
              <el-icon><FolderOpened /></el-icon>
              <span>分类管理</span>
            </template>
            <el-menu-item index="/categories">
              <el-icon><List /></el-icon>
              <span>分类列表</span>
            </el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="book">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>图书管理</span>
            </template>
            <el-menu-item index="/books">
              <el-icon><List /></el-icon>
              <span>图书列表</span>
            </el-menu-item>
          </el-sub-menu>
          
          <el-sub-menu index="order">
            <template #title>
              <el-icon><TrendCharts /></el-icon>
              <span>订购管理</span>
            </template>
            <el-menu-item index="/orders">
              <el-icon><List /></el-icon>
              <span>订购单列表</span>
            </el-menu-item>
          </el-sub-menu>
          
          <el-menu-item index="/test">
            <el-icon><Connection /></el-icon>
            <span>连接测试</span>
          </el-menu-item>
        </el-menu>
        
        <div class="aside-footer">
          <div class="version-info">
            <span>版本 v1.0.0</span>
          </div>
        </div>
      </el-aside>
      
      <el-container>
        <el-header class="app-header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item 
                v-for="(item, index) in breadcrumbs" 
                :key="index"
                :to="item.path"
              >
                {{ item.name }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-avatar :size="36" icon="UserFilled" />
                <span class="user-name">管理员</span>
                <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人设置</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <el-main class="app-main">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
        
        <el-footer class="app-footer">
          <div class="footer-content">
            <span>© 2026 图书分类系统 | 技术支持：Spring Boot + Vue3 + MySQL</span>
          </div>
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  HomeFilled, 
  FolderOpened, 
  Document, 
  Connection, 
  List,
  Tools,
  UserFilled,
  ArrowDown,
  TrendCharts
} from '@element-plus/icons-vue'

const route = useRoute()

const activeMenu = computed(() => route.path)

const breadcrumbs = computed(() => {
  const routes = {
    '/': [{ name: '首页', path: '/' }],
    '/categories': [
      { name: '首页', path: '/' },
      { name: '分类管理', path: '' },
      { name: '分类列表', path: '/categories' }
    ],
    '/books': [
      { name: '首页', path: '/' },
      { name: '图书管理', path: '' },
      { name: '图书列表', path: '/books' }
    ],
    '/orders': [
      { name: '首页', path: '/' },
      { name: '订购管理', path: '' },
      { name: '订购单列表', path: '/orders' }
    ],
    '/test': [
      { name: '首页', path: '/' },
      { name: '连接测试', path: '/test' }
    ]
  }
  return routes[route.path] || [{ name: '首页', path: '/' }]
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessage.success('已退出登录')
  } else if (command === 'profile') {
    ElMessage.info('个人设置功能开发中...')
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  min-height: 100vh;
}

.app-container {
  min-height: 100vh;
}

.app-aside {
  background: linear-gradient(180deg, #304156 0%, #1a1f2e 100%);
  display: flex;
  flex-direction: column;
}

.logo-section {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 1px;
}

.nav-menu {
  border-right: none;
  flex: 1;
  padding-top: 10px;
}

.nav-menu .el-menu-item,
.nav-menu .el-sub-menu__title {
  height: 50px;
  line-height: 50px;
  margin: 5px 10px;
  border-radius: 6px;
}

.nav-menu .el-menu-item:hover,
.nav-menu .el-sub-menu__title:hover {
  background-color: rgba(64, 158, 255, 0.1) !important;
}

.nav-menu .el-menu-item.is-active {
  background-color: rgba(64, 158, 255, 0.2) !important;
}

.nav-menu .el-menu-item .el-icon,
.nav-menu .el-sub-menu__title .el-icon {
  margin-right: 10px;
  font-size: 18px;
}

.aside-footer {
  padding: 15px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.version-info {
  text-align: center;
  font-size: 12px;
  color: #606266;
}

.app-header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px !important;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 6px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.user-name {
  font-size: 14px;
  color: #303133;
}

.dropdown-icon {
  font-size: 12px;
  color: #909399;
}

.app-main {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  padding: 20px 24px;
  min-height: calc(100vh - 60px - 50px);
}

.app-footer {
  background: #fff;
  height: 50px !important;
  display: flex;
  align-items: center;
  justify-content: center;
  border-top: 1px solid #ebeef5;
}

.footer-content {
  font-size: 12px;
  color: #909399;
}

.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>