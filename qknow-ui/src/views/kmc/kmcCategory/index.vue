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
  @file src/views/kmc/kmcCategory/index.vue
  @description Implements the kmc kmcCategory index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-guide-tip tip-id="kmc/kmcCategory.list" />
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="{ fullContent: true }"
        >
            <template #search>
                <qt-search-bar
                  :items="searchStore.items"
                  :params="queryParams"
                  :config="{ form: { class: 'btn-style' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>

            <template #actions-data>
                <el-button
                  v-hasPermi="['kmc:kmcCategory:kmcCategory:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                  @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
                <el-button
                  type="primary"
                  plain
                  @click="toggleExpandAll"
                  class="toggle-expand-all"
                >
                    <qt-svg-icon v-if="isExpandAll" icon-class="toggle" />
                    <qt-svg-icon v-else icon-class="expand" />
                    <span>{{ isExpandAll ? '折叠' : '展开' }}</span>
                </el-button>
            </template>
            <qt-table v-bind="tableStore" ref="tableRef">
                <template #operation="{ row }">
                    <el-button
                      v-hasPermi="['kmc:kmcCategory:kmcCategory:add']"
                      link
                      type="primary"
                      icon="Plus"
                      @click="handleAdd(row)"
                    >新增</el-button>
                    <el-button
                      v-hasPermi="['kmc:kmcCategory:kmcCategory:edit']"
                      link
                      type="primary"
                      icon="Edit"
                      @click="handleUpdate(row)"
                    >修改</el-button>
                    <el-button
                      v-hasPermi="['kmc:kmcCategory:kmcCategory:remove']"
                      link
                      type="danger"
                      icon="Delete"
                      @click="handleDelete(row)"
                    >删除</el-button>
                </template>
                <template #empty>
                    <div class="empty-bg">
                        <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
                        <p>暂无记录</p>
                    </div>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 添加或修改知识分类对话框 -->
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
                </span>
            </template>
            <el-form
              ref="kmcCategoryRef"
              :model="form"
              :rules="rules"
              label-width="80px"
              @submit.prevent
            >
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="知识库" prop="knowledgeBaseId">
                            <el-select
                              v-model="form.knowledgeBaseId"
                              :filterable="true"
                              disabled
                              @change="handleQueryAdd"
                              class="select-size"
                            >
                                <el-option
                                  v-for="dict in knowledgeBaseList"
                                  :key="dict.id"
                                  :label="dict.name"
                                  :value="dict.id"
                                />
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row v-if="result" :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="上级类型" prop="parentId">
                            <el-tree-select
                              v-model="form.parentId"
                              :data="categoryOptions"
                              :props="{ value: 'id', label: 'name', children: 'children' }"
                              value-key="id"
                              placeholder="选择上级类型"
                              check-strictly
                              clearable
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="分类名称" prop="name">
                            <el-input v-model="form.name" placeholder="请输入分类名称" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="显示顺序" prop="orderNum">
                            <el-input-number
                              v-model="form.orderNum"
                              placeholder="请输入显示顺序"
                              controls-position="right"
                              :min="0"
                              class="select-size"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="备注" prop="remark">
                            <el-input
                              v-model="form.remark"
                              type="textarea"
                              placeholder="请输入备注"
                              maxlength="256"
                              show-word-limit
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="mini" @click="cancel">取 消</el-button>
                    <el-button type="primary" size="mini" @click="submitForm">确 定</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 知识分类详情对话框 -->
        <el-dialog
          :title="title"
          v-model="openDetail"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
        >
            <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
            </template>
            <el-form ref="kmcCategoryRef" :model="form" label-width="80px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="工作区id" prop="workspaceId">
                            <div>
                                {{ form.workspaceId }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="父级id" prop="parentId">
                            <div>
                                {{ form.parentId }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="分类名称" prop="name">
                            <div>
                                {{ form.name }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="显示顺序" prop="orderNum">
                            <div>
                                {{ form.orderNum }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="更新人id" prop="updaterId">
                            <div>
                                {{ form.updaterId }}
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
                    <el-button size="mini" @click="cancel">关 闭</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 用户导入对话框 -->
        <el-dialog
          :title="upload.title"
          v-model="upload.open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-upload
              ref="uploadRef"
              :limit="1"
              accept=".xlsx, .xls"
              :headers="upload.headers"
              :action="upload.url + '?updateSupport=' + upload.updateSupport"
              :disabled="upload.isUploading"
              :on-progress="handleFileUploadProgress"
              :on-success="handleFileSuccess"
              :auto-upload="false"
              drag
            >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <template #tip>
                    <div class="el-upload__tip text-center">
                        <div class="el-upload__tip">
                            <el-checkbox
                              v-model="upload.updateSupport"
                            />是否更新已经存在的知识分类数据
                        </div>
                        <span>仅允许导入xls、xlsx格式文件。</span>
                        <el-link
                          type="primary"
                          :underline="false"
                          @click="importTemplate"
                          class="link-text"
                        >下载模板</el-link>
                    </div>
                </template>
            </el-upload>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="upload.open = false">取 消</el-button>
                    <el-button type="primary" @click="submitFileForm">确 定</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="kmcCategory">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { ref } from 'vue';

import moment from 'moment/moment.js';

import {
        listKmcCategory,
        getKmcCategory,
        delKmcCategory,
        addKmcCategory,
        updateKmcCategory,
        getAllList
    } from '@/api/kmc/kmcCategory/kmcCategory';
import { getToken } from '@/utils/auth.js';
import { listDocument } from '@/api/kmc/kmcDocument/kmcDocument.js';
import { getKmcKnowledgeBaseList } from '@/api/kmc/knowledgeBase/knowledgeBase.js';

    const { proxy } = getCurrentInstance();

    const tableRef = ref(null);
    const searchStore = reactive({
        items: [
            {
                label: '分类名称',
                prop: 'name',
                component: { is: 'input', placeholder: '请输入分类名称', class: 'el-form-input-width' }
            }
        ]
    });

    const open = ref(false);
    const openDetail = ref(false);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const title = ref('');
    const router = useRouter();
    const route = useRoute();
    const categoryOptions = ref([]);
    const isExpandAll = ref(true);
    const result = ref(true);
    const knowledgeBaseList = ref([]);

    /*** 用户导入参数 */
    const upload = reactive({
        // 是否显示弹出层（用户导入）
        open: false,
        // 弹出层标题（用户导入）
        title: '',
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的用户数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: 'Bearer ' + getToken() },
        // 上传的地址
        url: import.meta.env.VITE_APP_BASE_API + '/kmc/kmcCategory/importData'
    });

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            parentId: null,
            name: null,
            orderNum: null,
            ancestors: null,
            createTime: null,
            updaterId: null,
            validFlag: undefined
        },
        rules: {
            workspaceId: [{ required: true, message: '工作区id不能为空', trigger: 'blur' }],
            // parentId: [{ required: true, message: "父级id不能为空", trigger: "blur" }],
            name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '是否有效不能为空', trigger: 'blur' }],
            delFlag: [{ required: true, message: '删除标志不能为空', trigger: 'blur' }],
            createTime: [{ required: true, message: '创建时间不能为空', trigger: 'blur' }],
            updateTime: [{ required: true, message: '更新时间不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        config: {
            notPagination: true,
            initResquest: false,
            sort: false,
            table: {
                rowKey: 'id',
                treeProps: { children: 'children', hasChildren: 'hasChildren' },
                defaultExpandAll: isExpandAll.value
            }
        },
        columns: [
            { label: '分类名称', prop: 'name', align: 'left', width: 250, minWidth: 250, showOverflowTooltip: true },
            { label: '显示顺序', prop: 'orderNum', width: 100, minWidth: 100 },
            { label: '备注', prop: 'remark', align: 'left', width: 300, minWidth: 300, showOverflowTooltip: { effect: 'light' } },
            { label: '创建人', prop: 'createBy' },
            { label: '创建时间', prop: 'createTime', width: 180, minWidth: 180, date: '{y}-{m}-{d} {h}:{i}' },
            { label: '操作', slot: 'operation', align: 'center', fixed: 'right', width: 240, minWidth: 240 }
        ],
        func: getAllList,
        params: useQtTableParams(() => queryParams.value),
        events: {
            formatData: (rows) => proxy.handleTree(rows, 'id')
        }
    });

    watch(
        () => route.params.kbId,
        (newKbId) => {
            if (newKbId) {
                getKnowledge(); // 调用 getKnowledge 方法
            }
        },
        { immediate: true } // 确保初始值也会触发
    );
    /** 查询知识分类列表 */
    function getList() {
        tableRef.value?.getList();
    }
    function getKnowledge() {
        getKmcKnowledgeBaseList().then((res) => {
            knowledgeBaseList.value = res.data;
            if (res.data.length > 0) {
                // 默认第一个
                nextTick(() => {
                    const kbId = route.params.kbId || '';
                    if (kbId) {
                        const matchedItem = res.data.find((item) => item.id == kbId);
                        if (matchedItem) {
                            console.log(matchedItem);

                            queryParams.value.knowledgeBaseId = matchedItem.id;
                            form.value.knowledgeBaseId = matchedItem.id;
                        } else {
                            console.warn(`kbId ${kbId} 未匹配到知识库列表中的任何项`);
                            queryParams.value.knowledgeBaseId = res.data[0].id;
                            form.value.knowledgeBaseId = res.data[0].id;
                        }
                    } else {
                        queryParams.value.knowledgeBaseId = res.data[0].id;
                        form.value.knowledgeBaseId = res.data[0].id;
                    }
                    getList();
                });
            }
        });
    }
    // 判断是不是一级分类
    const isValidData = (ancestors) => {
        if (ancestors && ancestors.includes(',')) {
            return true;
        }
        return false;
    };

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
            parentId: null,
            name: null,
            orderNum: 0,
            ancestors: null,
            validFlag: '0',
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('kmcCategoryRef');
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        tableRef.value?.resetQuery();
    }

    /** 搜索按钮操作 */
    function handleQueryAdd() {
        let param = {
            knowledgeBaseId: form.value.knowledgeBaseId,
            pageSize: 10,
            pageNum: 1
        };
        getAllList(param).then((response) => {
            categoryOptions.value = proxy.handleTree(response.data, 'id');
        });
        // 清空已选的上级信息
        form.value.parentId = null;
    }
    /** 重置按钮操作 */
    function resetQuery() {
        const preservedKnowledgeBaseId = queryParams.value.knowledgeBaseId;
        queryParams.value.name = null;
        queryParams.value.knowledgeBaseId = preservedKnowledgeBaseId;
        handleQuery();
    }

    // 多选框选中数据
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.id);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 新增按钮操作 */
    function handleAdd(row) {
        reset();
        form.value.knowledgeBaseId = queryParams.value.knowledgeBaseId;
        getAllList(queryParams.value).then((response) => {
            categoryOptions.value = proxy.handleTree(response.data, 'id');
        });
        if (row != undefined) {
            form.value.parentId = row.id;
        }

        open.value = true;
        title.value = '新增知识分类';
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        getAllList(queryParams.value).then((response) => {
            categoryOptions.value = proxy.handleTree(response.data, 'id');
        });
        const _id = row.id || ids.value;
        getKmcCategory(_id).then((response) => {
            form.value = response.data;
            result.value = form.value.ancestors.includes(',') ? true : false;
            open.value = true;
            title.value = '修改知识分类';
        });
    }

    /** 详情按钮操作 */
    function handleDetail(row) {
        reset();
        const _id = row.id || ids.value;
        getKmcCategory(_id).then((response) => {
            form.value = response.data;
            openDetail.value = true;
            title.value = '知识分类详情';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['kmcCategoryRef'].validate((valid) => {
            if (valid) {
                if (form.value.createTime != null) {
                    form.value.createTime = moment(form.value.createTime).format(
                        'YYYY-MM-DD HH:mm:ss'
                    );
                }
                if (form.value.updateTime != null) {
                    form.value.updateTime = moment(form.value.updateTime).format(
                        'YYYY-MM-DD HH:mm:ss'
                    );
                }
                if (form.value.parentId == null) {
                    form.value.parentId = 0;
                }
                if (form.value.id != null) {
                    updateKmcCategory(form.value)
                        .then((response) => {
                            proxy.$modal.msgSuccess('修改成功');
                            open.value = false;
                            getList();
                        })
                        .catch((error) => {});
                } else {
                    console.log(form.value);
                    addKmcCategory(form.value)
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
        const name = row.name;

        // 获取该分类下的文档列表
        listDocument({ categoryId: row.id }).then((res) => {
            console.log(res.data.total);

            // 判断该分类下是否存在文件
            if (res.data.total !== 0) {
                proxy.$modal.msgWarning('该分类下存有文件，不可删除');
                return;
            } else {
                // 获取该分类下的子分类
                getAllList({ parentId: row.id }).then((res) => {
                    if (res.data.length !== 0) {
                        proxy.$modal.msgWarning('该分类下存有子分类，不可删除');
                        return;
                    } else {
                        // 提示确认删除
                        proxy.$modal
                            .confirm('是否确认删除知识分类名称为"' + name + '"的数据项？')
                            .then(function () {
                                return delKmcCategory(_ids);
                            })
                            .then(() => {
                                getList();
                                proxy.$modal.msgSuccess('删除成功');
                            })
                            .catch(() => {});
                    }
                });
            }
        });
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'kmc/kmcCategory/export',
            {
                ...queryParams.value
            },
            `kmcCategory_${new Date().getTime()}.xlsx`
        );
    }

    /** ---------------- 导入相关操作 -----------------**/
    /** 导入按钮操作 */
    function handleImport() {
        upload.title = '知识分类导入';
        upload.open = true;
    }

    /** 下载模板操作 */
    function importTemplate() {
        proxy.download(
            'system/user/importTemplate',
            {},
            `kmcCategory_template_${new Date().getTime()}.xlsx`
        );
    }

    /** 提交上传文件 */
    function submitFileForm() {
        proxy.$refs['uploadRef'].submit();
    }

    /**文件上传中处理 */
    const handleFileUploadProgress = (event, file, fileList) => {
        upload.isUploading = true;
    };

    /** 文件上传成功处理 */
    const handleFileSuccess = (response, file, fileList) => {
        upload.open = false;
        upload.isUploading = false;
        proxy.$refs['uploadRef'].handleRemove(file);
        proxy.$alert(
            "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
                response.msg +
                '</div>',
            '导入结果',
            { dangerouslyUseHTMLString: true }
        );
        getList();
    };
    /** ---------------------------------**/

    function routeTo(link, row) {
        if (link !== '' && link.indexOf('http') !== -1) {
            window.location.href = link;
            return;
        }
        if (link !== '') {
            if (link === router.currentRoute.value.path) {
                window.location.reload();
            } else {
                router.push({
                    path: link,
                    query: {
                        id: row.id
                    }
                });
            }
        }
    }

    /** 展开/折叠操作 */
    function toggleExpandAll() {
        isExpandAll.value = !isExpandAll.value;
        tableStore.config.table.defaultExpandAll = isExpandAll.value;
        tableRef.value?.reload();
    }
</script>

<style scoped>
.select-size {
  width: 100%;
}

.link-text {
  font-size: 12px;
  vertical-align: baseline;
}
</style>
