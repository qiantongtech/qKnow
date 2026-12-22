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
  @file src/views/ext/extStructTask/add/basicInfoForm.vue
  @description Implements the ext extStructTask add basicInfoForm view and its page interactions.
  @author jinwang
  @created 2025-12-30
-->

<!-- BasicInfoForm.vue -->
<template>
    <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="170px"
        :disabled="disabled"
        class="form-spacing"
    >
        <div class="h2-titles">基础信息</div>
        <el-row :gutter="20">
            <el-col :span="11">
                <el-form-item label="任务名称" prop="name">
                    <el-input
                        maxlength="256"
                        v-model="formData.name"
                        placeholder="请输入任务名称"
                    />
                </el-form-item>
            </el-col>
            <el-col :span="9">
                <el-form-item label="数据源" prop="dataSourceId">
                    <el-select
                        v-model="formData.dataSourceId"
                        placeholder="请选择数据源"
                        @change="onDataSourceChange"
                    >
                        <el-option
                            v-for="item in dataSourceList"
                            :key="item.id"
                            :label="item.datasourceName"
                            :value="item.id"
                        />
                    </el-select>
                </el-form-item>
            </el-col>
            <el-col :span="2">
                <div>
                    <el-button type="primary" plain @click="onTestConnection">测试连接</el-button>
                    <div v-if="connectionSuccess" class="success-icon">
                        <el-icon class="icon-text"><check /></el-icon>
                    </div>
                    <div v-if="connectionError" class="error-icon">
                        <el-icon class="icon-text"><close /></el-icon>
                    </div>
                </div>
            </el-col>
        </el-row>
        <el-row :gutter="20">
            <el-col :span="11">
                <el-form-item label="更新类型" prop="updateType">
                    <el-radio-group v-model="formData.updateType">
                        <el-radio
                            v-for="item in updateTypeOptions"
                            :key="parseInt(item.value)"
                            :label="parseInt(item.value)"
                        >
                            {{ item.label }}
                        </el-radio>
                    </el-radio-group>
                </el-form-item>
            </el-col>
            <el-col :span="10">
                <el-form-item label="更新频率" prop="updateFrequency">
                    <el-input v-model="formData.updateFrequency" placeholder="请输入cron执行表达式">
                        <template #append>
                            <el-button type="primary" @click="onShowCron" class="button-text">
                                生成
                                <i class="el-icon-time el-icon--right"></i>
                            </el-button>
                        </template>
                    </el-input>
                </el-form-item>
            </el-col>
        </el-row>
        <el-row :gutter="20">
            <el-col :span="24">
                <el-form-item label="备注" prop="remark">
                    <el-input
                        type="textarea"
                        v-model="formData.remark"
                        :rows="2"
                        :maxlength="256"
                        show-word-limit
                    />
                </el-form-item>
            </el-col>
        </el-row>
    </el-form>
</template>

<script setup>
    import { ref, watch } from 'vue';

    import { Check, Close } from '@element-plus/icons-vue';

    const props = defineProps({
        formData: {
            type: Object,
            required: true
        },
        rules: {
            type: Object,
            default: () => ({})
        },
        dataSourceList: {
            type: Array,
            default: () => []
        },
        updateTypeOptions: {
            type: Array,
            default: () => []
        },
        disabled: {
            type: Boolean,
            default: false
        },
        connectionSuccess: Boolean,
        connectionError: Boolean
    });

    const emit = defineEmits([
        'data-source-change',
        'test-connection',
        'show-cron-dialog',
        'update:formData'
    ]);

    const formRef = ref();

    // 监听formData变化，同步到父组件
    watch(
        () => props.formData,
        (newVal) => {
            emit('update:formData', newVal);
        },
        { deep: true }
    );

    const onDataSourceChange = (value) => {
        emit('data-source-change', value);
    };

    const onTestConnection = () => {
        emit('test-connection');
    };

    const onShowCron = () => {
        emit('show-cron-dialog');
    };

    // 暴露方法给父组件
    defineExpose({
        validate: () => formRef.value?.validate(),
        validateField: (props) => formRef.value?.validateField(props)
    });
</script>

<style scoped lang="scss">
    .h2-titles {
        font-size: 16px;
        color: rgba(0, 0, 0, 0.85);
        display: flex;
        align-items: center;
        font-weight: var(--qt-font-weight-medium);
        margin: var(--qt-space-2) 0;
    }
    .h2-titles::before {
        display: inline-block;
        content: '';
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        border-radius: var(--qt-title-marker-radius);
        background: var(--el-color-primary);
        margin-right: var(--qt-title-marker-gap);
    }

    .success-icon,
    .error-icon {
        margin: -28.5px 0px 0px 102px;
        transform: translateY(2px);
        width: 20px;
        height: 20px;
        border-radius: 50%;
        display: flex;
        justify-content: center;
        align-items: center;
    }
    .success-icon {
        background-color: #0b930b;
    }
    .error-icon {
        background-color: rgba(246, 2, 2, 0.97);
    }
</style>

<style scoped>
    .form-spacing {
        padding-right: 90px;
    }

    .icon-text {
        color: white;
    }

    .button-text {
        background-color: #2666fb;
        color: #fff;
    }
</style>
