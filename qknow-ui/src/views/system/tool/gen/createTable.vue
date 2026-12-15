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
  @file src/views/system/tool/gen/createTable.vue
  @description Implements the system tool gen createTable view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <!-- 创建表 -->
    <el-dialog
      title="创建表"
      v-model="visible"
      width="800px"
      top="5vh"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
        <span>创建表语句(支持多个建表语句)：</span>
        <el-input
          type="textarea"
          :rows="10"
          placeholder="请输入文本"
          v-model="content"
        ></el-input>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="visible = false">取 消</el-button>
                <el-button type="primary" @click="handleImportTable">确 定</el-button>
            </div>
        </template>
    </el-dialog>
</template>

<script setup>
    import { createTable } from '@/api/system/tool/gen.js';

    const visible = ref(false);
    const content = ref('');
    const { proxy } = getCurrentInstance();
    const emit = defineEmits(['ok']);

    /** 显示弹框 */
    function show() {
        visible.value = true;
    }

    /** 导入按钮操作 */
    function handleImportTable() {
        if (content.value === '') {
            proxy.$modal.msgError('请输入建表语句');
            return;
        }
        createTable({ sql: content.value }).then((res) => {
            proxy.$modal.msgSuccess(res.msg);
            if (res.code === 200) {
                visible.value = false;
                emit('ok');
            }
        });
    }

    defineExpose({
        show
    });
</script>
