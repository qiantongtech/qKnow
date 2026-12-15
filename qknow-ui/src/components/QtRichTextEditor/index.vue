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
  @file src/components/QtRichTextEditor/index.vue
  @description Provides the shared QtRichTextEditor component.
  @author guchunxiao
  @created 2025-05-26
-->

<!--
  QtRichTextEditor shared component.
  @description Edits rich text and handles image uploads.
  @prop {String} modelValue Value bound through v-model.
  @prop {Number} height Rendered component height.
  @prop {Number} minHeight min height component property.
  @prop {Number} maxWidth max width component property.
  @prop {Boolean} readOnly read only component property.
  @prop {Number} fileSize file size component property.
  @prop {String} type Display type or behavior variant.
  @prop {String} placeholder Text displayed while the value is empty.
  @emits None This component emits no events.
-->
<template>
    <div>
        <el-upload
          v-if="type == 'url'"
          :action="uploadUrl"
          :before-upload="handleBeforeUpload"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          name="file"
          :show-file-list="false"
          :headers="headers"
          class="editor-img-uploader"
        >
            <i ref="uploadRef" class="editor-img-uploader"></i>
        </el-upload>
    </div>
    <div class="editor">
        <quill-editor
          ref="quillEditorRef"
          v-model:content="content"
          contentType="html"
          :options="options"
          @textChange="(e) => $emit('update:modelValue', content)"
          class="rich-editor-size" 
        />
    </div>
</template>

<script setup name="QtRichTextEditor">
    import { QuillEditor } from '@vueup/vue-quill';

import { getToken } from '@/utils/auth';

import '@vueup/vue-quill/dist/vue-quill.snow.css';

    const { proxy } = getCurrentInstance();

    const quillEditorRef = ref();
    const uploadUrl = ref(import.meta.env.VITE_APP_BASE_API + '/upload'); // 上传的图片服务器地址
    const headers = ref({
        Authorization: 'Bearer ' + getToken()
    });

    const props = defineProps({
        /* 编辑器的内容 */
        modelValue: {
            type: String
        },
        /* 高度 */
        height: {
            type: Number,
            default: null
        },
        /* 最小高度 */
        minHeight: {
            type: Number,
            default: null
        },
        /* 最大宽度 */
        maxWidth: {
            type: Number,
            default: null
        },
        /* 只读 */
        readOnly: {
            type: Boolean,
            default: false
        },
        /* 上传文件大小限制(MB) */
        fileSize: {
            type: Number,
            default: 5
        },
        /* 类型（base64格式、url格式） */
        type: {
            type: String,
            default: 'url'
        },
        /* 默认占位符 */
        placeholder: {
            type: String,
            default: '请输入内容'
        }
    });

    const options = ref({
        theme: 'snow',
        bounds: document.body,
        debug: 'warn',
        modules: {
            // 工具栏配置
            toolbar: [
                ['bold', 'italic', 'underline', 'strike'], // 加粗 斜体 下划线 删除线
                ['blockquote', 'code-block'], // 引用  代码块
                [{ list: 'ordered' }, { list: 'bullet' }], // 有序、无序列表
                [{ indent: '-1' }, { indent: '+1' }], // 缩进
                [{ size: ['small', false, 'large', 'huge'] }], // 字体大小
                [{ header: [1, 2, 3, 4, 5, 6, false] }], // 标题
                [{ color: [] }, { background: [] }], // 字体颜色、字体背景颜色
                [{ align: [] }], // 对齐方式
                ['clean'], // 清除文本格式
                ['link', 'image', 'video'] // 链接、图片、视频
            ]
        },
        placeholder: props.placeholder,
        readOnly: props.readOnly
    });

    const styles = computed(() => {
        let style = {};
        if (props.minHeight) {
            style.minHeight = `${props.minHeight}px`;
        }
        if (props.maxWidth) {
            style.maxWidth = `${props.maxWidth}px`;
        }
        if (props.height) {
            style.height = `${props.height}px`;
        }
        return style;
    });

    const content = ref('');
    watch(
        () => props.modelValue,
        (v) => {
            if (v !== content.value) {
                content.value = v === undefined ? '<p></p>' : v;
            }
        },
        { immediate: true }
    );

    // 如果设置了上传地址则自定义图片上传事件
    onMounted(() => {
        if (props.type == 'url') {
            let quill = quillEditorRef.value.getQuill();
            let toolbar = quill.getModule('toolbar');
            toolbar.addHandler('image', (value) => {
                if (value) {
                    proxy.$refs.uploadRef.click();
                } else {
                    quill.format('image', false);
                }
            });
        }
    });

    // 上传前校检格式和大小
    function handleBeforeUpload(file) {
        const type = ['image/jpeg', 'image/jpg', 'image/png', 'image/svg'];
        const isJPG = type.includes(file.type);
        //检验文件格式
        if (!isJPG) {
            proxy.$modal.msgError(`图片格式错误!`);
            return false;
        }
        // 校检文件大小
        if (props.fileSize) {
            const isLt = file.size / 1024 / 1024 < props.fileSize;
            if (!isLt) {
                proxy.$modal.msgError(`上传文件大小不能超过 ${props.fileSize} MB!`);
                return false;
            }
        }
        return true;
    }

    // 上传成功处理
    function handleUploadSuccess(res, file) {
        // 如果上传成功
        if (res.url) {
            // 获取富文本实例
            let quill = toRaw(quillEditorRef.value).getQuill();
            // 获取光标位置
            let length = quill.selection.savedRange.index;
            // 插入图片，res.url为服务器返回的图片链接地址
            quill.insertEmbed(
                length,
                'image',
                import.meta.env.VITE_APP_BASE_API + '/profile/' + res.path + res.filename
            );
            // 调整光标到最后
            quill.setSelection(length + 1);
        } else {
            proxy.$modal.msgError('图片插入失败');
        }
    }

    // 上传失败处理
    function handleUploadError() {
        proxy.$modal.msgError('图片插入失败');
    }
</script>

<style scoped>
    .editor-img-uploader {
        display: none;
    }
    .editor,
    .editor :deep(.ql-toolbar) {
        white-space: pre-wrap !important;
        line-height: normal !important;
    }
    .editor :deep(.quill-img) {
        display: none;
    }
    .editor :deep(.ql-snow .ql-tooltip[data-mode='link']::before) {
        content: '请输入链接地址:';
    }
    .editor :deep(.ql-snow .ql-tooltip.ql-editing a.ql-action::after) {
        border-right: 0px;
        content: '保存';
        padding-right: 0px;
    }
    .editor :deep(.ql-snow .ql-tooltip[data-mode='video']::before) {
        content: '请输入视频地址:';
    }
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-label::before),
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-item::before) {
        content: '14px';
    }
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-label[data-value='small']::before),
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-item[data-value='small']::before) {
        content: '10px';
    }
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-label[data-value='large']::before),
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-item[data-value='large']::before) {
        content: '18px';
    }
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-label[data-value='huge']::before),
    .editor :deep(.ql-snow .ql-picker.ql-size .ql-picker-item[data-value='huge']::before) {
        content: '32px';
    }
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-label::before),
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-item::before) {
        content: '文本';
    }
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-label[data-value='1']::before),
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-item[data-value='1']::before) {
        content: '标题1';
    }
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-label[data-value='2']::before),
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-item[data-value='2']::before) {
        content: '标题2';
    }
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-label[data-value='3']::before),
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-item[data-value='3']::before) {
        content: '标题3';
    }
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-label[data-value='4']::before),
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-item[data-value='4']::before) {
        content: '标题4';
    }
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-label[data-value='5']::before),
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-item[data-value='5']::before) {
        content: '标题5';
    }
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-label[data-value='6']::before),
    .editor :deep(.ql-snow .ql-picker.ql-header .ql-picker-item[data-value='6']::before) {
        content: '标题6';
    }
    .editor :deep(.ql-snow .ql-picker.ql-font .ql-picker-label::before),
    .editor :deep(.ql-snow .ql-picker.ql-font .ql-picker-item::before) {
        content: '标准字体';
    }
    .editor :deep(.ql-snow .ql-picker.ql-font .ql-picker-label[data-value='serif']::before),
    .editor :deep(.ql-snow .ql-picker.ql-font .ql-picker-item[data-value='serif']::before) {
        content: '衬线字体';
    }
    .editor :deep(.ql-snow .ql-picker.ql-font .ql-picker-label[data-value='monospace']::before),
    .editor :deep(.ql-snow .ql-picker.ql-font .ql-picker-item[data-value='monospace']::before) {
        content: '等宽字体';
    }
</style>

<style scoped>
.rich-editor-size {
  min-height: v-bind("styles.minHeight || '0px'");
  max-width: v-bind("styles.maxWidth || 'none'");
  height: v-bind("styles.height || 'auto'");
}
</style>
