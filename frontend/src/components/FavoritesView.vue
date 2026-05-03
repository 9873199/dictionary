<template>
  <div class="favorites-view">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>⭐ 收藏夹</span>
          <el-button 
            type="danger" 
            size="small"
            @click="handleClearFavorites"
            :disabled="favorites.length === 0"
          >
            清空收藏
          </el-button>
        </div>
      </template>
      
      <el-empty v-if="favorites.length === 0" description="暂无收藏的单词">
        <el-button type="primary" @click="goToLookup">去查词</el-button>
      </el-empty>
      
      <el-table v-else :data="favorites" style="width: 100%" stripe>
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
        
        <el-table-column prop="createdAt" label="收藏时间" width="200">
          <template #default="scope">
            {{ formatTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" align="center">
          <template #default="scope">
            <el-button 
              type="primary" 
              size="small"
              @click="handleLookupWord(scope.row.wordText)"
            >
              查询
            </el-button>
            <el-button 
              type="warning" 
              :icon="VolumeUp"
              size="small"
              circle
              @click="playPronunciation(scope.row.wordText)"
            />
            <el-button 
              type="danger" 
              :icon="Delete"
              size="small"
              circle
              @click="handleRemoveFavorite(scope.row.wordText)"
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
import { Delete, VolumeUp } from '@element-plus/icons-vue'
import favoriteApi from '../api/favorite'

const favorites = ref([])

const loadFavorites = async () => {
  try {
    const response = await favoriteApi.getFavorites()
    favorites.value = response.data
  } catch (err) {
    console.error('Failed to load favorites:', err)
  }
}

const goToLookup = () => {
  document.querySelector('[class*="main-tabs"] .el-tabs__item:nth-child(1)')?.click()
}

const handleLookupWord = (word) => {
  document.querySelector('[class*="main-tabs"] .el-tabs__item:nth-child(1)')?.click()
}

const handleRemoveFavorite = async (word) => {
  try {
    await ElMessageBox.confirm(
      `确定要取消收藏单词 "${word}" 吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await favoriteApi.removeFavorite(word)
    await loadFavorites()
    ElMessage.success('已取消收藏')
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleClearFavorites = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清空所有收藏吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await favoriteApi.clearFavorites()
    favorites.value = []
    ElMessage.success('收藏已清空')
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const playPronunciation = (word) => {
  if (!window.speechSynthesis) {
    ElMessage.warning('您的浏览器不支持语音合成')
    return
  }
  
  const utterance = new SpeechSynthesisUtterance(word)
  utterance.lang = 'en-US'
  utterance.rate = 0.9
  utterance.pitch = 1
  
  window.speechSynthesis.speak(utterance)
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
  loadFavorites()
})
</script>

<style scoped>
.favorites-view {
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
