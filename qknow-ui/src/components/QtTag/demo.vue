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
  @file src/components/QtTag/demo.vue
  @description Provides the shared QtTag component.
  @author chuhongen
  @created 2026-05-07
-->

<!--
  QtTag shared component.
  @description Renders one status or category tag.
  @prop None This component accepts no props.
  @emits None This component emits no events.
-->
<template>
    <div class="demo-container">
        <div class="demo-header">
            <div>
                <h2>TagPill 标签组件演示</h2>
                <p class="demo-subtitle">
                    默认显示直角标签，需显式传递 styleType="pill" 才显示圆角标签
                </p>
            </div>
            <el-button
              type="primary"
              plain
              @click="goToQtTag"
              class="nav-button"
            >
                返回QtTag样式
            </el-button>
        </div>

        <!-- 样式类型选择 -->
        <div class="demo-section">
            <h3>1. 样式类型选择</h3>
            <div class="style-toggle">
                <el-radio-group v-model="currentStyle" @change="handleStyleChange">
                    <el-radio label="pill">圆角标签 (styleType="pill")</el-radio>
                    <el-radio label="rect">直角标签 (styleType="rect")</el-radio>
                </el-radio-group>
            </div>
        </div>

        <!-- 六种类型演示 -->
        <div class="demo-section">
            <h3>2. 六种类型标签 - {{ currentStyle === 'pill' ? '圆角样式' : '直角样式' }}</h3>
            <qt-tag
              v-for="(name, type) in tagTypes"
              :key="type"
              :type="type"
              :name="name"
              :styleType="currentStyle"
            />
        </div>

        <!-- 大小控制 -->
        <div class="demo-section">
            <h3>3. 大小控制</h3>
            <div class="size-demo">
                <div class="size-item">
                    <p>大标签：</p>
                    <qt-tag
                      type="primary"
                      name="大标签"
                      size="large"
                      :styleType="currentStyle"
                    />
                </div>
                <div class="size-item">
                    <p>默认标签：</p>
                    <qt-tag
                      type="primary"
                      name="默认标签"
                      size="default"
                      :styleType="currentStyle"
                    />
                </div>
                <div class="size-item">
                    <p>小标签：</p>
                    <qt-tag
                      type="primary"
                      name="小标签"
                      size="small"
                      :styleType="currentStyle"
                    />
                </div>
            </div>
        </div>

        <!-- 组合使用 -->
        <div class="demo-section">
            <h3>4. 组合使用示例</h3>
            <div class="combo-demo">
                <qt-tag
                  type="success"
                  name="已完成"
                  size="small"
                  :styleType="currentStyle"
                />
                <qt-tag
                  type="warning"
                  name="进行中"
                  size="default"
                  :styleType="currentStyle"
                />
                <qt-tag
                  type="danger"
                  name="已取消"
                  size="large"
                  :styleType="currentStyle"
                />
            </div>
        </div>

        <!-- 实际应用场景 -->
        <div class="demo-section">
            <h3>5. 实际应用场景</h3>
            <div class="scenario">
                <p>任务状态：</p>
                <qt-tag type="success" name="已完成" :styleType="currentStyle" />
                <qt-tag type="warning" name="待处理" :styleType="currentStyle" />
                <qt-tag type="danger" name="已过期" :styleType="currentStyle" />
            </div>
            <div class="scenario">
                <p>优先级：</p>
                <qt-tag type="danger" name="紧急" :styleType="currentStyle" />
                <qt-tag type="warning" name="高" :styleType="currentStyle" />
                <qt-tag type="primary" name="中" :styleType="currentStyle" />
                <qt-tag type="info" name="低" :styleType="currentStyle" />
            </div>
        </div>

        <!-- 样式对比 -->
        <div class="demo-section">
            <h3>6. 两种样式对比</h3>
            <div class="comparison">
                <div class="comparison-item">
                    <h4>圆角标签 (styleType="pill")</h4>
                    <qt-tag type="primary" name="主要标签" styleType="pill" />
                    <qt-tag type="success" name="成功标签" styleType="pill" />
                    <qt-tag type="warning" name="警告标签" styleType="pill" />
                </div>
                <div class="comparison-item">
                    <h4>直角标签 (styleType="rect")</h4>
                    <qt-tag type="primary" name="主要标签" />
                    <qt-tag type="success" name="成功标签" />
                    <qt-tag type="warning" name="警告标签" />
                </div>
            </div>
        </div>
    </div>
</template>

<script setup name="QtTagDemo">
    import { ref } from 'vue';

import { useRouter } from 'vue-router';

import QtTag from './index.vue';

    const router = useRouter();

    // 当前选中的样式类型
    const currentStyle = ref('rect');

    // 标签类型映射
    const tagTypes = {
        default: '默认标签',
        primary: '主要标签',
        success: '成功标签',
        warning: '警告标签',
        danger: '危险标签',
        info: '信息标签'
    };

    // 跳转到QtTag页面
    const goToQtTag = () => {
        router.push('/QtTag');
    };

    // 样式切换处理
    const handleStyleChange = (value) => {
        console.log('切换到样式:', value);
    };
</script>

<style scoped>
    .demo-container {
        padding: var(--qt-space-5);
        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
        background: #f5f7fa;
        min-height: 100vh;
    }

    .demo-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 30px;
        padding-bottom: var(--qt-space-5);
        border-bottom: 2px solid #409eff;
    }

    .demo-header h2 {
        color: #303133;
        margin: 0;
        text-align: left;
    }

    .demo-subtitle {
        color: var(--qt-text-secondary);
        margin: 5px 0 0 0;
        font-size: var(--qt-font-size-base);
        font-weight: var(--qt-font-weight-regular);
    }

    .nav-button {
        margin-left: auto;
    }

    .demo-section {
        margin-bottom: 30px;
        padding: var(--qt-space-5);
        background: #f8f9fa;
        border-radius: 8px;
        border: 1px solid #e4e7ed;
    }

    h3 {
        color: var(--qt-text-regular);
        margin-bottom: 15px;
        font-size: 16px;
    }

    h4 {
        color: var(--qt-text-secondary);
        margin-bottom: 10px;
        font-size: var(--qt-font-size-base);
    }

    .style-toggle {
        margin-bottom: 15px;
    }

    .tag {
        margin-right: 10px;
        margin-bottom: 10px;
    }

    .size-demo {
        display: flex;
        gap: var(--qt-space-5);
        align-items: center;
    }

    .size-item {
        display: flex;
        align-items: center;
        gap: 10px;
    }

    .size-item p {
        margin: 0;
        color: var(--qt-text-regular);
        font-weight: var(--qt-font-weight-medium);
        min-width: 80px;
    }

    .combo-demo {
        display: flex;
        gap: 15px;
        align-items: center;
    }

    .scenario {
        margin-bottom: 15px;
        display: flex;
        align-items: center;
        gap: 10px;
    }

    .scenario p {
        margin: 0;
        color: var(--qt-text-regular);
        font-weight: var(--qt-font-weight-medium);
        min-width: 80px;
    }

    .comparison {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 30px;
    }

    .comparison-item {
        padding: 15px;
        background: var(--qt-surface-background);
        border-radius: 6px;
        border: 1px solid var(--qt-border-color);
    }

    /* 响应式设计 */
    @media (max-width: 768px) {
        .demo-container {
            padding: 10px;
        }

        .size-demo {
            flex-direction: column;
            align-items: flex-start;
            gap: 10px;
        }

        .combo-demo {
            flex-direction: column;
            align-items: flex-start;
            gap: 10px;
        }

        .scenario {
            flex-direction: column;
            align-items: flex-start;
        }

        .scenario p {
            margin-bottom: 5px;
        }

        .comparison {
            grid-template-columns: 1fr;
            gap: var(--qt-space-5);
        }
    }
</style>
