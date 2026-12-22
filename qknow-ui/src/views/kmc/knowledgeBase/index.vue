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
  @file src/views/kmc/knowledgeBase/index.vue
  @description Implements the kmc knowledgeBase index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-guide-tip tip-id="kmc/knowledgeBase.list" />

        <qt-wrap :columns="columns" :table-ref="{ getList }">
            <template #search>
                <qt-search-bar
                    :items="searchItems"
                    :params="queryParams"
                    :visible-count="4"
                    @query="handleQuery"
                    @reset="resetQuery"
                />
            </template>
            <template #actions-data>
                <el-button
                    v-hasPermi="['kmc:knowledgeBase:knowledgebase:add']"
                    type="primary"
                    plain
                    @click="handleAdd"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>
                    新增知识库
                </el-button>
            </template>
            <div v-loading="loading">
                <card :data="knowledgeBaseList" :columns="columns" />
                <el-empty v-if="!loading && !knowledgeBaseList.length" description="暂无记录" />
                <qt-pagination
                    v-show="total > 0"
                    :total="total"
                    v-model:page="queryParams.pageNum"
                    v-model:limit="queryParams.pageSize"
                    @pagination="getList"
                />
            </div>
        </qt-wrap>
        <el-dialog
            :title="title"
            v-model="open"
            width="800px"
            class="qt-form-dialog"
            :append-to="$refs['app-container']"
            draggable
            :close-on-click-modal="!submitting"
            :close-on-press-escape="!submitting"
            :show-close="!submitting"
            @close="closeForm"
        >
            <template #header>
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
            </template>
            <el-form
                ref="knowledgeBaseRef"
                :model="form"
                :rules="rules"
                :disabled="submitting"
                label-width="auto"
                @submit.prevent
            >
                <el-row :gutter="24">
                    <el-col :span="24">
                        <el-form-item label="知识库名称" prop="name" class="name-form-item">
                            <el-input
                                maxlength="256"
                                v-model="form.name"
                                placeholder="请输入知识库名称"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>

                <!-- 索引模式 -->
                <el-row :gutter="24">
                    <el-col :span="24">
                        <qt-form-item
                            label="索引方式"
                            prop="indexingTechnique"
                            :tip="
                                form.indexingTechnique === 'high_quality'
                                    ? '调用高级模型来处理文本以实现更精确的检索，可以相对大语言模型生成高质量的回答。'
                                    : '每个块使用 10 个关键词进行检索，不消耗tokens，但会降低检索准确性。'
                            "
                            class="index-form-item"
                        >
                            <el-select
                                v-model="form.indexingTechnique"
                                placeholder="请选择索引方式"
                                :disabled="isDisabled && form.indexingTechnique === 'high_quality'"
                            >
                                <el-option label="高质量 (推荐)" value="high_quality" />
                                <el-option label="经济" value="economy" />
                            </el-select>
                        </qt-form-item>
                    </el-col>
                </el-row>

                <!-- Embedding 模型 -->
                <el-row :gutter="24">
                    <el-col :span="24">
                        <el-form-item
                            label="Embedding模型"
                            prop="embeddingModel"
                            class="emdedding-form-item"
                        >
                            <el-select
                                v-model="form.embeddingModel"
                                placeholder="请选择Embedding模型"
                            >
                                <el-option-group
                                    v-for="group in embeddingModel"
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
                    </el-col>
                </el-row>

                <el-row :gutter="24">
                    <el-col :span="24">
                        <el-form-item label="封面图" prop="coverImage" class="image-form-item">
                            <qt-image-upload
                                v-model="form.coverImage"
                                :limit="1"
                                :fileSize="10"
                                :isShowTip="true"
                                :platForm="platForm"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="24">
                    <el-col :span="24">
                        <el-form-item label="标签" prop="tags" class="tag-form-item">
                            <div class="flex gap-2">
                                <el-tag
                                    v-for="(tag, index) in form.items.row"
                                    :key="index"
                                    closable
                                    :disable-transitions="false"
                                    @close="handleClose(tag)"
                                >
                                    {{ tag.name }}
                                </el-tag>
                                <el-input
                                    v-if="inputVisible"
                                    ref="InputRef"
                                    v-model="inputValue"
                                    size="small"
                                    @keyup.enter="handleInputConfirm"
                                    @blur="handleInputConfirm"
                                    class="w-20"
                                />
                                <el-button
                                    v-else
                                    size="small"
                                    @click="showInput"
                                    class="button-new-tag"
                                >
                                    + 添加标签
                                </el-button>
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="24">
                    <el-col :span="24">
                        <el-form-item
                            label="状态"
                            prop="validFlag"
                            class="status-form-item form-item-layout"
                        >
                            <el-radio-group v-model="form.validFlag">
                                <el-radio
                                    v-for="item in kmc_know_valid"
                                    :key="item.value"
                                    :label="item.value === 'true'"
                                >
                                    {{ item.label }}
                                </el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="24">
                    <el-col :span="24">
                        <el-form-item label="描述" prop="description" class="desc-form-item">
                            <el-input
                                type="textarea"
                                v-model="form.description"
                                placeholder="请输入描述"
                                :maxlength="256"
                                show-word-limit
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="cancel" :disabled="submitting">取 消</el-button>
                    <el-button type="primary" @click="submitForm" :loading="submitting">
                        确 定
                    </el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="KnowledgeBase">
    import { getCurrentInstance, nextTick, reactive, ref } from 'vue';
    import {
        listKnowledgeBase,
        addKnowledgeBase,
        getTextEmbedding
    } from '@/api/kmc/knowledgeBase/knowledgeBase';
    import { checkPermi } from '@/utils/permission';
    import Card from './components/card.vue';

    const columns = ref([
        { prop: 'name', label: '知识库名称', hide: false },
        { prop: 'validFlag', label: '状态', hide: false },
        { prop: 'description', label: '描述', hide: false },
        { prop: 'fileCount', label: '文件总数', hide: false },
        { prop: 'indexingTechnique', label: '索引方式', hide: false },
        { prop: 'createTime', label: '创建时间', hide: false },
        { prop: 'createBy', label: '创建人', hide: false },
        { prop: 'tags', label: '标签', hide: false },
        { prop: 'coverImage', label: '封面图', hide: false }
    ]);

    const { proxy } = getCurrentInstance();
    const { kmc_know_valid } = proxy.useDict('kmc_know_valid');
    const knowledgeBaseList = ref([]);
    const open = ref(false);
    const loading = ref(false);
    const submitting = ref(false);
    const total = ref(0);
    const title = ref('新增知识库');
    const isDisabled = ref(false);
    const embeddingModel = ref([]);
    const platForm = ref('local');
    const inputValue = ref('');
    const inputVisible = ref(false);
    const InputRef = ref(null);
    const form = ref({ items: { row: [] } });
    let listVersion = 0;
    let formVersion = 0;
    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        name: null,
        validFlag: null,
        orderByColumn: 'createTime',
        isAsc: 'descending'
    });
    const searchItems = [
        {
            label: '知识库名称',
            prop: 'name',
            component: {
                is: 'input',
                placeholder: '请输入知识库名称',
                class: 'el-form-input-width'
            }
        },
        {
            label: '启用状态',
            prop: 'validFlag',
            component: {
                is: 'select',
                placeholder: '请选择启用状态',
                class: 'el-form-input-width',
                options: [
                    { label: '启用', value: true },
                    { label: '禁用', value: false }
                ]
            }
        }
    ];
    const rules = {
        name: [{ required: true, message: '知识库名称不能为空', trigger: 'blur' }],
        validFlag: [{ required: true, message: '状态不能为空', trigger: 'change' }],
        indexingTechnique: [{ required: true, message: '索引方式不能为空', trigger: 'change' }],
        embeddingModel: [{ required: true, message: '请选择一个模型', trigger: 'change' }]
    };

    async function getList() {
        const current = ++listVersion;
        loading.value = true;
        try {
            let response = await listKnowledgeBase({ ...queryParams });
            if (current !== listVersion) return;
            const lastPage = Math.max(1, Math.ceil(response.data.total / queryParams.pageSize));
            if (queryParams.pageNum > lastPage) {
                queryParams.pageNum = lastPage;
                response = await listKnowledgeBase({ ...queryParams });
                if (current !== listVersion) return;
            }
            knowledgeBaseList.value = response.data.rows;
            total.value = response.data.total;
        } catch {
            if (current === listVersion) {
                knowledgeBaseList.value = [];
                total.value = 0;
            }
        } finally {
            if (current === listVersion) loading.value = false;
        }
    }
    function handleQuery() {
        queryParams.pageNum = 1;
        return getList();
    }
    function resetQuery() {
        queryParams.name = null;
        queryParams.validFlag = null;
        return handleQuery();
    }
    function handleAdd() {
        if (submitting.value || !checkPermi(['kmc:knowledgeBase:knowledgebase:add'])) return;
        formVersion++;
        reset();
        inputVisible.value = false;
        inputValue.value = '';
        open.value = true;
    }
    function closeForm() {
        formVersion++;
    }
    function cancel() {
        if (!submitting.value) open.value = false;
    }
    async function submitForm() {
        if (submitting.value || !checkPermi(['kmc:knowledgeBase:knowledgebase:add'])) return;
        submitting.value = true;
        const current = formVersion;
        try {
            const valid = await proxy.$refs.knowledgeBaseRef.validate().catch(() => false);
            if (!valid || current !== formVersion || !open.value) return;
            const payload = { ...form.value, tags: JSON.stringify(form.value.items.row) };
            const group = embeddingModel.value.find((item) =>
                item.models.some((model) => model.model === payload.embeddingModel)
            );
            payload.embeddingModelProvider = group?.provider || null;
            const response = await addKnowledgeBase(payload);
            if (response.data == null || response.data === '') {
                proxy.$modal.msgError('新增失败，未获取到知识库编号');
                return;
            }
            if (current !== formVersion) return;
            proxy.$modal.msgSuccess('新增成功');
            open.value = false;
            await getList();
        } catch {
            // 请求层提示错误，保留当前输入。
        } finally {
            submitting.value = false;
        }
    }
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
            rerankingEnable: true,
            rerankingProviderName: null,
            rerankingModelName: null,
            topK: 1,
            scoreThresholdEnabled: false,
            scoreThreshold: 0,
            validFlag: true,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null,
            keywordWeight: 0.5,
            vectorWeight: 0.5,
            rerankingMode: 'weighted_score'
        };
        proxy.resetForm('knowledgeBaseRef');
    }
    const handleClose = (tag) => {
        const index = form.value.items.row.findIndex((t) => t.name === tag.name);
        if (index !== -1) {
            form.value.items.row.splice(index, 1);
            form.value.tags = JSON.stringify(form.value.items.row);
        }
    };
    const handleInputConfirm = () => {
        const value = inputValue.value.trim();
        if (value) {
            form.value.items.row.push({ name: value });
            form.value.tags = JSON.stringify(form.value.items.row);
        }
        inputVisible.value = false;
        inputValue.value = '';
    };
    const showInput = () => {
        inputVisible.value = true;
        nextTick(() => {
            if (InputRef.value && InputRef.value.input) {
                InputRef.value.input.focus();
            }
        });
    };
    getTextEmbedding()
        .then((response) => {
            embeddingModel.value = response.data || [];
        })
        .catch(() => {});
    getList();
</script>

<style scoped>
    .el-form-item.form-item-appearance {
        float: right;
        margin-right: auto;
    }

    .form-item-layout {
        display: flex;
        align-items: center;
    }
</style>
