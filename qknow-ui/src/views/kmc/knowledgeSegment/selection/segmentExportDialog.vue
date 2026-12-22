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
  @file src/views/kmc/knowledgeSegment/selection/segmentExportDialog.vue
  @description Implements the kmc knowledgeSegment selection segmentExportDialog view and its page interactions.
  @author chenjinyao
  @created 2026-09-11
-->

<template>
  <el-dialog :title="title" v-model="openExport" width="800px" class="qt-form-dialog" draggable>
    <el-form ref="exportFormRef" :model="form" :rules="rules" label-width="80px">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="文件格式" prop="fileType">
            <el-select
              v-model="form.fileType"
              filterable
              placeholder="请选择文件格式"
              clearable
              @change="handleChange"
            >
              <el-option
                v-for="item in jsonDict"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="数据风格" prop="jsonStyle">
            <el-select
              v-model="form.jsonStyle"
              filterable
              placeholder="请选择数据风格"
              clearable
              @change="handleChange"
            >
              <el-option
                v-for="item in jsonStyleDict"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="数据示例" prop="exampleData">
            <el-input
              v-model="form.exampleData"
              type="textarea"
              show-word-limit
              autosize
              :readonly="true"
              :disabled="true"
              :rows="3"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button auto-insert-space @click="cancel" :disabled="exporting">取消</el-button>
        <el-button type="primary" auto-insert-space @click="handleDownload" :loading="exporting">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="segmentExportDialog">
import { genJsonFile } from '@/api/kmc/knowledgeSegment/knowledgeSegment';

const { proxy } = getCurrentInstance();
const openExport = ref(false);
const exporting = ref(false);
const exportIds = ref([]);
const title = ref('导出分段');
const form = ref({ fileType: '', jsonStyle: '', exampleData: '' });
const rules = ref({
  fileType: [{ required: true, message: '文件格式不能为空', trigger: 'change' }],
  jsonStyle: [{ required: true, message: '数据风格不能为空', trigger: 'change' }]
});

const props = defineProps({
  documentIdList: {
    type: Array,
    default: () => []
  },
  idType: {
    type: String,
    default: ''
  }
});

const jsonDict = ref([
  { value: 'json', label: 'json' },
  { value: 'jsonl', label: 'jsonl' }
]);

const jsonStyleDict = ref([
  { value: 'Alpaca', label: 'Alpaca' },
  { value: 'ShareGPT', label: 'ShareGPT' },
  { value: 'Multilingual Thinking', label: 'Multilingual Thinking' }
]);

const exampleDemo = {
  'Alpaca+json': `[
    {
        "instruction": "问题字段",
        "input": "",
        "output": "答案字段",
        "system": ""
    },
    {
        "instruction": "问题字段",
        "input": "",
        "output": "答案字段",
        "system": ""
    }
]`,
  'Alpaca+jsonl': `{"instruction": "问题字段","input": "","output": "答案字段","system": ""}
{"instruction": "问题字段","input": "","output": "答案字段","system": ""}`,
  'ShareGPT+json': `[
  {
    "messages": [
      { "role": "user", "content": "问题" },
      { "role": "assistant", "content": "答案" }
    ]
  }
]`,
  'ShareGPT+jsonl': `{"messages":[{"role":"user","content":"问题"},{"role":"assistant","content":"答案"}]}
{"messages":[{"role":"user","content":"问题"},{"role":"assistant","content":"答案"}]}
`,
  'Multilingual Thinking+json': `[
  {
    "reasoning_language": "English",
    "developer": "",
    "user": "问题",
    "analysis": "thinking",
    "final": "答案",
    "messages": [
      { "content": "", "role": "system", "thinking": null },
      { "content": "问题", "role": "user", "thinking": null },
      { "content": "答案", "role": "assistant", "thinking": "thinking" }
    ]
  }
]`,
  'Multilingual Thinking+jsonl': ` {"reasoning_language": "English","developer": "","user": "问题","analysis": "thinking","final": "答案","messages": [{"content": "","role": "system","thinking": null},{"content": "问题","role": "user","thinking": null},{"content": "答案","role": "assistant","thinking": "thinking"}]}
 {"reasoning_language": "English","developer": "","user": "问题","analysis": "thinking","final": "答案","messages": [{"content": "","role": "system","thinking": null},{"content": "问题","role": "user","thinking": null},{"content": "答案","role": "assistant","thinking": "thinking"}]}`
};

function open() {
  if (exporting.value) return;
  reset();
  exportIds.value = [...props.documentIdList];
  openExport.value = true;
}

function cancel() {
  openExport.value = false;
}

function reset() {
  form.value = { fileType: '', jsonStyle: '', exampleData: '' };
  proxy.resetForm('exportFormRef');
}

async function handleDownload() {
  if (exporting.value || !exportIds.value.length) return;
  exporting.value = true;
  try {
    const valid = await proxy.$refs.exportFormRef.validate().catch(() => false);
    if (!valid) return;
    const response = await genJsonFile({
      fileType: form.value.fileType,
      jsonStyle: form.value.jsonStyle,
      documentIds: exportIds.value.join(','),
      idType: props.idType
    });
    const url =
      import.meta.env.VITE_APP_BASE_API +
      '/docs/kmcDocument/streamDownload?fileId=' +
      encodeURIComponent(response.data);
    const link = document.createElement('a');
    link.href = url;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    cancel();
    proxy.$modal.msgWarning('已开始下载，请查看浏览器下载进度');
  } catch {
    // 请求失败保留导出配置。
  } finally {
    exporting.value = false;
  }
}

function handleChange() {
  if (!form.value.fileType || !form.value.jsonStyle) {
    form.value.exampleData = '';
    return;
  }
  const key = form.value.jsonStyle + '+' + form.value.fileType;
  form.value.exampleData = exampleDemo[key];
}

defineExpose({ open });
</script>
