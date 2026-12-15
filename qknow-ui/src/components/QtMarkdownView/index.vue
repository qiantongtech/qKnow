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
  @file src/components/QtMarkdownView/index.vue
  @description Provides the shared QtMarkdownView component.
  @author guchunxiao
  @created 2025-05-26
-->

<!--
  QtMarkdownView shared component.
  @description Renders markdown content with syntax highlighting.
  @prop {Number} messageId message id component property.
  @prop {String} content content component property.
  @prop {Array} documentIdList document id list component property.
  @prop {Array} documentNameList document name list component property.
  @emits None This component emits no events.
-->
<template>
    <div ref="contentRef" class="markdown-view markdown-body">
        <!-- 深度思考   -->
        <div
          v-if="deepThinking !== ''"
          v-html="deepThinking"
          class="div-appearance"
        ></div>
        <!-- 对话输出 -->
        <div v-html="renderedMarkdown"></div>
        <!-- 文章引用 -->
        <div v-if="documentEntries.length" class="quote">
            <el-divider content-position="left">引用</el-divider>
            <el-popover
              placement="top"
              :width="400"
              trigger="click"
              popper-class="popover"
              popper-style="padding: 0;border-radius: 4px"
            >
                <template #reference>
                    <div
                      v-for="({ item, key }, index) in documentEntries"
                      :key="key"
                      ref="quoteRef"
                      @click="showDetail(item)"
                      class="content"
                    >
                        <img :src="getFileType(documentNameList[index])" />
                        <span>{{ documentNameList[index] }}</span>
                    </div>
                </template>
                <div class="title">
                    <img :src="getFileType(title)" />
                    <span>{{ title }}</span>
                </div>
                <div class="content-body">
                    <div
                      v-for="({ item, key }, index) in resourceEntries"
                      :key="key"
                      class="item"
                    >
                        <div class="segment"># {{ item.segmentPosition }}</div>
                        <div class="content">
                            {{ item.content }}
                        </div>
                        <el-divider v-if="index + 1 < resourcesList.length" />
                    </div>
                </div>
            </el-popover>
        </div>
    </div>
</template>

<script setup name="QtMarkdownView">
    import { useClipboard } from '@vueuse/core';
import MarkdownIt from 'markdown-it';
import hljs from 'highlight.js';

import { renderContent } from '@/utils/app/chat/chat.js';
import { listByMessage } from '@/api/retriever/resources';
import { getFileFormat } from '../../utils/app/chat/chat.js';
import word from '@/assets/modules/ai/images/office/word-document.png';
import excel from '@/assets/modules/ai/images/office/excel-document.png';
import pdf from '@/assets/modules/ai/images/office/pdf-document.png';
import ppt from '@/assets/modules/ai/images/office/powerpoint-document.png';
import tet from '@/assets/modules/ai/images/office/text-document.png';

import 'highlight.js/styles/xcode.min.css';
import '@/assets/modules/ai/styles/dify-table.css';

    // 定义组件属性
    const props = defineProps({
        messageId: {
            type: Number,
            required: false
        },
        content: {
            type: String,
            required: true
        },
        documentIdList: {
            type: Array,
            required: false,
            default: () => {
                return [];
            }
        },
        documentNameList: {
            type: Array,
            required: false,
            default: () => {
                return [];
            }
        }
    });
    const { proxy } = getCurrentInstance();
    const message = proxy.$modal; // 消息弹窗

    const { copy } = useClipboard(); // 初始化 copy 到粘贴板
    const title = ref('');
    const resourcesList = ref([]);
    const documentEntries = computed(() => {
        return getEntriesWithKeys(props.documentIdList ?? [], (id) => id);
    });
    const resourceEntries = computed(() => {
        return getEntriesWithKeys(resourcesList.value, (item) => item.id ?? item.segmentPosition);
    });

    const contentRef = ref();
    const popoverRef = ref();
    const quoteRef = ref();
    const fileImg = {
        doc: word,
        docx: word,
        xlsx: excel,
        xls: excel,
        ppt: ppt,
        pptx: ppt,
        pdf: pdf,
        txt: tet
    };

    // 同一文档或分段重复出现时，保留原顺序并为每次引用分配独立的键。
    function getEntriesWithKeys(items, getId) {
        const occurrences = new Map();
        return items.map((item) => {
            const id = String(getId(item) ?? '');
            const occurrence = occurrences.get(id) ?? 0;
            occurrences.set(id, occurrence + 1);
            return { item, key: JSON.stringify([id, occurrence]) };
        });
    }

    const md = new MarkdownIt({
        highlight: function (str, lang) {
            if (lang && hljs.getLanguage(lang)) {
                try {
                    const copyHtml = `<div id="copy" data-copy='${str}' style="position: absolute; right: 10px; top: 5px; color: #fff;cursor: pointer;">复制</div>`;
                    return `<pre style="position: relative;">${copyHtml}<code class="hljs">${hljs.highlight(lang, str, true).value}</code></pre>`;
                } catch (__) {}
            }
            return ``;
        }
    });

    const showDetail = (id) => {
        listByMessage({
            messageId: props.messageId,
            qtDocumentId: id
        }).then((response) => {
            title.value = response.data[0].qtDocumentName;
            resourcesList.value = response.data;
            unref(popoverRef).popperRef?.delayHide?.();
        });
    };

    const getFileType = (name) => {
        return fileImg[getFileFormat(name)];
    };

    const deepThinking = computed(() => {
        const content = props.content;
        const startTag = '<think';
        const endTag = '</think>';
        const startIndex = content.indexOf(startTag);

        if (startIndex === -1) {
            return '';
        }

        const afterStart = content.substring(startIndex, content.length);
        const endIndex = afterStart.indexOf(endTag);
        let remainingContent = '';

        if (endIndex !== -1) {
            remainingContent = afterStart.substring(0, endIndex);
        } else {
            remainingContent = afterStart;
        }
        return '<span style="font-size: 12px;">思考中……</br></span>' + remainingContent;
    });

    /** 渲染 markdown */
    const renderedMarkdown = computed(() => {
        const content = props.content;
        let remainingContent = renderContent(content);
        return md.render(remainingContent);
    });

    /** 初始化 **/
    onMounted(async () => {
        // 添加 copy 监听
        contentRef.value.addEventListener('click', (e) => {
            if (e.target.id === 'copy') {
                copy(e.target?.dataset?.copy);
                message.msgSuccess('复制成功!');
            }
        });
    });
</script>

<style lang="scss" scoped>
    // 引入css

    .markdown-view {
        font-family: PingFang SC;
        font-size: 0.95rem;
        font-weight: var(--qt-font-weight-regular);
        line-height: 1.6rem;
        letter-spacing: 0em;
        text-align: left;
        color: #f0f0f6;
        max-width: 100%;

        pre {
            position: relative;
        }

        pre code.hljs {
            width: auto;
        }

        code.hljs {
            border-radius: 6px;
            padding-top: var(--qt-space-5);
            width: auto;
            @media screen and (min-width: 1536px) {
                width: 960px;
            }

            @media screen and (max-width: 1536px) and (min-width: 1024px) {
                width: calc(100vw - 400px - 64px - 32px * 2);
            }

            @media screen and (max-width: 1024px) and (min-width: 768px) {
                width: calc(100vw - 32px * 2);
            }

            @media screen and (max-width: 768px) {
                width: calc(100vw - 16px * 2);
            }
        }

        p,
        code.hljs {
            margin-bottom: var(--qt-space-4);
        }

        p {
            //margin-bottom: 1rem !important;
            margin: 0;
            margin-bottom: 3px;
        }

        /* 标题通用格式 */
        h1,
        h2,
        h3,
        h4,
        h5,
        h6 {
            color: var(--color-G900);
            margin: 24px 0 var(--qt-space-2);
            font-weight: 600;
        }

        h1 {
            font-size: 22px;
            line-height: 32px;
        }

        h2 {
            font-size: 20px;
            line-height: 30px;
        }

        h3 {
            font-size: 18px;
            line-height: 28px;
        }

        h4 {
            font-size: 16px;
            line-height: 26px;
        }

        h5 {
            font-size: 16px;
            line-height: 24px;
        }

        h6 {
            font-size: 16px;
            line-height: 24px;
        }

        /* 列表（有序，无序） */
        ul,
        ol {
            margin: 0 0 var(--qt-space-2) 0;
            padding: 0;
            font-size: 16px;
            line-height: 24px;
            color: #3b3e55; // var(--color-CG600);
        }

        li {
            margin: var(--qt-space-1) 0 0 var(--qt-space-5);
            margin-bottom: 1rem;
        }

        ol > li {
            list-style-type: decimal;
            margin-bottom: 1rem;
            // 表达式,修复有序列表序号展示不全的问题
            // &:nth-child(n + 10) {
            //     margin-left: 30px;
            // }

            // &:nth-child(n + 100) {
            //     margin-left: 30px;
            // }
        }

        ul > li {
            list-style-type: disc;
            font-size: 16px;
            line-height: 24px;
            margin-right: 11px;
            margin-bottom: 1rem;
            color: #3b3e55; // var(--color-G900);
        }

        ol ul,
        ol ul > li,
        ul ul,
        ul ul li {
            // list-style: circle;
            font-size: 16px;
            list-style: none;
            margin-left: 6px;
            margin-bottom: 1rem;
        }

        ul ul ul,
        ul ul ul li,
        ol ol,
        ol ol > li,
        ol ul ul,
        ol ul ul > li,
        ul ol,
        ul ol > li {
            list-style: square;
        }

        //  引用
        .quote {
            :deep(.el-divider__text) {
                background-color: #f0f0f6;
                padding: 0 10px;
            }
            .content {
                display: inline-flex;
                align-items: center;
                background: var(--qt-surface-background);
                width: auto;
                padding: 5px;
                border-radius: 5px;
                cursor: pointer;
                img {
                    width: 20px;
                    margin-right: 5px;
                }
            }
        }
    }
    .popover {
        .title {
            display: flex;
            align-items: center;
            background-color: rgb(249, 250, 251);
            padding: var(--qt-space-3) var(--qt-space-4) var(--qt-space-2) var(--qt-space-4);
            border-top-left-radius: var(--qt-radius-medium);
            border-top-right-radius: var(--qt-radius-medium);
            img {
                width: 20px;
                margin-right: 5px;
            }
            span {
                --tw-text-opacity: 1;
                color: rgb(52 64 84 / var(--tw-text-opacity));
                font-weight: var(--qt-font-weight-medium);
                text-overflow: ellipsis;
                overflow: hidden;
                white-space: nowrap;
            }
        }
        .content-body {
            padding: var(--qt-space-2) var(--qt-space-4) var(--qt-space-2) var(--qt-space-4);
            --tw-bg-opacity: 1;
            background-color: rgb(255 255 255 / var(--tw-bg-opacity));
            border-radius: var(--qt-radius-medium);
            overflow-y: auto;
            max-height: 450px;
            .item {
                .segment {
                    justify-content: space-between;
                    align-items: center;
                    display: inline-flex;
                    border-width: 1px;
                    --tw-border-opacity: 1;
                    border-color: rgb(234 236 240 / var(--tw-border-opacity));
                    border-radius: 6px;
                    height: 20px;
                    --tw-text-opacity: 1;
                    color: rgb(102 112 133 / var(--tw-text-opacity));
                    font-weight: var(--qt-font-weight-medium);
                    font-size: 11px;
                    border-style: solid;
                    padding: 5px;
                    margin-bottom: 5px;
                }
                .content {
                    --tw-text-opacity: 1;
                    color: rgb(29 41 57 / var(--tw-text-opacity));
                    font-size: 13px;
                    overflow-wrap: break-word;
                }
            }
        }
    }
</style>

<style scoped>
.div-appearance {
  background-color: #ddd;
  padding: 5px;
  border-radius: 5px;
}
</style>
