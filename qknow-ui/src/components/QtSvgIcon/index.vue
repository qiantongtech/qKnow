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
  @description 通过已注册的 SVG symbol 展示图标。
  @prop iconClass 图标名称；className 附加样式；color 图标填充色。
  @emits 无。
-->

<template>
  <svg aria-hidden="true" :class="svgClass">
    <use :xlink:href="iconName" :fill="color" />
  </svg>
</template>

<script setup name="QtSvgIcon">
import { computed } from 'vue';

const props = defineProps({
  iconClass: {
    type: String,
    required: true
  },
  className: {
    type: String,
    default: ''
  },
  color: {
    type: String,
    default: ''
  }
});

const iconName = computed(() => `#icon-${props.iconClass}`);
const svgClass = computed(() => props.className ? `svg-icon ${props.className}` : 'svg-icon');

defineExpose({
  iconName,
  svgClass
});
</script>

<style lang="scss" scoped>
.sub-el-icon, .nav-icon {
  display: inline-block;
  position: relative;
  margin-right: var(--qt-space-3);
  font-size: 15px;
}

.svg-icon {
  position: relative;
  width: 1.2em;
  height: 1.2em;
  vertical-align: -2px;
  font-size: 16px;
  fill: currentColor;
}
</style>
