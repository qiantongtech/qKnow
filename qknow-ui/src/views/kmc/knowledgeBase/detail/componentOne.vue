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

<template>
    <div class="justify-between mb15">
        <el-row :gutter="15" class="btn-style">
            <el-col :span="1.5">
                <el-button
                    type="primary"
                    plain
                    @click="handleAdd"
                    v-hasPermi="['knowledgeBase:knowledgeBase:add']"
                    @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button
                    type="warning"
                    plain
                    @click="handleExport"
                    v-hasPermi="['knowledgeBase:knowledgeBase:export']"
                    @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-download-line mr5"></i>导出
                </el-button>
            </el-col>
        </el-row>
        <div class="justify-end top-right-btn">
            <right-toolbar
                v-model:showSearch="showSearch"
                @queryTable="getList"
                :columns="columns"
            ></right-toolbar>
        </div>
    </div>
    <el-table
        stripe
        height="374px"
        v-loading="loading"
        :data="knowledgeBaseList"
        @selection-change="handleSelectionChange"
        :default-sort="defaultSort"
        @sort-change="handleSortChange"
    >
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column v-if="columns[0].visible" label="ID" align="center" prop="id" />
        <el-table-column
            v-if="columns[1].visible"
            label="工作区id"
            align="center"
            prop="workspaceId"
        >
            <template #default="scope">
                {{ scope.row.workspaceId || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[2].visible"
            label="灵桐知识库id"
            align="center"
            prop="qmDatasetId"
        >
            <template #default="scope">
                {{ scope.row.qmDatasetId || '-' }}
            </template>
        </el-table-column>
        <el-table-column v-if="columns[3].visible" label="名称" align="center" prop="name">
            <template #default="scope">
                {{ scope.row.name || '-' }}
            </template>
        </el-table-column>
        <el-table-column v-if="columns[4].visible" label="描述" align="center" prop="description">
            <template #default="scope">
                {{ scope.row.description || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[5].visible"
            label="索引方式"
            align="center"
            prop="indexingTechnique"
        >
            <template #default="scope">
                {{ scope.row.indexingTechnique || '-' }}
            </template>
        </el-table-column>
        <el-table-column v-if="columns[6].visible" label="权限" align="center" prop="permission">
            <template #default="scope">
                {{ scope.row.permission || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[7].visible"
            label="Embedding 模型名称"
            align="center"
            prop="embeddingModel"
        >
            <template #default="scope">
                {{ scope.row.embeddingModel || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[8].visible"
            label="Embedding 模型供应商"
            align="center"
            prop="embeddingModelProvider"
        >
            <template #default="scope">
                {{ scope.row.embeddingModelProvider || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[9].visible"
            label="检索方法"
            align="center"
            prop="searchMethod"
        >
            <template #default="scope">
                {{ scope.row.searchMethod || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[10].visible"
            label="是否开启 rerank"
            align="center"
            prop="rerankingEnable"
        >
            <template #default="scope">
                {{ scope.row.rerankingEnable || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[11].visible"
            label="Rerank 模型的提供商"
            align="center"
            prop="rerankingProviderName"
        >
            <template #default="scope">
                {{ scope.row.rerankingProviderName || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[12].visible"
            label="Rerank 模型的名称"
            align="center"
            prop="rerankingModelName"
        >
            <template #default="scope">
                {{ scope.row.rerankingModelName || '-' }}
            </template>
        </el-table-column>
        <el-table-column v-if="columns[13].visible" label="召回条数" align="center" prop="topK">
            <template #default="scope">
                {{ scope.row.topK || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[14].visible"
            label="是否开启召回分数限制"
            align="center"
            prop="scoreThresholdEnabled"
        >
            <template #default="scope">
                {{ scope.row.scoreThresholdEnabled || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[15].visible"
            label="召回分数限制"
            align="center"
            prop="scoreThreshold"
        >
            <template #default="scope">
                {{ scope.row.scoreThreshold || '-' }}
            </template>
        </el-table-column>
        <el-table-column v-if="columns[18].visible" label="创建人" align="center" prop="createBy">
            <template #default="scope">
                {{ scope.row.createBy || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            v-if="columns[20].visible"
            label="创建时间"
            align="center"
            prop="createTime"
            width="180"
            sortable="custom"
            :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
            </template>
        </el-table-column>
        <el-table-column v-if="columns[24].visible" label="备注" align="center" prop="remark">
            <template #default="scope">
                {{ scope.row.remark || '-' }}
            </template>
        </el-table-column>
        <el-table-column
            label="操作"
            align="center"
            class-name="small-padding fixed-width"
            fixed="right"
            width="240"
        >
            <template #default="scope">
                <el-button
                    link
                    type="primary"
                    icon="Edit"
                    @click="handleUpdate(scope.row)"
                    v-hasPermi="['knowledgeBase:knowledgeBase:edit']"
                    >修改</el-button
                >
                <el-button
                    link
                    type="danger"
                    icon="Delete"
                    @click="handleDelete(scope.row)"
                    v-hasPermi="['knowledgeBase:knowledgeBase:remove']"
                    >删除</el-button
                >
                <el-button
                    link
                    type="primary"
                    icon="view"
                    @click="handleDetail(scope.row)"
                    v-hasPermi="['knowledgeBase:knowledgeBase:edit']"
                    >详情</el-button
                >
            </template>
        </el-table-column>

        <template #empty>
            <div class="emptyBg">
                <img src="@/assets/system/images/no_data/noData.png" alt="" />
                <p>暂无记录</p>
            </div>
        </template>
    </el-table>

    <pagination
        v-show="total > 0"
        :total="total"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        @pagination="getList"
    />

    <!-- 添加或修改知识库对话框 -->
    <el-dialog
        :title="title"
        v-model="open"
        width="800px"
        :append-to="$refs['app-container']"
        draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
                <el-icon size="20" style="color: #909399; font-size: 16px">
                    <InfoFilled />
                </el-icon>
            </span>
            <button aria-label="el.dialog.close" class="el-dialog__headerbtn" type="button">
                <i class="el-icon el-dialog__close"
                    ><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                        <path
                            fill="currentColor"
                            d="M764.288 214.592 512 466.88 259.712 214.592a31.936 31.936 0 0 0-45.12 45.12L466.752 512 214.528 764.224a31.936 31.936 0 1 0 45.12 45.184L512 557.184l252.288 252.288a31.936 31.936 0 0 0 45.12-45.12L557.12 512.064l252.288-252.352a31.936 31.936 0 1 0-45.12-45.184z"
                        ></path></svg
                ></i>
            </button>
        </template>
        <el-form ref="knowledgeBaseRef" :model="form" :rules="rules" label-width="80px">
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="工作区id" prop="workspaceId">
                        <el-input v-model="form.workspaceId" placeholder="请输入工作区id" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="灵桐知识库id" prop="qmDatasetId">
                        <el-input v-model="form.qmDatasetId" placeholder="请输入灵桐知识库id" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="名称" prop="name">
                        <el-input v-model="form.name" placeholder="请输入名称" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="描述" prop="description">
                        <el-input v-model="form.description" placeholder="请输入描述" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="索引方式" prop="indexingTechnique">
                        <el-input v-model="form.indexingTechnique" placeholder="请输入索引方式" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="权限" prop="permission">
                        <el-input v-model="form.permission" placeholder="请输入权限" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="Embedding 模型名称" prop="embeddingModel">
                        <el-input
                            v-model="form.embeddingModel"
                            placeholder="请输入Embedding 模型名称"
                        />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="Embedding 模型供应商" prop="embeddingModelProvider">
                        <el-input
                            v-model="form.embeddingModelProvider"
                            placeholder="请输入Embedding 模型供应商"
                        />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="检索方法" prop="searchMethod">
                        <el-input v-model="form.searchMethod" placeholder="请输入检索方法" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="是否开启 rerank" prop="rerankingEnable">
                        <el-input
                            v-model="form.rerankingEnable"
                            placeholder="请输入是否开启 rerank"
                        />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="Rerank 模型的提供商" prop="rerankingProviderName">
                        <el-input
                            v-model="form.rerankingProviderName"
                            placeholder="请输入Rerank 模型的提供商"
                        />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="Rerank 模型的名称" prop="rerankingModelName">
                        <el-input
                            v-model="form.rerankingModelName"
                            placeholder="请输入Rerank 模型的名称"
                        />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="召回条数" prop="topK">
                        <el-input v-model="form.topK" placeholder="请输入召回条数" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="是否开启召回分数限制" prop="scoreThresholdEnabled">
                        <el-input
                            v-model="form.scoreThresholdEnabled"
                            placeholder="请输入是否开启召回分数限制"
                        />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="召回分数限制" prop="scoreThreshold">
                        <el-input v-model="form.scoreThreshold" placeholder="请输入召回分数限制" />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item label="备注" prop="remark">
                        <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button size="mini" @click="cancel">取 消</el-button>
                <el-button type="primary" size="mini" @click="submitForm">确 定</el-button>
            </div>
        </template>
    </el-dialog>

    <!-- 知识库详情对话框 -->
    <el-dialog
        :title="title"
        v-model="openDetail"
        width="800px"
        :append-to="$refs['app-container']"
        draggable
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
                <el-icon size="20" style="color: #909399; font-size: 16px">
                    <InfoFilled />
                </el-icon>
            </span>
            <button aria-label="el.dialog.close" class="el-dialog__headerbtn" type="button">
                <i class="el-icon el-dialog__close"
                    ><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                        <path
                            fill="currentColor"
                            d="M764.288 214.592 512 466.88 259.712 214.592a31.936 31.936 0 0 0-45.12 45.12L466.752 512 214.528 764.224a31.936 31.936 0 1 0 45.12 45.184L512 557.184l252.288 252.288a31.936 31.936 0 0 0 45.12-45.12L557.12 512.064l252.288-252.352a31.936 31.936 0 1 0-45.12-45.184z"
                        ></path></svg
                ></i>
            </button>
        </template>
        <el-form ref="knowledgeBaseRef" :model="form" label-width="80px">
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="工作区id" prop="workspaceId">
                        <div>
                            {{ form.workspaceId }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="灵桐知识库id" prop="qmDatasetId">
                        <div>
                            {{ form.qmDatasetId }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="名称" prop="name">
                        <div>
                            {{ form.name }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="描述" prop="description">
                        <div>
                            {{ form.description }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="索引方式" prop="indexingTechnique">
                        <div>
                            {{ form.indexingTechnique }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="权限" prop="permission">
                        <div>
                            {{ form.permission }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="Embedding 模型名称" prop="embeddingModel">
                        <div>
                            {{ form.embeddingModel }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="Embedding 模型供应商" prop="embeddingModelProvider">
                        <div>
                            {{ form.embeddingModelProvider }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="检索方法" prop="searchMethod">
                        <div>
                            {{ form.searchMethod }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="是否开启 rerank" prop="rerankingEnable">
                        <div>
                            {{ form.rerankingEnable }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="Rerank 模型的提供商" prop="rerankingProviderName">
                        <div>
                            {{ form.rerankingProviderName }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="Rerank 模型的名称" prop="rerankingModelName">
                        <div>
                            {{ form.rerankingModelName }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="召回条数" prop="topK">
                        <div>
                            {{ form.topK }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item label="是否开启召回分数限制" prop="scoreThresholdEnabled">
                        <div>
                            {{ form.scoreThresholdEnabled }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="12">
                    <el-form-item label="召回分数限制" prop="scoreThreshold">
                        <div>
                            {{ form.scoreThreshold }}
                        </div>
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item label="备注" prop="remark">
                        <div>
                            {{ form.remark }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button size="mini" @click="cancel">关 闭</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="ComponentOne">
    import {
        listKnowledgeBase,
        getKnowledgeBase,
        delKnowledgeBase,
        addKnowledgeBase,
        updateKnowledgeBase
    } from '@/api/kmc/knowledgeBase/knowledgeBase';

    const { proxy } = getCurrentInstance();

    const knowledgeBaseList = ref([]);

    // 列显隐信息
    const columns = ref([
        { key: 0, label: 'ID', visible: true },
        { key: 1, label: '工作区id', visible: true },
        { key: 2, label: '灵桐知识库id', visible: true },
        { key: 3, label: '名称', visible: true },
        { key: 4, label: '描述', visible: true },
        { key: 5, label: '索引方式', visible: true },
        { key: 6, label: '权限', visible: true },
        { key: 7, label: 'Embedding 模型名称', visible: true },
        { key: 8, label: 'Embedding 模型供应商', visible: true },
        { key: 9, label: '检索方法', visible: true },
        { key: 10, label: '是否开启 rerank', visible: true },
        { key: 11, label: 'Rerank 模型的提供商', visible: true },
        { key: 12, label: 'Rerank 模型的名称', visible: true },
        { key: 13, label: '召回条数', visible: true },
        { key: 14, label: '是否开启召回分数限制', visible: true },
        { key: 15, label: '召回分数限制', visible: true },
        { key: 16, label: '是否有效', visible: true },
        { key: 17, label: '删除标志', visible: true },
        { key: 18, label: '创建人', visible: true },
        { key: 19, label: '创建人id', visible: true },
        { key: 20, label: '创建时间', visible: true },
        { key: 21, label: '更新人', visible: true },
        { key: 22, label: '更新人id', visible: true },
        { key: 23, label: '更新时间', visible: true },
        { key: 24, label: '备注', visible: true }
    ]);

    const open = ref(false);
    const openDetail = ref(false);
    const loading = ref(true);
    const showSearch = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const total = ref(0);
    const title = ref('');
    const defaultSort = ref({ prop: 'createTime', order: 'desc' });

    const data = reactive({
        knowledgeBaseDetail: {},
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            qmDatasetId: null,
            name: null,
            description: null,
            indexingTechnique: null,
            permission: null,
            embeddingModel: null,
            embeddingModelProvider: null,
            searchMethod: null,
            rerankingEnable: null,
            rerankingProviderName: null,
            rerankingModelName: null,
            topK: null,
            scoreThresholdEnabled: null,
            scoreThreshold: null,
            createTime: null
        },
        rules: {
            workspaceId: [{ required: true, message: '工作区id不能为空', trigger: 'blur' }],
            qmDatasetId: [{ required: true, message: '灵桐知识库id不能为空', trigger: 'blur' }],
            name: [{ required: true, message: '名称不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, knowledgeBaseDetail, rules } = toRefs(data);

    /** 查询知识库列表 */
    function getList() {
        loading.value = true;
        listKnowledgeBase(queryParams.value).then((response) => {
            knowledgeBaseList.value = response.data.rows;
            total.value = response.data.total;
            loading.value = false;
        });
    }

    // 取消按钮
    function cancel() {
        open.value = false;
        openDetail.value = false;
        reset();
    }

    // 表单重置
    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            qmDatasetId: null,
            name: null,
            description: null,
            indexingTechnique: null,
            permission: null,
            embeddingModel: null,
            embeddingModelProvider: null,
            searchMethod: null,
            rerankingEnable: null,
            rerankingProviderName: null,
            rerankingModelName: null,
            topK: null,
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
            remark: null
        };
        proxy.resetForm('knowledgeBaseRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        getList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        proxy.resetForm('queryRef');
        handleQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 排序触发事件 */
    function handleSortChange(column, prop, order) {
        queryParams.value.orderByColumn = column.prop;
        queryParams.value.isAsc = column.order;
        getList();
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '添加知识库';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const _id = row.id || ids.value;
        getKnowledgeBase(_id).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改知识库';
        });
    }

    /** 详情按钮操作 */
    function handleDetail(row) {
        reset();
        const _id = row.id || ids.value;
        getKnowledgeBase(_id).then((response) => {
            form.value = response.data;
            openDetail.value = true;
            title.value = '知识库详情';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['knowledgeBaseRef'].validate((valid) => {
            if (valid) {
                if (form.value.id != null) {
                    updateKnowledgeBase(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('修改成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                } else {
                    addKnowledgeBase(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('新增成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                }
            }
        });
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const _ids = row.id || ids.value;
        proxy.$modal
            .confirm('是否确认删除知识库编号为"' + _ids + '"的数据项？')
            .then(function () {
                return delKnowledgeBase(_ids);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'kmc/knowledgeBase/export',
            {
                ...queryParams.value
            },
            `knowledgeBase_${new Date().getTime()}.xlsx`
        );
    }

    getList();
</script>
