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
  @file src/components/QtFormItem/index.vue
  @description Provides the shared QtFormItem component.
  @author chuhongen
  @created 2026-05-07
-->

<!--
  QtFormItem shared component.
  @description Renders QtFormItem content and handles its bound interactions.
  @prop {String|Object} tip tip component property.
  @emits None This component emits no events.
-->
<template>
    <el-form-item v-bind="$attrs">
        <template #default="scope">
            <div class="default-wrap">
                <slot name="default" v-bind="scope || {}" />
                <div v-if="isString && props.tip" class="tip-content">
                    <el-icon> <info-filled /> </el-icon>
                    <span v-html="props.tip"></span>
                </div>
            </div>
        </template>

        <template #label="scope">
            <div class="label-wrap">
                <slot name="label" v-bind="scope">
                    {{ scope.label }}
                </slot>
                <el-tooltip
                  v-if="!isString"
                  v-bind="props.tip"
                  :effect="props.tip.effect || 'light'"
                  :placement="props.tip.placement || 'right-start'"
                >
                    <el-icon class="tip-icon"> <info-filled /> </el-icon>
                    <template v-if="props.tip.custom" #content>
                        <div v-html="props.tip.content" class="tip-content"></div>
                    </template>
                </el-tooltip>
            </div>
        </template>
    </el-form-item>
</template>

<script setup name="QtFormItem">
    import { computed } from 'vue';

    const props = defineProps({
        tip: {
            type: [String, Object],
            default: ''
        }
    });

    const isString = computed(() => {
        return typeof props.tip === 'string';
    });
</script>

<style lang="scss" scoped>
    .default-wrap {
        width: 100%;
        position: relative;

        .tip-content {
            display: flex;
            align-items: center;
            gap: 2px;
            color: #888;
            font-size: 12px;
            line-height: 1.5;
            padding-top: var(--qt-space-1);
            white-space: wrap;
        }
    }

    .label-wrap {
        display: flex;
        align-items: center;
        gap: 2px;
        .el-icon {
            color: #888;
        }
    }

    :deep(.el-form-item__error) {
        padding-top: 6px;
    }

    .el-form-item.is-error {
        padding-bottom: var(--qt-space-4);
        .tip-content {
            display: none;
        }
    }
</style>
