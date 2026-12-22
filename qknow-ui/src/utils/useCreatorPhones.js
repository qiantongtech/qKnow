/*
 * This file is part of qOntology.
 *
 * Copyright (c) 2026-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qOntology logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qontology.cn/business/policy.html
 */

import { onBeforeUnmount, onMounted, ref } from "vue";
import { listUserAll } from "@/api/system/system/user";

export const creatorTableRowsKey = Symbol("creatorTableRows");

let pendingPhones;

/** 同时挂载的列表、详情共用一次查询；完成后释放，不跨页面保留用户号码。 */
function loadCreatorPhones() {
  if (!pendingPhones) {
    pendingPhones = Promise.resolve()
      // .then(() => listUserAll())
      // .then((response) => {
      //   const users = response.rows || response.data?.rows || response.data || [];
      //   return Object.fromEntries(
      //     (Array.isArray(users) ? users : [])
      //       .filter((user) => user.userId != null)
      //       .map((user) => [String(user.userId), String(user.phonenumber || '')])
      //   );
      // })
      .then(() => {
        const users = [
          {
            creatorId: null,
            createBy: "吴同",
            createTime: "2026-04-20 09:32:53",
            updaterId: null,
            updateBy: null,
            updateTime: null,
            remark: "管理员",
            userId: 1,
            authId: null,
            userName: "admin",
            password: null,
            nickName: "超级管理员",
            sex: "0",
            deptId: 100,
            deptName: null,
            postName: null,
            roleName: null,
            phonenumber: "15888888888",
            email: "support@qiantong.tech",
            avatar: null,
            status: "0",
            delFlag: "0",
            loginIp: "172.31.0.1",
            loginDate: "2026-12-21T09:14:39.000+08:00",
            dept: {
              creatorId: null,
              createBy: null,
              createTime: null,
              updaterId: null,
              updateBy: null,
              updateTime: null,
              remark: null,
              deptId: 100,
              parentId: null,
              ancestors: null,
              deptName: "江苏千桐科技有限公司",
              orderNum: null,
              leader: null,
              phone: null,
              email: null,
              status: null,
              delFlag: null,
              parentName: null,
              children: [],
            },
            roles: [],
            roleIds: null,
            postIds: null,
            roleId: null,
            admin: true,
          },
          {
            creatorId: null,
            createBy: "吴同",
            createTime: "2026-06-03 14:48:53",
            updaterId: null,
            updateBy: null,
            updateTime: null,
            remark: null,
            userId: 2,
            authId: null,
            userName: "qOntology",
            password: null,
            nickName: "吴同",
            sex: "1",
            deptId: 100,
            deptName: null,
            postName: null,
            roleName: null,
            phonenumber: "13903715097",
            email: "1424384916@qq.com",
            avatar: null,
            status: "0",
            delFlag: "0",
            loginIp: "172.31.0.1",
            loginDate: "2026-12-21T13:39:35.000+08:00",
            dept: {
              creatorId: null,
              createBy: null,
              createTime: null,
              updaterId: null,
              updateBy: null,
              updateTime: null,
              remark: null,
              deptId: 100,
              parentId: null,
              ancestors: null,
              deptName: "江苏千桐科技有限公司",
              orderNum: null,
              leader: null,
              phone: null,
              email: null,
              status: null,
              delFlag: null,
              parentName: null,
              children: [],
            },
            roles: [],
            roleIds: null,
            postIds: null,
            roleId: null,
            admin: false,
          },
        ];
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
