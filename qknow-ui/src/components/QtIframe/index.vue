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
  @file src/components/QtIframe/index.vue
  @description Provides the shared QtIframe component.
  @author guchunxiao
  @created 2025-05-26
-->

<!--
  QtIframe shared component.
  @description Displays an external page within an iframe.
  @prop {String} src Image source path or URL.
  @emits None This component emits no events.
-->
<template>
    <div v-loading="loading" class="iframe-frame" >
        <iframe
          :src="url"
          frameborder="no"
          scrolling="auto"
          class="iframe-size"
        />
    </div>
</template>

<script setup name="QtIframe">
    const props = defineProps({
        src: {
            type: String,
            required: true
        }
    });

    const height = ref(document.documentElement.clientHeight - 94.5 + 'px;');
    const loading = ref(true);
    const url = computed(() => props.src);

    onMounted(() => {
        setTimeout(() => {
            loading.value = false;
        }, 300);
        window.onresize = function temp() {
            height.value = document.documentElement.clientHeight - 94.5 + 'px;';
        };
    });
</script>

<style scoped>
.iframe-size {
  width: 100%;
  height: 100%;
}
</style>

<style scoped>
.iframe-frame {
  height: v-bind("height");
}
</style>
