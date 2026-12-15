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
  @file src/views/ai/modelMarket/detail/index.vue
  @description Implements the ai modelMarket detail index view and its page interactions.
  @author chuhongen
  @created 2026-04-29
-->

<template>
    <div ref="app-container" class="app-container">
        <div v-show="showSearch" class="pagecont-top div-spacing">
            <div class="infotop">
                <div class="infotop-title mb15">
                    <span class="span-spacing">
                        {{ modelDetail.name }}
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
                            <div class="infotop-row-lable">模型名称</div>
                            <div class="infotop-row-value">
                                {{ modelDetail.name || '-' }}
                            </div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">支持语言</div>
                            <div class="infotop-row-value">
                                {{ '中/英文' }}
                            </div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">模型提供方</div>
                            <div class="infotop-row-value">
                                <qt-dict-tag
                                  :options="ai_model_platform"
                                  :value="modelDetail.platform"
                                />
                            </div>
                        </div>
                    </el-col>
                </el-row>

                <el-row>
                    <el-col :span="24">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">描述</div>
                            <div class="infotop-row-value">
                                {{ modelDetail.description || '-' }}
                            </div>
                        </div>
                    </el-col>
                </el-row>
            </div>
        </div>

        <div class="pagecont-bottom">
            <el-tabs v-model="activeName" @tab-change="tabChange" class="demo-tabs">
                <el-tab-pane
                  v-for="item in platformKeyList"
                  :key="item.id"
                  :label="item.name"
                  :name="item.id"
                ></el-tab-pane>
            </el-tabs>
            <model-table :keyId="keyId" />
        </div>
    </div>
</template>

<script setup name="ModelMarketDetail">
    import { useRoute } from 'vue-router';

import { listByPlatform, getByPlatform } from '@/api/ai/modelMarket/key.js';
import ModelTable from './modelTable.vue';

    const { proxy } = getCurrentInstance();
    const { ai_apikey_status, ai_model_platform, ai_deploy_type } = proxy.useDict(
        'ai_apikey_status',
        'ai_model_platform',
        'ai_deploy_type'
    );

    const activeName = ref('1');
    const platformKeyList = ref([]);

    let keyId = 0;
    const showSearch = ref(true);
    const route = useRoute();
    let platform = route.query.platform;
    // 监听 id 变化
    watch(
        () => route.query.platform,
        (newPlatform) => {
            platform = newPlatform; // 如果 id 为空，使用默认值 1
            queryByPlatform(newPlatform);
            queryInfoByPlatform(newPlatform);
        },
        { immediate: true }
    );
    const data = reactive({
        modelDetail: {},
        form: {}
    });

    const { modelDetail, rules } = toRefs(data);

    function queryByPlatform(platform) {
        if (!platform) {
            return;
        }
        listByPlatform(platform).then((response) => {
            platformKeyList.value = response.data;
            keyId = response.data[0].id;
            activeName.value = response.data[0].id;
        });
    }

    function queryInfoByPlatform(platform) {
        if (!platform) {
            return;
        }
        getByPlatform(platform).then((response) => {
            modelDetail.value = response.data;
        });
    }

    function tabChange() {
        keyId = activeName.value;
    }

    function handleReturn() {
        const path = route.path;
        if (path.indexOf('/system/ai/myModel/detail') > -1) {
            proxy.$router.push({
                path: '/system/ai/myModel'
            });
        } else {
            proxy.$router.push({
                path: '/system/ai/modelMarket'
            });
        }
    }

    queryByPlatform(platform);
    queryInfoByPlatform(platform);
</script>

<style lang="scss" scoped>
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
