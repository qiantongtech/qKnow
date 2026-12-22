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
  @file src/views/system/system/role/authUser.vue
  @description Implements the system system role authUser view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
        >
            <template #search>
                <qt-search-bar
                  ref="searchRef"
                  :config="{ form: { class: 'btn-style' } }"
                  :params="queryParams"
                  @query="handleQuery"
                  @reset="resetQuery"
                >
                    <template #fields>
                <el-form-item label="用户名称" prop="userName">
                    <el-input
                      v-model="queryParams.userName"
                      placeholder="请输入用户名称"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item label="手机号码" prop="phonenumber">
                    <el-input
                      v-model="queryParams.phonenumber"
                      placeholder="请输入手机号码"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['system:role:add']"
                  type="primary"
                  plain
                  icon="Plus"
                  @click="openSelectUser"
                >添加用户</el-button>
                <el-button
                  v-hasPermi="['system:role:remove']"
                  type="danger"
                  plain
                  icon="CircleClose"
                  :disabled="multiple"
                  @click="cancelAuthUserAll"
                >批量取消授权</el-button>
                <el-button
                  type="warning"
                  plain
                  icon="Close"
                  @click="handleClose"
                >关闭</el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #columns="{ isColumnVisible }">
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column
                  label="用户名称"
                  prop="userName"
                  :show-overflow-tooltip="true"
                  v-if="isColumnVisible(tableStore.columns, 'userName')"
                />
                <el-table-column
                  label="用户昵称"
                  prop="nickName"
                  :show-overflow-tooltip="true"
                  v-if="isColumnVisible(tableStore.columns, 'nickName')"
                />
                <el-table-column
                  label="邮箱"
                  prop="email"
                  :show-overflow-tooltip="true"
                  v-if="isColumnVisible(tableStore.columns, 'email')"
                />
                <el-table-column
                  label="手机"
                  prop="phonenumber"
                  :show-overflow-tooltip="true"
                  v-if="isColumnVisible(tableStore.columns, 'phonenumber')"
                />
                <el-table-column
                  label="状态"
                  align="center"
                  prop="status"
                  v-if="isColumnVisible(tableStore.columns, 'status')"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_normal_disable" :value="scope.row.status" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'createTime')"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  width="180"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime) }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  label="操作"
                  align="center"
                  class-name="small-padding fixed-width"
                  v-if="isColumnVisible(tableStore.columns, 'actions')"
                >
                    <template #default="scope">
                        <el-button
                          v-hasPermi="['system:role:remove']"
                          link
                          type="primary"
                          icon="CircleClose"
                          @click="cancelAuthUser(scope.row)"
                        >取消授权</el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>
        <select-user ref="selectRef" :roleId="queryParams.roleId" @ok="handleQuery" />
    </div>
</template>

<script setup name="AuthUser">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import selectUser from './selectUser.vue';
import {
        allocatedUserList,
        authUserCancel,
        authUserCancelAll
    } from '@/api/system/system/role.js';

    const route = useRoute();
    const { proxy } = getCurrentInstance();
    const { sys_normal_disable } = proxy.useDict('sys_normal_disable');

    const multiple = ref(true);
    const userIds = ref([]);
    const tableRef = ref(null);
    const searchRef = ref(null);

    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        roleId: route.params.roleId,
        userName: undefined,
        phonenumber: undefined
    });

    const tableStore = reactive({
        columns: [
            { prop: 'userName', label: '用户名称', hide: false },
            { prop: 'nickName', label: '用户昵称', hide: false },
            { prop: 'email', label: '邮箱', hide: false },
            { prop: 'phonenumber', label: '手机', hide: false },
            { prop: 'status', label: '状态', hide: false },
            { prop: 'createTime', label: '创建时间', hide: false },
            { prop: 'actions', label: '操作', hide: false }
        ],
        config: {
            sort: false,
            pagination: { showWhenEmpty: true },
            table: {
                stripe: true,
                onSelectionChange: handleSelectionChange
            }
        },
        func: requestAllocatedUserList,
        params: useQtTableParams(() => queryParams),
        events: {
            onPageCurrentChange: syncPaginationParams,
            onPageSizeChange: syncPaginationParams
        }
    });

    function requestAllocatedUserList(params) {
        return allocatedUserList(params).then((response) => ({
            data: { rows: response.rows, total: response.total }
        }));
    }

    function getList() {
        tableRef.value?.getList();
    }

    function syncPaginationParams(params) {
        queryParams.pageNum = params.pageNum;
        queryParams.pageSize = params.pageSize;
    }

    /** 返回按钮 */
    function handleClose() {
        const obj = { path: '/system/role' };
        proxy.$tab.closeOpenPage(obj);
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        searchRef.value?.resetFields();
        tableRef.value?.resetQuery();
    }

    /** 多选框选中数据 */
    function handleSelectionChange(selection) {
        userIds.value = selection.map((item) => item.userId);
        multiple.value = !selection.length;
    }

    /** 打开授权用户表弹窗 */
    function openSelectUser() {
        proxy.$refs['selectRef'].show();
    }

    /** 取消授权按钮操作 */
    function cancelAuthUser(row) {
        proxy.$modal
            .confirm('确认要取消该用户"' + row.userName + '"角色吗？')
            .then(function () {
                return authUserCancel({ userId: row.userId, roleId: queryParams.roleId });
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('取消授权成功');
            })
            .catch(() => {});
    }

    /** 批量取消授权按钮操作 */
    function cancelAuthUserAll(row) {
        const roleId = queryParams.roleId;
        const uIds = userIds.value.join(',');
        proxy.$modal
            .confirm('是否取消选中用户授权数据项?')
            .then(function () {
                return authUserCancelAll({ roleId: roleId, userIds: uIds });
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('取消授权成功');
            })
            .catch(() => {});
    }

</script>
