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
  @file src/views/app/graphExploration/addEntity.vue
  @description Implements the app graphExploration addEntity view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <el-dialog
        v-model="open"
        width="800px"
        class="qt-form-dialog"
        :append-to="$refs['app-container']"
        draggable
        destroy-on-close
        :close-on-click-modal="!saving"
        :close-on-press-escape="!saving"
        :show-close="!saving"
        @close="handleClose"
    >
        <template #header>
            <span role="heading" aria-level="2" class="el-dialog__title">
                {{ title }}
            </span>
        </template>
        <el-form
            ref="handleRef"
            :model="form"
            :rules="rules"
            :disabled="saving || deleting"
            label-width="80px"
            @submit.prevent
        >
            <el-row :gutter="20">
                <el-col :span="24">
                    <el-form-item label="实体" prop="tableData">
                        <template #label>实体</template>
                        <el-button type="primary" plain icon="Plus" @click="addItem" class="button-spacing">
                            新增实体
                        </el-button>
                        <el-table :data="form.tableData" class="table-size">
                            <el-table-column label="实体名称" min-width="180">
                                <template #default="scope">
                                    <el-input
                                        v-model="scope.row.name"
                                        type="text"
                                        placeholder="请填写名称"
                                    />
                                </template>
                            </el-table-column>
                            <el-table-column label="描述" min-width="180">
                                <template #default="scope">
                                    <el-input
                                        v-model="scope.row.dec"
                                        autosize
                                        type="textarea"
                                        placeholder="请填写描述"
                                        :maxlength="256"
                                        show-word-limit
                                        :rows="4"
                                    />
                                </template>
                            </el-table-column>
                            <!-- 操作列 -->
                            <el-table-column label="操作" min-width="70">
                                <template #default="scope">
                                    <el-button
                                        link
                                        type="danger"
                                        icon="Delete"
                                        @click="deleteItem(scope.row)"
                                    >
                                        删除
                                    </el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </el-form-item>
                </el-col>
            </el-row>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button auto-insert-space @click="handleClose" :disabled="saving">取消</el-button>
                <el-button
                    type="primary"
                    auto-insert-space
                    @click="submitForm"
                    :loading="saving"
                    :disabled="deleting"
                >
                    确定
                </el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup name="addEntity">
    import { addNode, deleteNodeByIds } from '@/api/app/graph';

    const { proxy } = getCurrentInstance();

    // eslint-disable-next-line vue/valid-define-emits
    const emit = defineEmits();

    const props = defineProps({
        title: {
            type: String,
            default: '实体'
        },
        graphId: {
            default: {}
        }
    });
    const open = ref(false);
    const saving = ref(false);
    const deleting = ref(false);
    const title = computed(() => props.title);
    const graphId = computed(() => props.graphId.id);
    const itemData = () => {
        return {
            name: '',
            dec: '',
            entityType: 3,
            graphId: graphId.value,
            workspaceId: 0
        };
    };
    const openDialog = (row) => {
        reset();
        let data = row.map((item) => {
            return {
                id: item.id,
                name: item.name,
                dec: item.dec,
                entityType: item.entityType,
                graphId: graphId.value,
                workspaceId: 0
            };
        });
        console.log(row, data, 'row');
        open.value = true;
        if (data.length > 0) {
            form.value = {
                tableData: [...data]
            };
        } else {
            form.value = {
                tableData: [itemData()]
            };
        }
    };
    // 表单重置
    function reset() {
        ids.value = [];
        form.value = {
            tableData: [itemData()]
        };
        proxy.resetForm('handleRef');
    }

    function handleClose() {
        if (saving.value) return;
        reset();
        open.value = false;
    }

    const data = reactive({
        form: {
            tableData: []
        },
        rules: {
            tableData: [{ required: true, message: '实体不能为空', trigger: 'blur' }]
        }
    });

    const { form, rules } = toRefs(data);

    /** 提交按钮 */
    async function submitForm() {
        if (saving.value || deleting.value || !open.value) return;
        saving.value = true;
        let removed = false;
        try {
            if (!(await proxy.$refs['handleRef'].validate().catch(() => false))) return;
            const rows = form.value.tableData
                .filter((row) => row.id != null || row.name || row.dec)
                .map((row) => ({ ...row }));
            if (rows.some((row) => !row.name?.trim())) {
                proxy.$modal.msgWarning('请填写全部实体的名称');
                return;
            }
            if (ids.value.length) {
                await deleteNodeByIds([...ids.value]);
                ids.value = [];
                removed = true;
            }
            const response = await addNode(rows);
            if (response.code === 200) {
                proxy.$modal.msgSuccess('提交成功');
                emit('handleRefresh');
                open.value = false;
                reset();
            }
        } catch {
            if (removed) {
                proxy.$modal.msgWarning('已删除选定实体，其余修改保存失败，请核对后重试');
                emit('handleRefresh');
            }
        } finally {
            saving.value = false;
        }
    }
    const ids = ref([]);
    // 删除操作
    const deleteItem = async (row) => {
        if (saving.value || deleting.value || !open.value) return;
        const draft = form.value;
        deleting.value = true;
        try {
            if (row.id != null) {
                await proxy.$modal.confirm(`是否确认删除实体为【${row.name}】的数据项？`);
            }
            if (!open.value || draft !== form.value) return;
            const currentIndex = draft.tableData.indexOf(row);
            if (currentIndex < 0) return;
            draft.tableData.splice(currentIndex, 1);
            if (row.id != null) ids.value.push(row.id);
            if (!draft.tableData.length) draft.tableData.push(itemData());
        } catch {
            // 取消确认时保留当前草稿。
        } finally {
            deleting.value = false;
        }
    };

    const addItem = () => {
        form.value.tableData.push(itemData());
    };
    defineExpose({ openDialog });
</script>

<style scoped>
    .button-spacing {
        margin-bottom: 15px;
    }

    .table-size {
        width: 100%;
    }
</style>
