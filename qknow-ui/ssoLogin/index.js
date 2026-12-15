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
 * @file ssoLogin/index.js
 * @description Implements the single sign-on entry and page.
 * @author guchunxiao
 * @created 2025-05-26
 */

import { createApp } from 'vue';

import ElementPlus from 'element-plus';
import locale from 'element-plus/es/locale/lang/zh-cn';
import Cookies from 'js-cookie';

import App from './index.vue';

import 'element-plus/dist/index.css';
import './index.scss';
import '@/styles/system/anivia.scss';

const app = createApp(App);

const store = createPinia();
app.use(store);

app.use(ElementPlus, {
    locale: locale,
    size: Cookies.get('size') || 'default'
});

app.mount('#app');
