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
  @file src/layout/components/Navbar.vue
  @description Renders the components application layout.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div class="navbar">
    <logo
      v-if="appStore.sidebar.hide && isOnlyLogoRoute"
      :collapse="false"
      :current-route="route.path"
      class="navbar-logo"
    />
    <qt-sidebar-toggle
      id="hamburger-container"
      :is-active="appStore.sidebar.opened"
      @toggleClick="toggleSideBar"
      class="hamburger-container"
    />
    <qt-breadcrumb
      v-if="!settingsStore.topNav"
      id="breadcrumb-container"
      class="breadcrumb-container"
    />
    <qt-top-nav
      v-if="settingsStore.topNav"
      id="topmenu-container"
      @getRouter="getRouter"
      class="topmenu-container"
      :class="{ 'has-navbar-logo': appStore.sidebar.hide && isOnlyLogoRoute }"
    />

    <div class="right-menu">
      <template v-if="appStore.device !== 'mobile'">
        <div v-if="showSelector && knowledgeBaseId" class="page-form">
          <el-form
            :model="route.params"
            :rules="selectorRules"
            ref="queryRef"
            :inline="true"
            label-width="93px"
            class="btn-style"
          >
            <el-form-item label="" prop="knowledgeBaseId">
              <el-select
                :fit-input-width="true"
                v-model="knowledgeBaseId"
                placeholder="请选择所属知识库"
                popper-class="custom-option-style"
                @change="knowledgeBaseIdChange"
                class="select-size"
              >
                <el-option
                  v-for="item in knowledgeBaseOptions"
                  :key="item.id"
                  :label="item.name"
                  :value="String(item.id)"
                >
                  <template #default>
                    <template v-if="item.name.length > 10">
                      <el-tooltip
                        placement="left"
                        :content="item.name"
                        effect="dark"
                      >
                        <div class="ellipsis-option">{{ item.name }}</div>
                      </el-tooltip>
                    </template>
                    <template v-else>
                      <div class="ellipsis-option">{{ item.name }}</div>
                    </template>
                  </template>
                </el-option>
              </el-select>
            </el-form-item>
          </el-form>
        </div>
        <el-popover
          trigger="hover"
          popper-style="
                        width: 336px;
                        height: 360px;
                        background: #FFFFFF;
                        box-shadow: 0px 2px 8px 0px rgba(0,0,0,0.15);
                        padding:0;
                    "
        >
          <template #reference>
            <el-badge
              :value="msgCount"
              :max="99"
              :offset="[0, 0]"
              :hidden="msgCount == 0"
              class="badge"
              :class="msgCount > 0 ? 'flash' : ''"
            >
              <!--                            <i-->
              <!--                                class="iconfont right-menu-item hover-effect"-->
              <!--                                style="font-size: 22px"-->
              <!--                            >&#xebe7;</i>-->
              <i
                class="iconfont icon-a-dingbulingdangxianxing right-menu-item hover-effect notification-icon"
              ></i>
            </el-badge>
          </template>
          <template #default>
            <el-tabs
              v-model="activeMsg"
              stretch
              @tab-click="handleClick"
              class="mag-tabs"
            >
              <el-tab-pane label="消息提醒" name="first">
                <div class="message-list">
                  <div
                    v-for="(msg, index) in messages"
                    :key="index"
                    @click="clickViewMessage(msg)"
                    class="msg-item"
                  >
                    <img
                      src="@/assets/common/images/layout/msg/icon1.png"
                      alt=""
                      class="icon"
                    />
                    <div class="content">
                      <div class="title">{{ msg.title }}</div>
                      <div class="time">{{ msg.time }}</div>
                    </div>
                  </div>
                  <el-empty
                    v-show="messages.length === 0"
                    :image-size="100"
                    description="暂无消息"
                    class="empty-block"
                  />
                </div>
              </el-tab-pane>
              <el-tab-pane label="通知" name="second">
                <!--                <message-list :msg-category="'first'"></message-list>-->
                <div class="message-list">
                  <div
                    v-for="msg in noticeList"
                    :key="msg.noticeId"
                    v-show="msg.entityType == 1"
                    @click="clickViewMessage(msg)"
                    class="msg-item"
                  >
                    <img
                      src="@/assets/common/images/layout/msg/icon1.png"
                      alt=""
                      class="icon"
                    />
                    <div class="content">
                      <div class="title">{{ msg.title }}</div>
                      <div class="time">{{ msg.time }}</div>
                    </div>
                  </div>
                </div>
              </el-tab-pane>
              <el-tab-pane label="公告" name="third">
                <!--                <message-list :msg-category="'second'"></message-list>-->
                <div class="message-list">
                  <div
                    v-for="msg in noticeList"
                    :key="msg.noticeId"
                    v-show="msg.entityType == 2"
                    @click="clickViewMessage(msg)"
                    class="msg-item"
                  >
                    <img
                      src="@/assets/common/images/layout/msg/icon1.png"
                      alt=""
                      class="icon"
                    />
                    <div class="content">
                      <div class="title">{{ msg.title }}</div>
                      <div class="time">{{ msg.time }}</div>
                    </div>
                  </div>
                </div>
              </el-tab-pane>
            </el-tabs>
            <div class="msg-btns">
              <div @click="clearNotification" class="btn-item">全部已读</div>
              <div @click="messageDetail" class="btn-item">查看更多</div>
            </div>
          </template>
        </el-popover>
        <qt-header-search id="header-search" class="right-menu-item" />
      </template>
      <div class="avatar-container">
        <el-dropdown
          trigger="click"
          @command="handleCommand"
          class="right-menu-item hover-effect"
        >
          <div class="avatar-wrapper">
            <img :src="userStore.avatar" class="user-avatar" />
            <span class="nick-name">{{ userStore.nickName }}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <router-link to="/user/profile">
                <el-dropdown-item>个人中心</el-dropdown-item>
              </router-link>
              <el-dropdown-item
                v-if="settingsStore.showSettings"
                command="setLayout"
              >
                <span>布局设置</span>
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <span>退出登录</span>
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <el-dialog
      title="消息详情"
      v-model="openView"
      width="800px"
      draggable
      destroy-on-close
      class="qt-record-detail-dialog"
    >
      <el-form label-width="100px">
        <el-row :gutter="20">
          <el-col :offset="4">
            <el-form-item label="创建时间：">
              <div class="form-value-ifon">
                {{ parseTime(viewData.createTime, '{y}-{m}-{d} {h}:{i}') || '-' }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :offset="4">
            <el-form-item label="消息标题：">
              <div class="form-value-ifon">
                {{ viewData.title }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :offset="4">
            <el-form-item label="消息内容：">
              <div v-html="viewData.content"></div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button auto-insert-space @click="openView = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { onMounted, ref, watch } from "vue";

import { ElMessageBox } from "element-plus";
import picomatch from "picomatch";

import QtBreadcrumb from "@/components/QtBreadcrumb";
import QtTopNav from "@/components/QtTopNav";
import QtSidebarToggle from "@/components/QtSidebarToggle";
import QtHeaderSearch from "@/components/QtHeaderSearch";
import useAppStore from "@/store/system/app";
import useUserStore from "@/store/system/user";
import useSettingsStore from "@/store/system/settings";
import defaultSettings from "@/settings";
import Logo from "./Sidebar/Logo";
import {
  getNum,
  listMessage,
  readAll,
} from "@/api/system/system/message/message";
import { loginOut } from "@/api/system/ssoAuth.js";
import { listNotice } from "@/api/system/system/notice";
import { getKmcKnowledgeBaseList } from "@/api/kmc/knowledgeBase/knowledgeBase.js";

// 认证模式
const authType = import.meta.env.VITE_APP_AUTH_TYPE;

const route = useRoute();
const router = useRouter();
const appStore = useAppStore();
const userStore = useUserStore();
const settingsStore = useSettingsStore();
const { proxy } = getCurrentInstance();
const isOnlyLogoRoute = computed(() => {
  const navbarLogoRoutes = defaultSettings.navbarLogoRoutes || [];
  console.log("navbarLogoRoutes", navbarLogoRoutes);
  return navbarLogoRoutes.some((logoPath) => route.path.startsWith(logoPath));
});

// 默认选择的消息类型
const activeMsg = ref("first");

const isFlag = ref(false);
const showSelector = computed(() => isFlag.value);
const knowledgeBaseOptions = ref([]);
const knowledgeBaseId = ref("");

watch(
  () => route.params.kbId,
  (val) => {
    knowledgeBaseId.value = val;
    if (val) {
      getKnowledgeBase();
    }
  },
  { immediate: true }
);

// 知识库或知识图谱下拉框逻辑
function knowledgeBaseIdChange(value) {
  // if (route.meta.activeMenu) {
  //   proxy.$tab.closeOpenPage({
  //     path: route.meta.activeMenu.replace(":kbId", value),
  //     query: route.query
  //   })
  // }
  const obj = {
    path: "/kmc/" + value + "/kmcDocument",
  };
  proxy.$tab.openPage(obj);
  proxy.$tab.closeOtherPage(obj);
}

function getKnowledgeBase() {
  getKmcKnowledgeBaseList().then((res) => {
    knowledgeBaseOptions.value = res.data;
  });
}
const selectorRules = ref({
  knowledgeBaseId: [
    { required: true, message: "请选择知识库或知识图谱", trigger: "change" },
  ],
});

const openView = ref(false);
const viewData = ref({
  title: "",
  content: "",
  createTime: "",
});

function clickViewMessage(msg) {
  // 通知公告使用独立详情页，保证从顶部通知和首页公告进入的内容保持一致。
  if (msg && msg.noticeId != null) {
    router.push({
      path: "/system/notice/detail",
      query: { id: msg.noticeId },
    });
    return;
  }

  console.log("消息 " + JSON.stringify(msg));
  openView.value = true;
  viewData.value.title = msg.title;
  viewData.value.content = msg.noticeContent;
  viewData.value.createTime = msg.createTime ?? msg.time;
}

/**
 * 检查路径是否匹配任何模式
 * @param {string} path - 要检查的路径
 * @param {string[]} patterns - 模式数组
 * @returns {boolean} 是否匹配
 */
function matchPatterns(path, patterns) {
  return patterns.some((pattern) => picomatch(pattern)(path));
}

function getRouter(path) {
  const paths = ["kmc"];
  const notPaths = ["/kmc/knowledgeBase/**"];
  const firstPath = path.split("/")[1];

  console.log("path", path);
  //处理特殊页面的导航logo展开部分
  if (path == "/kmc/knowledgeBase") {
    const appStore = useAppStore();
    appStore.sidebar.opened = true;
  }
  if (paths.includes(firstPath) && !matchPatterns(path, notPaths)) {
    isFlag.value = true;
  } else {
    isFlag.value = false;
  }
}

// 消息通知数量
const msgCount = ref(0);
const messages = ref([]);
const noticeList = ref([]);
getMessageNum(); // 第一次主要获取消息

const wsUri =
  import.meta.env.VITE_APP_WEBSOCKET_API +
  "/websocket/message/" +
  userStore.userId;
// 建立socket连接
const ws = new WebSocket(wsUri);

const initWebSocket = () => {
  //查询通知公告
  listNotice().then((response) => {
    console.log("---------- response.rows-------------", response);
    response.rows.forEach((item) => {
      item.title = item.noticeTitle;
      item.entityType = item.noticeType;
      item.time =
        item.updateTime != undefined && item.updateTime != null
          ? formatTimestamp(item.updateTime)
          : proxy.parseTime(item.createTime, '{y}-{m}-{d} {h}:{i}');
    });
    noticeList.value = response.rows;
    console.log("----------noticeList-------------", noticeList.value);
    // messages.value.push(messageData)
  });

  //查询未读消息通知
  listMessage({
    receiverId: userStore.userId,
    hasRead: 0,
    pageNum: 1,
    pageSize: 1000,
  }).then((response) => {
    response.data.rows.forEach((item) => {
      item.time = item.updateTime ?? proxy.parseTime(item.createTime, '{y}-{m}-{d} {h}:{i}');
      item.entityType = item.category;
      // item.title = item.title
    });
    messages.value = [...response.data.rows, ...messages.value];
    msgCount.value = messages.value ? messages.value.length : 0;
    console.log("------messages.value----", messages.value);
  });
  ws.onmessage = (event) => {
    // 服务端推送数据
    // console.log('===服务端推送数据=========>',event.data)
    const messageData = JSON.parse(event.data);
    console.log("===监测数据 messageData=========>", messageData);
    if (messageData) {
      messageData.time =
        messageData.updateTime != undefined && messageData.updateTime != null
          ? formatTimestamp(messageData.updateTime)
          : proxy.parseTime(messageData.createTime, '{y}-{m}-{d} {h}:{i}');
      // messages.value.push(messageData)
      messages.value = [messageData, ...messages.value];
    }
    console.log("===存储的数据 messages=========>", messages.value);
    // 消息数量更新
    msgCount.value = messages.value ? messages.value.length : 0;
  };
};

onMounted(() => {
  initWebSocket();
});
// 页面注销
onBeforeUnmount(() => {
  console.log("------页面注销----");
  ws.close(); // 关闭socket
});

// 格式化时间戳为 YYYY-MM-DD HH:mm:ss 格式
function formatTimestamp(timestamp) {
  const date = new Date(timestamp);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0"); // 月份从0开始
  const day = String(date.getDate()).padStart(2, "0");
  const hours = String(date.getHours()).padStart(2, "0");
  const minutes = String(date.getMinutes()).padStart(2, "0");
  const seconds = String(date.getSeconds()).padStart(2, "0");

  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

// 消息查询
function getMessageNum() {
  getNum();
}

// tab-click 事件处理函数
const handleClick = (tab) => {
  console.log("当前选中的 tab:", tab.props); // tab 是一个对象，包含当前被点击的 tab 的信息
  activeMsg.value = tab.props.name;
};

function toggleSideBar() {
  appStore.toggleSideBar();
}

function handleCommand(command) {
  switch (command) {
    case "setLayout":
      setLayout();
      break;
    case "logout":
      logout();
      break;
    default:
      break;
  }
}

function logout() {
  ElMessageBox.confirm("确定注销并退出系统吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      userStore.logOut().then(() => {
        if (authType === "sso") {
          // 退出统一认证中心的登录状态
          loginOut(userStore.userId).then(() => {
            location.href = "/index";
          });
        } else {
          location.href = "/index";
        }
      });
    })
    .catch(() => {});
}

const emits = defineEmits(["setLayout"]);

function setLayout() {
  emits("setLayout");
}

function messageDetail() {
  if (activeMsg.value == "first") {
    router.push({ path: "/bases/message" });
  } else {
    router.push({ path: "/system/notice" });
  }
}

function clearNotification() {
  readAll().then(() => {
    messages.value = [];
    msgCount.value = 0;
    ElMessage.success("已全部已读！");
  });
}
</script>

<style lang="scss" scoped>
.ellipsis-option {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  width: 100%;
}

.custom-option-style .el-select-dropdown__item {
  display: flex;
  align-items: center;
}

:deep(.el-select__wrapper) {
  box-shadow: 0 0 0 1px var(--qt-border-color) inset;
  border-radius: var(--qt-radius-small) !important;
}

.message-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  height: 100%;
  box-sizing: border-box;
  overflow-y: auto;
  overflow-x: hidden;
}

.msg-item {
  cursor: pointer;
  display: flex;
  align-items: center;
  width: 100%;
  padding: 10px var(--qt-space-4);
  margin-bottom: 10px;
  background: #f9f9f9;
  border-radius: var(--qt-radius-medium);
}

.icon {
  width: 34px;
  height: 34px;
  margin-right: var(--qt-space-3);
}

.content {
  .title {
    font-size: var(--qt-font-size-base);
    font-weight: var(--qt-font-weight-medium);
    color: rgba(0, 0, 0, 0.85);
    margin-bottom: 6px;
  }

  .time {
    font-size: 12px;
    color: rgba(0, 0, 0, 0.45);
  }
}

.navbar {
  height: 60px;
  overflow: hidden;
  position: relative;
  text-align: center;
  line-height: 60px;
  background: url(@/assets/common/images/layout/navbar-background.jpg) no-repeat center
    center;
  background-size: 100% 100%;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.15);

  :deep(.el-menu) {
    background-color: transparent;
    padding-top: 0;
    padding-bottom: 0;
    display: flex;
    align-items: center;
    padding: 0 var(--qt-space-4);
    border-bottom: none;
  }

  .navbar-logo {
    float: left;
    width: 200px !important;
    height: 100% !important;
    background-color: transparent !important;

    :deep(.sidebar-logo-link) {
      background-color: transparent !important;
    }

    // :deep(.sidebar-logo) {
    //   height: 48px !important;
    //   margin-top: 6px !important;
    //   transform: none !important;
    // }
  }

  .hamburger-container {
    line-height: 60px;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background var(--qt-motion-duration);
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }

  .breadcrumb-container {
    float: left;
  }

  .topmenu-container {
    position: absolute;
    left: 40px;
    right: var(--topnav-right-offset, 430px);
    overflow: hidden;
    &.has-navbar-logo {
      left: 200px;
    }
  }

  .right-menu {
    float: right;
    height: 100%;
    line-height: 60px;
    display: flex;

    &:focus {
      outline: none;
    }

    .page-form {
      display: flex;
      align-items: center;

      .el-form-item {
        margin-bottom: 0;
        margin-right: 15px;
      }
    }

    .right-menu-item {
      display: inline-block;
      padding: 0 var(--qt-space-2);
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.notification-icon {
        font-size: 20px;
      }

      &.hover-effect {
        cursor: pointer;
        transition: background var(--qt-motion-duration);

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }

    .avatar-container {
      margin: 0 15px 0 0;

      .avatar-wrapper {
        display: flex;
        align-items: center;
        margin-top: 10px;
        position: relative;

        .user-avatar {
          cursor: pointer;
          width: 40px;
          height: 40px;
          border-radius: 20px;
        }

        .nick-name {
          font-size: 15px;
          /*font-weight: bold;*/
          // color: rgba(0, 0, 0, 0.65);
          color: var(--themeColor);
          display: inline-block;
          margin-left: 10px;
        }

        i {
          cursor: pointer;
          position: absolute;
          right: -20px;
          top: 25px;
          font-size: 12px;
        }
      }
    }
  }

  .flash :deep(.el-badge__content.is-fixed) {
    animation: twinkle 1s infinite;
    /*margin-top: 16px;*/
    margin-right: 6px;
  }

  /* 定义闪烁的动画 */
  @keyframes twinkle {
    0% {
      opacity: 1; /* 完全可见 */
    }
    50% {
      opacity: 0.3; /* 半透明 */
    }
    100% {
      opacity: 1; /* 完全可见 */
    }
  }

  .badge :deep(.el-badge__content.is-fixed) {
    top: 20px;
    transform: translateY(-50%) translateX(64%);
  }
}

.mag-tabs {
  height: calc(100% - 50px);

  :deep(.el-tabs__item) {
    height: 50px;
    line-height: 50px;
  }

  :deep(.el-tabs__header) {
    margin-bottom: 6px;
  }

  :deep(.el-tabs__content) {
    height: calc(100% - 56px);

    .el-tab-pane {
      height: 100%;
    }
  }
}

.msg-btns {
  display: flex;
  height: 50px;
  line-height: 50px;
  border-top: 1px solid #e6e6e6;

  .btn-item {
    width: 50%;
    text-align: center;
    cursor: pointer;
    color: rgba(0, 0, 0, 0.85);

    &:last-child {
      border-left: 1px solid #e6e6e6;
    }
  }
}

</style>

<style scoped>
.select-size {
  width: 200px;
}
</style>
