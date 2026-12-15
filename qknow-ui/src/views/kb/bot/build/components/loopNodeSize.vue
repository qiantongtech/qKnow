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
  @file src/views/kb/bot/build/components/loopNodeSize.vue
  @description Applies measured dimensions to nested workflow node surfaces.
  @author qknow
  @created 2026-12-14
-->

<!--
  Sizes one workflow node surface from the node's measured canvas dimensions.
  @prop {Object} nodeSize Computed width and height for the node surface.
  @emits None This component emits no events.
-->
<template>
  <div class="loop-node-size">
    <slot />
  </div>
</template>

<script setup name="LoopNodeSize">
const props = defineProps({
  nodeSize: {
    type: Object,
    required: true,
  },
});
</script>

<style scoped>
.loop-node-size {
  width: v-bind('props.nodeSize.width');
  height: v-bind('props.nodeSize.height');
}
</style>
