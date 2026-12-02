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
    <el-dialog
        title="文件分段-单选"
        v-model="visible"
        width="1200px"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
        @close="cancel"
    >
        <el-form
            class="btn-style"
            :model="queryParams"
            ref="queryRef"
            :inline="true"
            v-show="showSearch"
            label-width="68px"
        >
            <el-form-item label="分段添加dify状态" prop="syncStatus">
                <el-select
                    style="width: 240px"
                    v-model="queryParams.syncStatus"
                    placeholder="请选择分段添加dify状态"
                    clearable
                >
                    <el-option
                        v-for="dict in sync_status"
                        :key="dict.value"
                        :label="dict.label"
                        :value="dict.value"
                    />
                </el-select>
            </el-form-item>
            <el-form-item>
                <el-button
                    plain
                    type="primary"
                    @click="handleQuery"
                    @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
                </el-button>
                <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                    <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
                </el-button>
            </el-form-item>
        </el-form>

        <el-table
            ref="tableRef"
            stripe
            height="300px"
            v-loading="loading"
            :data="dataList"
            highlight-current-row
            row-key="id"
            @current-change="handleCurrentChange"
        >
            <el-table-column label="ID" align="center" prop="id" />
            <el-table-column label="分段内容文本" align="center" prop="content">
                <template #default="scope">
                    {{ scope.row.content || '-' }}
                </template>
            </el-table-column>
            <el-table-column label="答案内容(如果有)" align="center" prop="answer">
                <template #default="scope">
                    {{ scope.row.answer || '-' }}
                </template>
            </el-table-column>
            <el-table-column label="内容长度" align="center" prop="wordCount">
                <template #default="scope">
                    {{ scope.row.wordCount || '-' }}
                </template>
            </el-table-column>
            <el-table-column label="关键词" align="center" prop="keywords">
                <template #default="scope">
                    {{ scope.row.keywords || '-' }}
                </template>
            </el-table-column>
            <el-table-column label="访问次数" align="center" prop="hitCount">
                <template #default="scope">
                    {{ scope.row.hitCount || '-' }}
                </template>
            </el-table-column>
            <el-table-column label="分段添加dify状态" align="center" prop="syncStatus">
                <template #default="scope">
                    <dict-tag :options="sync_status" :value="scope.row.syncStatus" />
                </template>
            </el-table-column>
            <el-table-column label="创建时间" align="center" prop="createTime" width="180">
                <template #default="scope">
                    <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d}') }}</span>
                </template>
            </el-table-column>
        </el-table>

        <pagination
            v-show="total > 0"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"
        />

        <template #footer>
            <div class="dialog-footer">
                <el-button size="mini" @click="cancel">取 消</el-button>
                <el-button type="primary" size="mini" @click="confirm"> 确 定 </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="KnowledgeSegmentSingle">
    import { listKnowledgeSegment } from '@/api/kmc/knowledgeSegment/knowledgeSegment';
    import { ref } from 'vue';
    const { proxy } = getCurrentInstance();

    const { sync_status, segment_type } = proxy.useDict('sync_status', 'segment_type');

    const dataList = ref([]);
    const loading = ref(true);
    const showSearch = ref(true);
    const total = ref(0);
    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            content: null,
            syncStatus: null
        }
    });
    const { queryParams, form } = toRefs(data);

    // -------------------------------------------
    const visible = ref(false);
    // 定义单选数据
    const single = ref();
    // 当前界面table
    const tableRef = ref();

    const emit = defineEmits(['open', 'confirm', 'cancel']);

    /** 单选选中事件 */
    function handleCurrentChange(selection) {
        if (selection) {
            single.value = selection;
        }
    }

    /**
     * 设置当前行
     * @param {Object} row 行对象
     * @returns 更改选中对象
     */
    function setCurrentRow(row) {
        if (row) {
            let data = dataList.value.filter((item) => item.id == row.id);
            tableRef.value?.setCurrentRow(data[0]);
        }
    }

    /**
     * 打开选择框
     * @param {Array} val 选中的对象数组
     */
    function open(val) {
        visible.value = true;
        single.value = val;
        resetQuery();
        getList();
    }

    /**
     * 取消按钮
     * @description 取消按钮时，重置所有状态
     */
    function cancel() {
        queryParams.value.pageNum = 1;
        proxy.resetForm('queryRef');
        visible.value = false;
    }

    /**
     * 确定按钮
     * @description 确定按钮时，emit confirm 事件，以便父组件接收到选中的数据
     */
    function confirm() {
        if (!single.value) {
            proxy.$modal.msgWarning('请选择数据！');
            return;
        }
        emit('confirm', single.value);
        visible.value = false;
    }

    /** 查询字典类型列表 */
    function getList() {
        loading.value = true;
        listKnowledgeSegment(proxy.addDateRange(queryParams.value, daterangeCreateTime.value)).then(
            async (response) => {
                dataList.value = response.data.rows;
                total.value = response.data.total;
                loading.value = false;
                // 初始化及分页切换选中逻辑
                await nextTick();
                setCurrentRow(single.value);
            }
        );
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        getList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        proxy.resetForm('queryRef');
        queryParams.value.pageNum = 1;
        handleQuery();
    }

    defineExpose({ open });
</script>
