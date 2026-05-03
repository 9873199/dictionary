<template>
  <div class="word-lookup">
    <el-card class="search-card">
      <template #header>
        <span>🔍 查询单词</span>
      </template>
      
      <div class="search-form">
        <el-input
          v-model="searchWord"
          placeholder="请输入英文单词"
          size="large"
          @keyup.enter="handleSearch"
          :disabled="loading"
          clearable
        >
          <template #append>
            <el-button 
              type="primary" 
              @click="handleSearch"
              :loading="loading"
            >
              查询
            </el-button>
          </template>
        </el-input>
      </div>
    </el-card>
    
    <el-card v-if="error" class="error-card">
      <el-alert
        :title="error"
        type="error"
        show-icon
        :closable="false"
      />
    </el-card>
    
    <el-card v-if="wordResult" class="result-card">
      <template #header>
        <div class="result-header">
          <div class="word-info">
            <h2 class="word-text">{{ wordResult.word }}</h2>
            <span class="phonetic" v-if="wordResult.phonetic">{{ wordResult.phonetic }}</span>
          </div>
          <div class="header-actions">
            <el-button 
              :type="isFavorite ? 'danger' : 'default'"
              :icon="isFavorite ? 'Star' : 'Star'"
              @click="toggleFavorite"
              circle
              title="收藏"
            />
            <AudioPlayer 
              :word="wordResult.word"
              :audio-url="wordResult.audioUrl"
            />
          </div>
        </div>
      </template>
      
      <div class="meanings">
        <div 
          v-for="(meaning, index) in wordResult.meanings" 
          :key="index"
          class="meaning-item"
        >
          <el-tag type="primary" class="part-of-speech">
            {{ meaning.partOfSpeech }}
          </el-tag>
          
          <div class="definitions">
            <div 
              v-for="(def, defIndex) in meaning.definitions" 
              :key="defIndex"
              class="definition-item"
            >
              <div class="definition-text">
                <span class="def-number">{{ defIndex + 1 }}.</span>
                {{ def.definition }}
              </div>
              <div v-if="def.example" class="example">
                <span class="example-label">例:</span>
                <span class="example-text">{{ def.example }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="meaning.synonyms && meaning.synonyms.length > 0" class="synonyms">
            <span class="synonyms-label">同义词:</span>
            <el-tag 
              v-for="(syn, sIndex) in meaning.synonyms.slice(0, 5)" 
              :key="sIndex"
              size="small"
              class="synonym-tag"
            >
              {{ syn }}
            </el-tag>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import wordApi from '../api/word'
import favoriteApi from '../api/favorite'
import AudioPlayer from './AudioPlayer.vue'

const searchWord = ref('')
const loading = ref(false)
const error = ref('')
const wordResult = ref(null)
const isFavorite = ref(false)

const handleSearch = async () => {
  if (!searchWord.value.trim()) {
    ElMessage.warning('请输入单词')
    return
  }
  
  loading.value = true
  error.value = ''
  wordResult.value = null
  
  try {
    const response = await wordApi.lookup(searchWord.value.trim())
    wordResult.value = response.data
    await checkIfFavorite()
  } catch (err) {
    if (err.response && err.response.status === 404) {
      error.value = `未找到单词 "${searchWord.value.trim()}" 的定义`
    } else {
      error.value = '查询失败，请稍后重试'
    }
  } finally {
    loading.value = false
  }
}

const checkIfFavorite = async () => {
  if (!wordResult.value) return
  
  try {
    const response = await favoriteApi.check(wordResult.value.word)
    isFavorite.value = response.data.isFavorite
  } catch (err) {
    console.error('Failed to check favorite:', err)
  }
}

const toggleFavorite = async () => {
  if (!wordResult.value) return
  
  try {
    if (isFavorite.value) {
      await favoriteApi.removeFavorite(wordResult.value.word)
      ElMessage.success('已取消收藏')
    } else {
      await favoriteApi.addFavorite(wordResult.value.word)
      ElMessage.success('已添加到收藏夹')
    }
    isFavorite.value = !isFavorite.value
  } catch (err) {
    ElMessage.error('操作失败')
  }
}
</script>

<style scoped>
.word-lookup {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  max-width: 600px;
}

.error-card {
  margin-bottom: 20px;
}

.result-card {
  margin-top: 20px;
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.word-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.word-text {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.phonetic {
  font-size: 18px;
  color: #909399;
  font-style: italic;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.meanings {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.meaning-item {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.part-of-speech {
  margin-bottom: 12px;
  font-size: 14px;
}

.definitions {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.definition-item {
  padding-left: 8px;
}

.definition-text {
  font-size: 15px;
  line-height: 1.6;
  color: #303133;
}

.def-number {
  color: #909399;
  margin-right: 4px;
}

.example {
  margin-top: 8px;
  padding-left: 24px;
  font-style: italic;
  color: #606266;
}

.example-label {
  font-weight: 500;
  margin-right: 4px;
}

.synonyms {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
}

.synonyms-label {
  font-size: 13px;
  color: #909399;
  margin-right: 8px;
}

.synonym-tag {
  margin-right: 8px;
  margin-bottom: 4px;
  cursor: pointer;
}
</style>
