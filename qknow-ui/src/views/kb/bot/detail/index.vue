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
  @file src/views/kb/bot/detail/index.vue
  @description Implements the kb bot detail index view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div ref="app-container" class="app-container">
        <div v-show="showSearch" class="pagecont-top div-spacing">
            <div class="infotop">
                <div class="infotop-title mb15">
                    <el-tag class="id-tag">
                        {{ bot.id }}
                    </el-tag>
                    <span class="span-spacing">
                        {{ bot.name || '-' }}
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
                            <div class="infotop-row-lable">Bot 名称</div>
                            <div class="infotop-row-value">
                                {{ bot.name || '-' }}
                            </div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">类型</div>
                            <div class="infotop-row-value">
                                <qt-dict-tag :options="kg_bot_type" :value="bot.type" />
                            </div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">是否内置</div>
                            <div class="infotop-row-value">
                                <qt-dict-tag :options="sys_is_or_not" :value="bot.builtinFlag" />
                            </div>
                        </div>
                    </el-col>
                </el-row>
                <el-row :gutter="3" class="row-spacing-2">
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">创建人</div>
                            <div class="infotop-row-value">
                                {{ bot.createBy || '-' }}
                            </div>
                        </div>
                    </el-col>
                    <el-col :span="8">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">创建时间</div>
                            <div class="infotop-row-value">
                                <span>{{ parseTime(bot.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
                            </div>
                        </div>
                    </el-col>
                </el-row>

                <el-row :gutter="3">
                    <el-col :span="24">
                        <div class="infotop-row border-top">
                            <div class="infotop-row-lable">描述</div>
                            <div class="infotop-row-value">
                                {{ bot.description || '-' }}
                            </div>
                        </div>
                    </el-col>
                </el-row>
            </div>
        </div>

        <div class="pagecont-bottom">
            <el-tabs v-model="activeName" class="demo-tabs">
                <el-tab-pane label="访问密钥" name="apiKey">
                    <bot-api-key-table
                      v-if="activeName === 'apiKey'"
                      :botId="bot.id"
                      ref="botApuKeyTable"
                    ></bot-api-key-table>
                </el-tab-pane>
                <el-tab-pane label="执行日志" name="log">
                    <bot-log-table v-if="activeName === 'log'" :botId="bot.id"></bot-log-table>
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script setup name="botDetail">
    import { useRoute, useRouter } from 'vue-router';

import { getBot } from '@/api/kb/bot/bot';
import BotLogTable from '@/views/kb/bot/detail/botLogTable.vue';
import BotApiKeyTable from '@/views/kb/bot/detail/botApiKeyTable.vue';

    const { proxy } = getCurrentInstance();
    const { kg_bot_type, sys_is_or_not } = proxy.useDict('kg_bot_type', 'sys_is_or_not');
    const router = useRouter();

    const { ai_apikey_status, ai_model_platform, ai_deploy_type } = proxy.useDict(
        'ai_apikey_status',
        'ai_model_platform',
        'ai_deploy_type'
    );

    const activeName = ref('apiKey');

    const showSearch = ref(true);
    const botApuKeyTable = ref(null);
    const route = useRoute();
    let botId = route.query.botId;
    let bot = ref({});
    // 监听 id 变化
    watch(
        () => route.query.botId,
        (newBotId) => {
            botId = newBotId;
            queryBot();
        },
        { immediate: true }
    );
    const data = reactive({
        modelDetail: {},
        form: {}
    });

    const { modelDetail, rules } = toRefs(data);

    /**
     * 查询 bot 信息
     */
    function queryBot() {
        if (!botId) {
            return;
        }
        getBot(botId).then((response) => {
            bot.value = response.data;
        });
    }
    const handleReturn = () => {
        let path = '';
        let botType = 0;
        if (route.path.includes('workflow')) {
            path = '/kb/bot/workflow';
            botType = 0;
        } else if (route.path.includes('chatflow')) {
            path = '/kb/bot/chatflow';
            botType = 1;
        } else if (route.path.includes('agent')) {
            path = '/kb/bot/agent';
            botType = 2;
        }
        router.push({
            path: path,
            query: {
                botType: botType
            }
        });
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
