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
  @file src/components/QtGuideTip/index.vue
  @description Provides the shared QtGuideTip component.
  @author chuhongen
  @created 2026-05-13
-->

<!--
  QtGuideTip shared component.
  @description Displays contextual guidance at the top of a page.
  @prop {String} tipId tip id component property.
  @emits None This component emits no events.
-->
<template>
    <div v-if="visible" :class="['guide-tip', config.type]">
        <div class="tip-header">
            <span ref="titleRef" class="tip-title">
                <qt-svg-icon
                  v-if="config.type === 'warning' || config.type === 'danger'"
                  iconClass="warning"
                  class="tip-icon"
                />
                <qt-svg-icon v-if="config.type === 'remind'" iconClass="remind" class="tip-icon" />
                <span v-html="config.title"></span>
            </span>
            <div class="header-buttons">
                <el-button
                  v-if="config.type !== 'danger'"
                  @click="neverShow"
                  class="btn-never-show"
                >不再展示</el-button>
                <el-button @click="close" :class="['btn-close', config.type]">关闭</el-button>
            </div>
        </div>
        <div
          v-if="config.content"
          v-html="config.content"
          @click="handleClick"
          class="tip-content"
        ></div>
    </div>
</template>

<script setup name="QtGuideTip">
    import { ref, onMounted, onActivated, computed } from 'vue';

import { useRouter } from 'vue-router';

import { guideTipConfig } from './guideTipConfig';
import useUserStore from '@/store/system/user';

    const { proxy } = getCurrentInstance();
    const userStore = useUserStore();
    const STORAGE_KEY = 'guide_tip_status';

    const props = defineProps({
        tipId: { type: String, required: true }
    });

    const router = useRouter();
    const visible = ref(true);

    const config = computed(() => guideTipConfig[props.tipId] || {});

    // 获取存储对象
    function getGuideTipStorage() {
        const stored = localStorage.getItem(STORAGE_KEY);
        if (stored) {
            return JSON.parse(stored);
        }
        return {};
    }

    // 生成存储 key，按用户区分
    function getStorageKey() {
        return `${userStore.id}_${props.tipId}_v${config.value.version}`;
    }

    // 当前 guideTip 是否显示
    function isGuideTipShown() {
        if (!config.value.version) return true;
        const storage = getGuideTipStorage();
        const key = getStorageKey();
        return !storage[key] || storage[key].status === 'shown';
    }

    // 更新 guideTip 状态
    function setGuideTipStatus(status) {
        if (!config.value.version) return;
        const storage = getGuideTipStorage();
        const key = getStorageKey();
        storage[key] = { status, timestamp: Date.now() };
        localStorage.setItem(STORAGE_KEY, JSON.stringify(storage));
    }

    // 激活时检查显示状态
    function checkVisible() {
        visible.value = isGuideTipShown();
    }

    onMounted(() => {
        checkVisible();
    });
    onActivated(() => {
        checkVisible();
    });

    // 不再提醒
    function neverShow() {
        setGuideTipStatus('hidden');
        visible.value = false;
        // proxy.$modal.msgSuccess("随时可在【个人中心】→【新手引导】重新开启，不怕找不到！");
    }

    function close() {
        visible.value = false;
    }

    // 点击内容处理
    function handleClick(event) {
        if (event.target.tagName.toLowerCase() === 'a') return;
        const funcName = event.target.dataset.func;
        if (!funcName) return;
        const link = event.target.dataset.link || '';
        const id = event.target.dataset.id;
        const info = event.target.dataset.info;
        const row = { id, info };
        if (methods[funcName] && typeof methods[funcName] === 'function') {
            methods[funcName](link, row);
        }
    }

    // 在组件内定义的方法
    const methods = {
        routeTo(link, row) {
            if (link !== '' && link.indexOf('http') !== -1) {
                window.location.href = link;
                return;
            }
            if (link !== '') {
                if (link === router.currentRoute.value.path) {
                    window.location.reload();
                } else {
                    router.push({
                        path: link,
                        query: {
                            id: row.id,
                            info: row.info
                        }
                    });
                }
            }
        }
    };
</script>

<style lang="less" scoped>
    @font-title: 'PingFang SC', 'Microsoft YaHei';
    @font-content: 'Microsoft YaHei';
    @color-text-title: #000;
    @color-text-content: #666;

    .guide-tip {
        width: 100%;
        margin: 0 0 15px 0;
        padding: var(--qt-space-2) 19px var(--qt-space-2) 19px;
        position: relative;
        border-radius: var(--qt-radius-small);

        &.remind {
            background-color: #fff7e6;
            border: 1px solid #ffe58f;
        }

        &.warning {
            background-color: #fceaea;
            border: 1px solid #ffacae;
        }

        &.danger {
            background-color: #ffacae;
            border: 1px solid #fe4f4f;
        }

        &.info {
            background-color: var(--qt-surface-background);
            border: 1px solid #ddd;
        }

        .tip-header {
            display: flex;
            justify-content: space-between;
            align-items: center;

            .tip-title {
                font-family: @font-title;
                font-weight: 600;
                font-size: var(--qt-font-size-base);
                color: @color-text-title;
                line-height: 24px;
                display: flex;
                align-items: center;

                .tip-icon {
                    font-size: 16px;
                    margin-right: 7px;
                }
            }

            .header-buttons {
                display: flex;
                margin-top: 2px;

                .el-button {
                    height: 22px;
                    font-family: PingFangSC-Regular, PingFangSC-Regular;
                    font-weight: var(--qt-font-weight-regular);
                    font-size: 12px;
                    line-height: 18px;
                    text-align: left;
                    text-transform: none;
                    padding: 2px var(--qt-space-1);
                    border-radius: var(--qt-radius-small);

                    &.btn-never-show {
                        background-color: var(--qt-surface-background);
                        color: #565656;
                        border: 1px solid var(--qt-surface-background);
                    }

                    &.btn-close.remind {
                        background-color: #f88825;
                        color: var(--qt-text-inverse);
                        border: none;
                        padding: var(--qt-space-1) 7px;
                        margin-left: 9px;
                    }

                    &.btn-close.warning,
                    &.btn-close.danger {
                        background-color: #fe4f4f;
                        color: var(--qt-text-inverse);
                        border: none;
                        padding: var(--qt-space-1) 7px;
                        margin-left: 9px;
                    }
                }
            }
        }

        .tip-content {
            font-family: @font-content;
            font-weight: var(--qt-font-weight-regular);
            font-size: var(--qt-font-size-base);
            color: @color-text-content;
            line-height: 22px;
            margin-top: 0px;
            padding-left: 23px;
            cursor: default;

            :deep(a) {
                color: var(--el-color-primary);
            }

            :deep(.clickable) {
                color: var(--el-color-primary);
                cursor: pointer;
            }
        }
    }
</style>
