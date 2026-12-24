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
  @file src/views/system/system/message/index.vue
  @description Implements the system system message index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div class="app-container">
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
                <el-form-item label="消息类型" prop="category">
                    <el-select
                      v-model="queryParams.category"
                      placeholder="消息类型"
                      clearable
                      class="el-form-input-width"
                    >
                        <el-option
                          v-for="dict in message_category"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                    </el-select>
                </el-form-item>

                <el-form-item label="创建时间">
                    <el-date-picker
                      v-model="queryParams.dateRange"
                      value-format="YYYY-MM-DD"
                      type="daterange"
                      range-separator="-"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      class="el-form-input-width"
                    ></el-date-picker>
                </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button plain @click="readAllMsg">
                    <i class="iconfont-mini icon-a-zu22378 mr5"></i>全部设为已读
                </el-button>
            </template>
            <qt-table
              ref="tableRef"
              v-bind="tableStore"
            >
                <template #columns="{ isColumnVisible }">
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'title')"
                  key="title"
                  label="消息标题"
                  align="center"
                  prop="title"
                />
                <el-table-column
                  key="category"
                  label="消息类型"
                  align="center"
                  v-if="isColumnVisible(tableStore.columns, 'category')"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="message_category" :value="scope.row.category" />
                    </template>
                </el-table-column>
                <el-table-column
                  key="hasRead"
                  label="是否已读"
                  align="center"
                  v-if="isColumnVisible(tableStore.columns, 'hasRead')"
                >
                    <template #default="scope">
                        <el-tag :type="scope.row.hasRead ? 'success' : 'danger'">
                            {{ scope.row.hasRead ? '已读' : '未读' }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'content')"
                  key="content"
                  label="消息内容"
                  align="center"
                  prop="content"
                />

                <el-table-column
                  min-width="150"
                  sortable="custom"
                  v-if="isColumnVisible(tableStore.columns, 'createTime')"
                  key="createTime"
                  label="创建时间"
                  align="center"
                  prop="createTime"
                  :formatter="row => parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}') || '-'"
                />

                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'actions')"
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
                          icon="View"
                          @click="handleView(scope.row)"
                        >
                            详情
                        </el-button>
                        <el-button
                          link
                          type="danger"
                          icon="Delete"
                          @click="deleteMsg(scope.row.id)"
                        >
                            删除
                        </el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <el-dialog
          title="消息详情"
          v-model="openView"
          width="1000px"
          draggable
          destroy-on-close
          class="qt-record-detail-dialog"
        >
            <el-form label-width="100px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="消息标题：">
                            <div class="form-value-ifon">
                                {{ viewData.title }}
                            </div>
                        </el-form-item>
                    </el-col>

                    <el-col :span="12">
                        <el-form-item label="类型：">
                            <qt-dict-tag :options="message_category" :value="viewData.category" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="是否已读：">
                            <el-tag
                                v-if="viewData.hasRead != null && viewData.hasRead !== ''"
                                :type="viewData.hasRead ? 'success' : 'danger'"
                            >
                                {{ viewData.hasRead ? '已读' : '未读' }}
                            </el-tag>
                            <span v-else>-</span>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="消息内容：">
                            <div class="form-value-ifon">
                                {{ viewData.content }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item label="创建时间：">
                            <div class="form-value-ifon">
                                {{ parseTime(viewData.createTime, '{y}-{m}-{d} {h}:{i}') || '-' }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button auto-insert-space @click="openView = false">关闭</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Message">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { getCurrentInstance, ref } from 'vue';

import useUserStore from '@/store/system/user';
import {
        listMessage,
        delMessage,
        readAll,
        updateMessage
    } from '@/api/system/system/message/message';

    const openView = ref(false);
    const viewData = ref({});
    const userStore = useUserStore();
    const queryParams = ref({
        dateRange: [],
        pageNum: 1,
        pageSize: 10,
        receiverId: userStore.userId
    });
    const msgList = ref([]);
    const tableRef = ref(null);
    const { proxy } = getCurrentInstance();
    const { message_category } = proxy.useDict('message_category');

    const tableStore = reactive({
        config: { sort: true, table: { stripe: true } },
        columns: [
            { prop: 'title', label: '消息标题' },
            { prop: 'category', label: '消息类型', slot: 'category' },
            { prop: 'hasRead', label: '是否已读', slot: 'hasRead' },
            { prop: 'content', label: '消息内容' },
            { prop: 'createTime', sortable: 'custom', label: '创建时间' },
            { prop: 'actions', label: '操作', width: 240, minWidth: 240 }
        ],
        func: (params) => {
            const { dateRange, ...query } = params;
            const requestParams = {
                orderByColumn: query.orderByColumn,
                isAsc: query.isAsc,
                category: query.category,
                receiverId: userStore.userId,
                pageNum: query.pageNum,
                pageSize: query.pageSize
            };
            if (dateRange?.length > 0) {
                requestParams.startTime = dateRange[0];
                requestParams.endTime = dateRange[1];
            }
            return listMessage(requestParams).then((response) => ({ data: response.data }));
        },
        params: useQtTableParams(() => queryParams.value),
        events: {
            onDataLoaded: (rows) => {
                msgList.value = rows;
            }
        }
    });

    const handleQuery = () => {
        tableRef.value?.resetQuery();
    };

    const resetQuery = () => {
        queryParams.value.dateRange = [];
        queryParams.value.category = undefined;
        queryParams.value.receiverId = userStore.userId;
        tableRef.value?.resetQuery();
    };

    const handleView = (e) => {
        e.hasRead = '1';
        e.delFlag = 1;
        updateMessage(e);
        const message = msgList.value.find((item) => item.id === e.id);
        if (message) message.hasRead = '1';
        openView.value = true;
        viewData.value = e;
    };

    /** 全部已读 */
    function readAllMsg() {
        ElMessageBox.confirm('确定全部设为已读吗？')
            .then(() => {
                return readAll();
            })
            .then((res) => {
                console.log('------设置为已读----', res);
                tableRef.value?.getList();
                ElMessage.success('操作成功');
            })
            .catch(() => {});
    }
    /** 删除 */
    function deleteMsg(id) {
        ElMessageBox.confirm('确定删除改条消息吗？')
            .then(() => {
                return delMessage(id);
            })
            .then(() => {
                tableRef.value?.getList();
                ElMessage.success('操作成功');
            })
            .catch(() => {});
    }

    // /**
    //  * 修改状态为已读
    //  * @param id
    //  */
    // function updateMsg(row) {
    //     row.hasRead = '1'
    //     updateMessage(row);
    // }
</script>
