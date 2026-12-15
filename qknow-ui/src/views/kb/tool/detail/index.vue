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
  @file src/views/kb/tool/detail/index.vue
  @description Implements the kb tool detail index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="app-container" class="app-container">
        <div v-show="showSearch" class="pagecont-top div-spacing">
            <div class="infotop">
                <div class="infotop-title mb15">
                    <el-tag class="id-tag">
                        {{ toolDetail.id }}
                    </el-tag>
                    <span class="span-spacing">
                        {{ toolDetail.name || '-' }}
                    </span>
                    <el-row :gutter="15" class="btn-style row-spacing">
                        <el-col :span="1.5">
                            <el-button
                              type="primary"
                              size="small"
                              plain
                              @click="handleReturn"
                              @mousedown="(e) => e.preventDefault()"
                              class="fhbtn"
                            >
                                <qt-svg-icon
                                  :iconClass="'fhs'"
                                  class="qt-svg-icon-appearance"
                                />
                                返回
                            </el-button>
                        </el-col>
                    </el-row>
                </div>
                <el-row :gutter="3" class="row-spacing-2">
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">标签</div>
                            <div class="infotop-row-value">
                                <div class="multiline-ellipsis">
                                    <el-tag
                                      v-for="(tag, tagIndex) in getTags(toolDetail)"
                                      :key="tagIndex"
                                      size="medium"
                                      class="card-tag"
                                    >
                                        {{ tag.name }}
                                    </el-tag>
                                    <span v-if="getTags(toolDetail).length <= 0">-</span>
                                </div>
                            </div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">创建人</div>
                            <div class="infotop-row-value">
                                {{ toolDetail.createBy || '-' }}
                            </div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">创建时间</div>
                            <div class="infotop-row-value">
                                {{ parseTime(toolDetail.createTime, '{y}-{m}-{d} {h}:{i}') }}
                            </div>
                        </div>
                    </el-col>
                </el-row>
                <el-row class="row-spacing-2">
                    <el-col :span="24">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">描述</div>
                            <div class="infotop-row-value">
                                {{ toolDetail.description || '-' }}
                            </div>
                        </div>
                    </el-col>
                </el-row>
                <el-row>
                    <el-col :span="24">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">备注</div>
                            <div class="infotop-row-value">
                                {{ toolDetail.remark || '-' }}
                            </div>
                        </div>
                    </el-col>
                </el-row>
            </div>
        </div>

        <div class="pagecont-bottom">
            <el-tabs v-model="activeName" @tab-click="handleClick" class="demo-tabs">
                <el-tab-pane label="工具方法" name="1">
                    <method :key="toolDetail.id" :toolId="toolDetail.id"></method>
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script setup name="Tool">
    import { useRoute } from 'vue-router';

import { getTool } from '@/api/kb/tool/tool';
import Method from '@/views/kb/tool/detail/method.vue';
    const { proxy } = getCurrentInstance();

    const activeName = ref('1');

    const handleClick = (tab, event) => {};

    const showSearch = ref(true);
    const route = useRoute();
    let id = route.query.id || 1;
    // 监听 id 变化
    watch(
        () => route.query.id,
        (newId) => {
            id = newId || 1; // 如果 id 为空，使用默认值 1
            getToolDetailById();
        },
        { immediate: true } // `immediate` 为 true 表示页面加载时也会立即执行一次 watch
    );
    const data = reactive({
        toolDetail: {},
        form: {}
    });

    const { toolDetail, rules } = toRefs(data);

    /** 复杂详情页面上方表单查询 */
    function getToolDetailById() {
        const _id = id;
        getTool(_id).then((response) => {
            toolDetail.value = response.data;
        });
    }

    getToolDetailById();

    function getTags(row) {
        if (!row.tags) {
            return [];
        }
        return JSON.parse(row.tags);
    }

    const handleReturn = () => {
        const obj = { path: `/kb/tool` };
        proxy.$tab.closeOpenPage(obj);
    };
</script>

<style scoped lang="scss">
    .id-tag {
        display: inline-flex;
        justify-content: center;
        align-items: center;
        padding: 2px;
        background-color: var(--qt-primary);
        color: var(--qt-text-inverse);
        aspect-ratio: 1 / 1;
        width: 20px;
        height: 20px;
    }
    .card-tag {
        margin: 2px;
    }
    .multiline-ellipsis {
        display: -webkit-box;
        -webkit-line-clamp: 2; /* 限制为2行 */
        -webkit-box-orient: vertical;
        overflow: hidden;
        text-overflow: ellipsis;
    }
    .svg-icon {
        font-size: 12px;
        margin-right: 3px;
        vertical-align: middle;
        margin-top: -3px;
    }
    .fhbtn {
        .svg-icon {
            font-size: 12px;
            margin-right: 3px;
            vertical-align: middle;
            margin-top: -3px;
        }
        &:hover {
            .svg-icon {
                filter: brightness(0) invert(1) !important;
            }
        }
    }
</style>

<style scoped>
.pagecont-top.div-spacing {
  padding-bottom: 15px;
}

.span-spacing {
  margin-left: 8px;
}

.row-spacing {
  /* el-row 的 gutter 会写入负的行内边距，返回按钮仍需靠右。 */
  margin-left: auto !important;
}

.fhbtn .qt-svg-icon-appearance {
  width: 1em;
  height: 1em;
  margin-right: 3px;
}

.row-spacing-2 {
  margin-bottom: 3px;
}
</style>
