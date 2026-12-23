<template>
  <div class="upload-file">
    <el-upload
      drag
      :action="uploadUrl"
      :headers="headers"
      :file-list="files"
      :disabled="disabled || uploading"
      :limit="limit"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :on-exceed="handleExceed"
      :accept="fileType.map(type => '.' + type).join(',')"
      :aria-busy="uploading"
      class="upload-file-uploader"
    >
      <el-icon class="el-icon--upload" :class="{ 'is-loading': uploading }">
        <Loading v-if="uploading" />
        <UploadFilled v-else />
      </el-icon>
      <div v-if="uploading" class="el-upload__text">正在上传文件，请稍候...</div>
      <div v-else class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
    </el-upload>
    <div class="el-upload__tip">请上传 大小不超过 <b>{{ fileSize }}MB</b> 格式为 <b>{{ fileType.join('/') }}</b> 的文件</div>
    <ul class="upload-file-list el-upload-list el-upload-list--text">
      <li v-for="file in files" :key="file.url" class="filelistcont">
        <span class="filelistcont-name" :title="file.name">{{ file.name }}</span>
        <el-link type="danger" :underline="false" :disabled="disabled || uploading" @click="remove">删除</el-link>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { Loading, UploadFilled } from '@element-plus/icons-vue';

import { getToken } from '@/utils/auth';

/** 本体文件上传，同时回传存储路径与原始文件名。 */
const props = defineProps({
  modelValue: { type: String, default: '' },
  fileName: { type: String, default: '' },
  fileSize: { type: Number, default: 20 },
  fileType: { type: Array, default: () => ['ttl'] },
  limit: { type: Number, default: 1 },
  disabled: { type: Boolean, default: false }
});
const emit = defineEmits(['update:modelValue', 'update:fileName', 'uploading']);
const uploading = ref(false);
const uploadUrl = import.meta.env.VITE_APP_BASE_API + '/upload';
const headers = computed(() => ({ Authorization: 'Bearer ' + getToken() }));
const files = computed(() => props.modelValue ? [{
  name: props.fileName || props.modelValue.split('/').pop(),
  url: props.modelValue
}] : []);

function setUploading(value) {
  uploading.value = value;
  emit('uploading', value);
}

function beforeUpload(file) {
  if (!props.fileType.includes(file.name.split('.').pop().toLowerCase())) {
    ElMessage.error(`请上传 ${props.fileType.join('/')} 格式文件`);
    return false;
  }
  if (file.size > props.fileSize * 1024 * 1024) {
    ElMessage.error(`上传文件大小不能超过 ${props.fileSize} MB`);
    return false;
  }
  setUploading(true);
  return true;
}

function handleSuccess(response, file) {
  setUploading(false);
  const data = response.data || response;
  const url = data.url || data.fileName;
  if (!url || (response.code != null && ![0, 200].includes(response.code))) {
    ElMessage.error(response.msg || '上传失败');
    return;
  }
  emit('update:fileName', file.name);
  emit('update:modelValue', url);
}

function handleError() {
  setUploading(false);
  ElMessage.error('上传文件失败');
}

function handleExceed() {
  ElMessage.warning(`上传文件数量不能超过 ${props.limit} 个`);
}

function remove() {
  emit('update:fileName', '');
  emit('update:modelValue', '');
}
</script>

<style scoped lang="scss">
.upload-file { width: 100%; }
.upload-file-uploader {
  width: 100%;
  margin-bottom: 5px;

  :deep(.el-upload) { width: 100%; }
  :deep(.el-upload-dragger) {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 196px;
  }
}
.el-upload__tip b { color: var(--el-color-danger); }
.filelistcont { display: flex; align-items: center; }
.filelistcont-name { margin-right: 10px; }
</style>
