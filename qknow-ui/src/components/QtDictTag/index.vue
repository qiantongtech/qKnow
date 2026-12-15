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
  @file src/components/QtDictTag/index.vue
  @description Provides the shared QtDictTag component.
  @author guchunxiao
  @created 2025-05-26
-->

<!--
  QtDictTag shared component.
  @description Maps a dictionary value to its display label and tag style.
  @prop {Array} options Available options or dictionary entries.
  @prop {Number|String|Array} value Currently selected or displayed value.
  @prop {Boolean} showValue show value component property.
  @prop {String} separator separator component property.
  @prop {String} size Component size variant.
  @prop {String} type Display type or behavior variant.
  @emits None This component emits no events.
-->
<template>
    <div>
        <template v-for="(item, index) in options" :key="item.value">
            <template v-if="values.includes(item.value)">
                <span
                  v-if="
                        !type &&
                        (item.elTagType == 'default' || item.elTagType == '') &&
                        (item.elTagClass == '' || item.elTagClass == null)
                    "
                  :index="index"
                  :class="item.elTagClass"
                >{{ item.label + ' ' }}</span>
                <el-tag
                  v-else
                  :disable-transitions="true"
                  :index="index"
                  :type="type || item.elTagType"
                  :size="size || undefined"
                  :class="item.elTagClass"
                >{{ item.label + ' ' }}</el-tag>
                <!-- item.elTagType === 'primary' ? '' : item.elTagType 不知道为什么改？ -->
            </template>
        </template>
        <template v-if="unmatchedValues.length && showValue">
            {{ unmatchedValues.join(' ') }}
        </template>
    </div>
</template>

<script setup name="QtDictTag">
    import { computed } from 'vue';

    const props = defineProps({
        // 数据
        options: {
            type: Array,
            default: null
        },
        // 当前的值
        value: {
            type: [Number, String, Array],
            default: null
        },
        // 当未找到匹配的数据时，显示value
        showValue: {
            type: Boolean,
            default: true
        },
        separator: {
            type: String,
            default: ','
        },
        size: {
            type: String,
            default: ''
        },
        type: {
            type: String,
            default: ''
        }
    });

    const values = computed(() => {
        if (props.value === null || typeof props.value === 'undefined' || props.value === '')
            return [];
        return Array.isArray(props.value)
            ? props.value.map((item) => '' + item)
            : String(props.value).split(props.separator);
    });

    const unmatchedValues = computed(() => {
        if (!props.options?.length) return [];
        return values.value.filter((value) => !props.options.some((option) => option.value === value));
    });
</script>

<style scoped>
    .el-tag + .el-tag {
        margin-left: 10px;
    }
</style>
