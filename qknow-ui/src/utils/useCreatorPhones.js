/*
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
 */

import { onBeforeUnmount, onMounted, ref } from "vue";
import { listUserAll } from "@/api/system/system/user";

export const creatorTableRowsKey = Symbol("creatorTableRows");

let pendingPhones;

/** 同时挂载的列表、详情共用一次查询；完成后释放，不跨页面保留用户号码。 */
function loadCreatorPhones() {
  if (!pendingPhones) {
    pendingPhones = Promise.resolve()
      .then(() => listUserAll())
      .then((response) => {
        const users = response.rows || response.data?.rows || response.data || [];
        return Object.fromEntries(
          (Array.isArray(users) ? users : [])
            .filter((user) => user.userId != null)
            .map((user) => [String(user.userId), String(user.phonenumber || '')])
        );
      })
      .finally(() => {
        pendingPhones = undefined;
      });
  }
  return pendingPhones;
}

/**
 * 复用 qOntology 的创建人电话查询，按用户编号建立响应式电话表。
 * 挂载时查询，翻页与筛选复用结果；组件销毁后忽略迟到响应。
 * @returns {{ creatorPhones: import('vue').Ref, formatCreator: Function, getPhoneNum: Function }}
 */
export function useCreatorPhones() {
  const creatorPhones = ref({});
  let disposed = false;

  onMounted(async () => {
    try {
      const phones = await loadCreatorPhones();
      if (!disposed) creatorPhones.value = phones;
    } catch {
      // 请求层统一提示错误，电话加载失败时仍正常展示创建人姓名。
      if (!disposed) creatorPhones.value = {};
    }
  });

  onBeforeUnmount(() => {
    disposed = true;
  });

  /** 创建人详情展示为“姓名/电话”；缺少号码时只展示姓名。 */
  function formatCreator(record) {
    const name = record?.createBy ?? "";
    const phone = phoneOf(record?.creatorId);
    return [name, phone].filter((value) => value !== "").join("/") || "-";
  }

  function phoneOf(userId) {
    return userId == null ? "" : creatorPhones.value[String(userId)] || "";
  }

  /** 按用户编号读取电话，详情弹框缺号时展示统一占位符。 */
  function getPhoneNum(userId) {
    return phoneOf(userId) || "-";
  }

  return { creatorPhones, formatCreator, getPhoneNum };
}
