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
  @file src/components/QtSvgIcon/index.vue
  @description Provides the shared QtSvgIcon component.
  @author gpz
  @created 2026-12-09
-->

<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<!--
  Renders a registered SVG symbol by icon class.
  @prop {string} iconClass Registered symbol name without the icon- prefix.
  @prop {string} className Optional additional CSS class.
  @prop {string} color Optional symbol fill color.
-->

<!--
  QtSvgIcon shared component.
  @description Renders QtSvgIcon content and handles its bound interactions.
  @prop {String} iconClass Registered SVG symbol name.
  @prop {String} className Additional CSS class applied to the icon.
  @prop {String} color Color applied to the icon or tag.
  @emits None This component emits no events.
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
</script>

<style scoped lang="scss">
.sub-el-icon,
.nav-icon {
  display: inline-block;
  font-size: 15px;
  margin-right: var(--qt-space-3, 12px);
  position: relative;
}

.svg-icon {
  width: 1.2em;
  height: 1.2em;
  position: relative;
  fill: currentColor;
  vertical-align: -2px;
}
</style>
