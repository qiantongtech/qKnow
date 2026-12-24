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
  @file src/views/kmc/kmcDocument/selection/add.vue
  @description Implements the kmc kmcDocument selection add view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="app-container">
        <div class="pagecont-bottom">
            <div class="infotop-title mb15">
                <div class="title-left">
                    <span class="title-icon"></span>
                    {{ title }}
                </div>
            </div>
            <el-form
                ref="documentRef"
                v-loading="formLoading"
                :disabled="submitting || formLoading"
                :model="form"
                :rules="rules"
                label-width="96px"
                @submit.prevent
            >
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="所属知识库" prop="knowledgeBaseId">
                            <el-select
                                disabled
                                v-model="form.knowledgeBaseId"
                                placeholder="请选择知识库"
                                class="select-size"
                            >
                                <el-option
                                    v-for="item in knowledgeBaseList"
                                    :key="item.id"
                                    :label="item.name"
                                    :value="item.id"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="知识分类" prop="categoryId">
                            <el-tree-select
                                v-model="form.categoryId"
                                :data="KcOptions"
                                :props="{ value: 'id', label: 'label', children: 'children' }"
                                value-key="id"
                                placeholder="请选择知识分类"
                                check-strictly
                                @change="handleTypeChange"
                                class="select-size"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="文件类型" prop="fileType">
                            <div>
                                <el-radio-group v-model="form.fileType">
                                    <el-radio
                                        v-for="item in kmc_file_type"
                                        :key="item.value"
                                        :value="item.value"
                                    >
                                        {{ item.label }}
                                    </el-radio>
                                </el-radio-group>
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row v-if="form.fileType === 'json'" :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="数据风格" prop="jsonStyle">
                            <div class="json-style-wrap">
                                <el-select
                                    v-model="form.jsonStyle"
                                    clearable
                                    placeholder="请选择数据风格"
                                    class="select-size"
                                >
                                    <el-option
                                        v-for="item in jsonStyleDict"
                                        :key="item.value"
                                        :label="item.label"
                                        :value="item.value"
                                    />
                                </el-select>
                                <div class="json-style-tip">
                                    <el-icon><info-filled /></el-icon>
                                    <span>
                                        所选择数据风格应和上传文件中数据风格保持一致，否则文件会解析失败。
                                    </span>
                                </div>
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row v-if="form.fileType === 'json'" :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="上传文件" prop="path">
                            <div class="select-size">
                                <big-file-import
                                    :key="formVersion"
                                    ref="bigFileImportRef"
                                    v-model="form.path"
                                    v-model:fileName="form.name"
                                />
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row v-else :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="上传文件" prop="path">
                            <div class="select-size">
                                <qt-file-drag-upload
                                    :key="formVersion"
                                    v-model="form.path"
                                    :fileName="form.name"
                                    :fileSize="15"
                                    :platForm="platForm"
                                    :fileType="[
                                        'txt',
                                        'pdf',
                                        'html',
                                        'xlsx',
                                        'xls',
                                        'docx',
                                        'csv',
                                        'md',
                                        'mdx',
                                        'htm',
                                        'markdown'
                                    ]"
                                    @update:fileName="updateFormFileName"
                                    @remove-file="handleDeleteFile"
                                ></qt-file-drag-upload>
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <qt-file-names
                    :key="formVersion"
                    v-model="form.name"
                    :paths="form.path"
                    class="file-names"
                />
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="文件描述" prop="description">
                            <el-input
                                v-model="form.description"
                                type="textarea"
                                :rows="4"
                                :maxlength="256"
                                show-word-limit
                                placeholder="请输入文件描述"
                                class="select-size"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <div v-if="form.fileType !== 'json'">
                <div class="underline"></div>
                <div
                    v-if="settingBase == null || settingBase.mode === 'custom'"
                    @click="handleMode('custom')"
                    :class="form.mode == 'custom' ? 'segmentation act' : 'segmentation'"
                >
                    <div :class="form.mode == 'custom' ? 'title-box xz' : 'title-box'">
                        <div class="segmentation-title">
                            <img src="../../../../assets/modules/ai/images/universal.png" alt="" />
                            <div>
                                <div :class="form.mode == 'custom' ? 'hbt txz' : 'hbt'">通用</div>
                                <div class="text">通用文本分块模式，检索和召回的块相同的</div>
                            </div>
                        </div>
                    </div>
                    <div v-if="form.mode == 'custom'" class="item-box">
                        <div class="itema-two div-appearance">
                            <div class="two-item">
                                <div class="icontitle">
                                    <span>分段标识符</span>
                                    <el-tooltip
                                        content="分隔符是用于分隔文本的字符。\n\n和 \n 是常用于分隔段落和行的分隔符。用逗号连接分隔符(\n\n,\n)，当段落超过最大块长度时，会按行进行分割。你也可以使用自定义的特殊分隔符(例如 ***)。"
                                    >
                                        <!-- <QuestionFilled -->
                                        <img
                                            src="@/assets/modules/kmc/images/question-filled.png"
                                            alt=""
                                            class="imgicon"
                                        />
                                    </el-tooltip>
                                </div>
                                <div>
                                    <el-input
                                        v-model="form.separator"
                                        placeholder="请输入内容"
                                        class="input-size"
                                    ></el-input>
                                </div>
                            </div>
                            <div class="two-item">
                                <div class="icontitle">
                                    <span>分段最大长度</span>
                                </div>
                                <div>
                                    <el-input-number
                                        v-model="form.maxTokens"
                                        controls-position="right"
                                        class="input-size"
                                    ></el-input-number>
                                </div>
                            </div>
                            <div class="two-item">
                                <div class="icontitle">
                                    <span>分段重叠长度</span>
                                    <el-tooltip
                                        content="设置分段之间的重叠长度可以保留分段之间的语义关系，提升召回效果。建议设置为最大分段长度的10%-25%"
                                    >
                                        <!-- <QuestionFilled -->
                                        <img
                                            src="@/assets/modules/kmc/images/question-filled.png"
                                            alt=""
                                            class="imgicon"
                                        />
                                    </el-tooltip>
                                </div>
                                <div>
                                    <el-input-number
                                        v-model="form.chunkOverlap"
                                        controls-position="right"
                                        @change="handleChange"
                                        class="input-size"
                                    ></el-input-number>
                                </div>
                            </div>
                        </div>
                        <div class="item-a">
                            <img
                                src="../../../../assets/modules/ai/images/kmcDocumentAdd/icontitle.png"
                                alt=""
                            />
                            <span>文本预处理规则</span>
                        </div>
                        <el-checkbox v-model="form.removeExtraSpaces">
                            替换掉连续的空格、换行符和制表符
                        </el-checkbox>
                        <el-checkbox v-model="form.removeUrlsEmails">
                            删除所有 URL 和电子邮件地址
                        </el-checkbox>
                        <div class="bottom-check">
                            <el-checkbox v-model="checkedyy" @change="checkboxChange">
                                <span>使用 Q&A 分段</span>
                            </el-checkbox>
                        </div>
                    </div>
                </div>
                <div class="btn-box">
                    <el-button @click="cancel" :disabled="submitting">取消</el-button>
                    <el-button
                        type="primary"
                        @click="submitForm"
                        :loading="submitting"
                        :disabled="formLoading"
                        v-hasPermi="[
                            form.id != null
                                ? 'kmcDocument:kmcDocument:document:edit'
                                : 'kmcDocument:kmcDocument:document:add'
                        ]"
                    >
                        确定
                    </el-button>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
    import QtFileNames from '@/components/QtFileNames/index.vue';
    import moment from 'moment/moment.js';
    import { checkPermi } from '@/utils/permission';

    import QtFileDragUpload from '@/components/QtFileDragUpload/index.vue';
    import { kmcCategoryTree } from '@/api/kmc/kmcCategory/kmcCategory.js';
    import { getKmcKnowledgeBaseList } from '@/api/kmc/knowledgeBase/knowledgeBase.js';
    import { addDocument, updateDocument, getDocument } from '@/api/kmc/kmcDocument/kmcDocument.js';
    import { getChatModelDict } from '@/api/ai/myModel/myModel.js';
    import BigFileImport from '@/views/kmc/kmcDocument/selection/bigFileImport.vue';
    const platForm = ref('aliyun-oss-qt');
    const { proxy } = getCurrentInstance();
    const title = ref('新增知识文件');
    const submitting = ref(false);
    const formLoading = ref(false);
    let formVersion = 0;

    const data = reactive({
        form: {},
        rules: {
            knowledgeBaseId: [{ required: true, message: '所属知识库不能为空', trigger: 'blur' }],
            categoryId: [{ required: true, message: '知识分类不能为空', trigger: 'blur' }],
            path: [{ required: true, message: '请上传文件', trigger: 'blur' }],
            fileType: [{ required: true, message: '文件类型不能为空', trigger: 'change' }],
            jsonStyle: [
                {
                    required: true,
                    validator: (rule, value, callback) => {
                        if (data.form.fileType === 'json' && !value) {
                            callback(new Error('请选择数据风格'));
                            return;
                        }
                        callback();
                    },
                    trigger: ['change', 'blur']
                }
            ]
        }
    });
    const checkedyy = ref(false);
    const knowledgeBaseList = ref([]);
    const KcOptions = ref(undefined);

    const route = useRoute();
    const { form, rules } = toRefs(data);
    const chatModel = ref([]);
    const bigFileImportRef = ref(null);
    const { kmc_file_type } = proxy.useDict('kmc_file_type');
    const jsonStyleDict = [
        { value: 'Alpaca', label: 'Alpaca' },
        { value: 'ShareGPT', label: 'ShareGPT' },
        { value: 'Multilingual Thinking', label: 'Multilingual Thinking' }
    ];

    function handleMode(model) {
        form.value.mode = model;
        form.value.docForm = 'text_model';
        if (model === 'hierarchical') {
            form.value.docForm = 'hierarchical_model';
        }
    }

    async function getKmcCategoryTree() {
        const current = formVersion;
        const response = await kmcCategoryTree({ knowledgeBaseId: form.value.knowledgeBaseId });
        if (current !== formVersion) return;
        KcOptions.value = response.data || [];
        handleTypeChange(form.value.categoryId);
    }

    /** 处理选择变化的方法 */
    const handleTypeChange = (value) => {
        const selectedNode = findNodeById(KcOptions.value, value);
        if (selectedNode) {
            form.value.categoryName = selectedNode.label;
        }
    };
    const checkboxChange = () => {
        if (checkedyy.value) {
            form.value.docForm = 'qa_model';
        } else {
            form.value.docForm = 'text_model';
        }
    };
    /** 递归查找选中的节点 */
    const findNodeById = (nodes, id) => {
        for (let node of nodes) {
            if (node.id === id) {
                return node;
            }
            if (node.children) {
                const found = findNodeById(node.children, id);
                if (found) return found;
            }
        }
        return null;
    };
    const cancel = () => {
        const obj = {
            path: `/kmc/${route.params.kbId}/kmcDocument`
        };
        proxy.$tab.closeOpenPage(obj);
    };

    async function submitForm() {
        if (route.query.id && String(form.value.id) !== String(route.query.id)) return;
        const permission = form.value.id != null ? 'edit' : 'add';
        if (
            submitting.value ||
            formLoading.value ||
            !checkPermi(['kmcDocument:kmcDocument:document:' + permission])
        )
            return;
        if (form.value.fileType === 'json' && bigFileImportRef.value?.uploadStatus() === 'update') {
            proxy.$modal.msgWarning('请等待文件上传完成');
            return;
        }
        submitting.value = true;
        const current = formVersion;
        try {
            const valid = await proxy.$refs.documentRef.validate().catch(() => false);
            if (!valid || current !== formVersion) return;
            const payload = { ...form.value };
            payload.docForm =
                payload.fileType === 'json' || checkedyy.value
                    ? 'qa_model'
                    : payload.mode === 'hierarchical'
                      ? 'hierarchical_model'
                      : 'text_model';
            payload.separator = (payload.separator || '').replace(/\\n/g, '\n');
            payload.subchunkSeparator = (payload.subchunkSeparator || '').replace(/\\n/g, '\n');
            if (Array.isArray(payload.name)) payload.name = payload.name.join(',');
            for (const key of ['createTime', 'updateTime']) {
                if (payload[key] != null)
                    payload[key] = moment(payload[key]).format('YYYY-MM-DD HH:mm:ss');
            }
            const update = payload.id != null;
            await (update ? updateDocument(payload) : addDocument(payload));
            if (current !== formVersion) return;
            proxy.$modal.msgSuccess(update ? '修改成功' : '新增成功');
            cancel();
        } catch {
            // 保存失败保留文件、描述及分段配置，便于重试。
        } finally {
            submitting.value = false;
        }
    }

    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            categoryId: proxy.$route.query.categoryId
                ? Number(proxy.$route.query.categoryId)
                : null,
            categoryName: null,
            name: [],
            path: null,
            description: '',
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null,
            previewCount: null,
            downloadCount: null,

            knowledgeBaseId: Number(proxy.$route.params.kbId),
            knowledgeBaseName: null,
            mode: 'custom',
            parentMode: 'paragraph',
            removeExtraSpaces: true,
            removeUrlsEmails: false,
            chunkOverlap: 50,
            maxTokens: 1024,
            separator: '\n\n',
            docForm: checkedyy.value ? 'qa_model' : 'text_model',
            docLanguage: 'Chinese',
            subchunkMaxTokens: 512,
            subchunkSeparator: '\n',
            chatModel: null,
            chatModelProvider: null,
            fileType: 'text'
        };
        form.value.separator = form.value.separator.replace(/\n/g, '\\n');
        form.value.subchunkSeparator = form.value.subchunkSeparator.replace(/\n/g, '\\n');

        if (KcOptions.value) {
            handleTypeChange(form.value.categoryId);
        }

        proxy.resetForm('documentRef');
    }

    const updateFormFileName = (newValue) => {
        if (Array.isArray(form.value.name)) {
            form.value.name.push(newValue);
        }
    };

    // 处理文件删除
    const handleDeleteFile = (index) => {
        // 从form.name数组中删除对应索引的文件名
        if (Array.isArray(form.value.name)) {
            form.value.name.splice(index, 1);
        }
    };

    // 获取文件下的第一个配置

    watch(
        () => [route.params.kbId, route.query.id, route.query.categoryId],
        async ([kbId, id]) => {
            const current = ++formVersion;
            checkedyy.value = false;
            reset();
            title.value = id ? '修改知识文件' : '新增知识文件';
            formLoading.value = true;
            try {
                const bases = await getKmcKnowledgeBaseList();
                if (current !== formVersion) return;
                knowledgeBaseList.value = bases.data;
                if (id) {
                    const response = await getDocument(id);
                    if (current !== formVersion) return;
                    if (String(response.data?.knowledgeBaseId) !== String(kbId)) {
                        proxy.$modal.msgWarning('文档与当前知识库不匹配');
                        cancel();
                        return;
                    }
                    form.value = { ...form.value, ...response.data };
                    form.value.name = response.data.name ? String(response.data.name).split(',') : [];
                    checkedyy.value = response.data.docForm === 'qa_model';
                    form.value.separator = (form.value.separator || '').replace(/\n/g, '\\n');
                    form.value.subchunkSeparator = (form.value.subchunkSeparator || '').replace(
                        /\n/g,
                        '\\n'
                    );
                }
                await getKmcCategoryTree();
                if (current === formVersion)
                    nextTick(() => proxy.$refs.documentRef?.clearValidate());
            } catch {
                // 请求层统一提示异常。
            } finally {
                if (current === formVersion) formLoading.value = false;
            }
        },
        { immediate: true }
    );
    // 模型联动逻辑
    watchEffect(() => {
        const selectedModel = form.value.chatModel;
        if (!selectedModel) return;
        for (const group of chatModel.value) {
            const found = group.models.find((item) => item.model === selectedModel);
            if (found) {
                form.value.chatModelProvider = group.provider;
                return;
            }
        }
        form.value.chatModelProvider = '';
    });
    // 初始化模型数据
    function init() {
        getChatModelDict().then((response) => {
            chatModel.value = response.data;
        });
    }
    // 初始化
    init();
</script>

<style scoped lang="scss">
    .infotop-title {
        display: flex;
        align-items: center;
        //color: #4b7eed;
        border-bottom: 2px solid #f4f4f4;
        height: 40px;
        .title-left {
            display: flex;
            align-items: center;
            justify-content: space-between;
        }
        .title-icon {
            display: inline-block;
            width: 5px;
            height: 20px;
            border-radius: var(--qt-radius-small);
            background: #4b7eed;
            margin: 0 10px 0 0;
        }
    }
    .pagecont-bottom {
        margin-top: 0;
        .form-flex {
            display: flex;
        }
        .json-style-wrap {
            width: 100%;
        }
        .json-style-tip {
            display: flex;
            align-items: center;
            gap: 2px;
            padding-top: var(--qt-space-1);
            color: #888;
            font-size: 12px;
            line-height: 1.5;
        }
        .underline {
            border-bottom: 2px solid #f4f4f4;
            margin: -10px 0 22px 0;
        }
        .btn-box {
            margin-top: 15px;
            display: flex;
            justify-content: flex-end;
        }
        .segmentation {
            width: 852px;
            max-width: 100%;

            border: 1px solid #d9d9d9;
            border-radius: var(--qt-radius-small);
            &.act {
                border: 1px solid #92b3fc;
            }
            .title-box {
                width: 100%;
                // height: 50px;
                padding: 10px var(--qt-space-5);
                &.xz {
                    background: #f6f9ff;
                }
                .segmentation-title {
                    height: 100%;
                    display: flex;
                    align-items: center;

                    img {
                        width: 30px;
                        height: 30px;
                        margin-right: 10px;
                    }
                    .hbt {
                        color: #747474;
                        &.txz {
                            color: #135afb;
                        }
                    }
                    .text {
                        font-size: var(--qt-font-size-base);
                        color: #b4b4b4;
                    }
                }
            }
            .item-box {
                padding: 10px var(--qt-space-5);
                .item-a {
                    display: flex;
                    align-items: center;
                    img {
                        width: 13px;
                        height: 13px;
                        margin-right: 10px;
                    }
                    span {
                        color: #135afb;
                        font-size: var(--qt-font-size-base);
                    }
                }
                .bottom-check {
                    margin-top: 10px;
                    display: flex;
                    align-items: center;
                    :deep(.el-select__wrapper) {
                        min-height: 20px;
                        margin-left: 10px;
                    }

                    .imgicon {
                        width: 15px;
                        height: 15px;
                        margin-left: 10px;
                    }
                }
                .itema-one {
                    width: 100%;
                    border: 1px solid #f4f4f4;
                    margin-top: 10px;
                    padding: 5px 10px;
                    .itema-onetitle {
                        display: flex;
                        align-items: center;
                        justify-content: space-between;
                        .leftone {
                            display: flex;
                            align-items: center;
                            img {
                                width: 25px;
                                height: 25px;
                                margin-right: 10px;
                            }
                            .hbt {
                                font-size: var(--qt-font-size-base);
                                color: #747474;
                                &.txz {
                                    color: #135afb;
                                }
                            }
                            .text {
                                font-size: var(--qt-font-size-base);
                                color: #b4b4b4;
                            }
                        }
                    }
                }
                .itema-two {
                    width: 100%;
                    padding: 10px 10px;
                    border: 1px solid #f4f4f4;
                    border-top: none; /* 上边框不设置 */
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    .two-item {
                        .icontitle {
                            display: flex;
                            align-items: center;
                            font-size: var(--qt-font-size-base);
                            color: #747474;
                            margin-bottom: 5px;
                            img {
                                width: 15px;
                                height: 15px;
                                margin-left: 5px;
                            }
                        }
                    }
                }
                .itema-two2 {
                    width: 100%;
                    padding: 10px 10px;
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    .two-item {
                        .icontitle {
                            display: flex;
                            align-items: center;
                            font-size: var(--qt-font-size-base);
                            color: #747474;
                            margin-bottom: 5px;
                            img {
                                width: 15px;
                                height: 15px;
                                margin-left: 5px;
                            }
                        }
                    }
                }
            }
        }
        .segmentation2 {
            width: 852px;
            padding: 6px var(--qt-space-5);
            border: 1px solid #92b3fc;
            border-radius: var(--qt-radius-small);
            // height: 606px;
            .segmentation-title {
                height: 50px;
                display: flex;
                align-items: center;
                img {
                    width: 30px;
                    height: 30px;
                    margin-right: 10px;
                }
                .hbt {
                    color: #747474;
                }
                .text {
                    font-size: var(--qt-font-size-base);
                    color: #b4b4b4;
                }
            }
        }
    }

    :deep(.el-upload-dragger) {
        height: 110px;
    }
    :deep(.el-icon--upload) {
        font-size: 42px;
        margin-bottom: 0;
        margin-top: -50px;
    }
    :deep(.el-upload__text) {
        margin-top: -10px;
        font-size: var(--qt-font-size-base);
    }
    :deep(.checkbox__label) {
        width: 375px;
    }
    :deep(.el-checkbox__input.is-checked + .el-checkbox__label) {
        color: var(--qt-text-primary);
    }
</style>

<style scoped>
    .select-size,
    .file-names :deep(.el-form-item__content) {
        width: 755px;
    }

    .file-names :deep(.el-form-item__content) {
        flex: 0 1 auto;
    }

    .div-appearance {
        border: 0;
    }

    .input-size {
        width: 250px;
    }
</style>
