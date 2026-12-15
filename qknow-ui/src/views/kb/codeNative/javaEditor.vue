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
  @file src/views/kb/codeNative/javaEditor.vue
  @description Implements the kb codeNative javaEditor view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="editorContainer" class="editor"></div>
</template>

<script setup>
    import { ref, onMounted, onUnmounted } from 'vue';

import * as monaco from 'monaco-editor';

    const editorContainer = ref(null);
    let editor = null;

    const props = defineProps({
        code: String
    });
    // 监听 code 变化，自动设置到编辑器
    watchEffect(() => {
        if (editor && props.code) {
            editor.setValue(props.code);
        }
    });

    // 初始化编辑器
    onMounted(() => {
        editor = monaco.editor.create(editorContainer.value, {
            value: props.code,
            language: 'java', // JAVA 高亮
            theme: 'vs-dark', // 深色主题
            lineNumbers: 'on',
            minimap: { enabled: true },
            fontSize: 14,
            automaticLayout: true
        });
    });

    const getCurrentCode = () => {
        return editor.getValue().trim();
    };
    onUnmounted(() => {
        editor?.dispose();
    });

    // 暴露给父组件
    defineExpose({
        getCurrentCode
    });
</script>

<style scoped>
    .editor {
        width: 100%;
        height: 100%;
        border: 1px solid #ddd;
        border-radius: 6px;
        overflow: hidden;
    }
</style>
