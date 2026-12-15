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
 * @file src/plugins/tab.js
 * @description Registers the tab application integration.
 * @author guchunxiao
 * @created 2025-05-26
 */

import useTagsViewStore from '@/store/system/tagsView';
import router from '@/router';

function normalizeQuery(query) {
    if (typeof query !== 'string') {
        return query;
    }

    try {
        return JSON.parse(query);
    } catch {
        return query;
    }
}

export default {
    // 刷新当前tab页签
    refreshPage(obj) {
        const { path, query, matched } = router.currentRoute.value;
        let target = obj;
        if (target === undefined) {
            matched.forEach((m) => {
                if (m.components && m.components.default && m.components.default.name) {
                    if (!['Layout', 'QtParentView'].includes(m.components.default.name)) {
                        target = { name: m.components.default.name, path: path, query: query };
                    }
                }
            });
        }
        return useTagsViewStore()
            .delCachedView(target)
            .then(() => {
                const { path, query } = target;
                router.replace({
                    path: '/redirect' + path,
                    query: normalizeQuery(query)
                });
            });
    },
    // 关闭当前tab页签，打开新页签
    closeOpenPage(obj) {
        useTagsViewStore().delView(router.currentRoute.value);
        if (obj !== undefined) {
            return router.push(obj);
        }
    },
    // 关闭指定tab页签
    closePage(obj) {
        if (obj === undefined) {
            return useTagsViewStore()
                .delView(router.currentRoute.value)
                .then(({ visitedViews }) => {
                    const latestView = visitedViews.slice(-1)[0];
                    if (latestView) {
                        return router.push(latestView.fullPath);
                    }
                    return router.push('/');
                });
        }
        return useTagsViewStore().delView(obj);
    },
    // 关闭所有tab页签
    closeAllPage() {
        return useTagsViewStore().delAllViews();
    },
    // 关闭左侧tab页签
    closeLeftPage(obj) {
        return useTagsViewStore().delLeftTags(obj || router.currentRoute.value);
    },
    // 关闭右侧tab页签
    closeRightPage(obj) {
        return useTagsViewStore().delRightTags(obj || router.currentRoute.value);
    },
    // 关闭其他tab页签
    closeOtherPage(obj) {
        return useTagsViewStore().delOthersViews(obj || router.currentRoute.value);
    },
    // 打开tab页签
    openPage(url) {
        return router.push(url);
    },
    // 修改tab页签
    updatePage(obj) {
        return useTagsViewStore().updateVisitedView(obj);
    }
};
