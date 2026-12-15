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
  @file src/views/kb/bot/build/components/debugConversation.vue
  @description Implements the kb bot build components debugConversation view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="conversationRef" class="chatflow-debug-conversation">
        <div v-if="!normalizedMessages.length" class="chatflow-debug-conversation__empty">
            <div class="chatflow-debug-conversation__empty-title">开始调试 Chatflow</div>
            <div class="chatflow-debug-conversation__empty-desc">
                发送第一条消息后，这里会展示完整的对话调试记录。
            </div>
        </div>

        <div v-else class="chatflow-debug-conversation__list">
            <div
              v-for="message in normalizedMessages"
              :key="message.id"
              class="chatflow-debug-conversation__item"
              :class="[`is-${message.role}`]"
            >
                <div
                  class="chatflow-debug-conversation__avatar"
                  :class="{ 'is-image': Boolean(getAvatarImage(message)) }"
                >
                    <img
                      v-if="getAvatarImage(message)"
                      :src="getAvatarImage(message)"
                      :alt="message.role === 'assistant' ? 'AI' : '用户'"
                      class="chatflow-debug-conversation__avatar-image"
                      :class="{ 'is-cover': message.role === 'user' }"
                    />
                    <template v-else>
                        {{ getRoleAvatarText(message) }}
                    </template>
                </div>

                <div class="chatflow-debug-conversation__body">
                    <div
                      class="chatflow-debug-conversation__meta"
                      :class="{ 'is-placeholder': message.role !== 'assistant' }"
                    >
                        <!-- <span class="chatflow-debug-conversation__name">
              {{ message.role === "assistant" ? getRoleLabel(message) : "" }}
            </span> -->
                        <span
                          v-if="message.role === 'assistant' && message.status === 'streaming'"
                          class="chatflow-debug-conversation__status"
                        >
                            生成中...
                        </span>
                    </div>

                    <div class="chatflow-debug-conversation__bubble">
                        <div
                          v-if="
                                message.role !== 'assistant' || !`${message.content || ''}`.trim()
                            "
                          class="chatflow-debug-conversation__text"
                        >
                            {{
                                message.role === 'assistant' && message.status === 'streaming'
                                    ? '正在生成回复...'
                                    : message.content || '暂无内容'
                            }}
                        </div>
                        <qt-markdown-view
                          v-else
                          :content="message.content"
                          class="chatflow-debug-conversation__markdown"
                        />
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
    import { computed, nextTick, ref, watch } from 'vue';

import QtMarkdownView from '@/components/QtMarkdownView/index.vue';
import assistantAvatar from '@/assets/modules/ai/images/gpt-new.svg';
import userAvatar from '@/assets/common/images/profile.jpg';

    const props = defineProps({
        messages: {
            type: Array,
            default: () => []
        }
    });

    const conversationRef = ref(null);

    const normalizedMessages = computed(() =>
        Array.isArray(props.messages)
            ? props.messages.filter((message) => message && message.id)
            : []
    );

    const lastMessageSignature = computed(() => {
        const lastMessage = normalizedMessages.value[normalizedMessages.value.length - 1] || null;

        if (!lastMessage) {
            return '';
        }

        return [
            lastMessage.id,
            lastMessage.role,
            lastMessage.status,
            `${lastMessage.content || ''}`
        ].join('::');
    });

    async function scrollToBottom() {
        await nextTick();
        const container = conversationRef.value;

        if (!container) {
            return;
        }

        container.scrollTop = container.scrollHeight;
    }

    function getRoleLabel(message = {}) {
        return message.role === 'assistant' ? '助手' : '你';
    }

    function getRoleAvatarText(message = {}) {
        return message.role === 'assistant' ? 'AI' : '你';
    }

    function getAvatarImage(message = {}) {
        if (message.role === 'assistant') {
            return assistantAvatar;
        }

        if (message.role === 'user') {
            return userAvatar;
        }

        return '';
    }

    watch(
        () => normalizedMessages.value.length,
        () => {
            scrollToBottom();
        }
    );

    watch(lastMessageSignature, () => {
        scrollToBottom();
    });

    defineExpose({
        scrollToBottom
    });
</script>

<style scoped lang="scss">
    .chatflow-debug-conversation {
        flex: 1;
        min-height: 0;
        overflow-y: auto;
        padding-right: var(--qt-space-1);
    }

    .chatflow-debug-conversation__empty {
        min-height: 100%;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: var(--qt-space-3);
        padding: 32px var(--qt-space-5);
        border: 1px dashed var(--qt-border-color);
        background-color: #fafafa;
        text-align: center;
    }

    .chatflow-debug-conversation__empty-badge {
        min-width: 48px;
        height: 32px;
        padding: 0 var(--qt-space-3);
        border: 1px solid var(--qt-border-color);
        background-color: var(--qt-surface-background);
        color: var(--qt-text-regular);
        font-size: 12px;
        font-weight: 600;
        line-height: 32px;
    }

    .chatflow-debug-conversation__empty-title {
        font-size: 18px;
        font-weight: 600;
        color: #111827;
    }

    .chatflow-debug-conversation__empty-desc {
        max-width: 260px;
        font-size: 13px;
        line-height: 1.7;
        color: #6b7280;
    }

    .chatflow-debug-conversation__list {
        width: 100%;
        display: flex;
        flex-direction: column;
        gap: var(--qt-space-4);
        padding: var(--qt-space-1) 0;
    }

    .chatflow-debug-conversation__item {
        width: 100%;
        display: flex;
        align-items: flex-start;
        gap: var(--qt-space-3);
    }

    .chatflow-debug-conversation__item.is-user {
        justify-content: flex-end;
        flex-direction: row-reverse;
    }

    .chatflow-debug-conversation__avatar {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        border: 1px solid var(--qt-border-color);
        background: linear-gradient(135deg, var(--qt-surface-background) 0%, #f4f6fa 100%);
        color: #303133;
        flex-shrink: 0;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-size: 12px;
        font-weight: 600;
        box-shadow: 0 4px 10px rgba(17, 24, 39, 0.08);
    }

    .chatflow-debug-conversation__avatar.is-image {
        border: none;
        background: transparent;
        box-shadow: none;
    }

    .chatflow-debug-conversation__avatar-image {
        width: 100%;
        height: 100%;
        object-fit: contain;
    }

    .chatflow-debug-conversation__avatar-image.is-cover {
        object-fit: cover;
        border-radius: 50%;
    }

    .chatflow-debug-conversation__item.is-assistant .chatflow-debug-conversation__avatar {
        color: var(--qt-text-inverse);
    }

    .chatflow-debug-conversation__item.is-user .chatflow-debug-conversation__avatar {
        border-color: #c7d2fe;
        background: linear-gradient(135deg, #312e81 0%, #1d4ed8 100%);
        color: var(--qt-text-inverse);
    }

    .chatflow-debug-conversation__body {
        flex: 1;
        min-width: 0;
        display: flex;
        flex-direction: column;
        gap: var(--qt-space-2);
    }

    .chatflow-debug-conversation__item.is-assistant .chatflow-debug-conversation__body {
        max-width: calc(100% - 44px);
    }

    .chatflow-debug-conversation__item.is-user .chatflow-debug-conversation__body {
        flex: 0 1 82%;
        align-items: flex-end;
    }

    .chatflow-debug-conversation__meta {
        min-height: 20px;
        display: inline-flex;
        align-items: center;
        gap: var(--qt-space-2);
        font-size: 12px;
        color: #6b7280;
    }

    .chatflow-debug-conversation__meta.is-placeholder {
        visibility: hidden;
    }

    .chatflow-debug-conversation__name {
        color: #111827;
        font-weight: var(--qt-font-weight-medium);
    }

    .chatflow-debug-conversation__status {
        color: #0f766e;
    }

    .chatflow-debug-conversation__bubble {
        width: fit-content;
        max-width: min(100%, 82%);
        padding: 14px var(--qt-space-4);
        border-radius: var(--qt-radius-medium);
        background-color: #f0f0f6;
        border: none;
        color: #707070;
        overflow: hidden;
        box-shadow: none;
    }

    .chatflow-debug-conversation__item.is-user .chatflow-debug-conversation__bubble {
        min-width: 72px;
        max-width: min(100%, 100%);
        border-radius: var(--qt-radius-medium);
        background: #257fff;
        border: none;
        color: var(--qt-text-inverse);
    }

    .chatflow-debug-conversation__text {
        font-size: var(--qt-font-size-base);
        line-height: 1.75;
        white-space: pre-wrap;
        word-break: break-word;
    }

    .chatflow-debug-conversation__markdown {
        width: 100%;
        color: inherit;

        :deep(.markdown-view) {
            color: inherit;
        }

        :deep(.markdown-body) {
            background-color: transparent;
            color: inherit;
            font-size: var(--qt-font-size-base);
            line-height: 1.75;
            word-break: break-word;
        }

        :deep(.markdown-body a) {
            color: inherit;
        }

        :deep(.markdown-body > :first-child) {
            margin-top: 0 !important;
        }

        :deep(.markdown-body > :last-child) {
            margin-bottom: 0 !important;
        }

        :deep(.markdown-body p) {
            margin: 0 0 10px;
        }

        :deep(.markdown-body p:last-child) {
            margin-bottom: 0;
        }

        :deep(pre) {
            max-width: 100%;
            overflow-x: auto;
        }
    }
</style>
