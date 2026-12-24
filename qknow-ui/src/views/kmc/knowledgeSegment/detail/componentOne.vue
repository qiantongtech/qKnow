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
  @file src/views/kmc/knowledgeSegment/detail/componentOne.vue
  @description Implements the kmc knowledgeSegment detail componentOne view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <qt-wrap
      :columns="tableStore.columns"
      :table-ref="tableRef"
      :config="{ fullContent: false, actions: { show: true, table: { search: false } } }"
    >
        <template #actions-data>
            <el-button
              v-hasPermi="['knowledgeSegment:knowledgeSegment:add']"
              type="primary"
              plain
              @click="handleAdd"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
              v-hasPermi="['knowledgeSegment:knowledgeSegment:export']"
              type="warning"
              plain
              @click="handleExport"
              @mousedown="(e) => e.preventDefault()"
            >
                <i class="iconfont-mini icon-download-line mr5"></i>导出
            </el-button>
        </template>
    <qt-table
      ref="tableRef"
      v-bind="tableStore"
     :columns="tableSortColumns"
>
        <template #columns>
        <el-table-column type="selection" width="55" align="center" />
        <el-table-column
          width="60"
          sortable="custom"
          v-if="getColumnVisibility(0)"
          label="编号"
          align="center"
          prop="id"
        />
        <el-table-column
          v-if="getColumnVisibility(7)"
          label="分段内容文本"
          align="center"
          prop="content"
        >
            <template #default="scope">
                {{ scope.row.content || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(9)"
          label="答案内容(如果有)"
          align="center"
          prop="answer"
        >
            <template #default="scope">
                {{ scope.row.answer || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(10)"
          label="内容长度"
          align="center"
          prop="wordCount"
        >
            <template #default="scope">
                {{ scope.row.wordCount || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(12)"
          label="关键词"
          align="center"
          prop="keywords"
        >
            <template #default="scope">
                {{ scope.row.keywords || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(15)"
          label="访问次数"
          align="center"
          prop="hitCount"
        >
            <template #default="scope">
                {{ scope.row.hitCount || '-' }}
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(21)"
          label="分段添加dify状态"
          align="center"
          prop="syncStatus"
        >
            <template #default="scope">
                <qt-dict-tag :options="sync_status" :value="scope.row.syncStatus" />
            </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(28)"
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
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
            <template #default="scope">
                <el-button
                  v-hasPermi="['knowledgeSegment:knowledgeSegment:edit']"
                  link
                  type="primary"
                  icon="Edit"
                  @click="handleUpdate(scope.row)"
                >修改</el-button>
                <el-button
                  v-hasPermi="['knowledgeSegment:knowledgeSegment:remove']"
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleDelete(scope.row)"
                >删除</el-button>
                <el-button
                  v-hasPermi="['knowledgeSegment:knowledgeSegment:edit']"
                  link
                  type="primary"
                  icon="view"
                  @click="handleDetail(scope.row)"
                >详情</el-button>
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

    <!-- 添加或修改文件分段对话框 -->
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
                <el-icon class="icon-text">
                    <info-filled />
                </el-icon>
            </span>
            <button aria-label="el.dialog.close" type="button" class="el-dialog__headerbtn">
                <i
                  class="el-icon el-dialog__close"
                ><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                        <path
                          fill="currentColor"
                          d="M764.288 214.592 512 466.88 259.712 214.592a31.936 31.936 0 0 0-45.12 45.12L466.752 512 214.528 764.224a31.936 31.936 0 1 0 45.12 45.184L512 557.184l252.288 252.288a31.936 31.936 0 0 0 45.12-45.12L557.12 512.064l252.288-252.352a31.936 31.936 0 1 0-45.12-45.184z"
                        ></path></svg></i>
            </button>
        </template>
        <el-form
          ref="knowledgeSegmentRef"
          :model="form"
          :rules="rules"
          label-width="80px"
        >
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="分段内容文本">
                        <qt-rich-text-editor v-model="form.content" :min-height="192" />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item label="答案内容(如果有)" prop="answer">
                        <el-input v-model="form.answer" type="textarea" placeholder="请输入内容" />
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="关键词" prop="keywords">
                        <el-input
                          v-model="form.keywords"
                          type="textarea"
                          placeholder="请输入内容"
                        />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item label="备注" prop="remark">
                        <el-input show-word-limit :maxlength="256" v-model="form.remark" type="textarea" placeholder="请输入备注" />
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="cancel">取 消</el-button>
                <el-button type="primary" @click="submitForm">确 定</el-button>
            </div>
        </template>
    </el-dialog>

    <!-- 文件分段详情对话框 -->
    <el-dialog
      :title="title"
      v-model="openDetail"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      class="qt-record-detail-dialog"
    >
        <template #header="{ close, titleId, titleClass }">
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
                <el-icon class="icon-text">
                    <info-filled />
                </el-icon>
            </span>
            <button aria-label="el.dialog.close" type="button" class="el-dialog__headerbtn">
                <i
                  class="el-icon el-dialog__close"
                ><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024">
                        <path
                          fill="currentColor"
                          d="M764.288 214.592 512 466.88 259.712 214.592a31.936 31.936 0 0 0-45.12 45.12L466.752 512 214.528 764.224a31.936 31.936 0 1 0 45.12 45.184L512 557.184l252.288 252.288a31.936 31.936 0 0 0 45.12-45.12L557.12 512.064l252.288-252.352a31.936 31.936 0 1 0-45.12-45.184z"
                        ></path></svg></i>
            </button>
        </template>
        <el-form ref="knowledgeSegmentRef" :model="form" label-width="80px">
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="分段内容文本">
                        <div v-html="form.content"></div>
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item label="答案内容(如果有)" prop="answer">
                        <div>
                            {{ form.answer }}
                        </div>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="关键词" prop="keywords">
                        <div>
                            {{ form.keywords }}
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
                <el-button auto-insert-space @click="cancel">关闭</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="ComponentOne">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import {
        listKnowledgeSegment,
        getKnowledgeSegment,
        delKnowledgeSegment,
        addKnowledgeSegment,
        updateKnowledgeSegment
    } from '@/api/kmc/knowledgeSegment/knowledgeSegment';

    const { proxy } = getCurrentInstance();
    const { sync_status, segment_type } = proxy.useDict('sync_status', 'segment_type');

    const tableRef = ref(null);

    // 列显隐信息
    const columns = ref([
        { key: 0, label: '编号', visible: true },
        { key: 1, label: '工作空间id', visible: true },
        { key: 2, label: '文件名称', visible: true },
        { key: 3, label: '文件id', visible: true },
        { key: 4, label: 'dify段落id', visible: true },
        { key: 5, label: '位置', visible: true },
        { key: 6, label: 'dify所属文档ID', visible: true },
        { key: 7, label: '分段内容文本', visible: true },
        { key: 8, label: '签名内容文本', visible: true },
        { key: 9, label: '答案内容(如果有)', visible: true },
        { key: 10, label: '内容长度', visible: true },
        { key: 11, label: 'token数量', visible: true },
        { key: 12, label: '关键词', visible: true },
        { key: 13, label: '索引节点ID', visible: true },
        { key: 14, label: '索引节点哈希值', visible: true },
        { key: 15, label: '访问次数', visible: true },
        { key: 16, label: '启用状态', visible: true },
        { key: 17, label: '状态', visible: true },
        { key: 18, label: '完成时间戳', visible: true },
        { key: 19, label: '错误信息', visible: true },
        { key: 20, label: '子模块', visible: true },
        { key: 21, label: '分段添加dify状态', visible: true },
        { key: 22, label: '分段类型', visible: true },
        { key: 23, label: '父级id', visible: true },
        { key: 24, label: '是否有效', visible: true },
        { key: 25, label: '删除标志', visible: true },
        { key: 26, label: '创建人', visible: true },
        { key: 27, label: '创建人id', visible: true },
        { key: 28, label: '创建时间', visible: true },
        { key: 29, label: '更新人', visible: true },
        { key: 30, label: '更新人id', visible: true },
        { key: 31, label: '更新时间', visible: true },
        { key: 32, label: '备注', visible: true }
    ]);

    columns.value.forEach((column) => {
        column.prop = `column-${column.key}`;
        column.hide = false;
    });

    function getColumnVisibility(key) {
        const column = columns.value.find((item) => item.key === key);
        return column ? !column.hide : true;
    }

    const open = ref(false);
    const openDetail = ref(false);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');

    const data = reactive({
        knowledgeSegmentDetail: {},
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            content: null,
            syncStatus: null
        },
        rules: {
            workspaceId: [{ required: true, message: '工作空间id不能为空', trigger: 'blur' }],
            documentName: [{ required: true, message: '文件名称不能为空', trigger: 'blur' }],
            documentId: [{ required: true, message: '文件id不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, knowledgeSegmentDetail, rules } = toRefs(data);

    const tableStore = reactive({
        config: {
            sort: { prop: 'orderByColumn', order: 'isAsc' },
            table: {
                stripe: true,
                height: '374px',
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns: columns.value.filter((column) => [0, 7, 9, 10, 12, 15, 21, 28].includes(column.key)),
        func: (params) => listKnowledgeSegment(params).then((response) => ({
            data: { rows: response.data.rows, total: response.data.total }
        })),
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncTableParams,
            onPageSizeChange: syncTableParams,
            onSortChange: syncTableParams
        }
    });

    function syncTableParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    /** 查询文件分段列表 */
    function getList() {
        tableRef.value?.getList();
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
            documentName: null,
            documentId: null,
            qmSegmentId: null,
            position: null,
            qmDocumentId: null,
            content: null,
            signContent: null,
            answer: null,
            wordCount: null,
            tokens: null,
            keywords: null,
            indexNodeId: null,
            indexNodeHash: null,
            hitCount: null,
            enabled: null,
            status: null,
            completedAt: null,
            error: null,
            childChunks: null,
            syncStatus: null,
            segmentType: null,
            parentId: null,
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
        proxy.resetForm('knowledgeSegmentRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        handleQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        open.value = true;
        title.value = '添加文件分段';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const _id = row.id || ids.value;
        getKnowledgeSegment(_id).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改文件分段';
        });
    }

    /** 详情按钮操作 */
    function handleDetail(row) {
        reset();
        const _id = row.id || ids.value;
        getKnowledgeSegment(_id).then((response) => {
            form.value = response.data;
            openDetail.value = true;
            title.value = '文件分段详情';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['knowledgeSegmentRef'].validate((valid) => {
            if (valid) {
                if (form.value.id != null) {
                    updateKnowledgeSegment(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('修改成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                } else {
                    addKnowledgeSegment(form.value)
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
            .confirm('是否确认删除文件分段编号为"' + _ids + '"的数据项？')
            .then(function () {
                return delKnowledgeSegment(_ids);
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
            'kmc/knowledgeSegment/export',
            {
                ...queryParams.value
            },
            `knowledgeSegment_${new Date().getTime()}.xlsx`
        );
    }

// 排序列顺序与实际显示的自定义列一致。
const tableSortColumns = computed(() => [
  {},
  ...(getColumnVisibility(0) ? [{ prop: "id" }] : []),
  ...(getColumnVisibility(7) ? [{ prop: "content" }] : []),
  ...(getColumnVisibility(9) ? [{ prop: "answer" }] : []),
  ...(getColumnVisibility(10) ? [{ prop: "wordCount" }] : []),
  ...(getColumnVisibility(12) ? [{ prop: "keywords" }] : []),
  ...(getColumnVisibility(15) ? [{ prop: "hitCount" }] : []),
  ...(getColumnVisibility(21) ? [{ prop: "syncStatus" }] : []),
  ...(getColumnVisibility(28) ? [{ prop: "createTime" }] : []),
  {}
]);
</script>

<style scoped>
.icon-text {
  color: #909399;
  font-size: 16px;
}
</style>
