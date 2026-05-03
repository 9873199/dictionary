<template>
  <div class="app-container">
    <el-container>
      <el-header class="app-header">
        <div class="header-content">
          <h1 class="app-title">📚 在线英汉词典</h1>
          <span class="app-subtitle">Online Dictionary</span>
        </div>
      </el-header>
      
      <el-main class="app-main">
        <el-tabs v-model="activeTab" class="main-tabs">
          <el-tab-pane label="单词查询" name="lookup">
            <WordLookup />
          </el-tab-pane>
          
          <el-tab-pane label="批量查询" name="batch">
            <BatchLookup />
          </el-tab-pane>
          
          <el-tab-pane label="历史记录" name="history">
            <HistoryView />
          </el-tab-pane>
          
          <el-tab-pane label="收藏夹" name="favorites">
            <FavoritesView />
          </el-tab-pane>
        </el-tabs>
      </el-main>
      
      <el-footer class="app-footer">
        <span>在线英汉词典 | Powered by Free Dictionary API</span>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import WordLookup from './components/WordLookup.vue'
import BatchLookup from './components/BatchLookup.vue'
import HistoryView from './components/HistoryView.vue'
import FavoritesView from './components/FavoritesView.vue'

const activeTab = ref('lookup')
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

.app-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.el-container {
  min-height: 100vh;
}

.app-header {
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.app-title {
  font-size: 24px;
  font-weight: 600;
  color: #409eff;
  margin: 0;
}

.app-subtitle {
  font-size: 14px;
  color: #909399;
}

.app-main {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.main-tabs {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.app-footer {
  background: rgba(255, 255, 255, 0.95);
  text-align: center;
  padding: 20px;
  color: #909399;
  font-size: 14px;
}
</style>
