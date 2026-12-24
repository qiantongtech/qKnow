<!--
  This file is part of qKnow.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qKnow logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
-->

<!--
  @file src/views/kb/agent/components/agentMessageList.vue
  @description Implements the kb agent components agentMessageList view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
  <div ref="messageContainer" class="message-container">
    <el-empty
      v-if="list.length <= 0"
      description="在下方输入问题，看看 Bot 会如何回答"
      class="empty-size"
    />
    <div v-for="(item, index) in list" :key="index" class="chat-list">
      <!-- 靠左 message：system、assistant 类型 -->
      <div v-if="item.type === 1" class="left-message message-item">
        <div class="avatar">
          <el-avatar
            :src="roleAvatar"
            :size="46"
            class="avatar-appearance"
          />
        </div>
        <div class="message">
          <div>
            <el-text class="time">{{ parseTime(item.createTime, '{y}-{m}-{d} {h}:{i}') }}</el-text>
          </div>
          <div
            class="left-text-container"
            :class="{ 'error-container': isErrorMessage(item) }"
          >
            <details
              v-if="item.reasoningContent"
              :open="item.thinkingExpanded !== false"
              @toggle="handleThinkingToggle(item, $event)"
              class="thinking-details"
            >
              <summary>
                查看思考过程
                <span v-if="item.duration" class="thinking-duration">用时 {{ formatDuration(item.duration) }}</span>
              </summary>
              <div
                :ref="(el) => (thinkingContentRefs[index] = el)"
                class="thinking-content"
              >
                {{ item.reasoningContent }}
              </div>
            </details>
            <div v-if="isErrorMessage(item)" class="error-label">
              <el-icon color="#f56c6c"><warning-filled /></el-icon>
              <span>执行出错</span>
            </div>
            <qt-markdown-view
              ref="markdownViewRef"
              :messageId="item.id"
              :documentNameList="item.documentNameList"
              :content="item.content"
              :documentIdList="item.documentIdList"
              class="left-text"
            />
          </div>
        </div>
      </div>
      <!-- 靠右 message：user 类型 -->
      <div v-if="item.type === 0" class="right-message message-item">
        <div class="avatar">
          <el-avatar :src="userAvatar" :size="46" />
        </div>
        <div class="message">
          <div>
            <el-text class="time">{{ parseTime(item.createTime, '{y}-{m}-{d} {h}:{i}') }}</el-text>
          </div>
          <div class="right-text-container">
            <div class="right-text">{{ item.content }}</div>
          </div>
          <!--          <div class="right-btns">-->
          <!--            <el-button-->
          <!--                style="margin-left: 12px"-->
          <!--                class="btn-cus"-->
          <!--                link-->
          <!--                @click="copyContent(item.content)"-->
          <!--            >-->
          <!--              <img class="btn-image" src="@/assets/modules/ai/images/copy.png" />-->
          <!--            </el-button>-->
          <!--          </div>-->
        </div>
      </div>
    </div>
  </div>
  <!-- 回到底部 -->
  <!--  <div v-if="isScrolling" class="to-bottom" @click="handleGoBottom">-->
  <!--    <el-button icon="ArrowDownBold" circle />-->
  <!--  </div>-->
</template>

<script setup>
import { useClipboard } from "@vueuse/core";
import { WarningFilled } from "@element-plus/icons-vue";

import QtMarkdownView from "@/components/QtMarkdownView/index.vue";
import { ChatMessageApi } from "@/api/app/chat/message";
import useUserStore from "@/store/system/user";
import userAvatarDefaultImg from "@/assets/modules/sys/images/index/default-avatar.png";
import roleAvatarDefaultImg from "@/assets/modules/ai/images/gpt-new.svg";

const { proxy } = getCurrentInstance();
const message = proxy.$modal; // 消息弹窗
const userStore = useUserStore();
const { copy } = useClipboard(); // 初始化 copy 到粘贴板

// 判断“消息列表”滚动的位置(用于判断是否需要滚动到消息最下方)
const messageContainer = ref(null);
const isScrolling = ref(false); //用于判断用户是否在滚动
const markdownViewRef = ref(null);

const userAvatar = computed(() => userStore.avatar || userAvatarDefaultImg);
const roleAvatar = computed(() => roleAvatarDefaultImg);

// 定义 props
const props = defineProps({
  list: {
    type: Array,
    required: true,
  },
  suggestedList: {
    type: Array,
    default: () => [],
  },
});

const { list } = toRefs(props); // 消息列表

// 思考过程内容 DOM 引用（流式输出时自动滚动到底部）
const thinkingContentRefs = ref([]);

// 思考过程内容变化时自动滚动到底部
watch(
  () => list.value.map((m) => m.reasoningContent?.length || 0),
  () => {
    nextTick(() => {
      thinkingContentRefs.value.forEach((el) => {
        if (el) el.scrollTop = el.scrollHeight;
      });
    });
  },
  { deep: true }
);

const emits = defineEmits([
  "onDeleteSuccess",
  "onRefresh",
  "onEdit",
  "onPrompt",
]); // 定义 emits

// ============ 处理对话滚动 ==============

/** 格式化用时毫秒为可读文本：超过60秒显示 "Xm Ys"，否则显示 "Xs" */
function formatDuration(ms) {
  if (!ms || ms < 0) return "";
  const totalSeconds = Math.round(ms / 1000);
  if (totalSeconds < 60) return `${totalSeconds}s`;
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;
  return seconds ? `${minutes}m ${seconds}s` : `${minutes}m`;
}

/** 处理思考过程展开/收起的 toggle 事件，保持 Vue 状态与 DOM 同步 */
function handleThinkingToggle(item, event) {
  // event.target 就是 details 元素，event.target.open 是当前 DOM 状态
  const domOpen = event.target.open;
  // 只有当 Vue 状态与 DOM 状态不一致时才更新，避免循环触发
  if ((item.thinkingExpanded !== false) !== domOpen) {
    item.thinkingExpanded = domOpen;
  }
}

/** 判断消息是否为执行错误（内容以"错误："开头） */
function isErrorMessage(item) {
  return item && typeof item.content === "string" && item.content.startsWith("错误：");
}

/** 滚动到底部 */
const scrollToBottom = async (isIgnore) => {
  // 注意要使用 nextTick 以免获取不到 dom
  await nextTick();
  if (isIgnore || !isScrolling.value) {
    messageContainer.value.scrollTop =
      messageContainer.value.scrollHeight - messageContainer.value.offsetHeight;
  }
};

function handleScroll() {
  const scrollContainer = messageContainer.value;
  const scrollTop = scrollContainer.scrollTop;
  const scrollHeight = scrollContainer.scrollHeight;
  const offsetHeight = scrollContainer.offsetHeight;
  if (scrollTop + offsetHeight < scrollHeight - 100) {
    // 用户开始滚动并在最底部之上，取消保持在最底部的效果
    isScrolling.value = true;
  } else {
    // 用户停止滚动并滚动到最底部，开启保持到最底部的效果
    isScrolling.value = false;
  }
}

/** 回到底部 */
const handleGoBottom = () => {
  const scrollContainer = messageContainer.value;
  scrollContainer.scrollTop = scrollContainer.scrollHeight;
};

/** 回到顶部 */
const handlerGoTop = () => {
  const scrollContainer = messageContainer.value;
  scrollContainer.scrollTop = 0;
};

defineExpose({ scrollToBottom, handlerGoTop, handleGoBottom }); // 提供方法给 parent 调用

// ============ 处理消息操作 ==============

function isStringRobust(value) {
  if (value == null) return false;
  return typeof value === "string" || value instanceof String;
}

/** 复制 */
const copyContent = (index) => {
  if (isStringRobust(index)) {
    copy(index).then(() => {
      message.msgSuccess("复制成功！");
    });
    return;
  }
  let count = -1;
  for (let i = 0; i <= index; i++) {
    if (list.value[i].type === 1) {
      count++;
    }
  }
  markdownViewRef.value[count].copyContent();
};

/** 删除 */
const onDelete = async (id) => {
  // 删除 message
  await ChatMessageApi.deleteChatMessage(id);
  message.msgSuccess("删除成功！");
  // 回调
  emits("onDeleteSuccess");
};

/** 刷新 */
const onRefresh = (message) => {
  emits("onRefresh", message);
};

/** 编辑 */
const onEdit = (message) => {
  emits("onEdit", message);
};

/** 尝试问问 */
const handlerSuggested = (item) => {
  emits("onPrompt", item);
};

/** 初始化 */
onMounted(() => {
  messageContainer.value.addEventListener("scroll", handleScroll);
});
</script>

<style scoped lang="scss">
.message-container {
  position: relative;
  height: 100%;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
}

// 中间
.chat-list {
  display: flex;
  flex-direction: column;
  overflow-y: hidden;
  padding: 0 var(--qt-space-5);
  .message-item {
    margin-top: 50px;
  }

  .left-message {
    display: flex;
    flex-direction: row;
    align-items: flex-start;
    width: 100%;
  }

  .right-message {
    display: flex;
    flex-direction: row-reverse;
    justify-content: flex-start;
  }

  .message {
    display: flex;
    flex-direction: column;
    text-align: right;
    margin: 0 15px;

    .left-message & {
      flex: 1;
      min-width: 0;
      max-width: calc(100% - 76px);
    }

    .time {
      text-align: left;
      line-height: 22px;
      font-weight: var(--qt-font-weight-regular);
      font-size: var(--qt-font-size-base);
      color: rgba(0, 0, 0, 0.65);
      font-style: normal;
      text-transform: none;
    }

    .left-text-container {
      position: relative;
      display: flex;
      flex-direction: column;
      overflow-wrap: break-word;
      width: 100%;
      box-sizing: border-box;
      background-color: #f0f0f6;
      padding: var(--qt-space-3) 14px var(--qt-space-2);
      border: 1px solid #ebeef5;
      border-radius: 8px;
      margin-top: var(--qt-space-2);
      .left-text {
        width: 100%;
        color: #344054;
        font-size: var(--qt-font-size-base);
      }

      .thinking-details {
        margin-bottom: var(--qt-space-2);
        color: var(--qt-text-regular);
        text-align: left;

        summary {
          cursor: pointer;
          font-size: 13px;
        }

        .thinking-duration {
          margin-left: 6px;
          color: #98a2b3;
          font-size: 12px;
          font-weight: var(--qt-font-weight-regular);
        }

        .thinking-content {
          margin-top: var(--qt-space-2);
          padding: var(--qt-space-2) 10px;
          border-radius: 0 6px 6px 0;
          background: #f2f4f7;
          white-space: pre-wrap;
          overflow-wrap: anywhere;
          font-size: 12px;
          line-height: 1.6;
          max-height: 400px;
          overflow: auto;
        }
      }

      // 执行出错的消息气泡：红色背景 + 边框 + 警告标签
      &.error-container {
        background-color: #fef0f0;
        border: 1px solid #fbc4c4;

        .error-label {
          display: flex;
          align-items: center;
          gap: var(--qt-space-1);
          margin-bottom: 6px;
          font-size: 13px;
          font-weight: 600;
          color: var(--qt-status-danger);
        }

        .left-text {
          color: #c45656;
        }
      }
    }

    .right-text-container {
      display: flex;
      flex-direction: row-reverse;
      margin-top: var(--qt-space-2);

      .right-text {
        display: inline;
        background: #257fff;
        border-radius: var(--qt-radius-medium);
        padding: 10px;
        width: auto;
        overflow-wrap: break-word;
        white-space: pre-wrap;
        font-weight: var(--qt-font-weight-regular);
        font-size: var(--qt-font-size-base);
        color: var(--qt-text-inverse);
        text-align: left;
        font-style: normal;
        text-transform: none;
      }
    }

    .left-btns {
      display: flex;
      flex-direction: row;
      margin-top: var(--qt-space-2);
      align-items: center;
    }

    .right-btns {
      display: flex;
      flex-direction: row-reverse;
      margin-top: var(--qt-space-2);
      align-items: center;
    }
  }

  .btn-divider {
    --el-border-color: #d9d8e8;
    margin: 11px;
  }

  // 复制、删除按钮
  .btn-cus {
    display: flex;
    background-color: transparent;
    align-items: center;

    .btn-image {
      height: 14px;
    }
  }

  .btn-cus:hover {
    cursor: pointer;
    background-color: #f6f6f6;
  }
}

.suggested-list {
  display: flex;
  justify-content: center;
  gap: var(--qt-space-5);
}

// 回到底部
.to-bottom {
  position: absolute;
  z-index: 1000;
  bottom: 0;
  right: 50%;
}
</style>

<style scoped>
.empty-size {
  height: 100%;
}

.avatar-appearance {
  background-color: transparent;
}
</style>
