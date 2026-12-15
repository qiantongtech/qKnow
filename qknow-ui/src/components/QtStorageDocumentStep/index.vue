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
  @file src/components/QtStorageDocumentStep/index.vue
  @description Provides the shared QtStorageDocumentStep component.
  @author chuhongen
  @created 2026-08-25
-->

<!--
  QtStorageDocumentStep shared component.
  @description Renders QtStorageDocumentStep content and handles its bound interactions.
  @prop {Number|String} knowledgeBaseId knowledge base id component property.
  @prop {Boolean} hasSemiStructured has semi structured component property.
  @emits None This component emits no events.
-->
<template>
  <el-form
    ref="formRef"
    :model="form"
    :rules="rules"
    :validate-on-rule-change="false"
    label-width="170px"
    @submit.prevent
    class="storage-document-form"
  >
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="所属知识库" prop="knowledgeBaseId">
          <el-select
            v-model="form.knowledgeBaseId"
            :validate-event="false"
            disabled
            placeholder="请选择知识库"
          >
            <el-option
              v-for="item in knowledgeBaseList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-col>

      <el-col :span="12">
        <el-form-item label="所属分类" prop="categoryId">
          <el-tree-select
            v-model="form.categoryId"
            :data="categoryOptions"
            :props="{ value: 'id', label: 'label', children: 'children' }"
            value-key="id"
            :validate-event="false"
            placeholder="请选择所属分类"
            check-strictly
            @change="handleCategoryChange"
          />
        </el-form-item>
      </el-col>

      <el-col v-if="hasSemiStructured" :span="12">
        <el-form-item label="数据风格" prop="jsonStyle">
          <div class="json-style-field">
            <el-select
              v-model="form.jsonStyle"
              :validate-event="false"
              filterable
              clearable
              placeholder="请选择数据风格"
            >
              <el-option
                v-for="item in jsonStyleOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <div class="field-tip">
              <el-icon><info-filled /></el-icon>
              <span>所选数据风格应与 JSON/JSONL
                文件中的数据风格保持一致，否则文件会解析失败。</span>
            </div>
          </div>
        </el-form-item>
      </el-col>

      <el-col :span="24">
        <el-form-item label="文件描述" prop="description">
          <el-input
            v-model="form.description"
            :validate-event="false"
            type="textarea"
            :rows="3"
            maxlength="256个字符"
            placeholder="请输入文件描述"
            show-word-limit
            resize="vertical"
          />
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup name="QtStorageDocumentStep">
import { computed, onMounted, reactive, ref, watch } from "vue";

import { InfoFilled } from "@element-plus/icons-vue";

import { kmcCategoryTree } from "@/api/kmc/kmcCategory/kmcCategory.js";
import { getKmcKnowledgeBaseList } from "@/api/kmc/knowledgeBase/knowledgeBase.js";

const props = defineProps({
  knowledgeBaseId: {
    type: [Number, String],
    required: true,
  },
  hasSemiStructured: {
    type: Boolean,
    default: false,
  },
});

const formRef = ref();
const knowledgeBaseList = ref([]);
const categoryOptions = ref([]);
const form = reactive({
  knowledgeBaseId: Number(props.knowledgeBaseId),
  knowledgeBaseName: "",
  categoryId: null,
  categoryName: "",
  description: "",
  jsonStyle: "",
});

const jsonStyleOptions = [
  { value: "Alpaca", label: "Alpaca" },
  { value: "ShareGPT", label: "ShareGPT" },
  { value: "Multilingual Thinking", label: "Multilingual Thinking" },
];

const rules = computed(() => ({
  knowledgeBaseId: [
    { required: true, message: "所属知识库不能为空", trigger: "change" },
  ],
  categoryId: [
    { required: true, message: "所属分类不能为空", trigger: "change" },
  ],
  jsonStyle: props.hasSemiStructured
    ? [{ required: true, message: "请选择数据风格", trigger: "change" }]
    : [],
}));

watch(
  () => props.hasSemiStructured,
  (value) => {
    if (!value) form.jsonStyle = "";
    formRef.value?.clearValidate("jsonStyle");
  }
);

function findCategory(nodes, id) {
  for (const node of nodes || []) {
    if (String(node.id) === String(id)) return node;
    const child = findCategory(node.children, id);
    if (child) return child;
  }
  return null;
}

function handleCategoryChange(value) {
  form.categoryName = findCategory(categoryOptions.value, value)?.label || "";
}

async function loadOptions() {
  const [knowledgeResponse, categoryResponse] = await Promise.all([
    getKmcKnowledgeBaseList(),
    kmcCategoryTree({ knowledgeBaseId: Number(props.knowledgeBaseId) }),
  ]);
  knowledgeBaseList.value = knowledgeResponse?.data || [];
  categoryOptions.value = categoryResponse?.data || [];
  const knowledgeBase = knowledgeBaseList.value.find(
    (item) => String(item.id) === String(props.knowledgeBaseId)
  );
  form.knowledgeBaseName = knowledgeBase?.name || "";
}

function validate() {
  return formRef.value?.validate();
}

function getFormData() {
  return { ...form };
}

onMounted(loadOptions);

defineExpose({ validate, getFormData });
</script>

<style scoped lang="scss">
.storage-document-form {
  width: 100%;
  padding: 0 90px 0 15px;
  box-sizing: border-box;

  :deep(.el-form-item) {
    margin-bottom: var(--qt-space-4);
  }

  :deep(.el-select),
  :deep(.el-tree-select),
  :deep(.el-input) {
    width: 100%;
  }
}

.json-style-field {
  width: 100%;
}

.field-tip {
  display: flex;
  align-items: center;
  margin-top: 6px;
  color: var(--qt-text-secondary);
  font-size: 12px;
  line-height: 18px;

  .el-icon {
    margin-right: var(--qt-space-1);
  }
}
</style>
