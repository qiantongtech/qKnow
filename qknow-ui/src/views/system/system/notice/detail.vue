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
  @file src/views/system/system/notice/detail.vue
  @description Implements the system system notice detail view and its page interactions.
  @author chuhongen
  @created 2026-08-25
-->

<template>
  <div id="top" class="container">
    <p class="title">{{ notice.noticeTitle }}</p>
    <p class="time">
      时间：{{ notice.createTime }}<span class="separator">丨</span>作者：{{
        formatCreator(notice)
      }}
    </p>
    <div id="notice-content" class="content">
      <div class="content-line">
        <template
          v-if="notice.noticeContent != null && notice.noticeContent !== ''"
        >
          <div v-html="notice.noticeContent"></div>
        </template>
        <div v-else class="empty">
          <img
            src="@/assets/common/images/empty-state/no-data.png"
            alt="暂无公告内容"
          />
          <span>暂无公告内容</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="NoticeDetail">
import moment from "moment";

import { getNotice } from "@/api/system/system/notice.js";
import { useCreatorPhones } from "@/utils/useCreatorPhones";

const { formatCreator } = useCreatorPhones();
const route = useRoute();
const notice = ref({
  noticeTitle: "",
  noticeContent: "",
  createTime: "",
  createBy: "",
});

watch(
  () => route.query.id,
  (noticeId) => {
    if (noticeId != null && noticeId !== "") {
      loadNotice(noticeId);
    }
  },
  { immediate: true }
);

function loadNotice(noticeId) {
  getNotice(noticeId).then((response) => {
    notice.value = response.data || {};
    if (notice.value.createTime) {
      notice.value.createTime = moment(notice.value.createTime).format(
        "YYYY-MM-DD"
      );
    }
  });
}
</script>

<style scoped lang="scss">
.container {
  min-height: calc(100vh - 94px) !important;
  margin: 15px;
  padding: var(--qt-space-5) 0;
  scroll-behavior: smooth;
  background-color: var(--qt-surface-background);
}

.header-line {
  width: 4px;
  height: 28px;
  margin: 0 auto 10px;
  border-radius: var(--qt-radius-small);
  background-color: var(--el-color-primary);
}

.title {
  display: inline-block;
  width: 100%;
  margin: 10px 0;
  color: var(--qt-text-primary);
  font-size: 28px;
  font-weight: var(--qt-font-weight-bold);
  text-align: center;
  word-break: break-word;
}

.time {
  width: 100%;
  margin: 10px 0;
  color: #999999;
  font-size: var(--qt-font-size-base);
  text-align: center;
}

.separator {
  margin: 0 6px;
}

.content {
  max-width: 920px;
  margin: 0 auto;
  padding: 0 10px;
  overflow-wrap: break-word;
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
  line-height: 1.8;

  :deep(.content-line) {
    padding: 10px 0;
    border-top: 1px dashed #dddddd;
    border-bottom: 1px dashed #dddddd;
  }

  :deep(h1),
  :deep(h2),
  :deep(h3) {
    margin: 0.67em 0;
    font-weight: 600;
  }

  :deep(h1) {
    font-size: 2em;
  }

  :deep(h2) {
    margin: 0.83em 0;
    font-size: 1.5em;
  }

  :deep(h3) {
    font-size: 1.17em;
  }

  :deep(p) {
    margin: 1em 0;
  }

  :deep(ul),
  :deep(ol) {
    margin: 1em 0;
    padding-left: 2em;
  }

  :deep(img) {
    display: block;
    width: 100%;
    height: auto;
    margin: 1em 0;
    border-radius: var(--qt-radius-small);
    text-align: center;
  }

  :deep(a) {
    color: var(--el-color-primary);
    text-decoration: underline;
  }

  :deep(pre) {
    padding: var(--qt-space-3);
    overflow-x: auto;
    color: #f8f8f2;
    background: #23241f;
    border-radius: var(--qt-radius-small);
    white-space: pre-wrap;
    word-wrap: break-word;
  }

  :deep(blockquote) {
    margin: 5px 0;
    padding-left: var(--qt-space-4);
    border-left: 4px solid #cccccc;
  }
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: var(--qt-text-secondary);
  background: var(--qt-surface-background);

  img {
    width: 300px;
    height: 300px;
  }
}
</style>
