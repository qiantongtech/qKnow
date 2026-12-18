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
  @file src/views/kmc/knowledgeBase/components/querySet.vue
  @description Implements the kmc knowledgeBase components querySet view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="app-container">
        <el-form
            v-if="!loading"
            ref="knowledgeBaseRef"
            v-loading="formLoading || submitting"
            :disabled="submitting || formLoading"
            :model="form"
            :rules="rules"
            label-width="auto"
            @submit.prevent
        >
            <div class="section-block">
                <div class="header-text">
                    <div class="header-left">
                        <div class="blue-bar"></div>
                        检索方式
                    </div>
                </div>
                <div class="search-method-group">
                    <div v-if="form.indexingTechnique !== 'economy'" class="search-method-row">
                        <div
                            v-show="form.indexingTechnique !== 'economy'"
                            @click="form.searchMethod = 'semantic_search'"
                            class="search-method-item div-layout"
                        >
                            <el-radio
                                v-model="form.searchMethod"
                                label="semantic_search"
                                class="radio-label-hidden"
                            />
                            <div class="search-title">
                                <span>向量检索</span>
                            </div>
                        </div>
                        <div v-show="form.indexingTechnique !== 'economy'" class="search-desc">
                            <el-icon class="desc-icon">
                                <warning-filled />
                            </el-icon>
                            通过生成查询嵌入并查询与其向量表示最相似的文本分段。
                        </div>
                    </div>
                    <div v-if="form.indexingTechnique !== 'economy'" class="search-method-row">
                        <div
                            v-show="form.indexingTechnique !== 'economy'"
                            @click="form.searchMethod = 'full_text_search'"
                            class="search-method-item"
                        >
                            <el-radio
                                v-model="form.searchMethod"
                                label="full_text_search"
                                class="radio-label-hidden"
                            />
                            <div class="search-title">
                                <span>全文检索</span>
                            </div>
                        </div>
                        <div v-show="form.indexingTechnique !== 'economy'" class="search-desc">
                            <el-icon class="desc-icon">
                                <warning-filled />
                            </el-icon>
                            索引文档中的所有词汇，从而允许用户查询任意词汇，并返回包含这些词汇的文本片段。
                        </div>
                    </div>

                    <div v-if="form.indexingTechnique !== 'economy'" class="search-method-row">
                        <div
                            v-show="form.indexingTechnique !== 'economy'"
                            @click="form.searchMethod = 'hybrid_search'"
                            class="search-method-item"
                        >
                            <el-radio
                                v-model="form.searchMethod"
                                label="hybrid_search"
                                class="radio-label-hidden"
                            />
                            <div class="search-title">
                                <div class="search-recommend">
                                    <span>混合检索</span>
                                </div>
                            </div>
                        </div>
                        <div v-show="form.indexingTechnique !== 'economy'" class="search-desc">
                            <el-icon class="desc-icon">
                                <warning-filled />
                            </el-icon>
                            同时执行全文检案和向量检索，并应用重排序步骤，从查询结果中选择匹配用户问题的最佳结果，用户可以选择设置权重或配置重新排序模型。
                        </div>
                    </div>

                    <div class="search-method-row">
                        <div
                            v-show="form.indexingTechnique == 'economy'"
                            @click="form.searchMethod = 'full_text_search'"
                            class="search-method-item"
                        >
                            <el-radio
                                v-model="form.searchMethod"
                                label="full_text_search"
                                class="radio-label-hidden"
                            />
                            <div class="search-title">
                                <div class="search-recommend">
                                    <span>倒排索引</span>
                                </div>
                            </div>
                        </div>
                        <div v-show="form.indexingTechnique == 'economy'" class="search-desc">
                            <el-icon class="desc-icon">
                                <warning-filled />
                            </el-icon>
                            通过生成查询嵌入并查询与其向量表示最相似的文本分段。
                        </div>
                    </div>
                </div>
            </div>

            <div v-if="form.indexingTechnique !== 'economy'" class="section-block">
                <div class="header-text">
                    <div class="header-left">
                        <div class="blue-bar"></div>
                        检索规则
                    </div>
                </div>
                <div
                    class="search-rule-card"
                    :class="{
                        'no-border': form.searchMethod === 'hybrid_search',
                        'hybrid-full':
                            form.searchMethod == 'semantic_search' ||
                            form.searchMethod === 'full_text_search'
                    }"
                >
                    <div v-show="form.searchMethod === 'semantic_search'" class="query-rule">
                        <el-form-item class="form-item-inline">
                            <div class="option-label">Rerank模型启用状态:</div>
                            <el-switch v-model="vectorData.rerankingEnable" />
                        </el-form-item>
                        <el-form-item class="form-item-inline">
                            <div class="option-label">Rerank模型:</div>
                            <el-select
                                v-model="vectorData.rerankingModelName"
                                placeholder="请选择Rerank模型"
                                :disabled="!vectorData.rerankingEnable"
                                class="select-short"
                            >
                                <el-option-group
                                    v-for="group in rerankingModel"
                                    :key="group.label.zh_Hans"
                                    :label="group.label.zh_Hans"
                                >
                                    <el-option
                                        v-for="item in group.models"
                                        :key="item.model"
                                        :label="item.model"
                                        :value="item.model"
                                    />
                                </el-option-group>
                            </el-select>
                        </el-form-item>

                        <el-form-item class="form-item-inline">
                            <div class="score-tran">
                                <div class="option-label">Score阈值启用状态:</div>
                                <el-switch
                                    v-model="vectorData.scoreThresholdEnabled"
                                    class="switch-margin"
                                />
                            </div>
                        </el-form-item>

                        <el-form-item prop="topK" class="form-item-inline">
                            <div class="label-input-icon">
                                <div class="label-input">
                                    <div class="option-label">Top K:</div>
                                    <el-input
                                        v-model="vectorData.topK"
                                        type="number"
                                        :min="1"
                                        :max="10"
                                        placeholder="请输入1-10的数字"
                                        class="select-short"
                                    />
                                </div>
                                <div class="icon-text">
                                    <el-icon class="desc-icon">
                                        <warning-filled />
                                    </el-icon>
                                    选择返回的相似文本数量
                                </div>
                            </div>
                        </el-form-item>

                        <el-form-item
                            prop="scoreThreshold"
                            class="form-item-inline score-rule-posi"
                        >
                            <div class="label-input-icon">
                                <div class="label-input">
                                    <div class="option-label score-offset">Score阈值:</div>
                                    <el-input
                                        v-model="vectorData.scoreThreshold"
                                        :min="0"
                                        :max="1"
                                        :step="0.1"
                                        type="number"
                                        placeholder="请输入0-1的小数"
                                        :disabled="!vectorData.scoreThresholdEnabled"
                                        class="select-short"
                                    />
                                </div>
                                <div class="icon-text icon-margin">
                                    <el-icon class="desc-icon">
                                        <warning-filled />
                                    </el-icon>
                                    设置相似度分数的最小阈值
                                </div>
                            </div>
                        </el-form-item>
                    </div>

                    <div v-show="form.searchMethod === 'full_text_search'" class="query-rule">
                        <el-form-item class="form-item-inline">
                            <div class="option-label">Rerank模型启用状态:</div>
                            <el-switch v-model="fullTextData.rerankingEnable" />
                        </el-form-item>
                        <el-form-item class="form-item-inline">
                            <div class="option-label">Rerank模型:</div>
                            <el-select
                                v-model="fullTextData.rerankingModelName"
                                placeholder="请选择Rerank模型"
                                :disabled="!fullTextData.rerankingEnable"
                                class="select-short"
                            >
                                <el-option-group
                                    v-for="group in rerankingModel"
                                    :key="group.label.zh_Hans"
                                    :label="group.label.zh_Hans"
                                >
                                    <el-option
                                        v-for="item in group.models"
                                        :key="item.model"
                                        :label="item.model"
                                        :value="item.model"
                                    />
                                </el-option-group>
                            </el-select>
                        </el-form-item>
                        <el-form-item class="form-item-inline">
                            <div class="score-tran">
                                <div class="option-label">Score阈值启用状态:</div>
                                <el-switch
                                    v-model="fullTextData.scoreThresholdEnabled"
                                    class="switch-margin"
                                />
                            </div>
                        </el-form-item>
                        <el-form-item prop="topK" class="form-item-inline">
                            <div class="label-input-icon">
                                <div class="label-input">
                                    <div class="option-label">Top K:</div>
                                    <el-input
                                        v-model="fullTextData.topK"
                                        :min="1"
                                        :max="10"
                                        placeholder="请输入1-10的数字"
                                        class="select-short"
                                    />
                                </div>
                                <div class="icon-text">
                                    <el-icon class="desc-icon">
                                        <warning-filled />
                                    </el-icon>
                                    选择返回的相似文本数量
                                </div>
                            </div>
                        </el-form-item>

                        <el-form-item
                            prop="scoreThreshold"
                            class="form-item-inline score-rule-posi"
                        >
                            <div class="label-input-icon">
                                <div class="label-input">
                                    <div class="option-label score-offset">Score阈值:</div>
                                    <el-input
                                        v-model="fullTextData.scoreThreshold"
                                        :min="0"
                                        :max="1"
                                        :step="0.1"
                                        placeholder="请输入0-1的小数"
                                        type="number"
                                        :disabled="!fullTextData.scoreThresholdEnabled"
                                        class="select-short"
                                    />
                                </div>
                                <div class="icon-text icon-margin">
                                    <el-icon class="desc-icon">
                                        <warning-filled />
                                    </el-icon>
                                    设置相似度分数的最小阈值
                                </div>
                            </div>
                        </el-form-item>
                    </div>

                    <div v-show="form.searchMethod === 'hybrid_search'">
                        <el-form-item class="form-item-inline">
                            <div class="quan-rerank">
                                <div
                                    @click="mixData.rerankingMode = 'weighted_score'"
                                    class="label-input-query"
                                >
                                    <div class="search-method-row-mix">
                                        <div class="label-input">
                                            <el-radio
                                                v-model="mixData.rerankingMode"
                                                label="weighted_score"
                                                class="radio-label-hidden"
                                            ></el-radio>
                                            <div class="mode-title">权重设置</div>
                                        </div>

                                        <div class="icon-text mix-desc">
                                            <el-icon class="desc-icon">
                                                <warning-filled />
                                            </el-icon>
                                            通过调整分配的权重，重新排序策略确定是优先进行语义匹配还是关键字匹配。
                                        </div>
                                    </div>

                                    <div class="query-rule-mix">
                                        <el-form-item
                                            :prop="
                                                mixData.rerankingMode === 'weighted_score'
                                                    ? 'weightAllocation'
                                                    : ''
                                            "
                                            class="form-item-inline"
                                        >
                                            <div class="option-label">权重分配:</div>
                                            <el-input
                                                v-model="mixData.keywordWeight"
                                                :min="0"
                                                :max="1.0"
                                                :step="0.1"
                                                type="number"
                                                :disabled="
                                                    mixData.rerankingMode === 'reranking_model'
                                                "
                                                class="select-short"
                                            ></el-input>
                                        </el-form-item>

                                        <el-form-item class="form-item-inline">
                                            <div class="option-label">Score阈值启用状态:</div>
                                            <el-switch
                                                v-model="mixData.weightedScoreThresholdEnabled"
                                                :disabled="
                                                    mixData.rerankingMode === 'reranking_model'
                                                "
                                                class="switch-margin"
                                            />
                                        </el-form-item>

                                        <el-form-item
                                            :prop="
                                                mixData.rerankingMode === 'weighted_score'
                                                    ? 'topK'
                                                    : ''
                                            "
                                            class="form-item-inline topk-margin-r"
                                        >
                                            <div class="label-input-icon">
                                                <div class="label-input">
                                                    <div class="option-label">Top K:</div>
                                                    <el-input
                                                        v-model="mixData.weightedTopK"
                                                        :min="1"
                                                        :max="10"
                                                        controls-position="right"
                                                        :disabled="
                                                            mixData.rerankingMode ===
                                                            'reranking_model'
                                                        "
                                                        class="select-short"
                                                    />
                                                </div>

                                                <div class="icon-text mix-tip">
                                                    <el-icon class="desc-icon">
                                                        <warning-filled />
                                                    </el-icon>
                                                    选择返回的相似文本数量
                                                </div>
                                            </div>
                                        </el-form-item>

                                        <el-form-item
                                            :prop="
                                                mixData.rerankingMode === 'weighted_score'
                                                    ? 'scoreThreshold'
                                                    : ''
                                            "
                                            class="form-item-inline score-margin-wrap score-rule-posi-mix"
                                        >
                                            <div class="label-input-icon">
                                                <div class="label-input">
                                                    <div class="option-label score-margin">
                                                        Score阈值:
                                                    </div>
                                                    <el-input
                                                        v-model="mixData.weightedScoreThreshold"
                                                        :min="0"
                                                        :max="1"
                                                        :step="0.1"
                                                        controls-position="right"
                                                        placeholder="请输入0-1的小数"
                                                        type="number"
                                                        :disabled="
                                                            !mixData.weightedScoreThresholdEnabled ||
                                                            mixData.rerankingMode ===
                                                                'reranking_model'
                                                        "
                                                        class="select-short"
                                                    />
                                                </div>

                                                <div class="icon-text mix-score-tip">
                                                    <el-icon class="desc-icon">
                                                        <warning-filled />
                                                    </el-icon>
                                                    设置相似度分数的最小阈值
                                                </div>
                                            </div>
                                        </el-form-item>
                                    </div>
                                </div>

                                <div
                                    @click="mixData.rerankingMode = 'reranking_model'"
                                    class="label-input-query"
                                >
                                    <div class="search-method-row-mix">
                                        <div class="label-input">
                                            <el-radio
                                                v-model="mixData.rerankingMode"
                                                label="reranking_model"
                                                class="radio-label-hidden"
                                            ></el-radio>
                                            <div class="mode-title">Rerank模型</div>
                                        </div>

                                        <div class="icon-text mix-desc">
                                            <el-icon class="desc-icon">
                                                <warning-filled />
                                            </el-icon>
                                            重排序模型将根据候选文档列表与用户问题语义匹配度进行重新排序。
                                        </div>
                                    </div>

                                    <div class="query-rule-mix">
                                        <el-form-item class="form-item-inline">
                                            <div class="option-label">Rerank模型:</div>
                                            <el-select
                                                v-model="mixData.rerankingModelName"
                                                placeholder="请选择模型"
                                                :disabled="
                                                    mixData.rerankingMode === 'weighted_score' ||
                                                    !mixData.rerankingEnable
                                                "
                                                class="select-short"
                                            >
                                                <el-option-group
                                                    v-for="group in rerankingModel"
                                                    :key="group.label.zh_Hans"
                                                    :label="group.label.zh_Hans"
                                                >
                                                    <el-option
                                                        v-for="item in group.models"
                                                        :key="item.model"
                                                        :label="item.model"
                                                        :value="item.model"
                                                    />
                                                </el-option-group>
                                            </el-select>
                                        </el-form-item>

                                        <el-form-item class="form-item-inline">
                                            <div class="option-label">Score阈值启用状态:</div>
                                            <el-switch
                                                v-model="mixData.rerankScoreThresholdEnabled"
                                                :disabled="
                                                    mixData.rerankingMode === 'weighted_score'
                                                "
                                                class="switch-margin"
                                            />
                                        </el-form-item>
                                        <el-form-item
                                            :prop="
                                                mixData.rerankingMode === 'reranking_model'
                                                    ? 'topK'
                                                    : ''
                                            "
                                            class="form-item-inline topk-margin"
                                        >
                                            <div class="label-input-icon">
                                                <div class="label-input">
                                                    <div class="option-label">Top K:</div>
                                                    <el-input
                                                        v-model="mixData.rerankTopK"
                                                        :min="1"
                                                        :max="10"
                                                        controls-position="right"
                                                        :disabled="
                                                            mixData.rerankingMode ===
                                                            'weighted_score'
                                                        "
                                                        class="select-short"
                                                    />
                                                </div>

                                                <div class="icon-text mix-tip">
                                                    <el-icon class="desc-icon">
                                                        <warning-filled />
                                                    </el-icon>
                                                    选择返回的相似文本数量
                                                </div>
                                            </div>
                                        </el-form-item>

                                        <el-form-item
                                            :prop="
                                                mixData.rerankingMode === 'reranking_model'
                                                    ? 'scoreThreshold'
                                                    : ''
                                            "
                                            class="form-item-inline score-margin-wrap score-rule-posi-mix"
                                        >
                                            <div class="label-input-icon">
                                                <div class="label-input">
                                                    <div class="option-label score-margin">
                                                        Score阈值:
                                                    </div>
                                                    <el-input
                                                        v-model="mixData.rerankScoreThreshold"
                                                        :min="0"
                                                        :max="1"
                                                        :step="0.1"
                                                        controls-position="right"
                                                        placeholder="请输入0-1的小数"
                                                        type="number"
                                                        :disabled="
                                                            !mixData.rerankScoreThresholdEnabled ||
                                                            mixData.rerankingMode ===
                                                                'weighted_score'
                                                        "
                                                        class="select-short"
                                                    />
                                                </div>

                                                <div class="icon-text mix-score-tip">
                                                    <el-icon class="desc-icon">
                                                        <warning-filled />
                                                    </el-icon>
                                                    设置相似度分数的最小阈值
                                                </div>
                                            </div>
                                        </el-form-item>
                                    </div>
                                </div>
                            </div>
                        </el-form-item>
                    </div>
                </div>
                <div class="underline"></div>

                <div class="dialog-footer">
                    <el-button type="default" plain @click="back" :disabled="submitting">
                        取消
                    </el-button>
                    <el-button
                        type="primary"
                        @click="submitForm"
                        :loading="submitting"
                        :disabled="
                            formLoading ||
                            (route.params.kbId && String(form.id) !== String(route.params.kbId))
                        "
                        v-hasPermi="[
                            form.id != null
                                ? 'kmc:knowledgeBase:knowledgebase:edit'
                                : 'kmc:knowledgeBase:knowledgebase:add'
                        ]"
                    >
                        保存
                    </el-button>
                </div>
            </div>

            <div v-if="form.indexingTechnique == 'economy'" class="section-block">
                <div class="header-text">
                    <div class="header-left">
                        <div class="blue-bar"></div>
                        检索规则
                    </div>
                </div>
                <div class="search-rule-card economy-card div-spacing">
                    <el-form-item prop="topK" class="form-item-inline">
                        <div class="label-input-icon">
                            <div class="label-input">
                                <div class="option-label">Top K:</div>
                                <el-input
                                    v-model="form.topK"
                                    :min="1"
                                    :max="10"
                                    controls-position="right"
                                    class="select-short"
                                />
                            </div>
                            <div class="icon-text">
                                <el-icon class="desc-icon">
                                    <warning-filled />
                                </el-icon>
                                选择返回的相似文本数量
                            </div>
                        </div>
                    </el-form-item>
                </div>
                <div class="underline"></div>

                <div class="dialog-footer">
                    <el-button type="default" plain @click="back" :disabled="submitting">
                        取消
                    </el-button>
                    <el-button
                        type="primary"
                        @click="submitForm"
                        :loading="submitting"
                        :disabled="
                            formLoading ||
                            (route.params.kbId && String(form.id) !== String(route.params.kbId))
                        "
                        v-hasPermi="[
                            form.id != null
                                ? 'kmc:knowledgeBase:knowledgebase:edit'
                                : 'kmc:knowledgeBase:knowledgebase:add'
                        ]"
                    >
                        保存
                    </el-button>
                </div>
            </div>
        </el-form>
    </div>
</template>

<script setup>
    import { checkPermi } from '@/utils/permission';
    // 修正导入
    import { reactive, ref, watch, watchEffect, getCurrentInstance } from 'vue';

    import { WarningFilled } from '@element-plus/icons-vue';
    import { useRoute } from 'vue-router';

    import {
        addKnowledgeBase,
        getRerank,
        getTextEmbedding,
        updateKnowledgeBase,
        getKnowledgeBase
    } from '@/api/kmc/knowledgeBase/knowledgeBase.js';

    const { proxy } = getCurrentInstance();
    const submitting = ref(false);
    const formLoading = ref(false);
    let formVersion = 0;

    const data = reactive({
        form: {
            items: { row: [] } // 标签数组容器
        },
        rules: {
            name: [{ required: true, message: '名称不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '状态不能为空', trigger: 'blur' }],
            indexingTechnique: [{ required: true, message: '索引方式不能为空', trigger: 'blur' }],
            searchMethod: [{ required: true, message: '检索方式不能为空', trigger: 'blur' }],
            embeddingModel: [{ required: true, message: '请选择一个模型', trigger: 'change' }],
            // Score阈值通用校验规则
            scoreThreshold: [
                {
                    required: true,
                    message: 'Score阈值不能为空',
                    trigger: 'blur',
                    validator: (rule, value, callback) => {
                        let enabled = false;
                        let currentScoreThreshold = null;
                        // 混合检索：判断当前模式的启用状态
                        if (form.value.searchMethod === 'hybrid_search') {
                            if (mixData.value.rerankingMode === 'weighted_score') {
                                enabled = mixData.value.weightedScoreThresholdEnabled;
                                currentScoreThreshold = mixData.value.weightedScoreThreshold;
                            } else {
                                enabled = mixData.value.rerankScoreThresholdEnabled;
                                currentScoreThreshold = mixData.value.rerankScoreThreshold;
                            }
                        } else if (form.value.searchMethod === 'semantic_search') {
                            enabled = vectorData.value.scoreThresholdEnabled;
                            currentScoreThreshold = vectorData.value.scoreThreshold;
                        } else if (form.value.searchMethod === 'full_text_search') {
                            enabled = fullTextData.value.scoreThresholdEnabled;
                            currentScoreThreshold = fullTextData.value.scoreThreshold;
                        }
                        // 启用时校验必填
                        if (enabled && !currentScoreThreshold && currentScoreThreshold !== 0) {
                            callback(new Error('Score阈值不能为空'));
                        } else {
                            callback();
                        }
                    }
                },
                {
                    validator: (rule, value, callback) => {
                        let currentScoreThreshold = null;
                        if (form.value.searchMethod === 'hybrid_search') {
                            currentScoreThreshold =
                                mixData.value.rerankingMode === 'weighted_score'
                                    ? mixData.value.weightedScoreThreshold
                                    : mixData.value.rerankScoreThreshold;
                        } else if (form.value.searchMethod === 'semantic_search') {
                            currentScoreThreshold = vectorData.value.scoreThreshold;
                        } else if (form.value.searchMethod === 'full_text_search') {
                            currentScoreThreshold = fullTextData.value.scoreThreshold;
                        }
                        // 空值且未启用时跳过
                        if (!currentScoreThreshold && currentScoreThreshold !== 0) {
                            callback();
                            return;
                        }
                        // 限制 0 ≤ 值 ≤ 1
                        if (currentScoreThreshold < 0 || currentScoreThreshold > 1) {
                            callback(new Error('Score阈值必须在 0 到 1 之间'));
                        } else {
                            const decimalLen = (
                                currentScoreThreshold.toString().split('.')[1] || ''
                            ).length;
                            if (decimalLen > 1) {
                                callback(new Error('Score阈值最多保留 1 位小数'));
                            } else {
                                callback();
                            }
                        }
                    },
                    trigger: ['blur', 'change']
                }
            ],
            topK: [
                {
                    validator: (rule, value, callback) => {
                        let currentTopK = null;
                        // 1. 根据业务逻辑获取实际需要校验的 Top K 值
                        if (form.value.indexingTechnique === 'economy') {
                            currentTopK = form.value.topK;
                        } else if (form.value.searchMethod === 'hybrid_search') {
                            currentTopK =
                                mixData.value.rerankingMode === 'weighted_score'
                                    ? mixData.value.weightedTopK
                                    : mixData.value.rerankTopK;
                        } else if (form.value.searchMethod === 'semantic_search') {
                            currentTopK = vectorData.value.topK;
                        } else if (form.value.searchMethod === 'full_text_search') {
                            currentTopK = fullTextData.value.topK;
                        }

                        // 2. 先校验非空（针对实际的 currentTopK）
                        if (
                            currentTopK === null ||
                            currentTopK === undefined ||
                            currentTopK === ''
                        ) {
                            callback(new Error('Top K不能为空'));
                            return; // 非空校验失败，直接返回，不执行后续范围校验
                        }

                        // 3. 再校验数值范围
                        const numTopK = Number(currentTopK); // 确保是数值类型
                        if (isNaN(numTopK) || numTopK < 1 || numTopK > 10) {
                            callback(new Error('Top K必须在 1 到 10 之间'));
                        } else {
                            callback(); // 校验通过，执行回调
                        }
                    },
                    trigger: ['blur', 'change'] // 统一触发时机，覆盖所有场景
                }
            ],
            weightAllocation: [
                {
                    required: true,
                    message: '权重分配不能为空',
                    trigger: 'blur',
                    validator: (rule, value, callback) => {
                        // 仅在「混合检索+权重模式」下校验必填
                        if (
                            form.value.searchMethod === 'hybrid_search' &&
                            mixData.value.rerankingMode === 'weighted_score'
                        ) {
                            if (!mixData.value.keywordWeight && mixData.value.keywordWeight !== 0) {
                                callback(new Error('权重分配不能为空'));
                            } else {
                                callback();
                            }
                        } else {
                            callback(); // 非权重模式跳过必填校验
                        }
                    }
                },
                {
                    validator: (rule, value, callback) => {
                        const currentWeight = mixData.value.keywordWeight;
                        // 空值且非权重模式时跳过校验（避免禁用状态报错）
                        if (
                            !currentWeight &&
                            currentWeight !== 0 &&
                            !(
                                form.value.searchMethod === 'hybrid_search' &&
                                mixData.value.rerankingMode === 'weighted_score'
                            )
                        ) {
                            callback();
                            return;
                        }
                        // 校验0-1范围
                        if (currentWeight < 0 || currentWeight > 1) {
                            callback(new Error('权重分配必须在 0 到 1 之间'));
                        } else {
                            // 校验最多1位小数
                            const decimalLen = (currentWeight.toString().split('.')[1] || '')
                                .length;
                            if (decimalLen > 1) {
                                callback(new Error('权重分配最多保留 1 位小数'));
                            } else {
                                callback();
                            }
                        }
                    },
                    trigger: ['blur', 'change']
                }
            ]
        }
    });

    const vectorData = ref({
        rerankingEnable: null,
        rerankingModelName: null,
        topK: 1,
        scoreThresholdEnabled: null,
        scoreThreshold: 0
    });
    const fullTextData = ref({
        rerankingEnable: null,
        rerankingModelName: null,
        topK: 1,
        scoreThresholdEnabled: null,
        scoreThreshold: 0
    });
    const mixData = ref({
        rerankingEnable: null,
        rerankingModelName: null,
        // 公共变量（最终提交用）
        topK: 1,
        scoreThreshold: 0,
        scoreThresholdEnabled: null,
        // 权重设置专属变量
        weightedTopK: 1,
        weightedScoreThreshold: 0,
        weightedScoreThresholdEnabled: null,
        // Rerank模型专属变量
        rerankTopK: 1,
        rerankScoreThreshold: 0,
        rerankScoreThresholdEnabled: null,
        keywordWeight: 0.5,
        vectorWeight: null,
        rerankingMode: 'weighted_score'
    });

    // 标签操作

    // 响应式变量
    const isDisabled = ref(false);
    const { form, rules } = toRefs(data);

    const embeddingModel = ref([]);
    const rerankingModel = ref([]);

    const route = useRoute();

    const loading = ref(true); // 初始为加载中

    // 监听路由参数变化
    watch(
        () => route.params.kbId,
        (newKbId) => {
            handleUpdate(newKbId);
        },
        { deep: true, immediate: true }
    );

    // 模型联动逻辑
    watchEffect(() => {
        const selectedModel = form.value.embeddingModel;
        if (!selectedModel) return;
        for (const group of embeddingModel.value) {
            const found = group.models.find((item) => item.model === selectedModel);
            if (found) {
                form.value.embeddingModelProvider = group.provider;
                return;
            }
        }
        form.value.embeddingModelProvider = '';
    });

    watchEffect(() => {
        const selectedModel = form.value.rerankingModelName;
        if (!selectedModel) return;
        for (const group of rerankingModel.value) {
            const found = group.models.find((item) => item.model === selectedModel);
            if (found) {
                form.value.rerankingProviderName = group.provider;
                return;
            }
        }
        form.value.rerankingProviderName = '';
    });

    // 权重计算
    watch(
        () => mixData.value.keywordWeight,
        (newVal) => {
            mixData.value.vectorWeight = Math.round((1.0 - newVal) * 100) / 100;
        },
        { immediate: true }
    );

    // 表单重置
    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            qmDatasetId: null,
            name: null,
            items: { row: [] },
            tags: null,
            description: null,
            indexingTechnique: 'high_quality',
            permission: null,
            embeddingModel: null,
            embeddingModelProvider: null,
            searchMethod: 'hybrid_search',
            rerankingEnable: false,
            rerankingProviderName: null,
            rerankingModelName: null,
            topK: 1,
            scoreThresholdEnabled: null,
            scoreThreshold: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null,
            keywordWeight: null,
            vectorWeight: null,
            rerankingMode: null
        };
        proxy.resetForm('knowledgeBaseRef');
    }

    // 加载数据
    async function handleUpdate(_id) {
        const current = ++formVersion;
        formLoading.value = true;
        isDisabled.value = false;
        reset();
        if (_id) {
            try {
                const response = await getKnowledgeBase(_id);
                if (current !== formVersion) return;
                form.value = { ...response.data };
                // 处理标签数据
                try {
                    const tags = JSON.parse(form.value.tags || '[]');
                    form.value.items = { row: Array.isArray(tags) ? tags : [] };
                } catch {
                    form.value.items = { row: [] };
                }
                // 初始化检索参数
                if (form.value.searchMethod === 'semantic_search') {
                    Object.assign(vectorData.value, {
                        rerankingEnable: form.value.rerankingEnable,
                        rerankingModelName: form.value.rerankingModelName,
                        topK: form.value.topK,
                        scoreThresholdEnabled: form.value.scoreThresholdEnabled,
                        scoreThreshold: form.value.scoreThreshold
                    });
                } else if (form.value.searchMethod === 'full_text_search') {
                    Object.assign(fullTextData.value, {
                        rerankingEnable: form.value.rerankingEnable,
                        rerankingModelName: form.value.rerankingModelName,
                        topK: form.value.topK,
                        scoreThresholdEnabled: form.value.scoreThresholdEnabled,
                        scoreThreshold: form.value.scoreThreshold
                    });
                } else if (form.value.searchMethod === 'hybrid_search') {
                    // 混合检索回显：拆分到专属变量
                    Object.assign(mixData.value, {
                        rerankingEnable: form.value.rerankingEnable,
                        rerankingModelName: form.value.rerankingModelName,
                        keywordWeight: form.value.keywordWeight,
                        vectorWeight: form.value.vectorWeight,
                        rerankingMode: form.value.rerankingMode || 'weighted_score',
                        // 根据模式回显到专属变量
                        weightedTopK:
                            form.value.rerankingMode === 'weighted_score' ? form.value.topK : 1,
                        weightedScoreThreshold:
                            form.value.rerankingMode === 'weighted_score'
                                ? form.value.scoreThreshold
                                : 0,
                        weightedScoreThresholdEnabled:
                            form.value.rerankingMode === 'weighted_score'
                                ? form.value.scoreThresholdEnabled
                                : null,
                        rerankTopK:
                            form.value.rerankingMode === 'reranking_model' ? form.value.topK : 1,
                        rerankScoreThreshold:
                            form.value.rerankingMode === 'reranking_model'
                                ? form.value.scoreThreshold
                                : 0,
                        rerankScoreThresholdEnabled:
                            form.value.rerankingMode === 'reranking_model'
                                ? form.value.scoreThresholdEnabled
                                : null,
                        // 公共变量暂存（不影响）
                        topK: form.value.topK,
                        scoreThreshold: form.value.scoreThreshold,
                        scoreThresholdEnabled: form.value.scoreThresholdEnabled
                    });
                }

                if (form.value.indexingTechnique === 'high_quality') {
                    isDisabled.value = true;
                }
            } catch {
                // 请求层统一提示加载失败。
            } finally {
                if (current === formVersion) formLoading.value = false;
            }
        } else {
            formLoading.value = false;
        }
    }

    // 提交表单
    async function submitForm() {
        if (route.params.kbId && String(form.value.id) !== String(route.params.kbId)) return;
        const permission = form.value.id != null ? 'edit' : 'add';
        if (
            submitting.value ||
            formLoading.value ||
            !checkPermi(['kmc:knowledgeBase:knowledgebase:' + permission])
        )
            return;
        submitting.value = true;
        const current = formVersion;
        try {
            if (form.value.indexingTechnique !== 'economy') {
                // 同步检索参数到表单
                if (form.value.searchMethod === 'semantic_search') {
                    form.value.rerankingEnable = vectorData.value.rerankingEnable;
                    form.value.rerankingModelName = vectorData.value.rerankingModelName;
                    form.value.topK = vectorData.value.topK;
                    form.value.scoreThresholdEnabled = vectorData.value.scoreThresholdEnabled;
                    form.value.scoreThreshold = vectorData.value.scoreThreshold;
                } else if (form.value.searchMethod === 'full_text_search') {
                    form.value.rerankingEnable = fullTextData.value.rerankingEnable;
                    form.value.rerankingModelName = fullTextData.value.rerankingModelName;
                    form.value.topK = fullTextData.value.topK;
                    form.value.scoreThresholdEnabled = fullTextData.value.scoreThresholdEnabled;
                    form.value.scoreThreshold = fullTextData.value.scoreThreshold;
                } else if (form.value.searchMethod === 'hybrid_search') {
                    //混合检索：根据模式赋值专属变量到公共变量
                    if (mixData.value.rerankingMode === 'weighted_score') {
                        // 权重设置模式：取权重侧的变量
                        mixData.value.topK = mixData.value.weightedTopK;
                        mixData.value.scoreThreshold = mixData.value.weightedScoreThreshold;
                        mixData.value.scoreThresholdEnabled =
                            mixData.value.weightedScoreThresholdEnabled;
                    } else {
                        // Rerank模型模式：取模型侧的变量
                        mixData.value.topK = mixData.value.rerankTopK;
                        mixData.value.scoreThreshold = mixData.value.rerankScoreThreshold;
                        mixData.value.scoreThresholdEnabled =
                            mixData.value.rerankScoreThresholdEnabled;
                    }

                    // 原有混合检索同步逻辑（现在取的是赋值后的公共变量）
                    form.value.rerankingEnable = mixData.value.rerankingEnable;
                    form.value.rerankingModelName = mixData.value.rerankingModelName;
                    form.value.topK = mixData.value.topK;
                    form.value.scoreThresholdEnabled = mixData.value.scoreThresholdEnabled;
                    form.value.scoreThreshold = mixData.value.scoreThreshold;
                    form.value.keywordWeight = mixData.value.keywordWeight;
                    form.value.vectorWeight = mixData.value.vectorWeight;
                    form.value.rerankingMode = mixData.value.rerankingMode;
                }
            }

            const valid = await proxy.$refs.knowledgeBaseRef.validate().catch(() => false);
            if (!valid || current !== formVersion) return;
            const payload = { ...form.value };
            if (payload.id != null) {
                await updateKnowledgeBase(payload);
            } else {
                const response = await addKnowledgeBase(payload);
                if (response.data == null || response.data === '') {
                    proxy.$modal.msgError('新增失败，未获取到知识库编号');
                    return;
                }
                // 创建成功后立即记住 ID；后续只会更新该条记录。
                if (current === formVersion) form.value.id = response.data;
            }
            if (current !== formVersion) return;
            proxy.$modal.msgSuccess(payload.id != null ? '保存成功' : '新增成功');
            if (payload.id == null) back();
        } catch {
            // 请求层提示异常，保留输入。
        } finally {
            submitting.value = false;
        }
    }

    // 返回
    function back() {
        const obj = { path: '/kmc/knowledgeBase' };
        proxy.$tab.closeOpenPage(obj);
    }

    // 初始化模型数据
    function init() {
        getTextEmbedding().then((response) => {
            embeddingModel.value = response.data;
        });
        getRerank().then((response) => {
            rerankingModel.value = response.data;
            if (rerankingModel.value.length) {
                const defaultModel = rerankingModel.value[0].models[0].model;
                //只有值为空时，才赋值默认值（避免覆盖接口返回的已有值）
                if (!vectorData.value.rerankingModelName) {
                    vectorData.value.rerankingModelName = defaultModel;
                }
                if (!fullTextData.value.rerankingModelName) {
                    fullTextData.value.rerankingModelName = defaultModel;
                }
                if (!mixData.value.rerankingModelName) {
                    // 重点：mixData 只在空时赋值
                    mixData.value.rerankingModelName = defaultModel;
                }
                // 兜底默认值（仅初始化，不覆盖已有值）
                if (vectorData.value.rerankingEnable === null) {
                    vectorData.value.rerankingEnable = false;
                }
                if (fullTextData.value.rerankingEnable === null) {
                    fullTextData.value.rerankingEnable = false;
                }
                if (mixData.value.rerankingEnable === null) {
                    mixData.value.rerankingEnable = true;
                }
            }
            loading.value = false; // 模型数据加载完成，关闭加载
        });
    }

    // 初始化
    init();
</script>

<style scoped lang="scss">
    // 基础通用样式
    $tip-bg: #fffdf0;
    $tip-border: #ffe58f;
    $tip-icon-color: #efbd47;
    $text-color-main: #333333;
    $text-color-tip: #888888;
    $border-color: #e6e6e6;
    $underline-color: #f4f4f4;

    // 全局容器样式
    .app-container {
        .pagecont-top {
            height: 100%;
            padding: 0;
            background-color: var(--qt-page-background);
        }
    }

    // 区块通用样式
    .section-block {
        margin-bottom: 10px;
        background-color: var(--qt-surface-background);
        padding: var(--qt-space-5);
        &:last-child {
            margin-bottom: 0;
        }

        .header-text {
            display: flex;
            align-items: center;
            font-size: 16px;
            font-weight: 600;
            color: #303133;
            margin-bottom: var(--qt-space-4);

            .header-left {
                display: flex;
                align-items: center;

                .blue-bar {
                    background-color: var(--qt-title-marker-color);
                    width: var(--qt-title-marker-width);
                    height: var(--qt-title-marker-height);
                    margin-right: 10px;
                    border-radius: var(--qt-title-marker-radius);
                }
            }
        }
    }

    // 检索方式组样式
    .search-method-group {
        display: flex;
        //flex-wrap: wrap;
        flex-direction: column;

        .search-method-row {
            @extend %search-method;
        }

        .search-method-item {
            display: flex;
            cursor: pointer;
            transition: all 0.2s;
            align-items: center;
            margin-left: 17px;

            .search-title {
                min-width: 56px;
                font-size: var(--qt-font-size-base);
                font-family: PingFang SC-Medium;
                color: rgba(0, 0, 0, 0.85);
                line-height: 22px;

                .search-recommend {
                    display: flex;
                    align-items: center;

                    .recommend-tag {
                        margin-left: var(--qt-space-2);
                    }
                }
            }
        }

        // 检索方式描述（复用提示文本样式）
        .search-desc {
            @extend .base-tip-style;
            margin-left: 18px;
            //width: 532px;
        }
    }

    // 检索规则卡片通用样式
    .search-rule-card {
        border: 1px solid $border-color;
        border-radius: var(--qt-radius-medium);
        padding: 0px var(--qt-space-4) 15px var(--qt-space-4);

        // 向量/全文检索规则布局
        .query-rule {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            justify-items: start;
            padding-top: var(--qt-space-5);

            @media (min-width: 1280px) {
                grid-template-columns: 300px 1fr 200px;
            }
            @media (min-width: 1366px) {
                grid-template-columns: 350px 1fr 250px;
            }
            @media (min-width: 1440px) {
                grid-template-columns: 400px 1fr 300px;
            }
            @media (min-width: 1536px) {
                grid-template-columns: 450px 1fr 350px;
            }
            @media (min-width: 1712px) {
                grid-template-columns: 500px 1fr 380px;
            }
            @media (min-width: 2560px) {
                grid-template-columns: 580px 1fr 400px;
            }

            .score-tran {
                display: flex;
                align-items: center;
                transform: translateY(52px);
            }
        }

        // 混合检索规则布局
        .query-rule-mix {
            padding: 25px var(--qt-space-5) 5px var(--qt-space-5);
            margin: 10px 0px 10px 0;
            border: 1px solid #ebebeb;
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            justify-items: start;

            .topk-margin {
                margin-left: 37px;
            }

            .topk-margin-r {
                margin-left: 19px;
            }

            .score-margin {
                margin-left: 28px;
            }
        }

        // 表单行通用样式
        .form-item-inline {
            display: flex;
            align-items: center;
            margin-bottom: var(--qt-space-5);

            .option-label {
                margin-right: var(--qt-space-3);
                font-family: PingFangSC-Regular;
                font-size: var(--qt-font-size-base);
                line-height: 22px;
                color: $text-color-main;
            }

            // 输入框/选择器短样式
            .select-short {
                width: 372px;
                height: var(--qt-control-height);
                @media (max-width: 1260px) {
                    width: 100px;
                }
                @media (min-width: 1260px) {
                    width: 170px;
                }
                @media (min-width: 1366px) {
                    width: 190px;
                }
                @media (min-width: 1440px) {
                    width: 210px;
                }
                @media (min-width: 1536px) {
                    width: 270px;
                }
                @media (min-width: 1712px) {
                    width: 300px;
                }
                @media (min-width: 2560px) {
                    width: 400px;
                }

                :deep(.el-select__wrapper) {
                    height: 100% !important;
                    min-height: unset !important;
                    align-items: center;
                    border-radius: 3px !important;
                }
            }

            // 开关间距
            .switch-margin {
                margin-left: var(--qt-space-2);
            }

            // 标签+输入+图标文本容器
            .label-input-icon {
                display: flex;
                flex-direction: column;
                align-items: flex-start;

                .label-input {
                    display: flex;
                    align-items: center;
                    margin-bottom: var(--qt-space-2);
                }

                // 提示文本（复用基础提示样式）
                .icon-text {
                    @extend .base-tip-style;
                    margin-left: 52px;
                }

                // Score阈值提示文本偏移
                .icon-margin {
                    margin-left: 90px;
                }
            }

            // 混合检索-权重/Rerank模型容器
            .label-input-query {
                display: flex;
                flex-direction: column;
                width: 100%;

                .search-method-row-mix {
                    @extend %search-method;
                    //margin-top: 0px !important;
                }

                .label-input {
                    display: flex;
                    align-items: center;

                    .mode-title {
                        font-family: PingFang SC-Medium;
                        font-size: var(--qt-font-size-base);
                        line-height: 22px;
                        color: rgba(0, 0, 0, 0.85);
                        margin-right: 18px;
                    }
                }

                // 混合检索描述文本
                .mix-desc {
                    @extend .base-tip-style;
                    //width: 552px;
                    //background-color: #fffdf1;
                    //border-color: #f5ecbe;
                    //margin: 8px 0 16px 0;
                }

                // 混合检索TopK提示文本
                .mix-tip {
                    @extend .base-tip-style;
                    margin-left: 53px;
                    margin-top: 0px;
                }

                // 混合检索Score阈值提示文本
                .mix-score-tip {
                    @extend .base-tip-style;
                    margin-left: 109px;
                    margin-top: 0px;
                }
            }

            // 混合检索-权重/Rerank容器
            .quan-rerank {
                flex: 1;
                display: flex;
                flex-direction: column;
                gap: 24px;
            }

            // Score阈值标签偏移
            .score-offset {
                margin-left: 9px;
            }

            // Score阈值输入行偏移
            .score-margin-wrap {
                margin-left: -28px;
            }
        }
    }

    // 混合检索去除边框
    .search-rule-card.no-border {
        border: none !important;
    }

    // 经济模式卡片样式
    .search-rule-card.economy-card {
        height: 110px !important;
    }

    // 下划线样式
    .underline {
        border-bottom: 2px solid $underline-color;
        margin: 0 0 15px 0;
    }

    // 按钮区样式
    .dialog-footer {
        display: flex;
        justify-content: flex-end;
    }

    // 隐藏radio标签
    .radio-label-hidden {
        margin-right: 15px;

        :deep(.el-radio__label) {
            display: none !important;
        }
    }

    // 向量/全文检索下划线间距
    .section-block:has(.search-rule-card.hybrid-full) .underline {
        margin-top: 24px;
    }

    // 经济模式下划线间距
    .section-block:has(.search-rule-card.economy-card) .underline {
        margin-top: 24px;
    }

    // 基础提示文本样式（复用核心）
    %base-tip-style {
        display: flex;
        align-items: center;
        font-size: var(--qt-font-size-base);
        line-height: 22px;
        font-family: Microsoft YaHei-Regular;
        //background-color: $tip-bg;
        //border: 1px solid $tip-border;
        color: $text-color-tip;

        .desc-icon {
            margin-right: 3px;
            //color: $tip-icon-color;
        }
    }

    %search-method {
        display: flex;
        align-items: center;
        margin-top: 13px;
    }

    .base-tip-style {
        @extend %base-tip-style;
    }

    :deep(.score-rule-posi .el-form-item__error) {
        margin-left: 10px !important; // 距离输入框底部的距离
    }

    :deep(.score-rule-posi-mix .el-form-item__error) {
        margin-left: 28px !important; // 距离输入框底部的距离
    }
</style>

<style scoped>
    .div-layout {
        display: inline-flex;
    }

    .div-spacing {
        padding-top: 20px;
    }
</style>
