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
  @file src/views/kmc/knowledgeSegment/detail/componentTwo.vue
  @description Implements the kmc knowledgeSegment detail componentTwo view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div class="justify-between mb15">
        <el-row :gutter="10" class="btn-style">
            <el-col :span="1.5">
                <el-button type="primary" plain icon="Plus">新增</el-button>
            </el-col>
            <el-col :span="1.5">
                <el-button
                  type="info"
                  plain
                  icon="Sort"
                  @click="toggleExpandAll"
                >展开/折叠</el-button>
            </el-col>
        </el-row>
        <qt-right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></qt-right-toolbar>
    </div>

    <el-table
      v-if="refreshTable"
      v-loading="loading"
      @sort-change="handleSortChange"
      :data="sortedRows"
      row-key="id"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
        <el-table-column width="60" label="编号" align="center" prop="id" sortable="custom">
            <template #default="scope">
                {{ scope.row.id || '-' }}
            </template>
        </el-table-column>
        <el-table-column label="标题" prop="title" />
        <el-table-column label="内容" align="center" prop="content">
            <template #default="scope">
                {{ scope.row.content || '-' }}
            </template>
        </el-table-column>
        <qt-creator-column :rows="detailsList" />
        <el-table-column
          label="创建时间"
          align="center"
          sortable="custom"
          prop="createTime"
          width="180"
        >
            <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
            </template>
        </el-table-column>
        <el-table-column label="备注" align="center" prop="remark">
            <template #default="scope">
                {{ scope.row.remark || '-' }}
            </template>
        </el-table-column>
        <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
            <template #default="scope">
                <el-button link type="primary" icon="Edit">修改</el-button>
                <el-button link type="primary" icon="Plus">新增</el-button>
                <el-button link type="danger" icon="Delete">删除</el-button>
            </template>
        </el-table-column>
    </el-table>
    <!-- 添加或修改详情对话框 -->
</template>

<script setup name="ComponentTwo">
    import { sortTableRows } from '@/utils/tableSort';
    const { proxy } = getCurrentInstance();

    const detailsList = ref([]);
    const tableSort = ref({});
    const sortedRows = computed(() => sortTableRows(detailsList.value, tableSort.value));
    function handleSortChange({ prop, order }) {
      tableSort.value = { orderByColumn: prop, isAsc: order };
    }
    const open = ref(false);
    const loading = ref(true);
    const showSearch = ref(true);
    const title = ref('');
    const isExpandAll = ref(true);
    const refreshTable = ref(true);

    const props = defineProps(['bidId']);

    const data = reactive({
        form: {},
        queryParams: {
            parentId: null,
            bidId: null,
            title: null,
            content: null,
            createTime: null
        },
        rules: {
            parentId: [{ required: true, message: '节点不能为空', trigger: 'blur' }],
            title: [{ required: true, message: '标题不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    /** 查询详情列表 */
    function getList() {
        loading.value = true;
        let responseData = [
            {
                id: 1,
                parentId: 0,
                bidId: 13,
                title: '测试',
                content: '11',
                validFlag: true,
                delFlag: false,
                createBy: 'admin',
                creatorId: 1,
                createTime: '2024-12-16 12:08:41',
                updateBy: null,
                updatorId: null,
                updateTime: '2024-12-16 12:08:41',
                remark: '11'
            },
            {
                id: 2,
                parentId: 1,
                bidId: 13,
                title: '测试2',
                content: '2',
                validFlag: true,
                delFlag: false,
                createBy: 'admin',
                creatorId: 1,
                createTime: '2024-12-16 12:09:50',
                updateBy: null,
                updatorId: null,
                updateTime: '2024-12-16 12:09:50',
                remark: '2'
            }
        ];
        detailsList.value = proxy.handleTree(responseData, 'id', 'parentId');
        loading.value = false;
    }

    /** 查询详情下拉树结构 */
    function getTreeselect() {}

    // 取消按钮
    function cancel() {
        open.value = false;
        reset();
    }

    // 表单重置
    function reset() {
        form.value = {
            id: null,
            parentId: null,
            bidId: null,
            title: null,
            content: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updatorId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('bidDetailsRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        getList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        proxy.resetForm('queryRef');
        handleQuery();
    }

    /** 新增按钮操作 */
    function handleAdd(row) {
        reset();
        getTreeselect();
        if (row != null && row.id) {
            form.value.parentId = row.id;
        } else {
            form.value.parentId = 0;
        }
        open.value = true;
        title.value = '添加内容';
    }

    /** 展开/折叠操作 */
    function toggleExpandAll() {
        refreshTable.value = false;
        isExpandAll.value = !isExpandAll.value;
        nextTick(() => {
            refreshTable.value = true;
        });
    }

    /** 修改按钮操作 */
    async function handleUpdate(row) {
        reset();
        await getTreeselect();
        if (row != null) {
            form.value.parentId = row.parentId;
        }
        // (row.id).then(response => {
        //   form.value = response.data;
        //   open.value = true;
        //   title.value = "修改详情";
        // });
    }

    getList();
</script>
