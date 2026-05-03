<template>
  <div class="history-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📜 查询历史</span>
          <el-button 
            type="danger" 
            size="small"
            @click="handleClearHistory"
            :disabled="history.length === 0"
          >
            清空历史
          </el-button>
        </div>
      </template>
      
      <el-empty v-if="history.length === 0" description="暂无查询历史">
        <el-button type="primary" @click="$router && $router.push('/')">去查词</el-button>
      </el-empty>
      
      <el-table v-else :data="history" style="width: 100%" stripe>
        <el-table-column label="序号" width="70" align="center">
          <template #default="scope">
            {{ scope.$index + 1 }}
          </template>
        </el-table-column>
        
        <el-table-column prop="wordText" label="单词" width="200">
          <template #default="scope">
            <div class="word-cell">
              <el-button 
                type="text" 
                @click="handleLookupWord(scope.row.wordText)"
                class="word-link"
              >
                {{ scope.row.wordText }}
              </el-button>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="searchTime" label="查询时间" width="200">
          <template #default="scope">
            {{ formatTime(scope.row.searchTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="150" align="center">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small"
              @click="handleLookupWord(scope.row.wordText)"
            >
              查询
            </el-button>
            <el-button 
              type="primary" 
              :icon="Star"
              size="small"
              circle
              @click="handleAddFavorite(scope.row.wordText)"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import historyApi from '../api/history'
import favoriteApi from '../api/favorite'

const history = ref([])

const loadHistory = async () => {
  try {
    const response = await historyApi.getHistory()
    history.value = response.data
  } catch (err) {
    console.error('Failed to load history:', err)
  }
}

const handleLookupWord = (word) => {
  document.querySelector('[class*="main-tabs"] .el-tabs__item:nth-child(1)')?.click()
}

const handleAddFavorite = async (word) => {
  try {
    await favoriteApi.addFavorite(word)
    ElMessage.success('已添加到收藏夹')
  } catch (err) {
    ElMessage.error('添加失败')
  }
}

const handleClearHistory = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清空所有查询历史吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await historyApi.clearHistory()
    history.value = []
    ElMessage.success('历史记录已清空')
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const formatTime = (time) => {
  if (!time) return '-'
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

onMounted(() => {
  loadHistory()
})
</script>

<style scoped>
.history-view {
  width: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.word-link {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}

.word-link:hover {
  text-decoration: underline;
}
</style>
