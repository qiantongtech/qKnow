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
  @file src/views/ai/modelMarket/detail/modelTable.vue
  @description Implements the ai modelMarket detail modelTable view and its page interactions.
  @author chuhongen
  @created 2026-04-29
-->

<template>
    <qt-table
      stripe
      :data="modelList"
      :loading="loading"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      :refresh="showModelList"
      :default-sort="defaultSort"
      @sort-change="handleSortChange"
      @pagination="showModelList"
    >
        <template #columns>
        <el-table-column
          label="编号"
          align="center"
          prop="id"
          width="60"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                {{ scope.row.id || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          min-width="220"
          label="模型名称"
          align="left"
          prop="name"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                {{ scope.row.name || '-' }}
                <el-tag v-if="scope.row.defaultModel" class="ml5" size="small">系统默认</el-tag>
            </template>
        </el-table-column>
        <el-table-column label="模型类型" align="center" prop="type">
            <template #default="scope">
                <qt-dict-tag :options="tags" :value="scope.row.type" />
            </template>
        </el-table-column>
        <el-table-column label="启用/禁用" align="center" prop="status">
            <template #default="scope">
                <el-switch
                  v-model="scope.row.status"
                  :active-value="1"
                  :inactive-value="0"
                  @change="changeModel(scope.row.status, scope.row)"
                />
            </template>
        </el-table-column>
        <el-table-column
          label="创建人" prop="createBy" align="left" width="120" show-overflow-tooltip
        >
            <template #default="{ row }">{{ row.createBy || '-' }}</template>
        </el-table-column>
        <el-table-column
          label="创建时间"
          prop="createTime"
          align="center"
          width="180"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="{ row }">{{ parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}') || '-' }}</template>
        </el-table-column>
        <el-table-column
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
            <template #default>
                <el-button
                  link
                  type="primary"
                  icon="Edit"
                  :disabled="true"
                >编辑 </el-button>

                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  :disabled="true"
                >删除 </el-button>
            </template>
        </el-table-column>
        </template>
        <template #empty>
            <div class="empty-bg">
                <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
                <p>暂无记录</p>
            </div>
        </template>
    </qt-table>
</template>

<script setup>
    import { changeModelEnable, getModelPage } from '@/api/ai/myModel/myModel';
    import { getModelTypeTags } from '@/views/ai/modelMarket/modelOptions';

    const loading = ref(true);
    const data = reactive({
        modelList: [],
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            code: null,
            name: null,
            description: null,
            createTime: null,
            orderByColumn: 'createTime',
            isAsc: 'desc'
        },
        rules: {
            code: [{ required: true, message: '标识不能为空', trigger: 'blur' }],
            name: [{ required: true, message: '名称不能为空', trigger: 'blur' }]
            // description: [{ required: true, message: "描述不能为空", trigger: "blur" }],
        }
    });
    const { proxy } = getCurrentInstance();
    const { ai_model_tag } = proxy.useDict('ai_model_tag');

    const tags = computed(() => getModelTypeTags(ai_model_tag.value));
    const { modelList } = toRefs(data);
    const total = ref(0);
    const { queryParams, form, rules } = toRefs(data);
    const keyId = ref(0);
    const defaultSort = ref({ prop: 'createTime', order: 'descending' });

    const props = defineProps({
        keyId: {
            type: Number,
            default: null
        }
    });

    /** 模型管理操作 */
    function showModelList(id) {
        loading.value = true;
        queryParams.value.keyId = keyId.value;
        getModelPage(queryParams.value)
            .then((response) => {
                loading.value = false;
                modelList.value = response.data.list;
                total.value = response.data.total;
            })
            .catch(() => {
                loading.value = false;
            });
    }

    /**
     * 大模型管理
     * @param isEnable 是否启用
     * @param row 行数据
     */
    function changeModel(isEnable, row) {
        let data = {
            keyId: props.keyId,
            name: row.name,
            status: isEnable
        };

        const text = isEnable === 0 ? '关闭' : '启用';
        proxy.$modal
            .confirm('确认"' + text + '""' + row.name + '"模型吗?')
            .then(function () {
                return changeModelEnable(data);
            })
            .then(() => {
                proxy.$modal.msgSuccess(text + '成功');
            })
            .catch(function () {
                row.status = row.status === 0 ? 1 : 0;
            });
    }

    /** 排序触发事件 */
    function handleSortChange({ prop, order }) {
        queryParams.value.orderByColumn = prop;
        queryParams.value.isAsc = order;
        queryParams.value.pageNum = 1;
        showModelList();
    }

    watch(
        () => props.keyId,
        (val) => {
            if (val) {
                keyId.value = val;
                showModelList();
            }
        },
        { immediate: true }
    );
</script>
