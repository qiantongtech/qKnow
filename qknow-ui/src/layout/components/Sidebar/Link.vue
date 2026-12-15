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
  @file src/layout/components/Sidebar/Link.vue
  @description Renders the Sidebar application layout.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <component :is="type" v-bind="linkProps()">
        <slot />
    </component>
</template>

<script setup>
    import { isExternal } from '@/utils/validate';

    const props = defineProps({
        to: {
            type: [String, Object],
            required: true
        }
    });

    const isExt = computed(() => {
        return isExternal(props.to);
    });

    const type = computed(() => {
        if (isExt.value) {
            return 'a';
        }
        return 'router-link';
    });

    function linkProps() {
        if (isExt.value) {
            return {
                href: props.to,
                target: '_blank',
                rel: 'noopener'
            };
        }
        return {
            to: props.to
        };
    }
</script>
