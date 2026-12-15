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
 * @file src/plugins/download.js
 * @description Registers the download application integration.
 * @author guchunxiao
 * @created 2025-05-26
 */

import axios from 'axios';
import { ElLoading, ElMessage } from 'element-plus';
import { saveAs } from 'file-saver';

import { getToken } from '@/utils/auth';
import errorCode from '@/utils/errorCode';
import { blobValidate } from '@/utils/anivia.js';

const baseURL = import.meta.env.VITE_APP_BASE_API;
let downloadLoadingInstance;

export default {
    name(name, isDelete = true) {
        const url =
            baseURL +
            '/common/download?fileName=' +
            encodeURIComponent(name) +
            '&delete=' +
            isDelete;
        axios({
            method: 'get',
            url: url,
            responseType: 'blob',
            headers: { Authorization: 'Bearer ' + getToken() }
        }).then((res) => {
            const isBlob = blobValidate(res.data);
            if (isBlob) {
                const blob = new Blob([res.data]);
                this.saveAs(blob, decodeURIComponent(res.headers['download-filename']));
            } else {
                this.printErrMsg(res.data);
            }
        });
    },
    resource(resource) {
        const url = baseURL + '/common/download/resource?resource=' + encodeURIComponent(resource);
        axios({
            method: 'get',
            url: url,
            responseType: 'blob',
            headers: { Authorization: 'Bearer ' + getToken() }
        }).then((res) => {
            const isBlob = blobValidate(res.data);
            if (isBlob) {
                const blob = new Blob([res.data]);
                this.saveAs(blob, decodeURIComponent(res.headers['download-filename']));
            } else {
                this.printErrMsg(res.data);
            }
        });
    },
    zip(url, name) {
        const downloadUrl = baseURL + url;
        downloadLoadingInstance = ElLoading.service({
            text: '正在下载数据，请稍候',
            background: 'rgba(0, 0, 0, 0.7)'
        });
        axios({
            method: 'get',
            url: downloadUrl,
            responseType: 'blob',
            headers: { Authorization: 'Bearer ' + getToken() }
        })
            .then((res) => {
                const isBlob = blobValidate(res.data);
                if (isBlob) {
                    const blob = new Blob([res.data], { type: 'application/zip' });
                    this.saveAs(blob, name);
                } else {
                    this.printErrMsg(res.data);
                }
                downloadLoadingInstance.close();
            })
            .catch((r) => {
                console.error(r);
                ElMessage.error('下载文件出现错误，请联系管理员！');
                downloadLoadingInstance.close();
            });
    },
    saveAs(text, name, opts) {
        saveAs(text, name, opts);
    },
    async printErrMsg(data) {
        const resText = await data.text();
        const rspObj = JSON.parse(resText);
        const errMsg = errorCode[rspObj.code] || rspObj.msg || errorCode['default'];
        ElMessage.error(errMsg);
    }
};
