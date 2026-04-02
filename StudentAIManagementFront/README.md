# StudentAIManagementFront - 前端模块

## 模块简介

前端界面模块，提供 AI 对话交互和数据管理功能。使用 Vue 3 + Vite + Element Plus 构建，通过 `frontend-maven-plugin` 管理 Node.js 版本。

## 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.4.21 | 前端框架 |
| Vite | 5.1.6 | 构建工具 |
| Element Plus | 2.5.6 | UI 组件库 |
| Vue Router | 4.3.0 | 路由管理 |
| Pinia | 2.1.7 | 状态管理 |
| Axios | 1.6.7 | HTTP 请求 |
| Sass | 1.71.1 | CSS 预处理器 |

## 目录结构

```
StudentAIManagementFront/
├── pom.xml                    # Maven 配置 (含 frontend-maven-plugin)
├── package.json               # NPM 依赖配置
├── vite.config.js             # Vite 构建配置
├── index.html                 # 入口 HTML
├── public/                    # 静态资源
│   └── vite.svg
└── src/
    ├── main.js                # Vue 应用入口
    ├── App.vue                # 根组件
    │
    ├── api/                   # API 请求模块
    │   ├── index.js           # Axios 实例配置
    │   └── chat.js            # 聊天相关 API
    │
    ├── router/                # 路由配置
    │   └── index.js           # 路由定义
    │
    ├── stores/                # Pinia 状态管理
    │   └── user.js            # 用户状态
    │
    ├── views/                 # 页面组件
    │   ├── Layout.vue         # 布局组件 (侧边栏 + 顶栏)
    │   ├── Dashboard.vue      # 仪表盘页面
    │   ├── Chat.vue           # AI 对话页面
    │   └── Management.vue     # 数据管理页面
    │
    ├── components/            # 通用组件
    │
    └── assets/                # 静态资源 (图片、样式等)
```

## Maven 与 Node.js 集成

### frontend-maven-plugin 配置

本模块使用 `frontend-maven-plugin` 自动管理 Node.js 和 npm 版本，无需手动安装。

```xml
<plugin>
    <groupId>com.github.eirslett</groupId>
    <artifactId>frontend-maven-plugin</artifactId>
    <version>1.15.1</version>
    <configuration>
        <nodeVersion>v20.11.0</nodeVersion>
        <npmVersion>10.2.4</npmVersion>
    </configuration>
</plugin>
```

### 执行阶段

| Maven 阶段 | 执行操作 |
|------------|----------|
| generate-resources | npm install |
| compile | npm run build |

## 配置说明

### vite.config.js

```javascript
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')  // @ 指向 src 目录
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',  // 代理到后端
        changeOrigin: true
      }
    }
  }
})
```

### 路由配置

| 路径 | 组件 | 说明 |
|------|------|------|
| / | Layout | 布局容器 |
| /dashboard | Dashboard | 仪表盘 |
| /chat | Chat | AI 对话 |
| /management | Management | 数据管理 |

## 运行命令

### 通过 Maven (推荐)

```bash
# 安装依赖 + 构建
mvn clean install

# 只安装依赖 (不构建)
mvn frontend:install-node-and-npm frontend:npm
```

### 通过 NPM (开发模式)

```bash
# 安装依赖 (需要本地有 Node.js)
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览构建结果
npm run preview
```

## 开发规范

### 组件规范

使用 Vue 3 Composition API + `<script setup>` 语法：

```vue
<template>
  <div class="component">
    <!-- 模板内容 -->
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

// 响应式数据
const count = ref(0)

// 计算属性
const doubled = computed(() => count.value * 2)
</script>

<style scoped>
.component {
  /* 样式 */
}
</style>
```

### API 调用规范

```javascript
// src/api/example.js
import api from './index'

export const getList = (params) => {
  return api.get('/list', { params })
}

export const createItem = (data) => {
  return api.post('/item', data)
}
```

### 状态管理规范

```javascript
// src/stores/example.js
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useExampleStore = defineStore('example', () => {
  const data = ref([])

  const setData = (newData) => {
    data.value = newData
  }

  return { data, setData }
})
```

## 构建产物

构建后的文件输出到 `dist/` 目录：

```
dist/
├── index.html
├── assets/
│   ├── index-[hash].js
│   ├── index-[hash].css
│   └── ...
```

Maven 构建时会自动将 `dist/` 内容复制到 `target/classes/static/`，可打包到 Spring Boot JAR 中。

## 常见问题

### Q: Maven 构建时 Node.js 下载慢？

配置国内镜像，在 `pom.xml` 中添加：

```xml
<configuration>
    <nodeDownloadRoot>https://npmmirror.com/mirrors/node/</nodeDownloadRoot>
    <npmDownloadRoot>https://registry.npmmirror.com/npm/-/</npmDownloadRoot>
</configuration>
```

### Q: 如何添加新页面？

1. 在 `src/views/` 创建 Vue 组件
2. 在 `src/router/index.js` 添加路由
3. 在 `Layout.vue` 侧边栏菜单中添加入口

### Q: 如何修改 API 基础路径？

修改 `vite.config.js` 中的 `proxy` 配置或 `src/api/index.js` 中的 `baseURL`。
