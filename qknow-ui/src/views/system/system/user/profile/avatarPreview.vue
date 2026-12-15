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
  @file src/views/system/system/user/profile/avatarPreview.vue
  @description 在裁剪弹窗内绑定预览样式，避免弹窗挂到 body 后丢失父组件的 CSS 变量。
  @prop {Object} preview 裁剪器实时返回的图片地址、原始尺寸和变换信息。
  @author Codex
  @created 2026-12-15
-->

<template>
  <div class="avatar-upload-preview">
    <img v-if="preview.url" :src="preview.url" alt="头像预览" class="avatar-preview-image" />
  </div>
</template>

<script setup>
defineProps({
  preview: {
    type: Object,
    required: true
  }
});
</script>

<style scoped>
.avatar-preview-image {
  width: v-bind("preview.img?.width || 'auto'");
  height: v-bind("preview.img?.height || 'auto'");
  transform: v-bind("preview.img?.transform || 'none'");
  transform-origin: v-bind("preview.img?.transformOrigin || 'center'");
}
</style>
