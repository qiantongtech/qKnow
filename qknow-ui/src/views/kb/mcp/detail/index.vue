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
  @file src/views/kb/mcp/detail/index.vue
  @description Implements the kb mcp detail index view and its page interactions.
  @author fangbiao
  @created 2026-07-30
-->

<template>
  <div ref="app-container" class="app-container">
    <div v-show="showSearch" class="pagecont-top div-spacing">
      <div class="infotop">
        <div class="infotop-title mb15">
          <el-tag size="medium" class="id-tag">
            {{ mcpConfigDetail.id }}
          </el-tag>
          <span class="span-spacing">
            {{ mcpConfigDetail.name || "-" }}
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
                <qt-svg-icon :iconClass="'fhs'" class="qt-svg-icon-appearance" />
                返回
              </el-button>
            </el-col>
          </el-row>
        </div>
        <el-row :gutter="3" class="row-spacing-2">
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">名称</div>
              <div class="infotop-row-value">
                {{ mcpConfigDetail.name || '-' }}
              </div>
            </div>
          </el-col>

          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">类型</div>
              <div class="infotop-row-value">
                <!--                {{ mcpConfigDetail.type || '-' }}-->
                <qt-dict-tag :options="bot_mcp_type" :value="mcpConfigDetail.type" />
              </div>
            </div>
          </el-col>

          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">状态</div>
              <div class="infotop-row-value">
                <qt-dict-tag :options="bot_mcp_status" :value="mcpConfigDetail.status" />
              </div>
            </div>
          </el-col>
        </el-row>
        <el-row :gutter="3" class="row-spacing-2">
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">url</div>
              <div class="infotop-row-value">
                {{ mcpConfigDetail.url || '-' }}
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">命令</div>
              <div class="infotop-row-value">
                {{ mcpConfigDetail.command || '-' }}
              </div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">创建时间</div>
              <div class="infotop-row-value">{{ parseTime(mcpConfigDetail.createTime, '{y}-{m}-{d} {h}:{i}') }}</div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="3">
          <el-col :span="24">
            <div class="infotop-row border-top">
              <div class="infotop-row-lable">描述</div>
              <div class="infotop-row-value">
                {{ mcpConfigDetail.description || '-' }}
              </div>
            </div>
          </el-col>
        </el-row>

      </div>
    </div>

    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <el-tab-pane label="工具" name="1">
          <mcp-tool-list :mcpId="id"></mcp-tool-list>
        </el-tab-pane>
      </el-tabs>
    </div>

  </div>
</template>

<script setup name="McpConfig">
import {useRoute,useRouter} from 'vue-router';

import {getMcpConfig} from "@/api/kb/mcp/mcpConfig";
import McpToolList from "@/views/kb/mcp/detail/mcpToolList.vue";

const {proxy} = getCurrentInstance();

const activeName = ref('1')
const {bot_mcp_type, bot_mcp_status} = proxy.useDict("bot_mcp_type", "bot_mcp_status");

const showSearch = ref(true);
const route = useRoute();
const router = useRouter();
let id = route.query.id || 1;
// 监听 id 变化
watch(
    () => route.query.id,
    (newId) => {
      id = newId || 1;  // 如果 id 为空，使用默认值 1
      getMcpConfigDetailById();
    },
    {immediate: true}  // `immediate` 为 true 表示页面加载时也会立即执行一次 watch
);
const data = reactive({
  mcpConfigDetail: {},
  form: {},
});

const {mcpConfigDetail, rules} = toRefs(data);

/** 复杂详情页面上方表单查询 */
function getMcpConfigDetailById() {
  const _id = id;
  getMcpConfig(_id).then(response => {
    mcpConfigDetail.value = response.data;
  });
}

const handleReturn = () => {
  let path = "/kb/mcp";
  router.push({
    path: path,
  });
};

getMcpConfigDetailById();

</script>

<style scoped lang="scss">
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
