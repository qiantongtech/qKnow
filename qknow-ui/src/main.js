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

import { createApp } from 'vue';

import Cookies from 'js-cookie';

import ElementPlus from 'element-plus';
import AniviaComponents from 'anivia-components';
import 'anivia-components/style.css';
import 'element-plus/dist/index.css';
// fade/zoom
import 'element-plus/theme-chalk/base.css';
import locale from 'element-plus/es/locale/lang/zh-cn';

import '@/styles/index.scss'; // qData shared styles
import '@/assets/styles/system/index.scss'; // qKnow global styles
import '@/assets/styles/system/qknow.scss'; // qKnow theme overrides
import '@/assets/styles/system/table-style-optimized.scss'; // qKnow table overrides
import '@/assets/common/icons/iconfont/iconfont.css'; // iconfont css
import '@/assets/common/icons/iconfont/fontNew/iconfont.css'; // iconfont css

import App from './App';
import store from './store';
import router from './router';
import directive from './directive'; // directive

// 注册指令
import plugins from './plugins'; // plugins
import { download } from '@/utils/request';
// 引入自定义事件总线
import bus from '@/utils/bus';

// svg图标
import 'virtual:svg-icons-register';
import QtSvgIcon from '@/components/QtSvgIcon';
import elementIcons from '@/components/QtSvgIcon/svgicon';

import './permission'; // permission control

import { useDict } from '@/utils/dict';
import {
    parseTime,
    resetForm,
    addDateRange,
    handleTree,
    selectDictLabel,
    selectDictLabels
} from '@/utils/anivia.js';

// 分页组件
import QtPagination from '@/components/QtPagination';
// 自定义表格工具组件
import QtRightToolbar from '@/components/QtRightToolbar';
// 自定义表格工具组件 样式二
import QtRightToolbar2 from '@/components/QtRightToolbar/index2.vue';
// 富文本组件
import QtRichTextEditor from '@/components/QtRichTextEditor';
// 文件上传组件
import QtFileDragUpload from '@/components/QtFileDragUpload';
// 提示组件
import QtGuideTip from '@/components/QtGuideTip';
// 文件上传组件
// 图片上传组件
import QtImageUpload from '@/components/QtImageUpload';
// 图片预览组件
import QtImagePreview from '@/components/QtImagePreview';
// 自定义树选择组件
import QtTreeSelect from '@/components/QtTreeSelect';
import QtWrap from '@/components/QtWrap';
import QtSearchBar from '@/components/QtSearchBar';
import QtTable from '@/components/QtTable';
import QtTableToolbar from '@/components/QtTableToolbar';
import QtTagGroup from '@/components/QtTagGroup';
// 字典标签组件
import QtDictTag from '@/components/QtDictTag';
// 表单提示组件
import QtFormItem from '@/components/QtFormItem';
//标签组件
import QtTag from '@/components/QtTag';

const app = createApp(App);
app.use(AniviaComponents);

// 全局方法挂载
app.config.globalProperties.useDict = useDict;
app.config.globalProperties.download = download;
app.config.globalProperties.parseTime = parseTime;
app.config.globalProperties.resetForm = resetForm;
app.config.globalProperties.handleTree = handleTree;
app.config.globalProperties.addDateRange = addDateRange;
app.config.globalProperties.selectDictLabel = selectDictLabel;
app.config.globalProperties.selectDictLabels = selectDictLabels;
// 将事件总线挂载到全局属性
app.config.globalProperties.$bus = bus;

// 全局组件挂载
app.component('QtDictTag', QtDictTag);
app.component('QtTag', QtTag);
app.component('QtPagination', QtPagination);
app.component('QtTreeSelect', QtTreeSelect);
app.component('QtWrap', QtWrap);
app.component('QtSearchBar', QtSearchBar);
app.component('QtTable', QtTable);
app.component('QtTableToolbar', QtTableToolbar);
app.component('QtTagGroup', QtTagGroup);
app.component('QtFileDragUpload', QtFileDragUpload);
app.component('QtImageUpload', QtImageUpload);
app.component('QtImagePreview', QtImagePreview);
app.component('QtRightToolbar', QtRightToolbar);
app.component('QtRightToolbar2', QtRightToolbar2);
app.component('QtRichTextEditor', QtRichTextEditor);
app.component('QtGuideTip', QtGuideTip);
app.component('QtFormItem', QtFormItem);
app.use(router);
app.use(store);
app.use(plugins);
app.use(elementIcons);
app.component('QtSvgIcon', QtSvgIcon);

directive(app);

// 使用element-plus 并且设置全局的大小
app.use(ElementPlus, {
    locale: locale,
    // 支持 large、default、small
    size: Cookies.get('size') || 'default'
});

app.mount('#app');
