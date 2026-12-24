/*
 * This file is part of qKnow.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qKnow logo, copyright notices,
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
 * Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
 */

/**
 * @file src/main.js
 * @description Defines main project behavior.
 * @author guchunxiao
 * @created 2025-05-26
 */

import { createApp } from "vue";

import Cookies from "js-cookie";
import ElementPlus from "element-plus";
import AniviaComponents from "anivia-components";
import locale from "element-plus/es/locale/lang/zh-cn";
// svg icon
import "virtual:svg-icons-register";

// iconfont css
import "anivia-components/style.css";
import "element-plus/dist/index.css";
import "element-plus/theme-chalk/base.css";
import "@/styles/index.scss";
// global css
import "@/assets/common/icons/iconfont/iconfont.css";
// iconfont css
import "@/assets/common/icons/iconfont/fontNew/iconfont.css";

import App from "./App";
import store from "./store";
import router from "./router";
import directive from "./directive";
// directive

// Registration instructions
import plugins from "./plugins";
// plugins
import { download } from "@/utils/request";
// Introducing a custom event bus
import bus from "@/utils/bus";
import elementIcons from "@/components/QtSvgIcon/svgicon";
import "./permission";
// permission control

import { useDict } from "@/utils/dict";
import {
  parseTime,
  resetForm,
  addDateRange,
  handleTree,
  selectDictLabel,
  selectDictLabels,
} from "@/utils/anivia.js";
// Public components
import QtSvgIcon from "@/components/QtSvgIcon";
import QtPagination from "@/components/QtPagination";
import QtRightToolbar from "@/components/QtRightToolbar";
import QtRightToolbar2 from "@/components/QtRightToolbar/index2.vue";
import QtRichTextEditor from "@/components/QtRichTextEditor";
import QtFileDragUpload from "@/components/QtFileDragUpload";
import QtGuideTip from "@/components/QtGuideTip";
import QtGuideTipPanel from "@/components/QtGuideTipPanel";
import QtDetailInfo from "@/components/QtDetailInfo";
import QtImageUpload from "@/components/QtImageUpload";
import QtImagePreview from "@/components/QtImagePreview";
import QtTreeSelect from "@/components/QtTreeSelect";
import QtWrap from "@/components/QtWrap";
import QtSearchBar from "@/components/QtSearchBar";
import QtTableName from "@/components/QtTableName";
import QtTableDescription from "@/components/QtTableDescription";
import QtCategoryTag from "@/components/QtCategoryTag";
import QtTable from "@/components/QtTable";
import QtCreatorColumn from "@/components/QtCreatorColumn";
import QtTableToolbar from "@/components/QtTableToolbar";
import QtTagGroup from "@/components/QtTagGroup";
import QtDictTag from "@/components/QtDictTag";
import QtFormItem from "@/components/QtFormItem";
import QtTag from "@/components/QtTag";

const app = createApp(App);
// Initialize multilingual (must be done before using store / element-plus)
const setupAll = async () => {
  app.use(router);
  app.use(store);
  app.use(plugins);
  app.use(elementIcons);
  app.use(AniviaComponents);

  // Global method mounting
  app.config.globalProperties.useDict = useDict;
  app.config.globalProperties.download = download;
  app.config.globalProperties.parseTime = parseTime;
  app.config.globalProperties.getFormatValue = value => value == null || value === 'null' ? '-' : value;
  app.config.globalProperties.resetForm = resetForm;
  app.config.globalProperties.handleTree = handleTree;
  app.config.globalProperties.addDateRange = addDateRange;
  app.config.globalProperties.selectDictLabel = selectDictLabel;
  app.config.globalProperties.selectDictLabels = selectDictLabels;
  // Mount event bus to global properties
  app.config.globalProperties.$bus = bus;

  // Global component mounting
  app.component("QtDictTag", QtDictTag);
  app.component("QtTag", QtTag);
  app.component("QtPagination", QtPagination);
  app.component("QtTreeSelect", QtTreeSelect);
  app.component("QtWrap", QtWrap);
  app.component("QtSearchBar", QtSearchBar);
  app.component("QtTableName", QtTableName);
  app.component("QtTableDescription", QtTableDescription);
  app.component("QtCategoryTag", QtCategoryTag);
  app.component("QtTable", QtTable);
  app.component("QtCreatorColumn", QtCreatorColumn);
  app.component("QtTableToolbar", QtTableToolbar);
  app.component("QtTagGroup", QtTagGroup);
  app.component("QtFileDragUpload", QtFileDragUpload);
  app.component("QtImageUpload", QtImageUpload);
  app.component("QtImagePreview", QtImagePreview);
  app.component("QtRightToolbar", QtRightToolbar);
  app.component("QtRightToolbar2", QtRightToolbar2);
  app.component("QtRichTextEditor", QtRichTextEditor);
  app.component("QtGuideTip", QtGuideTip);
  app.component("QtGuideTipPanel", QtGuideTipPanel);
  app.component("QtDetailInfo", QtDetailInfo);
  app.component("QtFormItem", QtFormItem);
  app.component("QtSvgIcon", QtSvgIcon);

  directive(app);

  // Use Element Plus and set the global size
  app.use(ElementPlus, {
    locale: locale,
    // Support large, default, small
    size: Cookies.get("size") || "default",
  });

  app.mount("#app");
};

setupAll();
