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
  @file src/views/kb/tool/detail/method.vue
  @description Implements the kb tool detail method view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <qt-wrap :columns="columns" :table-ref="tableRef" :config="{ fullContent: false, searchShadow: false }">
      <template #search><qt-search-bar :items="searchItems" :params="queryParams" :visible-count="4" @query="handleQuery" @reset="resetQuery" /></template>
      <template #actions-data>
        <el-button type="primary" plain icon="Plus" @click="handleAdd">新增</el-button>
        <el-button type="danger" plain icon="Delete" :disabled="multiple || deleting" @click="handleDelete()">批量删除</el-button>
      </template>
    <qt-table ref="tableRef"
      stripe
      :data="methodList"
      :loading="loading"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      :refresh="getList"
      :default-sort="defaultSort"
      @selection-change="handleSelectionChange"
      @sort-change="handleSortChange"
      @pagination="getList"
    >
        <template #columns>
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column
          v-if="getColumnVisibility(0)"
          label="编号"
          align="center"
          prop="id"
          width="60"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        />
        <el-table-column
          v-if="getColumnVisibility(3)"
          label="唯一标识"
          align="left"
          prop="code"
          min-width="120"
        >
            <template #default="scope">
                {{ scope.row.code || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(4)"
          label="名称"
          align="left"
          prop="name"
          min-width="250"
        >
            <template #default="scope">
                <el-link type="primary" :underline="false" @click="detailRef.show(scope.row, getMethod)">{{ scope.row.name || '-' }}</el-link>
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(5)"
          label="描述"
          align="left"
          prop="description"
          min-width="250"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
            <template #default="scope">
                {{ scope.row.description || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(14)"
          label="备注"
          align="left"
          prop="remark"
          width="250"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
            <template #default="scope">
                {{ scope.row.remark || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(8)"
          label="创建人"
          align="left"
          prop="createBy"
        >
            <template #default="scope">
                {{ scope.row.createBy || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(10)"
          label="创建时间"
          align="center"
          prop="createTime"
          width="180"
          sortable="custom"
          :sort-orders="['descending', 'ascending']"
        >
            <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(16)"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
            <template #default="scope">
                <el-button link type="primary" icon="View" @click="detailRef.show(scope.row, getMethod)">详情</el-button>
                <el-button
 link
                  type="primary"
                  icon="Edit"
                  @click="handleUpdate(scope.row)"
                >修改</el-button>
                <el-button
 link
                  type="danger"
                  icon="Delete"
                  @click="handleDelete(scope.row)"
                >删除</el-button>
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
    </qt-wrap>
    <kb-record-detail ref="detailRef" title="工具方法详情"
      :fields="[{ key: 'code', label: '唯一标识' }, { key: 'name', label: '名称' }, { key: 'description', label: '描述', multiline: true }, { key: 'remark', label: '备注', multiline: true }]"
/>

    <!-- 添加或修改工具方法对话框 -->
    <el-dialog class="kb-standard-dialog"
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
        <template #header>
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
            </span>
        </template>
        <el-form
          ref="methodRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          @submit.prevent
        >
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="唯一标识" prop="code">
                        <el-input v-model="form.code" placeholder="请输入唯一标识" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="名称" prop="name">
                        <el-input v-model="form.name" placeholder="请输入名称" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="描述" prop="description">
                        <el-input
                          v-model="form.description"
                          placeholder="请输入描述"
                          type="textarea"
                          maxlength="512"
                          show-word-limit
                        />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item label="备注" prop="remark">
                        <el-input
                          v-model="form.remark"
                          type="textarea"
                          placeholder="请输入备注"
                          maxlength="512"
                          show-word-limit
                        />
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="cancel">取 消</el-button>
                <el-button type="primary" @click="submitForm" :loading="saving">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="Method">
import KbRecordDetail from '@/views/kb/components/KbRecordDetail.vue';
import { deleteRecords } from '@/views/kb/components/deleteRecords';
const tableRef = ref(null);
const detailRef = ref(null);
const selectedRows = ref([]);
const deleting = ref(false);
const saving = ref(false);
const searchItems = [{ label: '名称', prop: 'name', component: { is: 'input' } }, { label: '唯一标识', prop: 'code', component: { is: 'input' } }];

import '@/views/kb/components/standard.scss';

    import {
        listMethod,
        getMethod,
        delMethod,
        addMethod,
        updateMethod
    } from '@/api/kb/tool/method';

    const { proxy } = getCurrentInstance();

    const methodList = ref([]);

    const props = defineProps({
        toolId: {
            type: Number,
            required: true
        }
    });

    // 列显隐信息
    const columns = ref([
        { key: 0, prop: 'id', label: '编号', hide: false },
        { key: 3, prop: 'code', label: '唯一标识', hide: false },
        { key: 4, prop: 'name', label: '名称', hide: false },
        { key: 5, prop: 'description', label: '描述', hide: false },
        { key: 14, prop: 'remark', label: '备注', hide: false },
        { key: 8, prop: 'createBy', label: '创建人', hide: false },
        { key: 10, prop: 'createTime', label: '创建时间', hide: false },
        { key: 16, prop: 'handle', label: '操作', hide: false }
    ]);

    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.key === key);
        // 如果没有找到对应列配置，默认显示
        if (!column) return true;
        // 与 QtWrap 的列显隐配置保持一致。
        return !column.hide;
    };

    const open = ref(false);
    const openDetail = ref(false);
    const loading = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const total = ref(0);
    const title = ref('');
    const defaultSort = ref({ prop: 'createTime', order: 'descending' });

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            toolId: props.toolId,
            code: null,
            name: null,
            description: null,
            createTime: null,
            orderByColumn: 'createTime',
            isAsc: 'descending'
        },
        rules: {
            code: [{ required: true, message: '标识不能为空', trigger: 'blur' }],
            name: [{ required: true, message: '名称不能为空', trigger: 'blur' }]
            // description: [{ required: true, message: "描述不能为空", trigger: "blur" }],
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    /** 查询工具方法列表 */
    function getList() {
        if (!props.toolId) return;
        loading.value = true;
        listMethod(queryParams.value).then((response) => {
            methodList.value = response.data.rows;
            total.value = response.data.total;
            loading.value = false;
        }).catch(() => { loading.value = false; methodList.value = []; total.value = 0; });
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
            toolId: props.toolId,
            code: null,
            name: null,
            description: null,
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
        proxy.resetForm('methodRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        getList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.value.name = null;
        queryParams.value.code = null;
        handleQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        selectedRows.value = selection;
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 排序触发事件 */
    function handleSortChange({ prop, order }) {
        queryParams.value.orderByColumn = prop;
        queryParams.value.isAsc = order || "descending";
        queryParams.value.pageNum = 1;
        getList();
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '新增工具方法';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const _id = row.id || ids.value;
        getMethod(_id).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改工具方法';
        });
    }

    /** 提交按钮 */
    async function submitForm() {
      if (saving.value) return;
      saving.value = true;
      try {
        await proxy.$refs.methodRef.validate();
        const updating = form.value.id != null;
        await (updating ? updateMethod(form.value) : addMethod(form.value));
        proxy.$modal.msgSuccess(updating ? '修改成功' : '新增成功');
        open.value = false;
        getList();
      } catch { /* Keep the draft for correction. */ }
      finally { saving.value = false; }
    }

    /** 删除按钮操作 */
    async function handleDelete(row) {
      if (deleting.value) return;
      deleting.value = true;
      try {
        await deleteRecords({ rows: row ? [row] : [...selectedRows.value], canDelete: () => true,
          confirm: message => proxy.$modal.confirm(message), remove: ids => delMethod(ids.join(',')),
          notify: message => proxy.$modal.msgWarning(message), noun: '工具方法',
          refresh: () => { proxy.$modal.msgSuccess('删除成功'); tableRef.value?.elTableRef?.clearSelection(); queryParams.value.pageNum = 1; getList(); }
        });
      } catch { /* API errors are handled by the request interceptor. */ }
      finally { deleting.value = false; }
    }

    watch(() => props.toolId, () => { queryParams.value.toolId = props.toolId; queryParams.value.pageNum = 1; getList(); }, { immediate: true });
</script>
