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
  @file src/views/kac/horizontal/components/card.vue
  @description Implements the kac horizontal components card view and its page interactions.
  @author chuhongen
  @created 2026-05-15
-->

<template>
    <div
      class="card-container"
      :class="{ 'card-container--overview': props.variant === 'overview' }"
    >
        <div v-for="(item, index) in data" :key="item.id || index" class="card">
            <div class="card-inner">
                <div class="card-title-row">
                    <div class="card-title-info">
                        <span class="card-title-icon">
                            <img :src="getImage(item)" alt="应用图标" />
                        </span>
                        <div class="card-title-text">
                            <div class="card-title">{{ item.name || '-' }}</div>
                            <div
                              v-if="props.variant === 'overview' && getTags(item).length > 0"
                              class="card-tags card-tags--title"
                            >
                                <el-tag
                                  v-for="(tag, tagIndex) in getTags(item)"
                                  :key="tagIndex"
                                  class="card-tag"
                                >
                                    {{ tag.name }}
                                </el-tag>
                            </div>
                        </div>
                    </div>

                    <div class="card-title-extra">
                        <span
                          v-if="props.source !== 'myApp'"
                          class="status-pill"
                          :class="getStatusClass(item.status)"
                        >
                            {{ getStatusLabel(item.status) }}
                        </span>

                        <div v-if="props.source === 'myApp'" class="card-top">
                            <div class="card-title-button">
                                <el-popover
                                  placement="bottom"
                                  trigger="click"
                                  :width="96"
                                  popper-class="card-more-popper"
                                >
                                    <template #reference>
                                        <el-button
                                          type="primary"
                                          link
                                          @click.stop
                                          :class="[
                                                'custom-more-button',
                                                {
                                                    'custom-more-button--plain':
                                                        props.source === 'myApp'
                                                }
                                            ]"
                                        >
                                            <el-icon class="more-icon"><more /></el-icon>
                                        </el-button>
                                    </template>
                                    <div class="card-button-group">
                                        <el-button
                                          v-hasPermi="['kac:apply:apply:edit']"
                                          text
                                          type="primary"
                                          @click.stop="handleUpdate(item)"
                                          class="card-menu-btn"
                                        >
                                            <el-icon class="card-menu-icon"><edit-pen /></el-icon>
                                            修改
                                        </el-button>
                                        <el-button
                                          v-hasPermi="['kac:apply:apply:remove']"
                                          text
                                          type="danger"
                                          @click.stop="handleDelete(item)"
                                          class="card-menu-btn"
                                        >
                                            <el-icon class="card-menu-icon"><delete /></el-icon>
                                            删除
                                        </el-button>
                                    </div>
                                </el-popover>
                            </div>
                        </div>
                    </div>
                </div>

                <el-divider class="card-divider" />

                <div class="card-body">
                    <div class="card-body-main">
                        <div class="card-description">
                            <el-text
                              :ref="(el) => setDescriptionRef(index, el)"
                              :line-clamp="props.variant === 'overview' ? 2 : 3"
                              class="description-text"
                            >
                                {{ item.description || '-' }}
                            </el-text>
                        </div>

                        <div
                          v-if="props.variant !== 'overview' && getTags(item).length > 0"
                          class="card-tags"
                        >
                            <el-tag
                              v-for="(tag, tagIndex) in getTags(item)"
                              :key="tagIndex"
                              class="card-tag"
                            >
                                {{ tag.name }}
                            </el-tag>
                        </div>
                    </div>
                </div>

                <div class="card-actions">
                    <el-button
                      type="primary"
                      @click.stop="handleExperience(item)"
                      class="card-action-btn"
                    >
                        <el-icon class="card-action-icon"><video-play /></el-icon>
                        立即体验
                    </el-button>
                    <el-button
                      type="primary"
                      @click.stop="handleDetail(item)"
                      class="card-action-btn card-action-btn--detail"
                    >
                        <el-icon class="card-action-icon"><view-icon /></el-icon>
                        查看详情
                    </el-button>
                </div>
            </div>
        </div>

        <el-dialog :title="title" v-model="open" width="800px">
            <el-form
              ref="applyRef"
              :model="form"
              :rules="rules"
              label-width="80px"
            >
                <el-form-item label="来源应用" prop="source">
                    <el-input v-model="form.source" placeholder="请输入来源应用名称" disabled />
                </el-form-item>
                <el-form-item label="应用名称" prop="name">
                    <el-input v-model="form.name" placeholder="请输入应用名称" />
                </el-form-item>
                <el-form-item label="描述" prop="description">
                    <el-input
                      v-model="form.description"
                      type="textarea"
                      placeholder="请输入描述"
                      :maxlength="256"
                      show-word-limit
                    />
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                    <el-input
                      v-model="form.remark"
                      type="textarea"
                      placeholder="请输入备注"
                      :maxlength="256"
                      show-word-limit
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="mini" @click="cancel">取消</el-button>
                    <el-button type="primary" size="mini" @click="submitForm"> 确定 </el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
    import {
        getCurrentInstance,
        onBeforeUnmount,
        onMounted,
        nextTick,
        reactive,
        ref,
        toRefs,
        watch
    } from 'vue';

import { ElMessage } from 'element-plus';
import { Delete, EditPen, More, View as ViewIcon, VideoPlay } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';

import GraphCover from '@/assets/modules/app/images/wzbx.png';
    // import {
    //   delApply,
    //   getByApplyIdId,
    //   updateApply,
    // } from "@/api/kac/apply/apply.js";
    // import { listBot } from "@/api/kb/bot/bot.js";
    // import { listKnowledgeBase } from "@/api/kmc/knowledgeBase/knowledgeBase.js";

    const { proxy } = getCurrentInstance();
    const router = useRouter();

    const { kac_horizontal_status } = proxy.useDict('kac_horizontal_status');

    const props = defineProps({
        data: {
            type: Array,
            required: true
        },
        source: {
            type: String,
            default: 'horizontal',
            validator: (value) => ['horizontal', 'vertical', 'myApp'].includes(value)
        },
        variant: {
            type: String,
            default: 'overview',
            validator: (value) => ['default', 'overview'].includes(value)
        }
    });

    const emit = defineEmits(['refresh']);

    const rules = reactive({
        name: [
            { required: true, message: '请输入应用名称', trigger: 'blur' },
            { max: 100, message: '应用名称不能超过100个字符', trigger: 'blur' }
        ]
    });

    const open = ref(false);
    const title = ref('');
    const dataS = reactive({
        form: {}
    });
    const knowledgeBaseList = ref([]);
    const graphList = ref([]);
    const botList = ref([]);
    const dropdownLoaded = ref(false);

    const { form } = toRefs(dataS);
    const descriptionRefs = ref([]);
    const overflowStates = ref({});

    function setDescriptionRef(index, el) {
        const target = el?.$el ?? el;
        if (target) {
            descriptionRefs.value[index] = target;
        }
    }

    function checkOverflow() {
        nextTick(() => {
            descriptionRefs.value.forEach((el, index) => {
                if (el) {
                    overflowStates.value[index] = el.scrollHeight > el.clientHeight;
                }
            });
        });
    }

    function getImage(row) {
        if (!row.icon) {
            return GraphCover;
        }
        if (/^(data:|blob:|https?:\/\/)/.test(row.icon)) {
            return row.icon;
        }
        return `${import.meta.env.VITE_APP_BASE_API}/profile${row.icon}`;
    }

    function getStatusOption(status) {
        const options = Array.isArray(kac_horizontal_status.value)
            ? kac_horizontal_status.value
            : [];
        return options.find((item) => String(item.value) === String(status));
    }

    function getStatusLabel(status) {
        return getStatusOption(status)?.label || '--';
    }

    function getStatusClass(status) {
        const option = getStatusOption(status);
        const label = option?.label || '';
        const tagType = option?.elTagType || '';

        if (
            ['warning', 'danger', 'info'].includes(tagType) ||
            label.includes('停') ||
            label.includes('禁')
        ) {
            return 'status-pill--warning';
        }

        return 'status-pill--primary';
    }

    function getTags(row) {
        if (!row.tags) {
            return [];
        }
        try {
            return JSON.parse(row.tags);
        } catch {
            return [];
        }
    }

    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            pluginId: null,
            name: null,
            category: null,
            description: null,
            status: null,
            source: null,
            tags: null,
            useScene: null,
            useCount: null,
            kacApplyKnowledgeList: [],
            kacApplyGraphList: [],
            kacApplyBotList: [],
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('applyRef');
    }

    async function ensureDropdownData() {
        if (dropdownLoaded.value) {
            return;
        }

        const [knowledgeBaseRes, graphRes, botRes] = await Promise.all([
            listKnowledgeBase({ pageSize: 1000, pageNum: 1 }),
            listSimple({ pageSize: 1000, pageNum: 1 }),
            listBot({ pageSize: 1000, pageNum: 1 })
        ]);

        knowledgeBaseList.value = knowledgeBaseRes.data.rows;
        graphList.value = graphRes.data.rows;
        botList.value = botRes.data.rows;
        dropdownLoaded.value = true;
    }

    function handleDelete(row) {
        proxy.$modal.msgWarning('演示数据，不可删除！');
    }

    async function handleUpdate(row) {
        proxy.$modal.msgWarning('演示数据，不可修改！');
    }

    // id 与页面类型的映射关系
    const pageTypeMap = {
        2: 'sunWeekMoonReports',
        3: 'templateReports',
        4: 'chat',
        5: 'semanticSearch',
        6: 'entityRelationSearch',
        7: 'preciseSearch',
        8: 'batchSearch'
    };

    function handleExperience(row) {
        ElMessage({
            message: '功能正在开发中',
            type: 'warning'
        });
        return;
        // vertical 页面时，直接提示
        if (props.source === 'vertical') {
            ElMessage({
                message: '功能正在开发中',
                type: 'warning'
            });
            return;
        }

        const id = Number(row.id);

        // myApp 时直接跳转
        if (props.source === 'myApp') {
            const path = '/kac/myApp/pluginApply';
            router.push({
                path: path,
                query: {
                    applyId: row.id,
                    title: row.name
                }
            });
            return;
        }

        // status 为 0 时，提示开发中
        if (String(row.status) === '0') {
            ElMessage({
                message: '功能正在开发中',
                type: 'warning'
            });
            return;
        }

        // id = 1: 正常跳转
        if (row.pluginId != null) {
            const path = '/kac/horizontal/pluginApply';
            router.push({
                path: path,
                query: {
                    applyId: row.id,
                    title: row.name
                }
            });
            return;
        }

        // id = 2, 3: 使用动态路由跳转
        if (pageTypeMap[id]) {
            const pageType = pageTypeMap[id];
            const path = `/kac/horizontal/page/${pageType}`;
            router.push({
                path: path,
                query: {
                    applyId: row.id,
                    title: row.name
                }
            });
            return;
        }

        // id >= 10 或其他情况，提示开发中
        ElMessage({
            message: '功能正在开发中',
            type: 'warning'
        });
    }

    function handleDetail(row) {
        if (props.source === 'vertical') {
            const id = Number(row.id);
            if ([101, 102].includes(id)) {
                router.push({
                    path: '/kac/vertical/verticalDetail',
                    query: {
                        id: row.id
                    }
                });
                return;
            }

            ElMessage({
                message: '功能正在开发中',
                type: 'warning'
            });
            return;
        }

        const id = Number(row.id);

        // myApp 时直接跳转
        if (props.source === 'myApp') {
            let path = '/kac/myApp/myAppDetail';
            router.push({
                path,
                query: {
                    id: row.id
                }
            });
            return;
        }

        // status 为 0 时，提示开发中
        if (String(row.status) === '0') {
            ElMessage({
                message: '功能正在开发中',
                type: 'warning'
            });
            return;
        }

        // id = 1: 正常跳转
        if (row.pluginId != null) {
            const path = '/kac/horizontal/horizontalDetail';
            router.push({
                path,
                query: {
                    id: row.id
                }
            });
            return;
        }

        if ([8, 20].includes(id)) {
            const path = '/kac/horizontal/horizontalDetail';
            router.push({
                path,
                query: {
                    id: row.id
                }
            });
            return;
        }

        // id = 2, 3: 提示暂无详情
        if (id === 2 || id === 3 || id === 4 || id === 5 || id === 6 || id === 7) {
            ElMessage({
                message: '功能正在开发中',
                type: 'warning'
            });
            return;
        }

        // id >= 10，提示开发中
        if (id >= 10) {
            ElMessage({
                message: '功能正在开发中',
                type: 'warning'
            });
            return;
        }

        // 其他情况正常跳转
        const path = '/kac/horizontal/horizontalDetail';
        router.push({
            path,
            query: {
                id: row.id
            }
        });
    }

    function submitForm() {
        proxy.$refs.applyRef.validate((valid) => {
            if (valid && form.value.id != null) {
                updateApply(form.value)
                    .then(() => {
                        proxy.$modal.msgSuccess('修改成功');
                        emit('refresh');
                        open.value = false;
                    })
                    .catch(() => {});
            }
        });
    }

    function cancel() {
        open.value = false;
        reset();
    }

    onMounted(() => {
        checkOverflow();
        window.addEventListener('resize', checkOverflow);
    });

    onBeforeUnmount(() => {
        window.removeEventListener('resize', checkOverflow);
    });

    watch(
        () => props.data,
        () => {
            descriptionRefs.value = [];
            overflowStates.value = {};
            checkOverflow();
        },
        { deep: true, immediate: true }
    );
</script>

<style scoped lang="scss">
    .card-container {
        display: grid;
        grid-template-columns: repeat(1, minmax(0, 1fr));
        gap: 14px;
        padding: 14px 0;
        width: 100%;
        box-sizing: border-box;
    }

    .card {
        min-width: 0;
        min-height: 220px;
        height: 100%;
        background: var(--qt-surface-background);
        border-radius: var(--qt-radius-small);
        cursor: default;
    }

    .card-inner {
        min-height: 220px;
        height: 100%;
        padding: 14px;
        display: flex;
        flex-direction: column;
    }

    .card-title-row {
        display: grid;
        grid-template-columns: minmax(0, 1fr) auto;
        align-items: flex-start;
        gap: var(--qt-space-3);
    }

    .card-title-info {
        min-width: 0;
        width: 100%;
        display: flex;
        align-items: center;
        gap: 10px;
    }

    .card-title-icon {
        width: 36px;
        height: 36px;
        border-radius: 8px;
        overflow: hidden;
        background: #f4f6fb;
        border: 1px solid #eef1f6;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;

        img {
            width: 100%;
            height: 100%;
            object-fit: cover;
        }
    }

    .card-title-text {
        min-width: 0;
    }

    .card-title {
        font-family: PingFang SC;
        font-weight: 800;
        font-size: 16px;
        line-height: 22px;
        color: var(--qt-text-primary);
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }

    .card-title-extra {
        display: flex;
        align-items: center;
        gap: var(--qt-space-2);
        flex-shrink: 0;
        min-width: max-content;
        justify-self: end;
    }

    .status-pill {
        display: inline-flex;
        align-items: center;
        gap: 6px;
        padding: var(--qt-space-1) 10px;
        border-radius: 999px;
        font-size: 12px;
        font-weight: 600;
        line-height: 18px;
        white-space: nowrap;

        &::before {
            content: '';
            width: 6px;
            height: 6px;
            border-radius: 50%;
            background: currentColor;
        }
    }

    .status-pill--primary {
        background: #edf3ff;
        color: #2b70f4;
    }

    .status-pill--warning {
        background: #f3f5f7;
        color: #7d8797;
    }

    .card-top {
        position: relative;
        z-index: 2;
    }

    .card-title-button {
        display: flex;
        align-items: center;
    }

    .card-button-group {
        display: flex;
        flex-direction: column;
        align-items: stretch;
        width: 100%;
        gap: 2px;
    }

    .card-menu-btn {
        min-height: 34px;
        font-size: var(--qt-font-size-base);
        margin-left: 0px;
    }

    .card-menu-icon {
        margin-right: var(--qt-space-2);
        width: 14px;
        height: 14px;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-size: var(--qt-font-size-base);
        line-height: 1;
        flex-shrink: 0;
    }

    .custom-more-button {
        width: 28px;
        height: 28px;
        padding: 0;
        border-radius: 50%;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        color: var(--qt-text-inverse);
        background: rgba(31, 35, 41, 0.58);
    }

    .custom-more-button--plain {
        color: #8b95a6;
        background: transparent;
    }

    .more-icon {
        font-size: 16px;
        line-height: 1;
    }

    :deep(.custom-more-button:hover) {
        color: var(--qt-text-inverse);
        background: rgba(43, 112, 244, 0.92);
    }

    :deep(.custom-more-button--plain:hover) {
        color: #5f6b7c;
        background: transparent;
    }

    :deep(.card-more-popper.el-popover) {
        min-width: 96px !important;
        padding: 6px;
    }

    :deep(.card-more-popper .el-button) {
        width: 100%;
        margin-left: 0 !important;
        justify-content: flex-start;
        padding: var(--qt-space-2) 10px;
        line-height: 20px;
        display: flex;
        align-items: center;
    }

    :deep(.card-more-popper .el-button > span) {
        width: 100%;
        display: inline-flex;
        align-items: center;
        line-height: 20px;
    }

    :deep(.card-more-popper .el-button + .el-button) {
        margin-top: 0;
    }

    .card-divider {
        margin: var(--qt-space-2) 0;
    }

    .card-body {
        flex: 1;
        min-width: 0;
    }

    .card-body-main {
        min-width: 0;
        display: flex;
        flex-direction: column;
    }

    .card-description {
        height: 60px;
    }

    .description-text {
        width: 100%;
        line-height: 19px;
        font-family: PingFang SC;
        font-weight: var(--qt-font-weight-bold);
        font-size: var(--qt-font-size-base);
        color: rgba(0, 0, 0, 0.85);
        word-break: break-all;
    }

    .card-tags {
        min-height: 24px;
        margin-top: 6px;
        display: flex;
        flex-wrap: wrap;
        align-content: flex-start;
        gap: 6px;
    }

    .card-tag {
        margin: 0;
        border: none !important;
        background: #eaf3ff !important;
        color: #2b70f4 !important;
        font-family: PingFang SC;
        font-weight: var(--qt-font-weight-bold);
    }

    .card-actions {
        margin-top: 10px;
        padding-top: 10px;
        border-top: 1px solid #e8edf5;
        display: flex;
        gap: 10px;
    }

    .card-action-btn {
        flex: 1;
        min-width: 0;
        height: 30px;
        padding: 0 var(--qt-space-3);
        border-radius: var(--qt-radius-small);
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-family: PingFang SC;
        font-weight: var(--qt-font-weight-regular);
        font-size: 12px;
    }

    .card-action-icon {
        margin-right: 6px;
        font-size: var(--qt-font-size-base);
    }

    :deep(.card-action-btn.el-button--primary) {
        border: none;
        background: linear-gradient(90deg, #3d83ff 0%, #266cf4 100%);
    }

    :deep(.card-action-btn--detail.el-button--primary) {
        color: #2b70f4;
        border: 1px solid #5185fc;
        background: var(--qt-surface-background);
        box-shadow: none;
    }

    :deep(.card-action-btn--detail.el-button--primary:hover) {
        color: var(--qt-text-inverse);
        border-color: #5185fc;
        background: #5185fc;
    }

    :deep(.card-action-btn--detail.el-button--primary:focus) {
        color: #2b70f4;
        border-color: #5185fc;
        background: var(--qt-surface-background);
    }

    :deep(.card-actions .el-button + .el-button) {
        margin-left: 0;
    }

    :deep(.card-action-btn.is-disabled) {
        opacity: 0.65;
    }

    .card-container--overview {
        grid-template-columns: repeat(4, minmax(0, 1fr));
        gap: 15px;
        padding: 0;

        .card {
            min-height: 196px;
            border: 1px solid #e5ebf5;
            border-radius: var(--qt-radius-medium);
            box-shadow: none;
        }

        .card-inner {
            min-height: 196px;
            padding: var(--qt-space-5);
        }

        .card-title-row {
            align-items: flex-start;
            gap: var(--qt-space-3);
        }

        .card-title-icon {
            width: 58px;
            height: 58px;
            border: 0;
            border-radius: 8px;
        }

        .card-title {
            font-size: 16px;
            font-weight: 600;
            line-height: 24px;
            color: #111827;
        }

        .status-pill {
            height: 24px;
            padding: 0 10px;
            border: 1px solid #a8e8b7;
            background: #eafbf0;
            color: #20b759;
            font-size: var(--qt-font-size-base);
            font-weight: var(--qt-font-weight-regular);
        }

        .status-pill--warning {
            border-color: #d8dce6;
            background: #f5f7fa;
            color: var(--qt-status-info);
        }

        .card-tags--title {
            min-height: 24px;
            margin-top: var(--qt-space-2);
        }

        .card-tag {
            height: 24px;
            padding: 0 14px;
            border-radius: var(--qt-radius-small);
            font-size: var(--qt-font-size-base);
            font-weight: var(--qt-font-weight-regular);
            line-height: 22px;
        }

        .card-divider {
            display: none;
        }

        .card-body {
            margin-top: var(--qt-space-3);
        }

        .card-description {
            height: 44px;
        }

        .description-text {
            font-size: var(--qt-font-size-base);
            font-weight: var(--qt-font-weight-regular);
            line-height: 22px;
            color: #4b5563;
            display: -webkit-box;
            overflow: hidden;
            text-overflow: ellipsis;
            -webkit-box-orient: vertical;
            -webkit-line-clamp: 2;
        }

        .card-actions {
            margin-top: 14px;
            padding-top: 0;
            border-top: 0;
            gap: var(--qt-space-5);
        }

        .card-action-btn {
            height: 30px;
            border-radius: var(--qt-radius-medium);
            font-size: var(--qt-font-size-base);
        }

        .card-action-icon {
            display: none;
        }
    }

    @media (min-width: 768px) {
        .card-container {
            grid-template-columns: repeat(2, minmax(0, 1fr));
        }

        .card-container--overview {
            grid-template-columns: repeat(2, minmax(0, 1fr));
        }
    }

    @media (min-width: 1280px) {
        .card-container {
            grid-template-columns: repeat(4, minmax(0, 1fr));
        }

        .card-container--overview {
            grid-template-columns: repeat(4, minmax(0, 1fr));
        }
    }

    @media (max-width: 767px) {
        .card-inner {
            min-height: 206px;
            padding: 14px;
        }

        .card-title-row {
            grid-template-columns: minmax(0, 1fr);
        }

        .card-title-extra {
            width: 100%;
            min-width: 0;
            justify-content: space-between;
            justify-self: stretch;
        }

        .card-actions {
            flex-direction: column;
        }
    }
</style>
