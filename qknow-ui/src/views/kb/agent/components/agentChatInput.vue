

<!--
  @file src/views/kb/agent/components/agentChatInput.vue
  @description Implements the kb agent components agentChatInput view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
  <el-footer class="chat-input-footer">
    <form @submit.prevent class="prompt-form">
      <el-input
        type="textarea"
        :autosize="{ minRows: 2, maxRows: 2 }"
        v-model="inputValue"
        :placeholder="placeholder"
        resize="none"
        @keydown.enter.prevent="handleEnter"
        @keydown.shift.enter="handleShiftEnter"
        class="prompt-input"
      />
      <div class="prompt-btns">
        <el-button
          type="primary"
          size="default"
          :loading="loading"
          @click="handleSend"
          class="send-btn"
        >
          <el-icon><promotion /></el-icon>
          {{ sendButtonText }}
        </el-button>
      </div>
    </form>
  </el-footer>
</template>

<script setup name="AgentChatInput">
import { Promotion } from "@element-plus/icons-vue";

const props = defineProps({
  // 输入框的值
  modelValue: {
    type: String,
    default: "",
  },
  // 占位符
  placeholder: {
    type: String,
    default: "和 Bot 聊天...（Enter 发送）",
  },
  // 是否加载中
  loading: {
    type: Boolean,
    default: false,
  },
  // 发送按钮文字
  sendButtonText: {
    type: String,
    default: "发送",
  },
});

const emit = defineEmits(["update:modelValue", "send"]);

const inputValue = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value),
});

// 处理发送
function handleSend() {
  if (!inputValue.value.trim()) {
    return;
  }
  emit("send", inputValue.value);
}

// 处理回车发送
function handleEnter() {
  handleSend();
}

// 处理 Shift+Enter 换行（预留）
function handleShiftEnter(event) {
  // 允许默认行为（换行）
}
</script>

<style scoped lang="scss">
.chat-input-footer {
  flex-shrink: 0;
  //padding: 16px 20px;
  background: var(--qt-surface-background);
  border-top: 1px solid #e4e7ed;
  padding: 0;
  height: 67px;

  .prompt-form {
    display: flex;
    flex-direction: column;

    .prompt-input {
      margin-bottom: var(--qt-space-3);

      :deep(.el-textarea__inner) {
        height: 60px !important;
        padding: var(--qt-space-3) var(--qt-space-4);
        font-size: var(--qt-font-size-base);
        box-shadow: none;
      }
    }

    .prompt-btns {
      display: flex;
      justify-content: flex-end;
      position: absolute;
      right: 30px;
      bottom: 30px;

      .send-btn {
        min-width: 100px;

        .el-icon {
          margin-right: var(--qt-space-1);
        }
      }
    }
  }
}
</style>
