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
  @file src/views/ext/extStructTask/add/tableMapping.vue
  @description Implements the ext extStructTask add tableMapping view and its page interactions.
  @author jinwang
  @created 2025-12-30
-->

<!-- TableMapping.vue -->
<template>
    <div>
        <div class="h2-titles">表映射</div>
        <div class="justify-between mb15">
            <el-row :gutter="15">
                <el-col :span="1.5" class="header-actions">
                    <el-button type="primary" plain @click="onImportTable"> 导入表 </el-button>
                    <el-icon size="20" class="tip-icon">
                        <info-filled />
                    </el-icon>
                    <span class="tip-text">注：导入表之前需确保数据库连接信息正确</span>
                </el-col>
            </el-row>
        </div>
        <el-table :data="tableData" max-height="410">
            <el-table-column prop="tableName" label="表名"></el-table-column>
            <el-table-column prop="tableComment" label="表显示名称">
                <template #default="scope">
                    {{ scope.row.tableComment || '-' }}
                </template>
            </el-table-column>
            <el-table-column prop="operate" label="对应概念">
                <template #default="scope">
                    {{ scope.row.operate || '-' }}
                </template>
            </el-table-column>
            <el-table-column
              prop="status"
              label="状态"
              align="center"
              width="180"
            >
                <template #default="scope">
                    <qt-dict-tag :options="ext_mapping_status" :value="scope.row.status" />
                </template>
            </el-table-column>
            <el-table-column
              prop="operate"
              align="center"
              label="操作"
              width="180"
            >
                <template #default="scope">
                    <el-button
                      link
                      type="primary"
                      icon="Edit"
                      @click="onMappingClick(scope.row)"
                    >
                        映射
                    </el-button>
                    <el-button
                      link
                      type="danger"
                      icon="Delete"
                      @click="onDeleteClick(scope.row)"
                    >
                        删除
                    </el-button>
                </template>
            </el-table-column>
        </el-table>
    </div>
</template>

<script setup>
    import { InfoFilled } from '@element-plus/icons-vue';
    const { proxy } = getCurrentInstance();
    const { ext_mapping_status, ext_update_type } = proxy.useDict(
        'ext_mapping_status',
        'ext_update_type'
    );

    const props = defineProps({
        tableData: {
            type: Array,
            default: () => []
        },
        mappingStatusOptions: {
            type: Array,
            default: () => []
        }
    });

    const emit = defineEmits(['import-table', 'mapping-click', 'delete-click']);

    const onImportTable = () => {
        emit('import-table');
    };

    const onMappingClick = (row) => {
        emit('mapping-click', row);
    };

    const onDeleteClick = (row) => {
        emit('delete-click', row);
    };
</script>

<style scoped lang="scss">
    .h2-titles {
        font-size: 16px;
        color: rgba(0, 0, 0, 0.85);
        display: flex;
        align-items: center;
        font-weight: var(--qt-font-weight-medium);
        margin: var(--qt-space-2) 0;
    }
    .h2-titles::before {
        display: inline-block;
        content: '';
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        border-radius: var(--qt-title-marker-radius);
        background: var(--el-color-primary);
        margin-right: var(--qt-title-marker-gap);
    }

    .header-actions {
        display: flex;
        align-items: center;
    }
    .tip-icon {
        color: var(--qt-text-secondary);
        font-size: 16px;
        margin-left: var(--qt-space-3);
        margin-right: 2px;
    }
    .tip-text {
        color: var(--qt-text-secondary);
        font-size: 12px;
    }
</style>
