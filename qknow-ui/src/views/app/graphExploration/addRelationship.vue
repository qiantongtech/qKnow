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
  @file src/views/app/graphExploration/addRelationship.vue
  @description Implements the app graphExploration addRelationship view and its page interactions.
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
                    <el-form-item label="实体关系" prop="tableData">
                        <template #label>实体关系</template>
                        <el-button type="primary" plain icon="Plus" @click="addItem" class="button-spacing">
                            新增实体关系
                        </el-button>
                        <el-table :data="form.tableData" class="table-size">
                            <el-table-column label="实体名称1" min-width="180">
                                <template #default="scope">
                                    <el-input
                                        v-model="scope.row.entityName1"
                                        readonly
                                        type="text"
                                        placeholder="请选择实体名称"
                                        @click="openEntity(scope.row, 'pre')"
                                    />
                                </template>
                            </el-table-column>
                            <el-table-column label="关系名称" min-width="180">
                                <template #default="scope">
                                    <el-input
                                        v-model="scope.row.relationshipType"
                                        type="text"
                                        placeholder="请填写名称"
                                    />
                                </template>
                            </el-table-column>
                            <el-table-column label="实体名称2" min-width="180">
                                <template #default="scope">
                                    <el-input
                                        v-model="scope.row.entityName2"
                                        readonly
                                        type="text"
                                        placeholder="请选择实体名称"
                                        @click="openEntity(scope.row, 'post')"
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
        <entity-single ref="entitySingle" :graphId="graphId" @confirm="confirm"></entity-single>
    </el-dialog>
</template>

<script setup name="addEntity">
    import EntitySingle from './selection/entitySingle.vue';
    import { addTripletRel, deleteRelationshipsByIds } from '@/api/app/graph';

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
    const graphId = computed(() => props.graphId);
    const itemData = () => {
        return {
            entityId1: null,
            entityName1: null,
            relationshipType: null,
            entityId2: null,
            entityName2: null
        };
    };
    const openDialog = (row) => {
        let data = row.map((item) => {
            return {
                id: String(item.id).replace(/edge/g, ''),
                entityId1: item.startId,
                entityName1: item.startName,
                relationshipType: item.relationType,
                entityId2: item.endId,
                entityName2: item.endName
            };
        });
        reset();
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
            tableData: []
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
                .filter(
                    (row) =>
                        row.id != null ||
                        row.entityId1 != null ||
                        row.entityId2 != null ||
                        row.relationshipType
                )
                .map((row) => ({ ...row }));
            if (
                rows.some(
                    (row) =>
                        row.entityId1 == null ||
                        row.entityId2 == null ||
                        !row.relationshipType?.trim()
                )
            ) {
                proxy.$modal.msgWarning('请填写全部三元组的实体及关系名称');
                return;
            }
            if (ids.value.length) {
                await deleteRelationshipsByIds([...ids.value]);
                ids.value = [];
                removed = true;
            }
            const response = await addTripletRel(rows);
            if (response.code === 200) {
                proxy.$modal.msgSuccess('提交成功');
                emit('handleRefresh');
                open.value = false;
                reset();
            }
        } catch {
            if (removed) {
                proxy.$modal.msgWarning('已删除选定三元组，其余修改保存失败，请核对后重试');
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
            if (row.id != null) await proxy.$modal.confirm('是否确认删除当前三元组？');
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

    let selectData = null;
    let selectType = null;
    const openEntity = (data, type) => {
        proxy.$refs['entitySingle'].open();
        selectData = data;
        selectType = type;
    };

    const confirm = (data) => {
        if (selectType === 'pre') {
            selectData.entityId1 = data.id;
            selectData.entityName1 = data.name;
        } else {
            selectData.entityId2 = data.id;
            selectData.entityName2 = data.name;
        }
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
