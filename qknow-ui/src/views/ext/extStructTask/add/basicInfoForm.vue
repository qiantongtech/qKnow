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
  @file src/views/ext/extStructTask/add/basicInfoForm.vue
  @description Implements the ext extStructTask add basicInfoForm view and its page interactions.
  @author jinwang
  @created 2025-12-30
-->

<!-- BasicInfoForm.vue -->



<!-- BasicInfoForm.vue -->
<template>
  <el-form
    ref="formRef"
    :model="localForm"
    :rules="rules"
    label-width="170px"
    class="struct-basic-form"
    :disabled="disabled"
  >
    <div class="h2-titles mb15">基础信息</div>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="项目" prop="projectId">
          <el-select
            v-model="localForm.projectId"
            placeholder="请选择项目"
            @change="onProjectChange"
          >
            <el-option
              v-for="item in projectList"
              :key="item.dictValue"
              :label="item.dictLabel || item.label || item.name"
              :value="String(item.dictValue)"
            />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="项目版本" prop="projectVersionId">
          <el-select
            v-model="localForm.projectVersionId"
            placeholder="请选择项目版本"
            @change="onProjectVersionChange"
          >
            <el-option
              v-for="item in projectVersionList"
              :key="getOptionValue(item)"
              :label="item.dictLabel"
              :value="getOptionValue(item)"
            />
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <qt-form-item label="责任人" prop="responsibleUserId" class="row-full">
          <el-select
            v-model="localForm.responsibleUserId"
            placeholder="请选择责任人"
            clearable
            filterable
            @change="handleResponsibleUserChange"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.value"
              :label="user.label"
              :value="user.value"
            />
          </el-select>
        </qt-form-item>
      </el-col>
      <el-col :span="12">
        <qt-form-item label="联系电话" class="row-full">
          <el-input
            :model-value="localForm.responsiblePhone"
            disabled
            placeholder="请输入联系电话"
          />
        </qt-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="任务名称" prop="name">
          <el-input v-model="localForm.name" placeholder="请输入任务名称" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="数据源" prop="dataSourceId">
          <div class="data-source-wrap">
            <el-select
              class="data-source-select"
              v-model="localForm.dataSourceId"
              @change="onDataSourceChange"
              placeholder="请选择"
            >
              <el-option
                v-for="item in dataSourceList"
                :key="item.id"
                :label="item.datasourceName"
                :value="item.id"
              />
            </el-select>
            <div class="data-source-btn">
              <el-button type="primary" @click="onTestConnection">
                测试连接
              </el-button>
              <el-icon v-if="connectionSuccess" class="status-icon success-icon"><check/></el-icon>
              <el-icon v-if="connectionError" class="status-icon error-icon"><close/></el-icon>
            </div>
          </div>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="更新策略" prop="updateType">
          <el-radio-group v-model="localForm.updateType">
            <el-radio
              v-for="item in updateTypeOptions"
              :key="parseInt(item.value)"
              :label="parseInt(item.value)"
            >
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="更新频率" prop="updateFrequency">
          <div class="data-source-wrap">
            <el-input
              v-model="localForm.updateFrequency"
              placeholder="请输入 Cron 表达式"
            >
            </el-input>
            <div class="data-source-btn">
              <el-button type="primary" @click="onShowCron"> 配置 </el-button>
            </div>
          </div>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="24">
        <el-form-item label="描述" prop="description">
          <el-input
            type="textarea"
            v-model="localForm.description"
            :rows="2"
            placeholder="请输入描述"
            :maxlength="256"
            show-word-limit
          />
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch } from "vue";
import { Check, Close } from "@element-plus/icons-vue";
import { useSystemUsers } from "@/composables/useSystemUsers";

const props = defineProps({
  formData: {
    type: Object,
    required: true,
  },
  rules: {
    type: Object,
    default: () => ({}),
  },
  dataSourceList: {
    type: Array,
    default: () => [],
  },
  updateTypeOptions: {
    type: Array,
    default: () => [],
  },
  projectList: { type: Array, default: () => [] },
  projectVersionList: { type: Array, default: () => [] },
  disabled: {
    type: Boolean,
    default: false,
  },
  connectionSuccess: Boolean,
  connectionError: Boolean,
});

const emit = defineEmits([
  "dataSourceChange",
  "testConnection",
  "showCronDialog",
  "update:formData",
  "projectChange",
  "projectVersionChange",
]);

const { userOptions } = useSystemUsers();
const formRef = ref();
const localForm = reactive({});
let syncingFromParent = false;

function getOptionValue(item) {
  const value = item?.dictValue ?? item?.value ?? item?.id;
  return value == null ? "" : String(value);
}

// 父组件数据变化时同步本地草稿，避免子组件直接修改 prop。
watch(
  () => props.formData,
  (value) => {
    syncingFromParent = true;
    const draft = value || {};
    for (const key of Object.keys(localForm)) {
      if (!(key in draft)) delete localForm[key];
    }
    Object.assign(localForm, draft);
    syncingFromParent = false;
  },
  { deep: true, immediate: true }
);

// 本地草稿变化时通过标准 update 事件同步父组件。
// 必须同步 flush：el-select 先 update:modelValue 再触发 change，
// 父组件在 change 里会同步修改 form（如清空 projectVersionId），
// 若异步回传，props 深度监听会先于回传执行，用父组件旧对象覆盖
// localForm，导致刚点选的值被回滚（第一次点不中、第二次才生效）。
watch(
  localForm,
  (value) => {
    if (!syncingFromParent) emit("update:formData", { ...value });
  },
  { deep: true, flush: "sync" }
);

// 通知父组件切换数据源。
const onDataSourceChange = (value) => {
  emit("dataSourceChange", value);
};

// 负责人选择变化时更新电话（按字符串比对，兼容数字/字符串类型）
function handleResponsibleUserChange(value) {
  const user = userOptions.value.find(
    (user) => String(user.value) === String(value)
  );
  localForm.responsiblePhone = user?.phone || "";
  localForm.responsiblePersonName = user?.label || "";
}
// 切换项目。
const onProjectChange = (value) => emit("projectChange", value);

// 切换项目版本。
const onProjectVersionChange = (value) => emit("projectVersionChange", value);

// 通知父组件测试数据源连接。
const onTestConnection = () => {
  emit("testConnection");
};

// 通知父组件打开更新频率配置弹框。
const onShowCron = () => {
  emit("showCronDialog");
};

// 暴露方法给父组件
defineExpose({
  validate: () => formRef.value?.validate(),
  validateField: (fields) => formRef.value?.validateField(fields),
  clearValidate: () => formRef.value?.clearValidate(),
});
watch([userOptions, () => localForm.responsibleUserId], () => {
  const user = userOptions.value.find(item => String(item.value) === String(localForm.responsibleUserId));
  if (user) { localForm.responsiblePhone = user.phone; localForm.responsiblePersonName = user.label; }
});
</script>

<style scoped lang="scss">
.struct-basic-form {
  width: 100%;

  :deep(.el-input),
  :deep(.el-select),
  :deep(.el-textarea) {
    width: 100%;
  }
}

.success-icon,
.error-icon {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  color: var(--qt-text-inverse);
  font-size: var(--qt-font-size-small);
}
.success-icon {
  background-color: var(--qt-status-success);
}
.error-icon {
  background-color: var(--qt-status-danger);
}

.data-source-wrap {
  display: flex;
  width: 100%;
}
.data-source-wrap .data-source-select {
  flex: 1;
  min-width: 0;

  :deep(.el-select__wrapper) {
    border-radius: var(--qt-radius-medium) 0 0 var(--qt-radius-medium);
  }
}
.data-source-btn {
  display: flex;
  align-items: center;
  flex-shrink: 0;

  .el-button {
    margin-left: -1px;
    border-radius: 0 var(--qt-radius-medium) var(--qt-radius-medium) 0;
  }

  .status-icon {
    margin-left: var(--qt-space-1);
  }
}

:deep(.el-input-group__append) {
  padding: 0;
  background: var(--qt-element-fixed-primary);
  border-color: var(--qt-element-fixed-primary);
}
</style>
