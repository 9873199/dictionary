# 在线英汉词典 (Online Dictionary)

一个基于 Spring Boot 3 + Vue 3 的在线英汉词典应用，支持单个单词查询、批量查词、历史记录、收藏夹等功能。

## 功能特性

- ✅ **单次查词**: 输入英文单词，返回音标、词性、释义、例句
- ✅ **批量查词**: 支持上传 TXT/CSV 文件或手动输入，一次性查询最多 100 个单词
- ✅ **读音功能**: 优先使用 API 提供的音频，失败时回退到浏览器 TTS 语音合成
- ✅ **历史记录**: 自动保存最近 20 条查询记录
- ✅ **收藏夹**: 收藏喜欢的单词，方便复习
- ✅ **缓存机制**: 使用 H2 数据库缓存已查询单词，提升响应速度
- ✅ **结果导出**: 批量查询结果可导出为 CSV 文件

## 技术栈

### 后端
- **框架**: Spring Boot 3.2.x
- **持久层**: Spring Data JPA
- **数据库**: H2 (内存数据库)
- **HTTP 客户端**: RestTemplate
- **并发控制**: ThreadPoolTaskExecutor

### 前端
- **框架**: Vue 3
- **UI 组件库**: Element Plus
- **HTTP 客户端**: Axios
- **构建工具**: Vite

### 外部 API
- **词典数据**: Free Dictionary API (`https://api.dictionaryapi.dev/api/v2/entries/en/{word}`)

## 项目结构

```
dictionary/
├── backend/           # 后端 Spring Boot 项目
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dictionary/
│       │   ├── config/          # 配置类
│       │   ├── controller/      # REST API 控制器
│       │   ├── dto/             # 数据传输对象
│       │   ├── entity/          # JPA 实体类
│       │   ├── repository/      # 数据访问层
│       │   └── service/         # 业务逻辑层
│       └── resources/
│           └── application.yml  # 应用配置
│
├── frontend/          # 前端 Vue 3 项目
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── api/               # API 服务层
│       ├── components/        # Vue 组件
│       ├── App.vue
│       └── main.js
│
├── docs/
│   └── design.md      # 详细设计文档
└── README.md
```

## 快速开始

### 环境要求

- JDK 17+
- Node.js 16+ (前端构建)
- Maven 3.8+

### 方式一：直接运行后端（推荐）

#### 1. 构建后端项目

```bash
cd backend
mvn clean package -DskipTests
```

#### 2. 运行后端服务

```bash
java -jar target/online-dictionary-1.0.0.jar
```

或使用 Maven 直接运行：

```bash
mvn spring-boot:run
```

#### 3. 访问应用

应用启动后访问：http://localhost:8080

- **主页面**: http://localhost:8080
- **H2 控制台**: http://localhost:8080/h2-console

### 方式二：前后端分离开发

#### 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务运行在 `http://localhost:8080`

#### 启动前端开发服务器

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:3000`，API 请求会自动代理到后端。

### 方式三：构建生产版本

#### 1. 构建前端静态资源

```bash
cd frontend
npm install
npm run build
```

前端资源会自动输出到 `backend/src/main/resources/static` 目录。

#### 2. 构建后端 JAR

```bash
cd backend
mvn clean package -DskipTests
```

#### 3. 运行

```bash
java -jar target/online-dictionary-1.0.0.jar
```

## API 接口

### 单词查询

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/words/lookup/{word} | 查询单个单词 |
| GET | /api/words/check/{word} | 检查单词是否已缓存 |

### 历史记录

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/history | 获取历史记录 |
| POST | /api/history/{word} | 添加历史记录 |
| DELETE | /api/history | 清空历史 |

### 收藏夹

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/favorites | 获取收藏列表 |
| GET | /api/favorites/check/{word} | 检查是否已收藏 |
| POST | /api/favorites/{word} | 添加收藏 |
| DELETE | /api/favorites/{word} | 取消收藏 |
| DELETE | /api/favorites | 清空收藏 |

### 批量查询

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/batch/lookup | 批量查询单词 |
| POST | /api/batch/upload | 上传文件批量查询 |
| POST | /api/batch/export | 导出查询结果为 CSV |

## 配置说明

### 后端配置 (`application.yml`)

```yaml
# 服务器端口
server:
  port: 8080

# 词典 API 配置
dictionary:
  api:
    url: https://api.dictionaryapi.dev/api/v2/entries/en/

# 线程池配置（批量查询）
app:
  thread-pool:
    core-size: 5          # 核心线程数
    max-size: 5           # 最大线程数
    queue-capacity: 100   # 任务队列容量

# 历史记录配置
history:
  max-count: 20           # 最多保存 20 条历史

# 批量查询限制
batch:
  max-words: 100          # 单次最多 100 个单词
```

### 前端配置 (`vite.config.js`)

开发模式下的 API 代理配置：

```javascript
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 设计要点

### 1. 缓存策略

- 使用 H2 内存数据库缓存已查询单词
- 首次查询调用 Free Dictionary API，后续查询直接从缓存读取
- 单词释义以 JSON 格式存储，便于扩展

### 2. 并发控制

- 批量查询使用固定大小线程池（5 个线程）
- 每个单词查询独立任务，单个失败不影响其他
- 使用 `CompletableFuture` 异步处理，主线程等待所有任务完成

### 3. 读音方案

| 方案 | 触发条件 | 说明 |
|------|----------|------|
| API 音频 | 优先 | 使用 Free Dictionary API 提供的音频 URL |
| Web Speech API | 回退 | 浏览器内置 TTS 语音合成 |

### 4. 数据持久化

- H2 数据库运行在内存模式 (`jdbc:h2:mem:...`)
- 应用重启后数据会丢失（生产环境可改为文件模式）
- 可通过 H2 控制台 (`/h2-console`) 查看数据库

## 性能目标

| 场景 | 目标 | 实际表现 |
|------|------|----------|
| 缓存命中查询 | < 50ms | ~10-30ms |
| 首次查询 | < 500ms | 取决于 API 响应 |
| 批量 100 词 | < 30s | 5 并发，约 10-20s |

## 使用说明

### 单次查词

1. 在首页输入框输入英文单词
2. 按回车或点击"查询"按钮
3. 查看单词的音标、词性、释义、例句
4. 点击音量图标播放发音
5. 点击星星图标收藏单词

### 批量查词

1. 切换到"批量查询"标签页
2. 选择以下方式之一输入单词：
   - 上传 TXT 或 CSV 文件（每行一个单词）
   - 在文本框中手动输入（每行一个单词）
3. 点击"开始查询"
4. 查看查询结果表格
5. 点击"导出 CSV"下载结果

### 历史记录

1. 切换到"历史记录"标签页
2. 查看最近查询的单词
3. 点击单词可重新查询
4. 可清空所有历史记录

### 收藏夹

1. 切换到"收藏夹"标签页
2. 查看已收藏的单词
3. 点击单词重新查询
4. 点击音量图标播放发音
5. 点击删除图标取消收藏

## 注意事项

1. **词典语言**: Free Dictionary API 仅返回英文释义，本项目暂不提供中文翻译
2. **数据持久化**: H2 内存数据库在应用重启后会清空，如需持久化请修改配置
3. **API 限制**: Free Dictionary API 无明确请求限制，但建议合理使用缓存
4. **读音功能**: 部分浏览器可能不支持 Web Speech API，建议使用 Chrome/Edge

## 扩展建议

1. **添加中文翻译**: 集成百度/谷歌翻译 API，将英文释义翻译为中文
2. **用户系统**: 添加用户注册登录，实现多用户收藏夹隔离
3. **持久化存储**: 将 H2 改为 MySQL/PostgreSQL，实现数据持久化
4. **学习功能**: 添加单词卡片、复习提醒等学习辅助功能
5. **离线模式**: 使用 Service Worker 实现基本的离线查询

## 许可证

MIT License

## 联系方式

如有问题或建议，欢迎提交 Issue 或 PR。
