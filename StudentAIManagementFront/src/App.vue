<template>
  <el-config-provider :locale="zhCn">
    <router-view />
  </el-config-provider>
</template>

<script setup>
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
</script>

<style>
/* 全局CSS变量 */
:root {
  --bg-primary: #0a0a0f;
  --bg-secondary: #0f1419;
  --bg-card: rgba(255, 255, 255, 0.03);
  --bg-glass: rgba(255, 255, 255, 0.05);
  --border-glass: rgba(255, 255, 255, 0.1);
  --text-primary: #ffffff;
  --text-secondary: rgba(255, 255, 255, 0.6);
  --text-muted: rgba(255, 255, 255, 0.4);
  --accent-cyan: #00f0ff;
  --accent-purple: #7c3aed;
}

/* 重置样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  width: 100%;
  min-height: 100vh;
  background: var(--bg-primary);
  font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, sans-serif;
  color: var(--text-primary);
}

body {
  font-family: 'DM Sans', 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
  background: var(--bg-primary);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* Element Plus 暗色主题覆盖 */
.el-button--primary {
  --el-button-bg-color: linear-gradient(135deg, var(--accent-cyan), var(--accent-purple));
  background: linear-gradient(135deg, var(--accent-cyan), var(--accent-purple)) !important;
  border: none !important;
}

.el-button--primary:hover {
  opacity: 0.9;
}

.el-card {
  --el-card-bg-color: rgba(255, 255, 255, 0.03);
  background: rgba(255, 255, 255, 0.03) !important;
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
  color: var(--text-primary) !important;
}

.el-input__wrapper {
  background: rgba(255, 255, 255, 0.05) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: none !important;
}

.el-input__wrapper:hover {
  border-color: rgba(0, 240, 255, 0.3) !important;
}

.el-input__wrapper.is-focus {
  border-color: var(--accent-cyan) !important;
  box-shadow: 0 0 0 2px rgba(0, 240, 255, 0.1) !important;
}

.el-input__inner {
  color: var(--text-primary) !important;
}

.el-input__inner::placeholder {
  color: var(--text-muted) !important;
}

.el-select-dropdown {
  background: var(--bg-secondary) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-select-dropdown__item {
  color: var(--text-secondary) !important;
}

.el-select-dropdown__item:hover,
.el-select-dropdown__item.selected {
  background: rgba(0, 240, 255, 0.1) !important;
  color: var(--accent-cyan) !important;
}

.el-table {
  --el-table-bg-color: transparent;
  --el-table-header-bg-color: rgba(255, 255, 255, 0.03);
  --el-table-row-hover-bg-color: rgba(255, 255, 255, 0.05);
  --el-table-border-color: rgba(255, 255, 255, 0.08);
  background: transparent !important;
}

.el-table th.el-table__cell {
  background: rgba(255, 255, 255, 0.03) !important;
  color: var(--text-secondary) !important;
}

.el-table td.el-table__cell {
  color: var(--text-primary) !important;
}

.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell {
  background: rgba(255, 255, 255, 0.02) !important;
}

.el-pagination {
  --el-pagination-bg-color: rgba(255, 255, 255, 0.05);
  --el-pagination-button-bg-color: rgba(255, 255, 255, 0.05);
  --el-pagination-hover-color: var(--accent-cyan);
}

.el-pagination button {
  background: rgba(255, 255, 255, 0.05) !important;
  color: var(--text-secondary) !important;
}

.el-pagination .el-pager li {
  background: rgba(255, 255, 255, 0.05) !important;
  color: var(--text-secondary) !important;
}

.el-pagination .el-pager li:hover,
.el-pagination .el-pager li.is-active {
  background: rgba(0, 240, 255, 0.15) !important;
  color: var(--accent-cyan) !important;
}

.el-dialog {
  --el-dialog-bg-color: var(--bg-secondary);
  background: var(--bg-secondary) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 16px !important;
}

.el-dialog__header {
  border-bottom: 1px solid rgba(255, 255, 255, 0.08) !important;
}

.el-dialog__title {
  color: var(--text-primary) !important;
}

.el-form-item__label {
  color: var(--text-secondary) !important;
}

.el-message-box {
  background: var(--bg-secondary) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.el-message-box__title {
  color: var(--text-primary) !important;
}

.el-message-box__content {
  color: var(--text-secondary) !important;
}

/* 滚动条 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: rgba(0, 240, 255, 0.3);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(0, 240, 255, 0.5);
}

/* 选中文字 */
::selection {
  background: rgba(0, 240, 255, 0.3);
  color: #fff;
}

/* 禁用轮廓 */
:focus-visible {
  outline: 2px solid var(--accent-cyan);
  outline-offset: 2px;
}

/* 加载动画 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
