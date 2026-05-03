# 在线英汉词典设计文档

## 1. 项目概述

### 1.1 项目定位
Web 英汉词典应用，支持单个单词查询和批量查词，数据来源于 Free Dictionary API，本地 H2 数据库缓存以提高性能。

### 1.2 技术栈
- **后端**: Spring Boot 3 + JPA + H2 Database
- **前端**: Vue 3 + Element Plus + Axios
- **API**: Free Dictionary API (`https://api.dictionaryapi.dev/api/v2/entries/en/{word}`)
- **构建工具**: Maven (后端) + Vite (前端)

---

## 2. API 数据缓存策略

### 2.1 缓存设计目标
- 减少对 Free Dictionary API 的重复调用
- 提高查询响应速度（目标：< 500ms）
- 减轻外部 API 压力

### 2.2 缓存数据模型

**Word 实体** (`backend/src/main/java/com/dictionary/entity/Word.java`)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键，自增 |
| wordText | String | 单词文本（唯一索引） |
| phonetic | String | 音标 |
| audioUrl | String | 音频 URL |
| meanings | String | 释义 JSON 字符串 |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

### 2.3 缓存查询流程

```
用户查询单词
    │
    ▼
检查 H2 数据库缓存
    │
    ├── 缓存命中 ──► 直接返回缓存数据（< 50ms）
    │
    └── 缓存未命中
            │
            ▼
    调用 Free Dictionary API
            │
            ▼
    解析 API 响应
            │
            ▼
    存入 H2 数据库缓存
            │
            ▼
    返回查询结果
```

### 2.4 缓存策略特点
- **写直达缓存**: 每次成功查询后立即写入缓存
- **无过期时间**: 单词定义相对稳定，暂不设置过期时间
- **唯一索引**: 通过 `wordText` 唯一索引确保不会重复存储
- **JSON 序列化**: 复杂的释义结构以 JSON 字符串存储，便于扩展

---

## 3. 批量查词并发控制

### 3.1 需求分析
- 单次最多支持 100 个单词批量查询
- 控制并发数，避免对外部 API 造成压力
- 确保查询稳定性，单个单词失败不影响整体

### 3.2 线程池配置

**配置文件** (`application.yml`)

```yaml
app:
  thread-pool:
    core-size: 5
    max-size: 5
    queue-capacity: 100
    keep-alive-seconds: 60
```

**线程池配置类** (`backend/src/main/java/com/dictionary/config/ThreadPoolConfig.java`)

| 参数 | 值 | 说明 |
|------|-----|------|
| corePoolSize | 5 | 核心线程数 |
| maxPoolSize | 5 | 最大线程数（固定大小） |
| queueCapacity | 100 | 任务队列容量 |
| keepAliveSeconds | 60 | 非核心线程空闲时间 |
| rejectedExecutionHandler | CallerRunsPolicy | 拒绝策略（调用者线程执行） |

### 3.3 批量查询流程

```
用户上传/输入单词列表
        │
        ▼
    单词预处理
    ├── 去重
    ├── 过滤空行
    └── 限制最多 100 个
        │
        ▼
    创建 CompletableFuture 任务列表
        │
        ▼
    线程池并发执行（最多 5 个并发）
        │
        ├─► Task-1 (Word A) ──► API ──► Result
        ├─► Task-2 (Word B) ──► API ──► Result
        ├─► Task-3 (Word C) ──► API ──► Result
        ├─► Task-4 (Word D) ──► API ──► Result
        └─► Task-5 (Word E) ──► API ──► Result
        │
        ▼
    等待所有任务完成
        │
        ▼
    汇总结果（成功/失败分开标识）
        │
        ▼
    返回给前端
```

### 3.4 异常处理
- **单个单词失败**: 标记为 `success: false`，记录错误信息，不影响其他单词
- **网络超时**: 每个请求有独立的超时控制
- **API 限流**: 通过固定线程池大小（5）自然限流

---

## 4. 读音备选方案

### 4.1 方案概述
提供双层读音支持，确保可用性：
1. **首选方案**: Free Dictionary API 提供的音频 URL
2. **备选方案**: 浏览器 Web Speech API (TTS)

### 4.2 首选方案：API 音频 URL

**数据来源**: 
Free Dictionary API 返回的 `phonetics[].audio` 字段

**示例响应**:
```json
{
  "phonetics": [
    {
      "text": "/həˈloʊ/",
      "audio": "https://api.dictionaryapi.dev/media/pronunciations/en/hello-1.mp3"
    }
  ]
}
```

**前端实现** (`frontend/src/components/AudioPlayer.vue`)

```javascript
// 优先使用 API 音频
if (props.audioUrl && props.audioUrl.trim()) {
  const audio = new Audio(props.audioUrl)
  await audio.play()
}
```

**优点**:
- 专业录音，发音标准
- 无需浏览器支持额外功能

**缺点**:
- 依赖网络连接
- 部分单词可能没有音频

### 4.3 备选方案：Web Speech API (TTS)

**触发条件**:
- API 未返回音频 URL
- API 音频播放失败

**前端实现**:

```javascript
const playFromTTS = () => {
  const utterance = new SpeechSynthesisUtterance(word)
  utterance.lang = 'en-US'
  utterance.rate = 0.9  // 语速稍慢
  utterance.pitch = 1
  
  window.speechSynthesis.speak(utterance)
}
```

**优点**:
- 离线可用（浏览器内置）
- 所有单词都能发音
- 无需额外网络请求

**缺点**:
- 机器合成音，音质略逊
- 依赖浏览器支持

### 4.4 读音流程图

```
用户点击播放按钮
        │
        ▼
检查是否有 API 音频 URL
        │
        ├── 有 ──► 尝试播放 API 音频
        │              │
        │              ├─► 播放成功 ──► 结束
        │              │
        │              └─► 播放失败 ──► 切换到 TTS
        │
        └── 无 ──► 直接使用 TTS 发音
                      │
                      ▼
                 检查浏览器支持
                      │
                      ├─► 支持 ──► 播放 TTS 语音
                      │
                      └─► 不支持 ──► 提示用户
```

---

## 5. 数据库设计

### 5.1 H2 数据库配置

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:dictionarydb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  h2:
    console:
      enabled: true
      path: /h2-console
  jpa:
    hibernate:
      ddl-auto: update
```

### 5.2 数据表结构

#### 表 1: words (单词缓存表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| word_text | VARCHAR(255) | UNIQUE, NOT NULL | 单词 |
| phonetic | VARCHAR(50) | | 音标 |
| audio_url | VARCHAR(500) | | 音频地址 |
| meanings | TEXT | | 释义 JSON |
| created_at | TIMESTAMP | NOT NULL | 创建时间 |
| updated_at | TIMESTAMP | NOT NULL | 更新时间 |

#### 表 2: history (查询历史表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| word_text | VARCHAR(255) | NOT NULL | 单词 |
| search_time | TIMESTAMP | NOT NULL | 查询时间 |

#### 表 3: favorites (收藏表)

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| word_text | VARCHAR(255) | UNIQUE, NOT NULL | 单词 |
| created_at | TIMESTAMP | NOT NULL | 收藏时间 |

---

## 6. API 接口设计

### 6.1 单词查询 API

#### GET /api/words/lookup/{word}
查询单个单词

**请求参数**:
- `word`: 单词（路径参数）

**成功响应** (200):
```json
{
  "word": "hello",
  "phonetic": "/həˈloʊ/",
  "audioUrl": "https://...",
  "meanings": [
    {
      "partOfSpeech": "exclamation",
      "definitions": [
        {
          "definition": "Used as a greeting...",
          "example": "She said hello to me..."
        }
      ]
    }
  ]
}
```

**失败响应** (404):
```json
{
  "error": "Word not found",
  "message": "Sorry, we couldn't find definitions..."
}
```

### 6.2 历史记录 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/history | 获取历史记录 |
| POST | /api/history/{word} | 添加历史记录 |
| DELETE | /api/history | 清空历史 |

### 6.3 收藏夹 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/favorites | 获取收藏列表 |
| GET | /api/favorites/check/{word} | 检查是否已收藏 |
| POST | /api/favorites/{word} | 添加收藏 |
| DELETE | /api/favorites/{word} | 取消收藏 |
| DELETE | /api/favorites | 清空收藏 |

### 6.4 批量查询 API

#### POST /api/batch/lookup
批量查询单词

**请求体**:
```json
{
  "words": ["hello", "world", "dictionary"]
}
```

**响应**:
```json
[
  {
    "word": "hello",
    "success": true,
    "phonetic": "/həˈloʊ/",
    "audioUrl": "...",
    "meanings": [...]
  },
  {
    "word": "unknownword123",
    "success": false,
    "errorMessage": "Word not found"
  }
]
```

#### POST /api/batch/upload
上传文件批量查询

- Content-Type: `multipart/form-data`
- 参数: `file` (TXT/CSV 文件)

#### POST /api/batch/export
导出查询结果为 CSV

**请求体**: 批量查询结果数组
**响应**: CSV 文件下载

---

## 7. 性能目标

| 场景 | 目标 | 说明 |
|------|------|------|
| 单次查词（缓存命中） | < 50ms | 直接从 H2 读取 |
| 单次查词（缓存未命中） | < 500ms | API 调用 + 缓存写入 |
| 批量查词（100 词） | < 30s | 5 并发，平均每词 ~1.5s |
| 并发用户 | 无明确限制 | 受 H2 内存数据库限制 |

---

## 8. 项目目录结构

```
dictionary/
├── backend/                          # 后端项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dictionary/
│       │   ├── DictionaryApplication.java
│       │   ├── config/              # 配置类
│       │   │   ├── ThreadPoolConfig.java
│       │   │   └── WebConfig.java
│       │   ├── controller/          # 控制器
│       │   │   ├── WordController.java
│       │   │   ├── HistoryController.java
│       │   │   ├── FavoriteController.java
│       │   │   └── BatchController.java
│       │   ├── dto/                 # 数据传输对象
│       │   │   ├── DictionaryApiResponse.java
│       │   │   └── BatchLookupResult.java
│       │   ├── entity/              # 实体类
│       │   │   ├── Word.java
│       │   │   ├── History.java
│       │   │   └── Favorite.java
│       │   ├── repository/          # 数据访问层
│       │   │   ├── WordRepository.java
│       │   │   ├── HistoryRepository.java
│       │   │   └── FavoriteRepository.java
│       │   └── service/             # 业务逻辑层
│       │       ├── DictionaryApiService.java
│       │       ├── WordService.java
│       │       ├── HistoryService.java
│       │       ├── FavoriteService.java
│       │       └── BatchLookupService.java
│       └── resources/
│           └── application.yml
│
├── frontend/                         # 前端项目
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/                      # API 服务
│       │   ├── index.js
│       │   ├── word.js
│       │   ├── history.js
│       │   ├── favorite.js
│       │   └── batch.js
│       └── components/               # Vue 组件
│           ├── WordLookup.vue
│           ├── BatchLookup.vue
│           ├── HistoryView.vue
│           ├── FavoritesView.vue
│           └── AudioPlayer.vue
│
├── docs/
│   └── design.md                     # 设计文档
└── README.md
```
