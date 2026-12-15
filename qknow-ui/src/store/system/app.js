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
 * @file src/store/system/app.js
 * @description Manages shared app application state.
 * @author guchunxiao
 * @created 2025-05-26
 */

import Cookies from 'js-cookie';

import bus from '@/utils/bus';

const useAppStore = defineStore('app', {
    state: () => ({
        sidebar: {
            opened: Cookies.get('sidebarStatus') ? !!+Cookies.get('sidebarStatus') : true,
            withoutAnimation: false,
            hide: false
        },
        device: 'desktop',
        size: Cookies.get('size') || 'default'
    }),
    actions: {
        toggleSideBar(withoutAnimation) {
            if (this.sidebar.hide) {
                return false;
            }
            const oldStatus = this.sidebar.opened;
            this.sidebar.opened = !this.sidebar.opened;
            this.sidebar.withoutAnimation = withoutAnimation;
            if (this.sidebar.opened) {
                Cookies.set('sidebarStatus', 1);
            } else {
                Cookies.set('sidebarStatus', 0);
            }
            if (oldStatus !== this.sidebar.opened) {
                bus.emit('getsidebarStatus', this.sidebar.opened);
            }
        },
        openSideBar({ withoutAnimation }) {
            const oldStatus = this.sidebar.opened;
            Cookies.set('sidebarStatus', 1);
            this.sidebar.opened = true;
            this.sidebar.withoutAnimation = withoutAnimation;
            if (oldStatus !== this.sidebar.opened) {
                bus.emit('getsidebarStatus', this.sidebar.opened);
            }
        },
        closeSideBar({ withoutAnimation }) {
            const oldStatus = this.sidebar.opened;
            Cookies.set('sidebarStatus', 0);
            this.sidebar.opened = false;
            this.sidebar.withoutAnimation = withoutAnimation;
            if (oldStatus !== this.sidebar.opened) {
                bus.emit('getsidebarStatus', this.sidebar.opened);
            }
        },
        toggleDevice(device) {
            this.device = device;
        },
        setSize(size) {
            this.size = size;
            Cookies.set('size', size);
        },
        toggleSideBarHide(status) {
            this.sidebar.hide = status;
        }
    }
});

export default useAppStore;
