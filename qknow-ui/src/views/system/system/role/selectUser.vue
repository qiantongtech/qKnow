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
  @file src/views/system/system/role/selectUser.vue
  @description Implements the system system role selectUser view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <!-- 授权用户 -->
    <el-dialog
      title="选择用户"
      v-model="visible"
      width="800px"
      style="max-width: calc(100% - 32px)"
      top="5vh"
      append-to-body
    >
        <qt-wrap
          :table-ref="tableRef"
          :columns="tableStore.columns"
          :config="{
            searchShadow: false,
            searchPadding: false
          }"
        >
            <template #search>
                <qt-search-bar
                  v-bind="searchStore"
                  :config="{ form: { class: 'btn-style' } }"
                  :params="queryParams"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <qt-table v-bind="tableStore" ref="tableRef" />
        </qt-wrap>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="visible = false">取 消</el-button>
                <el-button type="primary" @click="handleSelectUser">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="SelectUser">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { authUserSelectAll, unallocatedUserList } from '@/api/system/system/role.js';

    const props = defineProps({
        roleId: {
            type: [Number, String],
            default: undefined
        }
    });

    const { proxy } = getCurrentInstance();
    const visible = ref(false);
    const userIds = ref([]);
    const tableRef = ref(null);

    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        roleId: undefined,
        userName: undefined,
        phonenumber: undefined
    });
    const searchStore = reactive({
        items: [
            {
                label: '用户名称',
                prop: 'userName',
                component: { is: 'input', placeholder: '请输入用户名称', style: { width: '180px' } }
            },
            {
                label: '手机号码',
                prop: 'phonenumber',
                component: { is: 'input', placeholder: '请输入手机号码', style: { width: '180px' } }
            }
        ]
    });
    const tableStore = reactive({
        config: {
            initResquest: false,
            sort: false,
            table: {
                height: '260px',
                onRowClick: clickRow,
                onSelectionChange: handleSelectionChange
            }
        },
        columns: [
            { type: 'selection', width: 55, minWidth: 55 },
            { label: '用户名称', prop: 'userName', showOverflowTooltip: true },
            { label: '用户昵称', prop: 'nickName', showOverflowTooltip: true },
            { label: '邮箱', prop: 'email', showOverflowTooltip: true },
            { label: '手机', prop: 'phonenumber', showOverflowTooltip: true },
            { label: '状态', prop: 'status', dict: 'sys_normal_disable' },
            {
                label: '创建时间',
                prop: 'createTime',
                width: 180,
                minWidth: 180,
                date: '{y}-{m}-{d} {h}:{i}:{s}'
            }
        ],
        func: requestUserList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    // 显示弹框
    function show() {
        queryParams.roleId = props.roleId;
        visible.value = true;
        nextTick(() => tableRef.value?.resetQuery());
    }

    /**选择行 */
    function clickRow(row) {
        tableRef.value?.elTableRef?.toggleRowSelection(row);
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        userIds.value = selection.map((item) => item.userId);
    }

    // 查询表数据
    function requestUserList(params) {
        return unallocatedUserList(params).then((res) => ({
            data: { rows: res.rows, total: res.total }
        }));
    }

    function syncPaginationParams(params) {
        queryParams.pageNum = params.pageNum;
        queryParams.pageSize = params.pageSize;
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        queryParams.userName = undefined;
        queryParams.phonenumber = undefined;
        queryParams.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    const emit = defineEmits(['ok']);
    /** 选择授权用户操作 */
    function handleSelectUser() {
        const roleId = queryParams.roleId;
        const uIds = userIds.value.join(',');
        if (uIds == '') {
            proxy.$modal.msgError('请选择要分配的用户');
            return;
        }
        authUserSelectAll({ roleId: roleId, userIds: uIds }).then((res) => {
            proxy.$modal.msgSuccess(res.msg);
            visible.value = false;
            emit('ok');
        });
    }

    defineExpose({
        show
    });
</script>
