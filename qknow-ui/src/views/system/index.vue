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
  @file src/views/system/index.vue
  @description Implements the system index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <div class="app-container staging-index">
    <!-- 演示环境重要提醒 -->
    <qt-guide-tip v-if="isDemo" tip-id="index" />
    <el-row :gutter="15">
      <el-col
        :xs="24"
        :sm="24"
        :md="18"
        :lg="18"
        class="home-gutter"
      >
        <div class="user-info module-1">
          <div class="info-main">
            <img :src="userStore.avatar" alt="" class="avatar" />
            <div class="info-con">
              <div class="info-con-name">
                上午好，{{ userStore.nickName }} ，祝你开心每一天！
              </div>
              <div class="info-con-desc">
                <span class="span-text"> 系统管理员 </span>
                <el-divider direction="vertical" />
                {{ xljtcont }}
                <!-- 不要再纠缠于“长期”和“短期”，很多时候长期已经成为了现在不做事情的借口 -->
              </div>
            </div>
            <div class="info-btns">
              <div @click="goprofile" class="info-btn">
                <div class="icon"></div>
                <span>个人中心</span>
              </div>
              <div @click="logout" class="info-btn btn-dft">
                <div class="icon"></div>
                <span>退出登录</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col
        :xs="24"
        :sm="24"
        :md="6"
        :lg="6"
        class="home-gutter"
      >
        <!-- 模块2 -->
        <!-- <div class="module-2">
                    <img src="@/assets/modules/sys/images/index/weather.png" alt="" srcset="" />
                </div> -->
        <div class="module-2">
          <!-- <iframe
            width="100%"
            scrolling="no"
            height="150"
            frameborder="0"
            allowtransparency="true"
            src="https://i.tianqi.com?c=code&id=21&icon=1&site=12"
          ></iframe> -->
          <qt-weather />
        </div>
      </el-col>

      <el-col
        :xs="24"
        :sm="24"
        :md="18"
        :lg="18"
        class="home-gutter"
      >
        <!-- 模块3 -->
        <div class="module-3">
          <div
            v-for="item in module1"
            :key="item.name"
            class="module-item"
          >
            <!-- <router-link to="/sy/index"> -->
            <div class="module-item-t">
              <div class="module-item-t-l">
                <div class="name">{{ item.name }}</div>
                <span>{{ item.value }}</span>
              </div>
              <img :src="item.img" class="module-item-t-r" />
            </div>
            <!-- </router-link> -->

            <div class="module-item-border"></div>
            <div class="module-item-data">
              <span>周同比：</span>
              <span
                :class="[item.up ? 'data-up' : 'data-down']"
              >{{ item.speed }}%
              </span>
            </div>
          </div>
        </div>

        <el-row :gutter="15">
          <el-col
            :xs="24"
            :sm="24"
            :md="12"
            :lg="12"
          >
            <!-- 模块4 饼图 -->
            <div class="module-4 border-item">
              <div class="border-item-head">
                <span class="head-title">文件类型统计 </span>
              </div>
              <div class="border-item-body">
                <div ref="module4ChartRef" class="chart-container"></div>
              </div>
            </div>
          </el-col>
          <el-col
            :xs="24"
            :sm="24"
            :md="12"
            :lg="12"
          >
            <!-- 模块3 柱状图 -->
            <div class="module-5 border-item">
              <div class="border-item-head">
                <span class="head-title">近7日抽取数量统计</span>
              </div>
              <div class="border-item-body">
                <div ref="module5ChartRef" class="chart-container"></div>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-col>

      <el-col
        :xs="24"
        :sm="24"
        :md="6"
        :lg="6"
        class="home-gutter"
      >
        <div class="border-item module-6 home-gutter">
          <div class="border-item-head">
            <span class="head-title">新闻公告 </span>
            <el-link
              type="primary"
              :underline="false"
              @click="goxinwen('list')"
            >查看更多
            </el-link>
          </div>
          <div class="border-item-body">
            <div
              v-for="item in module6"
              :key="item.noticeId ?? item.date"
              @click="goxinwen(item)"
              class="module-item"
            >
              <qt-dict-tag :options="sys_notice_type" :value="item.noticeType" />
              <div :title="item.noticeTitle" class="value">
                {{ item.noticeTitle }}
              </div>
              <div class="time">
                {{ parseTime(item.createTime, "{y}-{m}-{d} {h}:{i}") }}
              </div>
            </div>
          </div>
        </div>
        <div class="border-item module-7">
          <div class="news">
            <div class="border-item">
              <div class="border-item-head">
                <span class="head-title">快捷功能入口</span>
                <router-link to="/"> </router-link>
              </div>
              <div class="border-item-body">
                <div class="all-entrance">
                  <!--                                    <div-->
                  <!--                                        class="entrance-item"-->
                  <!--                                        v-for="item in entranceList"-->
                  <!--                                        :key="item.name"-->
                  <!--                                        v-hasPermi="item.perm"-->
                  <!--                                        @click="routeTo(item.path, item.query)"-->
                  <!--                                    >-->
                  <!--                                        <div class="image">-->
                  <!--                                            <img :src="item.iconPath" class="icon" />-->
                  <!--                                        </div>-->
                  <!--                                        <div class="name">{{ item.name }}</div>-->
                  <!--                                    </div>-->
                  <div
                    v-for="item in entranceList"
                    :key="item.name"
                    v-hasPermi="item.perm"
                    @click="routeTo(item.path, item.query)"
                    class="entrance-item"
                  >
                    <div class="image">
                      <img :src="item.iconPath" class="icon" />
                    </div>
                    <div class="name">{{ item.name }}</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <el-col
        :xs="24"
        :sm="24"
        :md="9"
        :lg="9"
      >
        <div class="module-8 border-item">
          <div class="border-item-head">
            <span class="head-title">近半年实体新增趋势 </span>
            <!-- <el-link type="primary" :underline="false">查看更多 </el-link> -->
          </div>
          <div class="border-item-body">
            <div ref="module8ChartRef" class="chart-container"></div>
          </div>
        </div>
      </el-col>

      <el-col
        :xs="24"
        :sm="24"
        :md="15"
        :lg="15"
      >
        <div class="module-9 border-item">
          <div class="border-item-head">
            <span class="head-title">抽取任务 </span>
            <!-- <el-link type="primary" :underline="false">查看更多 </el-link> -->
          </div>
          <div class="border-item-body">
            <el-table :data="module9" height="100%" class="table-size">
              <el-table-column
                fixed
                prop="id"
                label="编号"
                align="center"
                width="60"
                sortable
              >
                <template #default="scope">
                  <div class="table-column-code">{{ scope.row.id }}</div>
                </template>
              </el-table-column>
              <el-table-column
                align="left"
                prop="name"
                label="任务名称"
                width="300"
                :show-overflow-tooltip="{ effect: 'light' }"
              />
              <el-table-column prop="status" align="center" label="任务状态">
                <template #default="scope">
                  <qt-dict-tag
                    :options="ext_task_status"
                    :value="scope.row.status"
                  />
                </template>
              </el-table-column>
              <el-table-column
                prop="publishStatus"
                align="center"
                label="发布状态"
              >
                <template #default="scope">
                  <qt-dict-tag
                    :options="publish_status"
                    :value="scope.row.publishStatus"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="publishBy" align="center" label="发布人" />
              <el-table-column
                prop="createTime"
                sortable
                align="center"
                label="发布时间"
                width="180"
              />
            </el-table>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- License agreement pop-up window -->
    <el-dialog
      v-model="licenseDialogVisible"
      :title="license.title"
      :close-on-click-modal="false"
      :show-close="false"
      @close="handleLicenseClose"
    >
      <div class="license-content">
        <p
          v-for="item in license.text.intro"
          :key="item"
          class="license-paragraph"
        >
          {{ item }}
        </p>

        <div
          v-for="(item, index) in license.text.terms"
          :key="item.title"
          class="license-term"
        >
          <div class="license-term-title">
            <span class="license-term-index">{{ index + 1 }}</span>
            <span>{{ item.title }}</span>
          </div>
          <p v-for="desc in item.desc" :key="desc" class="license-term-desc">
            {{ desc }}
          </p>
        </div>

        <div class="license-notice">
          <span>{{ license.text.notice.before }}</span>
          <a
            :href="license.text.notice.link"
            target="_blank"
            rel="noopener noreferrer"
          >
            {{ license.text.notice.linkText }}
          </a>
          <span>{{ license.text.notice.after }}</span>
        </div>

        <p
          v-for="item in license.text.footer"
          :key="item"
          class="license-footer-text"
        >
          {{ item }}
        </p>
      </div>
      <template #footer>
        <el-button @click="toPolicy">商用授权</el-button>
        <el-button
          type="primary"
          :disabled="licenseCountdown > 0"
          @click="handleLicenseClose"
          class="license-aware-btn"
        >
          {{
            licenseCountdown > 0
              ? `我已知晓 (${licenseCountdown}s)`
              : "我已知晓"
          }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Index">
// eslint-disable-next-line no-unused-vars
import {
  onBeforeUnmount,
  onMounted,
  nextTick,
  ref,
  watch,
  getCurrentInstance,
} from "vue";

import * as echarts from "echarts";

import useUserStore from "@/store/system/user";
import { listNotice } from "@/api/system/system/notice.js";
import QtWeather from "@/components/QtWeather/index.vue";
import useDemoMode from "@/composables/useDemoMode";

let { proxy } = getCurrentInstance();
const { ext_task_status, publish_status } = proxy.useDict(
  "ext_task_status",
  "publish_status"
);
const router = useRouter();
const { sys_notice_type } = proxy.useDict("sys_notice_type");
const getAssetsFile = (url) => {
  return new URL(`../../assets/modules/sys/images/index/${url}`, import.meta.url)
    .href;
};
const getEntranceIcon = (url) => {
  return new URL(`../../assets/modules/sys/images/entrance/${url}`, import.meta.url)
    .href;
};

const license = {
  title: "开源协议",
  text: {
    intro: [
      " qKnow 依据 Apache License 2.0 提供，并受以下针对  qKnow 的特定附加条件约束：",
      "在本协议中，“ qKnow” 是指整个软件项目，包括但不限于其前端、后端、API 及相关文档的全部或部分内容。",
      "在本协议中，“制作方” 是指江苏千桐科技有限公司。",
    ],
    terms: [
      {
        title:
          "您可以将  qKnow 用于商业目的，但不得移除、隐藏或修改  qKnow 中显示的  qKnow 标识、版权声明、许可声明或归属信息。",
        desc: [
          "如果您希望移除、隐藏、遮蔽、替换或修改上述标识、版权声明、许可声明或归属信息，包括但不限于白标使用、OEM 分发、品牌重塑或将  qKnow 作为其他产品展示，您必须向制作方另行申请商业许可。",
        ],
      },
      {
        title: "作为贡献者，您应当同意：",
        desc: [
          "a. 制作方可根据需要调整开源协议，使其更为严格或宽松。",
          "b. 您贡献的代码可能被用于商业目的，包括但不限于其云服务业务运营。",
        ],
      },
    ],
    notice: {
      before:
        "除上述特定条件外，其他所有权利和限制均遵循 Apache License 2.0 协议。有关 Apache License 2.0 的详细信息，请访问 ",
      link: "http://www.apache.org/licenses/LICENSE-2.0",
      linkText: "http://www.apache.org/licenses/LICENSE-2.0",
      after: "。",
    },
    footer: ["本产品的交互设计受外观专利保护。", "© 2025 江苏千桐科技有限公司"],
  },
};

// License pop-up window logic
const LICENSE_CACHE_KEY = " qKnow_license_acknowledged";
const LICENSE_COUNTDOWN_SECONDS = 10;
const licenseDialogVisible = ref(false);
const licenseCountdown = ref(0);
let licenseCountdownTimer = null;

function clearLicenseCountdown() {
  if (licenseCountdownTimer) {
    clearInterval(licenseCountdownTimer);
    licenseCountdownTimer = null;
  }
}

function startLicenseCountdown() {
  clearLicenseCountdown();
  licenseCountdown.value = LICENSE_COUNTDOWN_SECONDS;
  licenseCountdownTimer = setInterval(() => {
    if (licenseCountdown.value <= 1) {
      clearLicenseCountdown();
      licenseCountdown.value = 0;
      return;
    }

    licenseCountdown.value -= 1;
  }, 1000);
}

/**
 * Check whether the user has agreed to the License agreement
 */
function checkLicense() {
  const acknowledged = localStorage.getItem(LICENSE_CACHE_KEY);
  if (!acknowledged) {
    licenseDialogVisible.value = true;
    startLicenseCountdown();
  }
}

/**
 * Handle License pop-up window closing event
 * Record that the user has agreed to the License agreement
 */
function handleLicenseClose() {
  clearLicenseCountdown();
  localStorage.setItem(LICENSE_CACHE_KEY, "true");
  licenseDialogVisible.value = false;
}

/**
 * Jump to License agreement page
 */
function toPolicy() {
  window.open("https://community.qknow.ai/business/policy.html");
}

const entranceList = [
  {
    name: "Bot管理",
    path: "/kb/bot/workflow",
    query: { botType: 0 },
    perm: ["kb:bot:bot:list"],
    iconPath: getEntranceIcon("bot.png"),
    color: "color-primary",
  },
  {
    name: "图谱探索",
    path: "/kg/app/graphExploration",
    query: {},
    perm: ["app:graphExploration:graphExploration:list"],
    iconPath: getEntranceIcon("graph.png"),
    color: "color-pale-blue",
  },
  {
    name: "概念配置",
    path: "/kg/ext/schema",
    query: {},
    perm: ["ext:extSchema:schema:list"],
    iconPath: getEntranceIcon("concept.png"),
    color: "color-orange",
  },
  {
    name: "非结构化抽取",
    path: "/kg/ext/unstructTask",
    query: {},
    perm: ["ext:extUnstructTask:unstructtask:list"],
    iconPath: getEntranceIcon("unstruct.png"),
    color: "color-pink",
  },
  {
    name: "结构化抽取",
    path: "/kg/ext/extStructTask",
    query: {},
    perm: ["ext:extStructTask:struct:list"],
    iconPath: getEntranceIcon("struct.png"),
    color: "color-green",
  },
  {
    name: "应用中心",
    path: "/kac/overview",
    query: {},
    perm: ["kac:overview:overview:list"],
    iconPath: getEntranceIcon("app.png"),
    color: "color-purple",
  },
  {
    name: "知识库",
    path: "/kmc/knowledgeBase",
    query: {},
    perm: ["kmc:knowledgeBase:knowledgebase:list"],
    iconPath: getEntranceIcon("kb.png"),
    color: "color-yellow",
  },
  {
    name: "插件中心",
    path: "/plugin/plugin",
    query: {},
    perm: ["kac:plugin:plugin:remove"],
    iconPath: getEntranceIcon("plugin.png"),
    color: "color-red",
  },
];

const chartIntances = [];
// eslint-disable-next-line no-unused-vars
const userStore = useUserStore();
const module1 = ref([
  {
    name: "实体总数",
    value: 126,
    up: true,
    speed: 12,
    img: getAssetsFile("entity-count.png"),
  },
  {
    name: "关系总数",
    value: 72,
    up: true,
    speed: 2,
    img: getAssetsFile("relationship-count.png"),
  },
  {
    name: "三元组总数",
    value: 164,
    up: true,
    speed: 9,
    img: getAssetsFile("triple-count.png"),
  },
  {
    name: "文件总数",
    value: 76,
    up: true,
    speed: 10,
    img: getAssetsFile("file-count.png"),
  },
  {
    name: "抽取任务总数",
    value: 18,
    up: false,
    speed: 10,
    img: getAssetsFile("extraction-task-count.png"),
  },
]);

// 新闻公告跳转：查看更多进入列表，点击具体公告进入详情页。
function goxinwen(row) {
  if (row === "list") {
    proxy.$router.push("/system/notice");
  } else if (row && row.noticeId != null) {
    proxy.$router.push({
      path: "/system/notice/detail",
      query: { id: row.noticeId },
    });
  } else {
    proxy.$router.push("/system/notice");
  }
}

function goprofile() {
  proxy.$router.push("/user/profile"); // 内部页面路径
}

// 认证模式
const authType = import.meta.env.VITE_APP_AUTH_TYPE;
// 演示模式标识
const isDemo = useDemoMode();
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

async function routeTo(link, query = {}) {
  if (link && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }

  if (link) {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      try {
        await router.push({ path: link, query });
        // 跳转成功后再刷新
        // window.location.reload();
      } catch (err) {
        console.error("路由跳转失败:", err);
      }
    }
  }
}
//获取心灵鸡汤内容
const xljtcont = ref("");
function getxljtcont() {
  let xljtlist = [
    { value: "从知识图谱到智能应用，构建企业AI大脑。" },
    { value: "重塑企业知识力，构建 AI 落地新范式。" },
    // { value: "数据是新时代的金矿，用心挖掘就能发现无尽的价值。" },
    // { value: "AI赋能，让知识管理更智能，让工作效率倍增。" },
    // { value: "构建知识图谱，连接万物智慧，让信息不再孤岛。" },
    // { value: "文档管理井然有序，工作生活从容不迫。" },
    // { value: "每一次对话都是思想的碰撞，每一次搜索都是知识的探索。" },
    // { value: "系统稳定运行，服务永不止步，我们一直在路上。" },
    // { value: "知识积累如滴水成河，终能汇聚成智慧的海洋。" },
    // { value: "用科技赋能知识，让智慧触手可及。" },
  ];
  let num = Math.floor(Math.random() * xljtlist.length);
  xljtcont.value = xljtlist[num].value;
}

const module4ChartRef = ref(null);
function initModule4() {
  const intance = echarts.init(module4ChartRef.value, "macarons");
  let m2R2Data = [
    // {
    //     value: 335,
    //     legendname: '种类06',
    //     name: '种类06  335'
    //     // itemStyle: { color: '#fca4bb' }
    // },
    // {
    //     value: 335,
    //     legendname: '种类07',
    //     name: '种类07  335'
    //     // itemStyle: { color: '#f59a8f' }
    // },
    {
      value: 130,
      legendname: "基础理论",
      name: "基础理论",
      // itemStyle: { color: '#fdb301' }
    },
    {
      value: 150,
      legendname: "智能技术",
      name: "智能技术",
      // itemStyle: { color: '#57e7ec' }
    },
    {
      value: 100,
      legendname: "行业应用",
      name: "行业应用",
      // itemStyle: { color: '#cf9ef1' }
    },
    {
      value: 190,
      legendname: "未来趋势",
      name: "未来趋势",
      // itemStyle: { color: '#57e7ec' }
    },
    {
      value: 200,
      legendname: "其他",
      name: "其他",
      // itemStyle: { color: '#cf9ef1' }
    },
  ];

  let option = {
    title: [
      // {
      //     text: '标题',
      //     textStyle: {
      //         fontSize: 16,
      //         color: 'black'
      //     },
      //     left: '2%'
      // },
      {
        text: "100%",
        // subtext: 12312 + '个',
        textStyle: {
          fontSize: 30,
          color: "rgba(0,0,0,0.65)",
          fontFamily: "Sharp",
        },
        // subtextStyle: {
        //     fontSize: 20,
        //     color: 'black'
        // },
        textAlign: "center",
        x: "34.5%",
        y: "43%",
      },
    ],
    tooltip: {
      trigger: "item",
      formatter: function (parms) {
        let str =
          parms.seriesName +
          "</br>" +
          parms.marker +
          "" +
          parms.data.legendname +
          "</br>" +
          "数量：" +
          parms.data.value +
          "</br>" +
          "占比：" +
          parms.percent +
          "%";
        return str;
      },
    },
    legend: {
      type: "scroll",
      orient: "vertical",
      left: "75%",
      align: "left",
      top: "10%",
      // top: 'middle',
      itemWidth: 8, // 设置图例项的宽度
      itemHeight: 8, // 设置图例项的高度
      icon: "circle", // 设置图例图标为圆形
      // textStyle: {
      //     color: '#8C8C8C',
      //     fontSize: 14,
      //     lineHeight: 20 // 设置行高，以确保文本垂直居中
      // },

      formatter: function (name) {
        // 找到对应的项并计算百分比
        console.log(name, "============name");
        let total = 770;
        let item = m2R2Data.find((item) => item.name === name);
        // eslint-disable-next-line no-unused-vars
        let percent = item
          ? ((item.value / total) * 100).toFixed(2) + "%"
          : "0%";
        // return `${name} |  ${percent}  ${item.value}`; // 自定义图例显示
        // 使用 HTML 语法自定义颜色
        let arr = [
          "{a|" + name + "}",
          // '{b|' + '|   ' + percent + '}',
          // '{c|' + item.value + '}'
        ];
        return arr.join("  ");
        // return `${name}: <span style="color: red;">${percent}</span> (<span style="color: blue;">${percent}</span>)`;
      },
      textStyle: {
        lineHeight: 25, // 设置行高，以确保文本垂直居中

        // 添加
        padding: [0, 0, 0, 0],
        rich: {
          a: {
            fontSize: 14,
            width: 46,
          },
          b: {
            fontSize: 14,
            width: 70,
            color: "#888888",
          },
          c: {
            fontSize: 14,
            color: "rgba(0,0,0,0.65)",
          },
        },
      },
      // height:250
    },
    series: [
      {
        name: "标题",
        type: "pie",
        center: ["35%", "50%"],
        radius: ["35%", "55%"],
        clockwise: false, //饼图的扇区是否是顺时针排布
        avoidLabelOverlap: false,
        // label: {
        //     normal: {
        //         // show: true,
        //         // position: 'outter',
        //         formatter: function (parms) {
        //             return parms.data.value;
        //         }
        //     }
        // },
        label: {
          formatter: "{d}%", // 显示每个部分的名称和占比
          position: "outside", // 标签位置
        },
        itemStyle: {
          normal: {
            color: function (params) {
              let colorList = [
                {
                  c1: "#1E60FB",
                  c2: "#5D8EFE",
                },
                {
                  c1: "#6CD8D0",
                  c2: "#1DC7B5",
                },
                {
                  c1: "#F9D370",
                  c2: "#F7BD26",
                },
                {
                  c1: "#B28AE9",
                  c2: "#9358E3",
                },
                {
                  c1: "#EA7283",
                  c2: "#F53D57",
                },
              ];
              return new echarts.graphic.LinearGradient(1, 0, 0, 0, [
                {
                  //颜色渐变函数 前四个参数分别表示四个位置依次为左、下、右、上
                  offset: 0,
                  color: colorList[params.dataIndex].c1,
                },
                {
                  offset: 1,
                  color: colorList[params.dataIndex].c2,
                },
              ]);
            },
          },
        },
        data: m2R2Data,
      },
    ],
  };
  intance.setOption(option);
  chartIntances.push(intance);
  //  // 窗口大小变化时，自动更新图表大小
  // window.addEventListener('resize', function() {
  //     intance.resize();
  // });
}

const module5ChartRef = ref(null);
function initModule5() {
  const intance = echarts.init(module5ChartRef.value, "macarons");
  intance.setOption({
    grid: {
      top: "15%",
      bottom: "10%",
      right: "5%",
    },
    legend: {
      show: true,
      itemGap: 50,
      data: ["抽取实体数量"],
      icon: "circle",
      itemWidth: 8, // 设置图例项的宽度
      itemHeight: 8, // 设置图例项的高度
      right: "5%",
      top: "1%",
      textStyle: {
        color: "rgba(0,0,0,0.65)",
        fontSize: 15,
        lineHeight: 30, // 设置行高，以确保文本垂直居中
      },
    },
    xAxis: {
      type: "category",
      data: ["05-01", "05-02", "05-03", "05-04", "05-05", "05-06", "05-07"],
    },
    yAxis: {
      type: "value",
      max: 1000, // 设置 Y 轴最大值为 1000
    },
    series: [
      {
        type: "bar",
        name: "抽取实体数量",
        barWidth: 30,
        itemStyle: {
          normal: {
            color: new echarts.graphic.LinearGradient(
              0,
              0,
              0,
              1,
              [
                {
                  offset: 0,
                  color: "#5b8dfe",
                },
                {
                  offset: 1,
                  color: "#2263fc",
                },
              ],
              false
            ),
          },
        },
        data: [800, 550, 740, 450, 800, 730, 600],
      },
    ],
  });
  chartIntances.push(intance);
}

const module6 = ref([
  {
    date: "2016-05-05",
    title: "置顶",
    value: "XXXXXxxx科技有限公司",
    type: "danger",
  },
  {
    date: "2016-05-03",
    title: "新闻",
    value: "XXXXXxxx科技有限公司",
    type: "success",
  },
  {
    date: "2016-05-02",
    title: "其他",
    value: "XXXXXxxx科技有限公司",
    type: "primary",
  },
  {
    date: "2016-05-04",
    title: "其他",
    value: "XXXXXxxx科技有限公司",
    type: "info",
  },
  {
    date: "2016-05-06",
    title: "公告",
    value: "XXXXXxxx科技有限公司",
    type: "warning",
  },
]);

function initModule6() {
  let query = {
    pageNum: 1,
    pageSize: 5,
  };
  listNotice(query).then((response) => {
    module6.value = response.rows;
  });
}

const module8ChartRef = ref(null);
function initModule8() {
  const intance = echarts.init(module8ChartRef.value, "macarons");
  intance.setOption({
    // title: [
    //     {
    //         text: '告警趋势',
    //         textStyle: {
    //             fontSize: 14,
    //             color: 'rgba(0,0,0,0.65)'
    //         },
    //         right: '2%'
    //     }
    // ],
    legend: {
      show: true,
      itemGap: 50,
      data: ["实体新增趋势"],
      icon: "circle",
      itemWidth: 6, // 设置图例项的宽度
      itemHeight: 6, // 设置图例项的高度
      right: "5%",
      top: "1%",
      textStyle: {
        color: "rgba(0,0,0,0.65)",
        fontSize: 15,
        lineHeight: 30, // 设置行高，以确保文本垂直居中
      },
    },
    grid: {
      top: "18%",
      bottom: "10%",
      right: "5%",
    },
    xAxis: {
      type: "category",
      data: ["25年1月", "25年2月", "25年3月", "25年4月", "25年5月", "25年6月"],
    },
    yAxis: {
      type: "value",
      max: 1000, // 设置 Y 轴最大值为 1000
    },
    series: [
      {
        name: "告警趋势",
        lineStyle: {
          normal: {
            color: "#5285fd",
          },
        },
        // itemStyle: {
        //     color: '#3571FC',
        //     borderColor: '#3571FC'
        // },

        // symbol: 'circle', // 数据点形状
        symbolSize: 8, // 数据点大小
        itemStyle: {
          color: "#427afd",
          borderColor: "#427afd", // 边框颜色
          borderWidth: 1, // 边框宽度
        },

        areaStyle: {
          normal: {
            color: new echarts.graphic.LinearGradient(
              0,
              0,
              0,
              1,
              [
                {
                  offset: 0,
                  color: "rgba(204, 220, 254,1)",
                },
                {
                  offset: 1,
                  color: "rgba(204, 220, 254,0)",
                },
              ],
              false
            ),
            // shadowColor: 'rgba(204, 220, 254,0.1)',
            // shadowBlur: 20
          },
        },
        data: [250, 100, 780, 60, 760, 200],
        type: "line",
      },
    ],
  });
  chartIntances.push(intance);
}

const module9 = ref([
  {
    id: "1",
    name: "《2030年知识经济预测模型》",
    status: "1",
    publishStatus: "1",
    publishBy: "吴同",
    createTime: "2025-05-01 11:23",
  },
  {
    id: "2",
    name: "《金融知识图谱构建与风险预警白皮书》",
    status: "2",
    publishStatus: "1",
    publishBy: "吴同",
    createTime: "2025-05-01 11:23",
  },
  {
    id: "3",
    name: "《多模态知识融合算法白皮书》",
    status: "1",
    publishStatus: "1",
    publishBy: "吴同",
    createTime: "2025-05-01 11:23",
  },
  {
    id: "4",
    name: "《智慧城市知识管理解决方案》",
    status: "2",
    publishStatus: "0",
    publishBy: "吴同",
    createTime: "2025-05-01 11:23",
  },
  {
    id: "5",
    name: "《智能教育平台知识点分类体系》",
    status: "1",
    publishStatus: "1",
    publishBy: "吴同",
    createTime: "2025-05-01 11:23",
  },
]);

function chartIntancesResize() {
  chartIntances.forEach((intance) => {
    if (intance && !intance.isDisposed?.()) {
      intance.resize();
    }
  });
}

let chartResizeTimers = [];

function clearChartResizeTimers() {
  chartResizeTimers.forEach((timer) => window.clearTimeout(timer));
  chartResizeTimers = [];
}

function scheduleChartResize() {
  clearChartResizeTimers();
  nextTick(() => {
    [0, 80, 180, 320].forEach((delay) => {
      const timer = window.setTimeout(() => {
        window.requestAnimationFrame(chartIntancesResize);
      }, delay);
      chartResizeTimers.push(timer);
    });
  });
}

// 获取当前实例
const instance = getCurrentInstance();

const handleSidebarStatusChange = () => {
  scheduleChartResize();
};

// 在组件销毁时移除事件监听
onBeforeUnmount(() => {
  clearChartResizeTimers();
  window.removeEventListener("resize", scheduleChartResize);
  instance.appContext.config.globalProperties.$bus.off(
    "getsidebarStatus",
    handleSidebarStatusChange
  );
});

onMounted(() => {
  initModule4();
  initModule5();
  initModule6();
  initModule8();
  getxljtcont();
  scheduleChartResize();
  checkLicense();
  window.addEventListener("resize", scheduleChartResize);
  instance.appContext.config.globalProperties.$bus.on(
    "getsidebarStatus",
    handleSidebarStatusChange
  );
});
</script>

<style scoped lang="scss">
.home-gutter {
  position: relative;
}

.work-time-div {
  width: 85%;
  height: 99%;
  position: absolute;
  /* top: 20px; */
  right: var(--qt-space-5);
  background-color: var(--qt-surface-background);
  /* color: white; */
  /* font-size: 18px; */
  /* font-weight: bold; */
  /* padding: 30px 30px; */
  border-radius: var(--qt-radius-small);
  text-align: center;
  /* cursor: pointer; */
  /* box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2); */
  /* transition: transform 0.3s, box-shadow 0.3s;
        }

        .work-time-div:hover {
            /*transform: scale(1.05);*/
  /*box-shadow: 0 6px 12px rgba(0, 0, 0, 0.3);*/
}

.work-time-div:active {
  transform: scale(1);
}

.staging-index {
  min-width: 1290px;
  max-width: 100%;
  background: var(--qt-page-background);

  :deep(.el-carousel) {
    height: 100%;
    .el-carousel__container {
      height: 100%;
    }
    .el-carousel__arrow--left {
      display: none;
    }
    .el-carousel__arrow--right {
      display: none;
    }
  }
}

.module-4,
.module-5,
.module-8,
.module-9 {
  height: 350px !important;
  //   box-shadow: 1px 1px 3px rgba(0, 0, 0, 0.2);
}

.module-6,
.module-7 {
  height: 250px !important;
  //   box-shadow: 1px 1px 3px rgba(0, 0, 0, 0.2);
}
.module-report {
  margin-bottom: 15px;
  height: 60px !important;
}
.module-report .report-button {
  width: 100%;
  height: 60px;
  font-size: 22px;
  border-radius: var(--qt-radius-small);
}

.home-gutter {
  margin-bottom: 15px;
}

.user-info {
  height: 150px;
  padding: 35px 60px 0 32px;
  border-radius: var(--qt-radius-small);
  justify-content: space-between;
  align-items: center;
  background: url(@/assets/modules/sys/images/index/content.png) no-repeat center;
  background-size: 100% 100%;
  //   box-shadow: 1px 1px 3px rgba(0, 0, 0, 0.2);
}

.user-info .menu {
  margin-bottom: var(--qt-space-4);
}

.user-info .menu .el-breadcrumb__inner.is-link {
  font-family: PingFang SC;
  font-size: var(--qt-font-size-base);
  color: #888888;
  line-height: 22px;
  font-weight: var(--qt-font-weight-regular);
}

.user-info .menu .el-breadcrumb__inner {
  font-family: PingFang SC;
  font-size: var(--qt-font-size-base);
  color: rgba(0, 0, 0, 0.65);
  text-align: left;
  line-height: 22px;
  font-weight: var(--qt-font-weight-regular);
}

.user-info .menu .el-breadcrumb__separator {
  font-size: var(--qt-font-size-base);
  color: #888888;
}

.user-info .info-main {
  min-width: 100%;
  display: flex;
  position: relative;
  flex-shrink: 0;
  align-items: center;
}

.user-info .info-main .avatar {
  width: 72px;
  height: 72px;
  margin-right: 24px;
  border-radius: 50%;
}

.user-info .info-main .info-con {
  height: 72px;
  display: flex;
  flex-direction: column;
  justify-content: space-around;
}

.user-info .info-main .info-con .info-con-name {
  font-family: PingFang SC;
  font-size: 20px;
  color: rgba(0, 0, 0, 0.85);
  line-height: 28px;
  font-weight: 600;
}

.user-info .info-main .info-con .info-con-desc {
  font-family: PingFang SC;
  font-size: var(--qt-font-size-base);
  color: #888888;
  line-height: 22px;
  font-weight: var(--qt-font-weight-regular);
}

.info-btns {
  position: absolute;
  right: 0px;
  font-family: PingFang SC;
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-medium);

  img {
    margin-right: 5px;
  }

  .info-btn {
    cursor: pointer;
    color: var(--qt-text-inverse);
    width: 100px;
    height: 40px;
    display: inline-flex;
    justify-content: center;
    align-items: center;
    border-radius: var(--qt-radius-medium);
    background: var(--el-color-primary);

    .icon {
      width: 15px;
      height: 15px;
      background: url("@/assets/modules/sys/images/index/user-icon.png") no-repeat;
      margin-right: 5px;
    }
  }

  .btn-dft {
    color: var(--el-color-primary);
    border: 1px solid var(--el-color-primary);
    background: transparent;
    margin-left: var(--qt-space-5);

    .icon {
      width: 16px;
      height: 13px;
      background: url("@/assets/modules/sys/images/index/logout-icon.png") no-repeat;
    }
  }
}

.module-2 {
  height: 150px;
  // background-color: #fff;
  border-radius: var(--qt-radius-small);
  text-align: center;
  //   box-shadow: 1px 1px 3px rgba(0, 0, 0, 0.2);

  img {
    height: 100%;
  }
}

.module-3 {
  display: flex;

  justify-content: space-between;
  height: 150px;
  margin-bottom: 15px;
}

.module-3 .module-item {
  // width: 18.3%;
  // min-width: 185px;
  flex: 1;
  height: 100%;
  border-radius: var(--qt-radius-small);
  padding: var(--qt-space-5);
  background: var(--qt-surface-background);
  margin-right: 15px;
  //   box-shadow: 1px 1px 3px rgba(0, 0, 0, 0.2);
}
.module-3 .module-item:last-of-type {
  margin-right: 0px;
}

.module-3 .module-item .module-item-t {
  display: flex;

  align-items: center;

  justify-content: space-between;
}

.module-3 .module-item .module-item-t .module-item-t-l {
  font-family: PingFang SC;
  font-size: var(--qt-font-size-base);
  color: #888888;
  line-height: 22px;
  font-weight: var(--qt-font-weight-regular);
}

.module-3 .module-item .module-item-t .module-item-t-l .name {
  margin-bottom: var(--qt-space-3);
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
}

.module-3 .module-item .module-item-t .module-item-t-l span {
  font-family: Sharp;
  // font-size: 34px;
  font-size: 30px;
  color: #000;
}

.module-3 .module-item .module-item-t .module-item-t-r {
  width: 48px;
  height: 48px;
}

.module-3 .module-item .module-item-border {
  height: 1px;
  background: #e2e2e2;
  margin: var(--qt-space-5) 0 var(--qt-space-3);
}

.module-3 .module-item .module-item-data {
  display: flex;

  align-items: center;
  // color: #666;
  color: rgba(0, 0, 0, 0.65);
  font-size: var(--qt-font-size-base);
}

.module-3 .module-item .module-item-data .data-up {
  font-size: var(--qt-font-size-base);
  margin: 0 10px;
  // color: #000;
  color: rgba(0, 0, 0, 0.85);
  position: relative;
}

.module-3 .module-item .module-item-data .data-up:after {
  content: "";
  position: absolute;
  top: -2px;
  right: -16px;
  width: 0;
  height: 12px;
  border: 6px solid #f5222d;
  border-color: transparent transparent #f5222d transparent;
}

.module-3 .module-item .module-item-data .data-down {
  font-size: var(--qt-font-size-base);
  margin: 0 10px;
  color: #000;
  position: relative;
}

.module-3 .module-item .module-item-data .data-down:after {
  content: "";
  position: absolute;
  top: 4px;
  right: -16px;
  width: 0;
  height: 12px;
  border: 6px solid #f5222d;
  border-color: #60f522 transparent transparent transparent;
}

.module-3 .module-item .module-item-data .data-equal {
  font-size: var(--qt-font-size-base);
  margin: 0 10px;
  color: #000;
  position: relative;
}

.border-item {
  width: 100%;
  height: 100%;
  background: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
}

.border-item .border-item-head {
  height: 50px;
  padding: 0 var(--qt-space-5);
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e8e8e8;
}

.border-item .border-item-head .head-title {
  font-size: 16px;
  color: #000000d9;
  display: flex;
  align-items: center;
  font-family: PingFang SC;
  font-weight: var(--qt-font-weight-medium);
}
.border-item .border-item-head .head-title-seach {
  cursor: pointer;
  font-size: var(--qt-font-size-base);
  color: #0f62ff;
  line-height: 0px;
  font-style: normal;
}

.border-item .border-item-head .head-title:before {
  display: inline-block;
  content: "";
  width: var(--qt-title-marker-width);
  height: var(--qt-title-marker-height);
  border-radius: var(--qt-title-marker-radius);
  background: var(--el-color-primary);
  margin-right: var(--qt-title-marker-gap);
}

.border-item .border-item-body {
  height: calc(100% - 50px);
  position: relative;
}

.border-item .border-item-body .chart-container {
  height: 100%;
}

.border-item .border-item-body .border-item-order {
  display: flex;
  justify-content: space-between;
  padding: var(--qt-space-3) var(--qt-space-5) 0 var(--qt-space-5);
  font-size: var(--qt-font-size-base);
  color: rgba(0, 0, 0, 0.65);
  line-height: 22px;
  font-weight: var(--qt-font-weight-regular);
}

.border-item .border-item-body .border-item-order .name-span {
  width: 225px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
}

.border-item .border-item-body .border-item-order .name-span:hover {
  color: #409eff;
}

.border-item .border-item-body .border-item-order .time-span {
  margin-left: var(--qt-space-5);
  width: 60px;
  min-width: 60px;
  height: 22px;
  font-size: var(--qt-font-size-base);
  font-family: HelveticaNeue;
  color: #888888;
  line-height: 22px;
}

.border-item .border-item-body .border-item-order .top {
  width: 50px;
  height: 22px;
  background: rgba(255, 0, 25, 0.06);
  border-radius: var(--qt-radius-small);
  color: #ff0019;
}

.border-item .border-item-body .border-item-order .hui-span {
  background: var(--qt-page-background) !important;
  color: rgba(0, 0, 0, 0.65) !important;
}

.module3-item {
  background-color: #f7f7f7;
}

.module-6 {
  .border-item-body {
    overflow-y: auto;
    overflow-x: hidden;
    padding: var(--qt-space-3) 0px;
  }
  .module-item {
    display: flex;
    align-items: center;
    padding: 6px var(--qt-space-5);
    cursor: pointer;
  }
  // .value,
  // .title {
  //     margin: 0 10px;
  // }

  .value {
    margin: 0 10px;
    font-size: var(--qt-font-size-base);
    white-space: nowrap;
    text-overflow: ellipsis;
    overflow: hidden;
    flex: 1;
    font-size: var(--qt-font-size-base);
    color: rgba(0, 0, 0, 0.65);
  }

  .time {
    width: 90px;
    text-align: right;
    font-size: var(--qt-font-size-base);
    color: #888888;
  }
}

.module-7 {
  .news {
    height: 245px;

    .border-item-body {
      display: flex;
      justify-content: center;
      align-items: center;
    }

    .to-all {
      font-family: PingFangSC-Regular;
      font-size: var(--qt-font-size-base);
      color: #262626;
      font-weight: var(--qt-font-weight-regular);

      &:hover {
        color: #0f62ff;
      }
    }

    .all-entrance {
      width: 100%;
      display: grid;
      grid-template-columns: repeat(4, 1fr);

      .entrance-item {
        padding: 14px var(--qt-space-1);
        text-align: center;
        font-size: var(--qt-font-size-base);
        .name {
          margin-top: 5px;
          color: #5a5e66;
        }

        .image {
          height: 40px;
          display: flex;
          justify-content: center;

          // 图标圆角方形背景
          .icon-background {
            width: 40px;
            height: 40px;
            border-radius: 6px;
            position: relative;
            display: flex;
            justify-content: center;
            align-items: center;
          }

          // 图标
          .icon {
            display: flex;
            justify-content: center;
            align-items: center;
            font-size: 24px;
            color: var(--qt-text-inverse);
            line-height: 40px;
          }

          // 背景色：主色
          .color-primary {
            background-image: linear-gradient(
              to bottom right,
              #2162fc 30%,
              #4f84fd 80%
            );
          }

          // 背景色：橙色
          .color-orange {
            background-image: linear-gradient(
              to bottom right,
              #f59040 30%,
              #f9bd77 90%
            );
          }

          // 背景色：淡蓝色
          .color-pale-blue {
            background-image: linear-gradient(
              to bottom right,
              #348bf2 10%,
              #63abff 60%
            );
          }

          // 背景色：粉红色
          .color-pink {
            background-image: linear-gradient(
              to bottom right,
              #fb6594 20%,
              #fc92bb 80%
            );
          }
        }
      }
    }
  }
}

.module-9 {
  // :deep(.el-table) {
  //     thead .el-table__cell.is-leaf {
  //         background-color: #fff !important;
  //     }
  // }
}
.module-9 {
  .border-item-body {
    padding: 15px 34px 15px 34px;
  }
}

.license-content {
  padding: var(--qt-space-2) 24px 0;
  color: rgba(0, 0, 0, 0.82);
  font-family: PingFang SC, Microsoft YaHei, Helvetica Neue, Arial, sans-serif;
  font-size: var(--qt-font-size-base);
  line-height: 1.8;

  .license-paragraph,
  .license-term-desc,
  .license-footer-text {
    margin: 0;
    white-space: pre-wrap;
    word-break: break-word;
  }

  .license-paragraph {
    margin-bottom: 18px;
  }

  .license-paragraph:first-child {
    margin-bottom: var(--qt-space-5);
    color: rgba(0, 0, 0, 0.9);
    font-size: 16px;
    font-weight: 600;
    line-height: 1.6;
  }

  .license-term {
    padding: 18px 18px 17px var(--qt-space-4);
    background: linear-gradient(180deg, var(--qt-surface-background) 0%, #fbfdff 100%);
    border: 1px solid #d8e0ed;
    box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.95);
  }

  .license-term + .license-term {
    margin-top: var(--qt-space-2);
  }

  .license-term-title {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    color: rgba(0, 0, 0, 0.9);
    font-weight: 600;
    line-height: 1.7;
  }

  .license-term-index {
    flex: 0 0 20px;
    width: 20px;
    height: 20px;
    margin-top: 2px;
    border-radius: 50%;
    background: #1767ff;
    color: var(--qt-text-inverse);
    font-size: 12px;
    font-weight: 600;
    line-height: 20px;
    text-align: center;
  }

  .license-term-desc {
    margin-top: 14px;
    padding-left: 30px;
    color: rgba(0, 0, 0, 0.78);
  }

  .license-term-desc + .license-term-desc {
    margin-top: 2px;
  }

  .license-notice {
    position: relative;
    margin-top: var(--qt-space-2);
    padding: var(--qt-space-3) var(--qt-space-4) var(--qt-space-3) 44px;
    color: rgba(0, 0, 0, 0.78);
    background: #fbfdff;
    border: 1px solid #cddcff;
    line-height: 1.8;
    word-break: break-word;

    a {
      color: #1767ff;
      text-decoration: none;
    }
  }

  .license-notice::before {
    content: "i";
    position: absolute;
    width: 18px;
    height: 18px;
    margin-left: -30px;
    margin-top: 3px;
    border: 1px solid #1767ff;
    border-radius: 50%;
    color: #1767ff;
    font-size: 13px;
    font-weight: 600;
    line-height: 17px;
    text-align: center;
  }

  .license-footer-text {
    margin-top: 18px;
    color: rgba(0, 0, 0, 0.82);
    font-weight: 600;
  }

  .license-footer-text:last-child {
    margin-bottom: var(--qt-space-3);
  }
}

.license-aware-btn {
  min-width: 120px;
}
</style>

<style lang="scss" scoped>
@media screen and (max-width: 1280px) {
}
@media screen and (max-width: 992px) {
  .staging-index {
    min-width: 100%;
    padding: var(--qt-space-3);
    .user-info {
      height: 100px;
      padding: 15px 15px;
      .info-main {
        align-items: center;
        .avatar {
          width: 48px;
          height: 48px;
          margin-right: var(--qt-space-3);
        }
        .info-con {
          .info-con-name {
            font-size: var(--qt-font-size-base);
            line-height: 20px;
          }
          .info-con-desc {
            font-size: 10px;
            line-height: 20px;
          }
        }
      }
      .info-btns {
        display: none;
      }
    }
    .module-3 {
      flex-direction: column;
      height: auto;
    }
    .module-3 .module-item {
      width: 100%;
      margin-bottom: 15px;
    }
  }
}
@media screen and (max-width: 768px) {
  .staging-index {
    min-width: 100%;
    padding: var(--qt-space-3);
    .user-info {
      height: 100px;
      padding: 15px 15px;
      .info-main {
        align-items: center;
        .avatar {
          width: 48px;
          height: 48px;
          margin-right: var(--qt-space-3);
        }
        .info-con {
          .info-con-name {
            font-size: var(--qt-font-size-base);
            line-height: 20px;
          }
          .info-con-desc {
            font-size: 10px;
            line-height: 20px;
          }
        }
      }
      .info-btns {
        display: none;
      }
    }
    .module-3 {
      flex-direction: column;
      height: auto;
    }
    .module-3 .module-item {
      width: 100%;
      margin-bottom: 15px;
    }
  }
}
@media screen and (max-width: 576px) {
  .staging-index {
    min-width: 100%;
    padding: var(--qt-space-3);
    .user-info {
      height: 100px;
      padding: 15px 15px;
      .info-main {
        align-items: center;
        .avatar {
          width: 48px;
          height: 48px;
          margin-right: var(--qt-space-3);
        }
        .info-con {
          .info-con-name {
            font-size: var(--qt-font-size-base);
            line-height: 20px;
          }
          .info-con-desc {
            font-size: 10px;
            line-height: 20px;
          }
        }
      }
      .info-btns {
        display: none;
      }
    }
    .module-3 {
      flex-direction: column;
      height: auto;
    }
    .module-3 .module-item {
      width: 100%;
      margin-bottom: 15px;
    }
  }
}
</style>

<style scoped>
.span-text {
  color: var(--el-color-primary);
}

.table-size {
  width: 100%;
}
</style>
