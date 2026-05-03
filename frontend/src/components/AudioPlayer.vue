<template>
  <div class="audio-player">
    <el-tooltip content="播放发音" placement="top">
      <el-button 
        type="primary" 
        icon="Volume" 
        circle
        @click="playAudio"
        :loading="playing"
      />
    </el-tooltip>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  word: {
    type: String,
    required: true
  },
  audioUrl: {
    type: String,
    default: ''
  }
})

const playing = ref(false)
const audioElement = ref(null)

const playAudio = async () => {
  if (props.audioUrl && props.audioUrl.trim()) {
    await playFromUrl()
  } else {
    await playFromTTS()
  }
}

const playFromUrl = async () => {
  try {
    playing.value = true
    
    if (!audioElement.value) {
      audioElement.value = new Audio(props.audioUrl)
      audioElement.value.onended = () => {
        playing.value = false
      }
      audioElement.value.onerror = (e) => {
        console.error('Audio error:', e)
        playing.value = false
        playFromTTS()
      }
    }
    
    await audioElement.value.play()
  } catch (err) {
    console.error('Failed to play audio from URL:', err)
    playing.value = false
    playFromTTS()
  }
}

const playFromTTS = async () => {
  try {
    if (!window.speechSynthesis) {
      ElMessage.warning('您的浏览器不支持语音合成')
      return
    }
    
    playing.value = true
    
    const utterance = new SpeechSynthesisUtterance(props.word)
    utterance.lang = 'en-US'
    utterance.rate = 0.9
    utterance.pitch = 1
    
    utterance.onend = () => {
      playing.value = false
    }
    
    utterance.onerror = (e) => {
      console.error('TTS error:', e)
      playing.value = false
      ElMessage.error('语音播放失败')
    }
    
    window.speechSynthesis.speak(utterance)
  } catch (err) {
    console.error('Failed to play TTS:', err)
    playing.value = false
    ElMessage.error('语音播放失败')
  }
}
</script>

<style scoped>
.audio-player {
  display: inline-flex;
  align-items: center;
}
</style>
