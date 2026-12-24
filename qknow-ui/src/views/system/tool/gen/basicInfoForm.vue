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
  @file src/views/system/tool/gen/basicInfoForm.vue
  @description Implements the system tool gen basicInfoForm view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <el-form
      ref="basicInfoForm"
      :model="info"
      :rules="rules"
      label-width="150px"
    >
        <el-row>
            <el-col :span="12">
                <el-form-item label="表名称" prop="tableName">
                    <el-input placeholder="请输入表名称" v-model="info.tableName" />
                </el-form-item>
            </el-col>
            <el-col :span="12">
                <el-form-item label="表描述" prop="tableComment">
                    <el-input placeholder="请输入表描述" v-model="info.tableComment" />
                </el-form-item>
            </el-col>
            <el-col :span="12">
                <el-form-item label="实体类名称" prop="className">
                    <el-input placeholder="请输入实体类名称" v-model="info.className" />
                </el-form-item>
            </el-col>
            <el-col :span="12">
                <el-form-item label="作者" prop="functionAuthor">
                    <el-input placeholder="请输入作者" v-model="info.functionAuthor" />
                </el-form-item>
            </el-col>
            <el-col :span="24">
                <el-form-item label="备注" prop="remark">
                    <el-input show-word-limit :maxlength="256" type="textarea" :rows="3" v-model="info.remark"></el-input>
                </el-form-item>
            </el-col>
        </el-row>
    </el-form>
</template>

<script setup>
    defineProps({
        info: {
            type: Object,
            default: null
        }
    });

    // 表单校验
    const rules = ref({
        tableName: [{ required: true, message: '请输入表名称', trigger: 'blur' }],
        tableComment: [{ required: true, message: '请输入表描述', trigger: 'blur' }],
        className: [{ required: true, message: '请输入实体类名称', trigger: 'blur' }],
        functionAuthor: [{ required: true, message: '请输入作者', trigger: 'blur' }]
    });
</script>
