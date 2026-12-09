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
    <div ref="app-container" class="app-container">
        <div v-show="showSearch" class="pagecont-top">
            <el-form
              v-show="showSearch"
              :model="queryParams"
              ref="queryRef"
              :inline="true"
              class="btn-style"
            >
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
                <el-form-item>
                    <el-button type="primary" icon="Search" @click="handleQuery">查询</el-button>
                    <el-button icon="Refresh" @click="resetQuery">重置</el-button>
                </el-form-item>
            </el-form>
        </div>

        <div class="pagecont-bottom">
            <div class="justify-between mb15">
                <el-row :gutter="10" class="btn-style">
                    <el-col :span="1.5">
                        <el-button
                          type="primary"
                          plain
                          icon="Plus"
                          v-hasPermi="['system:role:add']"
                          @click="openSelectUser"
                        >添加用户</el-button>
                    </el-col>
                    <el-col :span="1.5">
                        <el-button
                          type="danger"
                          plain
                          icon="CircleClose"
                          :disabled="multiple"
                          v-hasPermi="['system:role:remove']"
                          @click="cancelAuthUserAll"
                        >批量取消授权</el-button>
                    </el-col>
                    <el-col :span="1.5">
                        <el-button
                          type="warning"
                          plain
                          icon="Close"
                          @click="handleClose"
                        >关闭</el-button>
                    </el-col>
                </el-row>
                <qt-right-toolbar
                  v-model:showSearch="showSearch"
                  @queryTable="getList"
                ></qt-right-toolbar>
            </div>

            <el-table
              stripe
              v-loading="loading"
              :data="userList"
              @selection-change="handleSelectionChange"
            >
                <el-table-column type="selection" width="55" align="center" />
                <el-table-column label="用户名称" prop="userName" :show-overflow-tooltip="true" />
                <el-table-column label="用户昵称" prop="nickName" :show-overflow-tooltip="true" />
                <el-table-column label="邮箱" prop="email" :show-overflow-tooltip="true" />
                <el-table-column label="手机" prop="phonenumber" :show-overflow-tooltip="true" />
                <el-table-column label="状态" align="center" prop="status">
                    <template #default="scope">
                        <qt-dict-tag :options="sys_normal_disable" :value="scope.row.status" />
                    </template>
                </el-table-column>
                <el-table-column
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  width="180"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime) }}</span>
                    </template>
                </el-table-column>
                <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
                    <template #default="scope">
                        <el-button
                          link
                          type="primary"
                          icon="CircleClose"
                          v-hasPermi="['system:role:remove']"
                          @click="cancelAuthUser(scope.row)"
                        >取消授权</el-button>
                    </template>
                </el-table-column>
            </el-table>

            <qt-pagination
              :total="total"
              v-model:page="queryParams.pageNum"
              v-model:limit="queryParams.pageSize"
              @pagination="getList"
            />
        </div>
        <select-user ref="selectRef" :roleId="queryParams.roleId" @ok="handleQuery" />
    </div>
</template>

<script setup name="AuthUser">
    import selectUser from './selectUser.vue';
    import {
        allocatedUserList,
        authUserCancel,
        authUserCancelAll
    } from '@/api/system/system/role.js';

    const route = useRoute();
    const { proxy } = getCurrentInstance();
    const { sys_normal_disable } = proxy.useDict('sys_normal_disable');

    const userList = ref([]);
    const loading = ref(true);
    const showSearch = ref(true);
    const multiple = ref(true);
    const total = ref(0);
    const userIds = ref([]);

    const queryParams = reactive({
        pageNum: 1,
        pageSize: 10,
        roleId: route.params.roleId,
        userName: undefined,
        phonenumber: undefined
    });

    /** 查询授权用户列表 */
    function getList() {
        loading.value = true;
        allocatedUserList(queryParams).then((response) => {
            userList.value = response.rows;
            total.value = response.total;
            loading.value = false;
        });
    }

    /** 返回按钮 */
    function handleClose() {
        const obj = { path: '/system/role' };
        proxy.$tab.closeOpenPage(obj);
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.pageNum = 1;
        getList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        proxy.resetForm('queryRef');
        handleQuery();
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

    getList();
</script>
