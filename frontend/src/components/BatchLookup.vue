<template>
  <div class="batch-lookup">
    <el-card class="upload-card">
      <template #header>
        <span>📁 批量查询</span>
      </template>
      
      <div class="upload-section">
        <el-upload
          class="upload-dragger"
          drag
          :auto-upload="false"
          :on-change="handleFileChange"
          :file-list="fileList"
          :limit="1"
          accept=".txt,.csv"
        >
          <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
          <div class="el-upload__text">
            将文件拖到此处，或<em>点击上传</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              支持 TXT 或 CSV 文件，每行一个单词，最多 100 个单词
            </div>
          </template>
        </el-upload>
        
        <el-divider>或</el-divider>
        
        <div class="input-section">
          <el-input
            v-model="wordsInput"
            type="textarea"
            :rows="5"
            placeholder="请输入单词，每行一个&#10;例如：&#10;hello&#10;world&#10;dictionary"
          />
        </div>
      </div>
      
      <div class="action-buttons">
        <el-button 
          type="primary" 
          @click="handleBatchLookup"
          :loading="loading"
          :disabled="!canLookup"
          size="large"
        >
          开始查询
        </el-button>
        <el-button 
          @click="clearAll"
          :disabled="loading"
          size="large"
        >
          清空
        </el-button>
      </div>
    </el-card>
    
    <el-card v-if="results.length > 0" class="results-card">
      <template #header>
        <div class="results-header">
          <span>📋 查询结果 ({{ successCount }}/{{ results.length }} 成功)</span>
          <el-button 
            type="primary" 
            size="small"
            :icon="Download"
            @click="handleExport"
            :loading="exporting"
          >
            导出 CSV
          </el-button>
        </div>
      </template>
      
      <el-table :data="results" style="width: 100%" stripe>
        <el-table-column prop="word" label="单词" width="150">
          <template #default="scope">
            <div class="word-cell">
              <span class="word-text">{{ scope.row.word }}</span>
              <AudioPlayer 
                :word="scope.row.word"
                :audio-url="scope.row.audioUrl"
              />
            </div>
          </template>
        </el-table-column>
        
        <el-table-column prop="phonetic" label="音标" width="120">
          <template #default="scope">
            <span v-if="scope.row.success && scope.row.phonetic" class="phonetic">
              {{ scope.row.phonetic }}
            </span>
            <span v-else class="placeholder">-</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="success" label="状态" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.success ? 'success' : 'danger'" size="small">
              {{ scope.row.success ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="meanings" label="释义">
          <template #default="scope">
            <div v-if="scope.row.success && scope.row.meanings" class="meanings-cell">
              <div 
                v-for="(meaning, idx) in scope.row.meanings.slice(0, 2)" 
                :key="idx"
                class="meaning-preview"
              >
                <el-tag size="small" type="primary" class="pos-tag">
                  {{ meaning.partOfSpeech }}
                </el-tag>
                <span v-if="meaning.definitions && meaning.definitions.length > 0">
                  {{ meaning.definitions[0].definition }}
                </span>
              </div>
              <div v-if="scope.row.meanings.length > 2" class="more-meanings">
                ... 还有 {{ scope.row.meanings.length - 2 }} 个释义
              </div>
            </div>
            <div v-else-if="!scope.row.success" class="error-msg">
              {{ scope.row.errorMessage }}
            </div>
            <span v-else class="placeholder">-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, UploadFilled } from '@element-plus/icons-vue'
import batchApi from '../api/batch'
import AudioPlayer from './AudioPlayer.vue'

const fileList = ref([])
const wordsInput = ref('')
const loading = ref(false)
const exporting = ref(false)
const results = ref([])

const canLookup = computed(() => {
  return (fileList.value.length > 0 || wordsInput.value.trim().length > 0) && !loading.value
})

const successCount = computed(() => {
  return results.value.filter(r => r.success).length
})

const handleFileChange = (file) => {
  fileList.value = [file]
}

const handleBatchLookup = async () => {
  let words = []
  
  if (fileList.value.length > 0) {
    const file = fileList.value[0].raw
    const text = await readFileAsText(file)
    words = parseWordsFromText(text)
  } else if (wordsInput.value.trim()) {
    words = parseWordsFromText(wordsInput.value)
  }
  
  if (words.length === 0) {
    ElMessage.warning('未找到有效单词')
    return
  }
  
  if (words.length > 100) {
    ElMessage.warning('单次最多查询 100 个单词，已自动截取前 100 个')
    words = words.slice(0, 100)
  }
  
  loading.value = true
  results.value = []
  
  try {
    const response = await batchApi.lookup(words)
    results.value = response.data
    ElMessage.success(`查询完成，成功 ${successCount.value} 个，失败 ${results.value.length - successCount.value} 个`)
  } catch (err) {
    ElMessage.error('批量查询失败')
    console.error(err)
  } finally {
    loading.value = false
  }
}

const readFileAsText = (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = (e) => resolve(e.target.result)
    reader.onerror = (e) => reject(e)
    reader.readAsText(file)
  })
}

const parseWordsFromText = (text) => {
  return text.split(/[\r\n]+/)
    .map(line => line.trim())
    .filter(line => line.length > 0 && /^[a-zA-Z\s'-]+$/.test(line))
    .filter((word, index, self) => self.indexOf(word) === index)
}

const handleExport = async () => {
  if (results.value.length === 0) {
    ElMessage.warning('没有可导出的数据')
    return
  }
  
  exporting.value = true
  
  try {
    const response = await batchApi.exportResults(results.value)
    const blob = new Blob([response.data], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `dictionary_results_${new Date().toISOString().slice(0, 10)}.csv`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (err) {
    ElMessage.error('导出失败')
    console.error(err)
  } finally {
    exporting.value = false
  }
}

const clearAll = () => {
  fileList.value = []
  wordsInput.value = ''
  results.value = []
}
</script>

<style scoped>
.batch-lookup {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.upload-card {
  margin-bottom: 20px;
}

.upload-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.upload-dragger {
  width: 100%;
}

.input-section {
  width: 100%;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 12px;
  justify-content: center;
}

.results-card {
  margin-top: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.word-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.word-text {
  font-weight: 600;
  color: #303133;
}

.phonetic {
  color: #909399;
  font-style: italic;
}

.placeholder {
  color: #c0c4cc;
}

.meanings-cell {
  max-height: 80px;
  overflow: hidden;
}

.meaning-preview {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 4px;
  line-height: 1.4;
}

.pos-tag {
  flex-shrink: 0;
}

.more-meanings {
  color: #909399;
  font-size: 12px;
}

.error-msg {
  color: #f56c6c;
  font-size: 12px;
}
</style>
