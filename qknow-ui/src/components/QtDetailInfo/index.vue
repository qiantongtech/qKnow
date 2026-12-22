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

<template>
  <!-- 通用详情页头部组件：标题/头部 + 栅格化信息行 -->
  <div
    class="pagecont-top pb15 detail-info"
    v-show="show"
  >
    <div class="infotop">
      <!-- 标题/头部区域 -->
      <div
        class="infotop-title mb15"
        :class="headerClasses"
        v-if="header || title"
      >
        <!-- 默认标题（未传 header 时展示） -->
        <template v-if="!header && title">
          {{ title || "-" }}
        </template>
        <!-- 固定头部：编号方块、名称、状态与类型，最右侧保留返回入口。 -->
        <template v-else>
          <div class="task-item">
            <div
              v-if="props.header?.showId !== false"
              class="task-id"
            >
              {{ stringify(getByPath(data, props.header?.idKey ?? "id")) || placeholder }}
            </div>
            <div class="task-name">
              {{ stringify(getByPath(data, props.header?.nameKey)) || merged.placeholder }}
            </div>
            <qt-dict-tag
              v-if="props.header?.statusKey && props.header?.statusOptions"
              :options="props.header?.statusOptions"
              :value="getByPath(data, props.header?.statusKey)"
            />
            <qt-dict-tag
              v-if="props.header?.typeKey && props.header?.typeOptions"
              :options="props.header?.typeOptions"
              :value="getByPath(data, props.header?.typeKey)"
            />
          </div>
          <div class="btn-style">
            <slot name="btn-right" />
            <el-button
              type="primary"
              plain
              class="fh_btn"
              @mousedown="(e) => e.preventDefault()"
              @click="handleBack"
            >
              <qt-svg-icon
                :iconClass="props.header?.backIcon ?? 'fhs'"
                class="detail-back-icon"
              />
              {{ props.header?.backText ?? "返回" }}
            </el-button>
          </div>
          <slot name="header-right" />
        </template>
      </div>
      <slot
        v-if="$slots.content"
        name="content"
        :data="data"
        :items="displayItems"
      />
      <!-- 信息栅格：默认一行 3 个（span=8），可按项覆盖 -->
      <el-row
        v-else
        :gutter="merged.gutter"
      >
        <el-col
          v-for="(item, idx) in displayItems"
          :key="idx"
          :span="item.span ?? merged.defaultSpan"
          :class="item.className"
        >
          <div class="infotop-row border-top">
            <div class="infotop-row-lable">
              {{ item.label }}
            </div>
            <div class="infotop-row-value">
              <slot
                v-if="item.slot"
                :name="item.slot"
                :item="item"
                :data="data"
              />
              <qt-dict-tag
                v-else-if="item.dictOptions"
                :options="item.dictOptions"
                :value="resolveValue(item)"
              />
              <qt-image-preview
                v-else-if="item.type === 'image' && (resolveValue(item) || item.imageFallback)"
                :src="getImageSrc(item)"
                :width="item.width ?? 50"
                :height="item.height ?? 50"
              />
              <span v-else-if="item.type === 'image'">
                {{ merged.placeholder }}
              </span>
              <!-- 时间展示（示例：{{ parseTime(dppEtlTaskDetail.createTime, "{y}-{m}-{d} {h}:{i}") }}） -->
              <span
                v-else-if="isTimeItem(item)"
                :class="item.ellipsisClass || 'ellipsis'"
                :title="formatTime(resolveValue(item))"
              >
                {{ formatTime(resolveValue(item)) || merged.placeholder }}
              </span>
              <!-- 格式化函数展示 -->
              <span
                v-else-if="isPersonItem(item) && !item.formatter"
                :class="item.ellipsisClass || 'ellipsis'"
                :title="formatPerson(item)"
              >
                {{ formatPerson(item) }}
              </span>
              <span
                v-else-if="item.formatter"
                :class="item.ellipsisClass || 'ellipsis'"
                :title="stringify(resolveFormatted(item))"
              >
                {{ stringify(resolveFormatted(item)) || merged.placeholder }}
              </span>
              <!-- 普通文本展示（支持嵌套 key） -->
              <span
                v-else
                :class="item.ellipsisClass || 'ellipsis'"
                :title="stringify(resolveValue(item))"
              >
                {{ stringify(resolveValue(item)) || merged.placeholder }}
              </span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
  <!-- 使用示例：
    <qt-detail-info
      :data="data"
      :header="{ idKey: 'id', nameKey: 'name', statusKey: 'status', statusOptions: sys_disable }"
      :items="[
        { label: '分类', key: 'categoryName' },
        { label: '备注', key: 'remark', span: 16 },
        { label: '描述', key: 'description', span: 24 },
        { label: '创建人', key: 'createBy' },
        { label: '创建时间', key: 'createTime', type: 'time' },
        { label: '更新时间', key: 'updateTime', type: 'time' },
      ]"
      :default-span="8"
      :gutter="2"
      mode="free"
    />
  -->
</template>

<script setup name="QtDetailInfo">
import { computed, getCurrentInstance } from "vue";
import { useRouter } from "vue-router";
import { useCreatorPhones } from "@/utils/useCreatorPhones";
// 设计说明：
// - 通用详情页头部展示组件，系统内各模块统一使用；
// - 默认每行 3 项（span=8），不足三项时扩展该行最后一项，描述独占第二行；
// - 支持四种展示方式：slot 插槽、字典组件、formatter 函数、普通文本；
// - 普通文本支持嵌套 key（如 'a.b.c'），为空时展示占位符；
// - 创建人、创建时间、更新时间固定末行；type='person' 可通过 personIdKey 指定真实人员编号。

const { proxy } = getCurrentInstance();
const { formatCreator, getPhoneNum } = useCreatorPhones();

const props = defineProps({
  // 标题文本
  title: { type: String, default: "" },
  // 是否显示
  show: { type: Boolean, default: true },
  // 头部配置（可展示：编号、名称、状态、类型、返回按钮）
  header: {
    type: Object,
    default: null, // { showId?, idKey?, nameKey, statusKey?, statusOptions?, typeKey?, typeOptions?, backText?, backIcon?, className?, routerBack? }
  },
  // 行间距
  gutter: { type: Number, default: 2 },
  // 默认每项 span（不传则一行 3 个）
  defaultSpan: { type: Number, default: 8 },
  // 详情数据源对象
  data: { type: Object, default: () => ({}) },
  // 配置项列表
  items: { type: Array, default: () => [] },
  // 空值占位符
  placeholder: { type: String, default: "-" },
  // 时间类型默认格式
  timeFormat: { type: String, default: "{y}-{m}-{d} {h}:{i}" },
  // 展示模式：'default' 使用固定布局；'free' 使用传入 items 布局
  mode: { type: String, default: "default" },
  // 可选配置对象，便于一次性设置不常改的参数
  config: {
    type: Object,
    default: () => ({}), // { gutter, defaultSpan, placeholder, timeFormat, mode }
  },
});

const headerClass = computed(() => props.header?.className ?? "clearfixs");
const headerIdVal = computed(() => stringify(getByPath(props.data, props.header?.idKey ?? "id")));
// 长编号取消正方形比例，防止编号徽标挤压标题；显式隐藏编号时不应用此样式。
const headerClasses = computed(() => {
  const cls = headerClass.value;
  const isLong = props.header?.showId !== false && typeof headerIdVal.value === "string" && headerIdVal.value.length > 12;
  return isLong ? [cls, "no-square-id"] : cls;
});

// 合并配置：config 优先，其次使用单独 props，最后使用默认
const merged = computed(() => ({
  gutter: props.config.gutter ?? props.gutter,
  defaultSpan: props.config.defaultSpan ?? props.defaultSpan,
  placeholder: props.config.placeholder ?? props.placeholder,
  timeFormat: props.config.timeFormat ?? props.timeFormat,
  mode: props.config.mode ?? props.mode,
}));

// 解析嵌套 key：支持 'a.b.c' 访问
function getByPath(obj, path) {
  if (!obj || !path) return undefined;
  if (typeof path !== "string") return obj[path];
  return path.split(".").reduce((acc, k) => (acc ? acc[k] : undefined), obj);
}

// 将任意值转为字符串（避免 [object Object]）
function stringify(val) {
  if (val === null || val === undefined) return "";
  if (typeof val === "object") {
    try {
      return JSON.stringify(val);
    } catch {
      return "";
    }
  }
  return String(val);
}

// 普通/字典项取值
function resolveValue(item) {
  // key 优先，其次直接读取 item.value，最后整个 data
  if (item.key) return getByPath(props.data, item.key);
  if (typeof item.value !== "undefined") return item.value;
  return props.data;
}

/** 人员始终使用各自的编号查询电话，缺少号码时沿用接口返回的姓名。 */
function isPersonItem(item) {
  return item.type === "person" || item.key === "createBy";
}

function formatPerson(item) {
  if (item.key === "createBy") return formatCreator(props.data);
  const name = stringify(resolveValue(item));
  const phone = getPhoneNum(getByPath(props.data, item.personIdKey));
  return [name, phone === "-" ? "" : phone].filter((value) => value !== "").join("/") || merged.value.placeholder;
}

// 判断是否为时间项（type='time' 或 key 以 'time' 结尾）
function isTimeItem(item) {
  return item?.type === "time" || (typeof item?.key === "string" && /time$/i.test(item.key));
}

// 时间格式化（模板中直接调用，简单直观）
function formatTime(val) {
  return val === null || val === undefined ? "" : (proxy.parseTime?.(val, merged.value.timeFormat) ?? val);
}

// formatter 格式化取值
function resolveFormatted(item) {
  try {
    const val = resolveValue(item);
    if (item.formatter) {
      return item.formatter(val, props.data, proxy);
    }
    return val;
  } catch {
    return resolveValue(item);
  }
}

/** 解析图片字段，缺少图片时使用当前配置项指定的备用地址。 */
function getImageSrc(item) {
  const val = resolveValue(item);
  return val || item.imageFallback || "";
}

// 默认模式追加通用审计信息；自由模式完整保留调用页面配置的字段和布局。
const displayItems = computed(() => {
  const items = Array.isArray(props.items) ? props.items : [];
  if (merged.value.mode === "default") {
    const firstRow = items.slice(0, 3).map((item) => ({ ...item }));
    if (firstRow.length) {
      const totalSpan = firstRow.reduce((sum, item) => sum + (item.span ?? merged.value.defaultSpan), 0);
      if (totalSpan < 24) {
        const lastItem = firstRow[firstRow.length - 1];
        lastItem.span = (lastItem.span ?? merged.value.defaultSpan) + 24 - totalSpan;
      }
    }
    const rows = [
      ...firstRow,
      { label: "描述", key: "description", span: 24, ellipsisClass: "ellipsis", className: "mt2 mb2" },
      { label: "创建人", key: "createBy", span: 8 },
      { label: "创建时间", key: "createTime", type: "time", span: 8 },
      { label: "更新时间", key: "updateTime", type: "time", span: 8 },
    ];
    return rows;
  }
  return items;
});

const emit = defineEmits(["back"]);
const router = useRouter();

/** 先通知调用方；routerBack=false 时由调用方接管导航，否则默认返回浏览器上一页。 */
function handleBack() {
  emit("back");
  if (props.header?.routerBack === false) return;
  try {
    router.back();
  } catch {
    return;
  }
}
</script>
<style scoped lang="scss">
/* 补齐来源项目的详情头部样式，并限制在组件内，避免影响现有页面。 */
.detail-info.pagecont-top {
  padding-bottom: 15px;
}
.detail-info .infotop-title {
  width: 100%;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.detail-info .task-item {
  display: flex;
  flex: 1 1 320px;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  min-width: 0;
}
.detail-info .task-id {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  padding: 2px;
  background-color: var(--qt-primary, var(--el-color-primary));
  color: #fff;
  font-size: 14px;
  border-radius: 0;
  aspect-ratio: 1 / 1;
  min-width: 20px;
  min-height: 20px;
  flex-shrink: 0;
}
.detail-info .task-name {
  min-width: 0;
  overflow-wrap: anywhere;
}
.detail-info .task-item :deep(.dict-tag-container) {
  flex-shrink: 0;
}
.detail-info .btn-style {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  margin-left: auto;
}
.detail-info .btn-style :deep(.el-button + .el-button) {
  margin-left: 0;
}
.detail-info .infotop-row-lable {
  flex-shrink: 0;
}
.detail-info .infotop-row-value {
  min-width: 0;
  overflow: hidden;
}
.detail-info .infotop-row-value .ellipsis {
  display: block;
  width: 100%;
}
.detail-info .mt2 {
  margin-top: 2px;
}
.detail-info .mb2 {
  margin-bottom: 2px;
}
.fh_btn .detail-back-icon {
  display: inline-block;
  width: 12px;
  height: 12px;
  flex-shrink: 0;
  margin-right: 5px;
  margin-top: -3px;
  vertical-align: middle;
}
.fh_btn:hover .svg-icon {
  filter: brightness(0) invert(1) !important;
}

.no-square-id .task-id {
  aspect-ratio: auto !important;
}
</style>
