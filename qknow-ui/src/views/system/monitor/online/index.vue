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
        <qt-wrap
          :config="{
            layout: 'qknow',
            fullContent: false,
            searchClass: 'pagecont-top',
            contentClass: 'pagecont-bottom',
            actions: { show: false }
          }"
        >
            <template #search>
                <qt-search-bar
                  ref="searchRef"
                  :config="{ layout: 'qknow', form: { class: 'btn-style', labelWidth: '68px' } }"
                  :params="queryParams"
                  @query="handleQuery"
                  @reset="resetQuery"
                >
                    <template #fields>
                <el-form-item label="登录地址" prop="ipaddr">
                    <el-input
                      v-model="queryParams.ipaddr"
                      placeholder="请输入登录地址"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="用户名称" prop="userName">
                    <el-input
                      v-model="queryParams.userName"
                      placeholder="请输入用户名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <qt-table
              ref="tableRef"
              :data="visibleOnlineList"
              :loading="loading"
              :total="total"
              :refresh="getList"
              v-model:page="pageNum"
              v-model:limit="pageSize"
              :config="{ pagination: { showWhenEmpty: false }, table: { stripe: true } }"
              @pagination="getList"
            >
                <template #columns>
                <el-table-column
                  label="序号"
                  width="80"
                  type="index"
                  align="center"
                >
                    <template #default="scope">
                        <span>{{ (pageNum - 1) * pageSize + scope.$index + 1 }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  label="会话编号"
                  align="center"
                  prop="tokenId"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="登录名称"
                  align="center"
                  prop="userName"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="所属部门"
                  align="center"
                  prop="deptName"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="主机"
                  align="center"
                  prop="ipaddr"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="登录地点"
                  align="center"
                  prop="loginLocation"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="操作系统"
                  align="center"
                  prop="os"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="浏览器"
                  align="center"
                  prop="browser"
                  :show-overflow-tooltip="true"
                />
                <el-table-column
                  label="登录时间"
                  align="center"
                  prop="loginTime"
                  width="180"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.loginTime) }}</span>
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
                          type="danger"
                          v-hasPermi="['monitor:online:forceLogout']"
                          @click="handleForceLogout(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                            强退</el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>
    </div>
</template>

<script setup name="Online">
    import { forceLogout, list as initData } from '@/api/system/monitor/online.js';

    const { proxy } = getCurrentInstance();

    const onlineList = ref([]);
    const visibleOnlineList = computed(() =>
        onlineList.value.slice((pageNum.value - 1) * pageSize.value, pageNum.value * pageSize.value)
    );
    const loading = ref(true);
    const total = ref(0);
    const pageNum = ref(1);
    const pageSize = ref(10);
    const tableRef = ref(null);
    const searchRef = ref(null);

    const queryParams = ref({
        ipaddr: undefined,
        userName: undefined
    });

    /** 查询登录日志列表 */
    function getList() {
        loading.value = true;
        initData(queryParams.value).then((response) => {
            onlineList.value = response.rows;
            total.value = response.total;
            loading.value = false;
        });
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        pageNum.value = 1;
        getList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        searchRef.value?.resetFields();
        handleQuery();
    }

    /** 强退按钮操作 */
    function handleForceLogout(row) {
        proxy.$modal
            .confirm('是否确认强退名称为"' + row.userName + '"的用户?')
            .then(function () {
                return forceLogout(row.tokenId);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    getList();
</script>
