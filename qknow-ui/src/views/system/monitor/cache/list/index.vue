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
  @file src/views/system/monitor/cache/list/index.vue
  @description Implements the system monitor cache list index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div class="app-container">
        <el-row :gutter="10">
            <el-col :span="8">
                <el-card class="card-size">
                    <template #header>
                        <collection class="collection-alignment" />
                        <span class="span-alignment">缓存列表</span>
                        <el-button
                          link
                          type="primary"
                          icon="Refresh"
                          @click="refreshCacheNames()"
                          class="button-appearance"
                        ></el-button>
                    </template>
                    <el-table
                      v-loading="loading"
                      stripe
                      :data="cacheNames"
                      :height="tableHeight"
                      highlight-current-row
                      @row-click="getCacheKeys"
                      class="table-size"
                    >
                        <el-table-column label="序号" width="60" type="index"></el-table-column>

                        <el-table-column
                          label="缓存名称"
                          align="center"
                          prop="cacheName"
                          :show-overflow-tooltip="true"
                          :formatter="nameFormatter"
                        ></el-table-column>

                        <el-table-column
                          label="备注"
                          align="center"
                          prop="remark"
                          :show-overflow-tooltip="{ effect: 'light' }"
                        />
                        <el-table-column
                          label="操作"
                          width="60"
                          align="center"
                          class-name="small-padding fixed-width"
                        >
                            <template #default="scope">
                                <el-button
                                  link
                                  type="danger"
                                  icon="Delete"
                                  @click="handleClearCacheName(scope.row)"
                                ></el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-card>
            </el-col>

            <el-col :span="8">
                <el-card class="card-size">
                    <template #header>
                        <key class="collection-alignment" />
                        <span class="span-alignment">键名列表</span>
                        <el-button
                          link
                          type="primary"
                          icon="Refresh"
                          @click="refreshCacheKeys()"
                          class="button-appearance"
                        ></el-button>
                    </template>
                    <el-table
                      v-loading="subLoading"
                      stripe
                      :data="cacheKeys"
                      :height="tableHeight"
                      highlight-current-row
                      @row-click="handleCacheValue"
                      class="table-size"
                    >
                        <el-table-column label="序号" width="60" type="index"></el-table-column>
                        <el-table-column
                          label="缓存键名"
                          align="center"
                          :show-overflow-tooltip="true"
                          :formatter="keyFormatter"
                        >
                        </el-table-column>
                        <el-table-column
                          label="操作"
                          width="60"
                          align="center"
                          class-name="small-padding fixed-width"
                        >
                            <template #default="scope">
                                <el-button
                                  link
                                  type="danger"
                                  icon="Delete"
                                  @click="handleClearCacheKey(scope.row)"
                                ></el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                </el-card>
            </el-col>

            <el-col :span="8">
                <el-card :bordered="false" class="card-size">
                    <template #header>
                        <document class="collection-alignment" />
                        <span class="span-alignment">缓存内容</span>
                        <el-button
                          link
                          type="primary"
                          @click="handleClearCacheAll()"
                          class="button-appearance"
                        >
                            <i class="iconfont-mini icon-a-shuaxinxianxing mr5"></i>
                            清理全部</el-button>
                    </template>
                    <el-form :model="cacheForm">
                        <el-row :gutter="32">
                            <el-col :offset="1" :span="22">
                                <el-form-item label="缓存名称:" prop="cacheName">
                                    <el-input v-model="cacheForm.cacheName" :readOnly="true" />
                                </el-form-item>
                            </el-col>
                            <el-col :offset="1" :span="22">
                                <el-form-item label="缓存键名:" prop="cacheKey">
                                    <el-input v-model="cacheForm.cacheKey" :readOnly="true" />
                                </el-form-item>
                            </el-col>
                            <el-col :offset="1" :span="22">
                                <el-form-item label="缓存内容:" prop="cacheValue">
                                    <el-input
                                      v-model="cacheForm.cacheValue"
                                      type="textarea"
                                      :rows="8"
                                      :readOnly="true"
                                    />
                                </el-form-item>
                            </el-col>
                        </el-row>
                    </el-form>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup name="CacheList">
    import {
        listCacheName,
        listCacheKey,
        getCacheValue,
        clearCacheName,
        clearCacheKey,
        clearCacheAll
    } from '@/api/system/monitor/cache.js';

    const { proxy } = getCurrentInstance();

    const cacheNames = ref([]);
    const cacheKeys = ref([]);
    const cacheForm = ref({});
    const loading = ref(true);
    const subLoading = ref(false);
    const nowCacheName = ref('');
    const tableHeight = ref(window.innerHeight - 200);

    /** 查询缓存名称列表 */
    function getCacheNames() {
        loading.value = true;
        listCacheName().then((response) => {
            cacheNames.value = response.data;
            loading.value = false;
        });
    }

    /** 刷新缓存名称列表 */
    function refreshCacheNames() {
        getCacheNames();
        proxy.$modal.msgSuccess('刷新缓存列表成功');
    }

    /** 清理指定名称缓存 */
    function handleClearCacheName(row) {
        clearCacheName(row.cacheName).then((response) => {
            proxy.$modal.msgSuccess('清理缓存名称[' + row.cacheName + ']成功');
            getCacheKeys();
        });
    }

    /** 查询缓存键名列表 */
    function getCacheKeys(row) {
        const cacheName = row !== undefined ? row.cacheName : nowCacheName.value;
        if (cacheName === '') {
            return;
        }
        subLoading.value = true;
        listCacheKey(cacheName).then((response) => {
            cacheKeys.value = response.data;
            subLoading.value = false;
            nowCacheName.value = cacheName;
        });
    }

    /** 刷新缓存键名列表 */
    function refreshCacheKeys() {
        getCacheKeys();
        proxy.$modal.msgSuccess('刷新键名列表成功');
    }

    /** 清理指定键名缓存 */
    function handleClearCacheKey(cacheKey) {
        clearCacheKey(cacheKey).then((response) => {
            proxy.$modal.msgSuccess('清理缓存键名[' + cacheKey + ']成功');
            getCacheKeys();
        });
    }

    /** 列表前缀去除 */
    function nameFormatter(row) {
        return row.cacheName.replace(':', '');
    }

    /** 键名前缀去除 */
    function keyFormatter(cacheKey) {
        return cacheKey.replace(nowCacheName.value, '');
    }

    /** 查询缓存内容详细 */
    function handleCacheValue(cacheKey) {
        getCacheValue(nowCacheName.value, cacheKey).then((response) => {
            cacheForm.value = response.data;
        });
    }

    /** 清理全部缓存 */
    function handleClearCacheAll() {
        clearCacheAll().then((response) => {
            proxy.$modal.msgSuccess('清理全部缓存成功');
        });
    }

    getCacheNames();
</script>

<style scoped>
.card-size {
  height: calc(100vh - 125px);
}

.collection-alignment {
  width: 1em;
  height: 1em;
  vertical-align: middle;
}

.span-alignment {
  vertical-align: middle;
}

.el-button.button-appearance {
  float: right;
  padding: 3px 0;
}

.table-size {
  width: 100%;
}
</style>
