<!-- 按上传文件的顺序编辑显示名称，接口以英文逗号分隔多文件。 -->
<template>
  <el-form-item label="文件名称" prop="name" :rules="rules">
    <el-input
      v-for="(name, index) in names.length ? names : [draftName]"
      :key="index"
      :model-value="name"
      :aria-label="names.length > 1 ? '文件名称 ' + (index + 1) : '文件名称'"
      placeholder="请输入文件名称"
      class="file-name-input"
      @update:model-value="rename(index, $event)"
    />
  </el-form-item>
</template>

<script setup>
import { ref, watch } from 'vue';

const props = defineProps({ paths: { type: [String, Array], default: '' } });
const names = defineModel({ type: Array, default: () => [] });
const draftName = ref('');
const rules = [{ required: true, validator: validateNames, trigger: ['blur', 'change'] }];

// 上传成功后以文件名为准，清空预填内容，避免删除文件后再次显示。
watch(() => names.value.length, (count) => {
  if (count) draftName.value = '';
});

function validateNames(_rule, value, done) {
  const paths = Array.isArray(props.paths) ? props.paths : (props.paths || '').split(',').filter(Boolean);
  const pending = !paths.length && !value?.length;
  const entries = pending ? [draftName.value] : value;
  if (!entries?.length || entries.some(name => !name?.trim())) {
    return done(new Error('文件名称不能为空'));
  }
  if (!pending && paths.length !== entries.length) {
    return done(new Error('文件名称与上传文件数量不一致，请检查上传列表'));
  }
  if (entries.some(name => name.includes(','))) {
    return done(new Error('文件名称不能包含英文逗号'));
  }
  done();
}

function rename(index, value) {
  if (!names.value.length) {
    draftName.value = value;
    return;
  }
  const next = names.value.slice();
  next[index] = value;
  names.value = next;
}
</script>

<style scoped>
.file-name-input + .file-name-input {
  margin-top: 8px;
}
</style>
