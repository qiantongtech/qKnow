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
  @file src/views/ai/modelMarket/ModelPlatformList.vue
  @description 模型市场和我的模型共用的平台列表与密钥设置。
  @author chuhongen
  @created 2026-04-29
-->

<template>
    <div class="app-container">
        <qt-guide-tip :tip-id="mine ? 'ai/myModel.list' : 'ai/key.list'" />
        <div class="pagecont-top">
            <qt-search-bar
                :items="searchItems"
                v-model:params="queryParams"
                @query="handleQuery"
                @reset="handleQuery"
            />
        </div>

        <div v-loading="loading" class="platform-content">
            <card
                v-if="keyList.length"
                :data="keyList"
                :tags="modelTypeTags"
                @handleUpdate="handleUpdate"
                @routeTo="routeTo"
            />
            <div v-else-if="!loading" class="platform-empty">
                <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
                <p>暂无记录</p>
            </div>
        </div>

        <div v-if="total > 0" class="pagecont-bottom">
            <qt-pagination
              :total="total"
              v-model:page="queryParams.pageNum"
              v-model:limit="queryParams.pageSize"
              @pagination="getList"
            />
        </div>

        <!-- 地址密钥列表 -->
        <el-dialog
          :title="keyTableTitle"
          v-model="showKeyOpen"
          width="800px"
          class="key-config-dialog"
        >
            <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ keyTableTitle }}
                </span>
            </template>

            <el-form
              ref="handleRef"
              :model="form"
              :rules="rules"
              label-width="80px"
              @submit.prevent
            >
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-button
                          type="primary"
                          plain
                          @click="addItem"
                          class="button-spacing"
                        >新增密钥</el-button>
                        <el-table :data="form.platformKeyList" class="table-size">
                            <el-table-column label="名称" align="center" prop="name">
                                <template #default="scope">
                                    <el-input
                                      v-model="scope.row.name"
                                      type="text"
                                      placeholder="请输入名称"
                                    />
                                </template>
                            </el-table-column>

                            <el-table-column
                              v-if="getColumnVisibility(1)"
                              label="API地址"
                              align="center"
                              prop="url"
                            >
                                <template #default="scope">
                                    <el-input
                                      v-model="scope.row.url"
                                      type="text"
                                      placeholder="请填写API地址"
                                    />
                                </template>
                            </el-table-column>
                            <el-table-column
                              v-if="getColumnVisibility(2)"
                              label="密钥"
                              align="center"
                              prop="apiKey"
                            >
                                <template #default="scope">
                                    <el-input
                                      v-model="scope.row.apiKey"
                                      type="password" show-password
                                      placeholder="请填写密钥"
                                    />
                                </template>
                            </el-table-column>
                            <!-- 操作列 -->
                            <el-table-column align="center" width="110px" label="操作">
                                <template #default="scope">
                                    <el-button
                                      type="danger"
                                      plain
                                      @click="deleteItem(scope.$index, scope.row)"
                                    >删除
                                    </el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm">提交</el-button>
                    <el-button @click="handleClose">取消</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
    import { listByPlatform, listKey, myModelPage, submitBatch } from '@/api/ai/modelMarket/key';
    import Card from './card.vue';
    import { getModelTypeTags, modelPlatforms, modelTags, statusOptions } from './modelOptions';

    const props = defineProps({ mine: Boolean });
    const { proxy } = getCurrentInstance();
    const { ai_model_platform, ai_model_tag } = proxy.useDict('ai_model_platform', 'ai_model_tag');
    const tags = computed(() => modelTags(ai_model_tag.value));
    const modelTypeTags = computed(() => getModelTypeTags(ai_model_tag.value));
    const searchItems = computed(() => {
        const items = [
            { label: '模型名称', prop: 'name', component: { is: 'input' } },
            { label: '模型平台', prop: 'platform', component: { is: 'select', options: modelPlatforms(ai_model_platform.value) } },
            { label: '模型能力', prop: 'platformTag', component: { is: 'select', options: tags.value } }
        ];
        if (!props.mine) {
            items.push({ label: '配置状态', prop: 'status', component: { is: 'select', options: statusOptions } });
        }
        return items;
    });

    // 列显隐信息
    const columns = ref([
        { key: 1, label: 'API 地址', visible: true },
        { key: 2, label: '密钥', visible: true }
    ]);
    const getColumnVisibility = (key) => {
        const column = columns.value.find((col) => col.key === key);
        // 如果没有找到对应列配置，默认显示
        if (!column) return true;
        // 如果找到对应列配置，根据visible属性来控制显示
        return column.visible;
    };

    const showKeyOpen = ref(false);
    const loading = ref(true);
    const total = ref(0);
    const keyTableTitle = ref('');
    const currentPlatform = ref('');
    const keyList = ref([]);
    const router = useRouter();
    const data = reactive({
        form: {
            platformKeyList: []
        },
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            name: null,
            apiKey: null,
            platform: null,
            platformTag: null,
            url: null,
            status: null,
            createTime: null
        },
        rules: {
            apiKey: [{ required: true, message: '密钥不能为空', trigger: 'blur' }],
            url: [{ required: true, message: 'API地址不能为空', trigger: 'blur' }],
            name: [{ required: true, message: '模型名称不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    /** 查询API密钥列表 */
    let requestVersion = 0;
    async function getList() {
        const version = ++requestVersion;
        const fetchPage = props.mine ? myModelPage : listKey;
        loading.value = true;
        try {
            const { data } = await fetchPage({
                ...queryParams.value,
                name: queryParams.value.name?.trim() || undefined
            });
            if (version !== requestVersion) return;
            keyList.value = data.rows || [];
            total.value = data.total || 0;
        } catch {
            if (version === requestVersion) {
                keyList.value = [];
                total.value = 0;
            }
        } finally {
            if (version === requestVersion) loading.value = false;
        }
    }

    // 表单重置
    function reset() {
        form.value = { platformKeyList: [] };
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        getList();
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        if (row.platform === 'Ollama') {
            columns.value[0].visible = true;
            columns.value[1].visible = false;
            rules.value.url = [{ required: true, message: 'API地址不能为空', trigger: 'blur' }];
        } else if (row.platform === 'OpenAI') {
            columns.value[0].visible = true;
            columns.value[1].visible = true;
            rules.value.url = [{ required: true, message: 'API地址不能为空', trigger: 'blur' }];
        } else {
            columns.value[0].visible = false;
            columns.value[1].visible = true;
            delete rules.value.url;
        }
        keyTableTitle.value = '密钥设置';
        currentPlatform.value = row.platform;
        listByPlatform(row.platform).then((response) => {
            form.value.platformKeyList = response.data || [];
            showKeyOpen.value = true;
        });
    }

    const addItem = () => {
        form.value.platformKeyList.push(itemData());
    };

    const itemData = () => {
        return {
            platform: currentPlatform.value,
            name: '',
            apiKey: '',
            url: ''
        };
    };

    function handleClose() {
        reset();
        showKeyOpen.value = false;
    }

    // 删除操作
    function deleteItem(index, row) {
        if (row.id) {
            proxy.$modal
                .confirm(`是否确认删除名称为【${row.name}】的密钥？`)
                .then(() => {
                    // 根据索引删除数据
                    form.value.platformKeyList.splice(index, 1);
                    // 最后一条清空不删掉
                    form.value.platformKeyList.length === 0 &&
                        form.value.platformKeyList.push(itemData());
                })
                .catch(() => {});
        } else {
            // 根据索引删除数据
            form.value.platformKeyList.splice(index, 1);
            // 最后一条清空不删掉
            form.value.platformKeyList.length === 0 && form.value.platformKeyList.push(itemData());
        }
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['handleRef'].validate(async (valid) => {
            if (valid) {
                const data = {
                    platform: currentPlatform.value,
                    keyList: form.value.platformKeyList
                };
                submitBatch(data).then((response) => {
                    proxy.$modal.msgSuccess('设置成功');
                    showKeyOpen.value = false;
                    getList();
                });
            }
        });
    }

    function routeTo(_link, row) {
        router.push({
            path: props.mine ? '/system/ai/myModel/detail' : '/system/ai/modelMarket/detail',
            query: { platform: row.platform }
        });
    }

    getList();
</script>

<style scoped lang="scss">
    .app-container {
        padding-bottom: 45px;
        overflow-x: hidden;

        .pagecont-bottom {
            position: fixed;
            bottom: 0;
            width: 100%;
            left: 0;
            height: 60px;
            background: var(--qt-surface-background);
            border-radius: var(--qt-radius-small);
            line-height: 60px;
            margin: 0;
            padding: 0 18px 0px 0;
            flex: none;

            .pagination-container {
                margin-top: 0;
            }
        }
    }

    .platform-content {
        flex: 1;
        min-height: 0;
        overflow-y: auto;
    }

    .platform-empty {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        height: calc(100% - 15px);
        margin-top: 15px;
        background: var(--qt-surface-background);
    }

    :deep(.key-config-dialog .el-dialog__body) {
        overflow: auto;
        padding: var(--qt-space-5) 40px 5px 40px !important;
    }

    :deep(.card-container) {
        padding: 15px 0px;
    }
</style>

<style scoped>
.button-spacing {
  margin-bottom: 15px;
}

.table-size {
  width: 100%;
}
</style>
