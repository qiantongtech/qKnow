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
  @file src/components/QtFileDragUpload/index.vue
  @description Provides the shared QtFileDragUpload component.
  @author guchunxiao
  @created 2025-05-26
-->

<!--
  QtFileDragUpload shared component.
  @description Uploads files selected by drag and drop.
  @prop {value} modelValue Value bound through v-model.
  @prop {Number} limit limit component property.
  @prop {String} fileName file name component property.
  @prop {Number} fileSize file size component property.
  @prop {Array} fileType file type component property.
  @prop {Boolean} isShowTip is show tip component property.
  @prop {String} platForm plat form component property.
  @prop {Boolean} dragFlag drag flag component property.
  @emits None This component emits no events.
-->
<template>
    <div class="upload-file">
        <el-upload
          multiple
          :action="uploadFileUrl"
          :before-upload="handleBeforeUpload"
          :file-list="fileList"
          :limit="limit"
          :on-error="handleUploadError"
          :on-exceed="handleExceed"
          :on-success="handleUploadSuccess"
          :show-file-list="false"
          :headers="headers"
          ref="fileUpload"
          :data="uploadData"
          :drag="dragFlag"
          class="upload-file-uploader"
        >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text div-size">
                将文件拖到此处，或<em>点击上传</em>
            </div>
        </el-upload>
        <!-- 上传提示 -->
        <div v-if="showTip" class="el-upload__tip">
            请上传
            <template v-if="fileSize">
                大小不超过 <b class="b-text">{{ fileSize }}MB</b>
            </template>
            <template v-if="fileType">
                格式为 <b class="b-text">{{ fileType.join('/') }}</b>
            </template>
            的文件
        </div>
        <!-- 文件列表 -->
        <transition-group
          name="el-fade-in-linear"
          tag="ul"
          class="upload-file-list el-upload-list el-upload-list--text"
        >
            <!-- <li :key="file.uid" class="el-upload-list__item ele-upload-list__item-content" v-for="(file, index) in fileList">
        <el-link :href="`${baseUrl}${file.url}`" :underline="false" target="_blank">
          <span class="el-icon-document"> {{ getFileName(file.name) }} </span>
        </el-link>
        <span class="el-icon-document"> {{ getFileName(file.name) }} </span>
        <div class="ele-upload-list__item-content-action">
          <el-link :underline="false" @click="handleDelete(index)" type="danger">删除</el-link>
        </div>
      </li> -->
            <li :key="file.uid" v-for="(file, index) in fileList" class="filelistcont">
                <div class="filelistcont-name">
                    <span class="el-icon-document"> {{ getFileName(file.name) }} </span>
                </div>
                <div class="ele-upload-list__item-content-action">
                    <el-link
                      :underline="false"
                      icon="Delete"
                      type="danger"
                      @click="handleDelete(index)"
                    >删除</el-link>
                </div>
            </li>
        </transition-group>
    </div>
</template>

<script setup name="QtFileDragUpload">
    import { getToken } from '@/utils/auth';

    const props = defineProps({
        modelValue: [String, Object, Array],
        // 数量限制
        limit: {
            type: Number,
            default: 5
        },
        fileName: {
            type: String,
            default: ''
        },
        // 大小限制(MB)
        fileSize: {
            type: Number,
            default: 5
        },
        // 文件类型, 例如['png', 'jpg', 'jpeg']
        fileType: {
            type: Array,
            default: () => ['txt', 'pdf', 'xlsx', 'xls', 'docx', 'csv']
        },
        // 是否显示提示
        isShowTip: {
            type: Boolean,
            default: true
        },
        // platform参数
        platForm: {
            type: String,
            default: ''
        },
        // 是否支持拖拽上传
        dragFlag: {
            type: Boolean,
            default: true
        }
    });

    const { proxy } = getCurrentInstance();
    const emit = defineEmits();
    const number = ref(0);
    const uploadList = ref([]);
    const baseUrl = import.meta.env.VITE_APP_BASE_API;
    const env = import.meta.env.VITE_APP_ENV;
    const uploadFileUrl = ref(import.meta.env.VITE_APP_BASE_API + '/upload'); // 上传文件服务器地址
    const headers = ref({ Authorization: 'Bearer ' + getToken() });
    const fileList = ref([]);
    const uploadData = ref({
        platForm: 'local'
    });
    const showTip = computed(() => props.isShowTip && (props.fileType || props.fileSize));

    watch(
        () => props.modelValue,
        (val) => {
            if (val) {
                let temp = 1;
                // 首先将值转为数组
                const list = Array.isArray(val) ? val : props.modelValue.split(',');
                //props.fileName逗号分割转成数组
                const fileName =
                    typeof props.fileName === 'string' ? [props.fileName] : props.fileName; // 然后将数组转为对象数组
                fileList.value = list.map((item, index) => {
                    const file = typeof item === 'string'
                        ? { name: fileName[index], url: item }
                        : { ...item };
                    file.uid = file.uid || new Date().getTime() + temp++;
                    return file;
                });
            } else {
                fileList.value = [];
                return [];
            }
        },
        { deep: true, immediate: true }
    );

    // 上传前校检格式和大小
    function handleBeforeUpload(file) {
        // 校检文件类型
        if (props.fileType.length) {
            const fileName = file.name.split('.');
            const fileExt = fileName[fileName.length - 1];
            const isTypeOk = props.fileType.indexOf(fileExt) >= 0;
            if (!isTypeOk) {
                proxy.$modal.msgError(`文件格式不正确, 请上传${props.fileType.join('/')}格式文件!`);
                return false;
            }
        }
        // 校检文件大小
        // if (props.fileSize) {
        //   const isLt = file.size / 1024 / 1024 < props.fileSize;
        //   if (!isLt) {
        //     proxy.$modal.msgError(`上传文件大小不能超过 ${props.fileSize} MB!`);
        //     return false;
        //   }
        // }
        proxy.$modal.loading('正在上传文件，请稍候...');
        number.value++;
        return true;
    }

    // 文件个数超出
    function handleExceed() {
        proxy.$modal.msgError(`上传文件数量不能超过 ${props.limit} 个!`);
    }

    // 上传失败
    function handleUploadError() {
        number.value--;
        uploadedSuccessfully();
        proxy.$modal.msgError('上传文件失败');
    }

    // 上传成功回调
    function handleUploadSuccess(res, file) {
        if (res.url) {
            const fileName = getFileName(file.name);
            uploadList.value.push({
                name: fileName,
                url: res.url
            });
            emit('update:fileName', fileName);
            if (res.size) {
                emit('update:fileSize', res.size); // 更新文件大小
            }
            if (res.ext) {
                emit('update:fileExt', res.ext); // 更新文件后缀名
            }
            uploadedSuccessfully();
        } else {
            number.value--;
            proxy.$modal.closeLoading();
            proxy.$modal.msgError(res.msg);
            proxy.$refs.fileUpload.handleRemove(file);
            uploadedSuccessfully();
        }
    }

    // 删除文件
    function handleDelete(index) {
        fileList.value.splice(index, 1);
        emit('removeFile', index);
        emit('update:modelValue', listToString(fileList.value));
        emit('update:fileExt', null); // 更新文件后缀名
        emit('update:fileSize', null); // 更新文件大小
    }

    // 上传结束处理
    function uploadedSuccessfully() {
        if (number.value === 0) {
            proxy.$modal.closeLoading();
            return;
        }
        if (uploadList.value.length === number.value) {
            fileList.value = fileList.value
                .filter((f) => f.url !== undefined)
                .concat(uploadList.value);
            uploadList.value = [];
            number.value = 0;
            emit('update:modelValue', listToString(fileList.value));
            proxy.$modal.closeLoading();
        }
    }

    // 获取文件名称
    function getFileName(name) {
        // 如果是url那么取最后的名字 如果不是直接返回
        if (name.lastIndexOf('/') > -1) {
            return name.slice(name.lastIndexOf('/') + 1);
        } else {
            return name;
        }
    }

    // 对象转成指定字符串分隔
    function listToString(list, separator) {
        let strs = '';
        const delimiter = separator || ',';
        for (let i in list) {
            if (list[i].url) {
                strs += list[i].url + delimiter;
            }
        }
        return strs != '' ? strs.substr(0, strs.length - 1) : '';
    }
</script>

<style scoped lang="scss">
    .upload-file {
        width: 100%;
    }
    .upload-file-uploader {
        margin-bottom: 5px;
    }
    // .upload-file-list .el-upload-list__item {
    //   border: 1px solid #e4e7ed;
    //   line-height: 2;
    //   margin-bottom: 10px;
    //   position: relative;
    // }
    // .upload-file-list .ele-upload-list__item-content {
    //   display: flex;
    //   justify-content: space-between;
    //   align-items: center;
    //   color: inherit;
    // }
    // .ele-upload-list__item-content-action .el-link {
    //   margin-right: 10px;
    // }
    .filelistcont {
        display: flex;
        align-items: center;
        .filelistcont-name {
            margin-right: 10px;
        }
    }
</style>

<style scoped>
.div-size {
  width: 100%;
}

.b-text {
  color: #f56c6c;
}
</style>
