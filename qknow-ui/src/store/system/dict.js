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
 * @file src/store/system/dict.js
 * @description Manages shared dict application state.
 * @author guchunxiao
 * @created 2025-05-26
 */

const useDictStore = defineStore('dict', {
    state: () => ({
        dict: new Array()
    }),
    actions: {
        // 获取字典
        getDict(_key) {
            if (_key == null && _key == '') {
                return null;
            }
            try {
                for (let i = 0; i < this.dict.length; i++) {
                    if (this.dict[i].key == _key) {
                        return this.dict[i].value;
                    }
                }
            } catch (e) {
                return null;
            }
        },
        // 设置字典
        setDict(_key, value) {
            if (_key !== null && _key !== '') {
                this.dict.push({
                    key: _key,
                    value: value
                });
            }
        },
        // 删除字典
        removeDict(_key) {
            try {
                for (let i = 0; i < this.dict.length; i++) {
                    if (this.dict[i].key == _key) {
                        this.dict.splice(i, 1);
                        return true;
                    }
                }
            } catch (e) {
                return false;
            }
            return false;
        },
        // 清空字典
        cleanDict() {
            this.dict = new Array();
        },
        // 初始字典
        initDict() {}
    }
});

export default useDictStore;
