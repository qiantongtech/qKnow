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
  @file src/views/system/error/401.vue
  @description Implements the system error 401 view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div class="err-page-container">
        <el-button icon="arrow-left" @click="back" class="pan-back-btn"> 返回 </el-button>
        <el-row>
            <el-col :span="12">
                <h1 class="text-jumbo text-ginormous">401错误!</h1>
                <h2>您没有访问权限！</h2>
                <h6>对不起，您没有访问权限，请不要进行非法操作！您可以返回主页面</h6>
                <ul class="list-unstyled">
                    <li class="link-type">
                        <router-link to="/"> 回首页 </router-link>
                    </li>
                </ul>
            </el-col>
            <el-col :span="12">
                <img
                  :src="errGif"
                  width="313"
                  height="428"
                  alt="Girl has dropped her ice cream."
                />
            </el-col>
        </el-row>
    </div>
</template>

<script setup>
    import errImage from '@/assets/common/images/error/401/access-denied.gif';

    let { proxy } = getCurrentInstance();

    const errGif = ref(errImage + '?' + +new Date());

    function back() {
        if (proxy.$route.query.noGoBack) {
            proxy.$router.push({ path: '/' });
        } else {
            proxy.$router.go(-1);
        }
    }
</script>

<style lang="scss" scoped>
    .err-page-container {
        width: 800px;
        max-width: 100%;
        margin: 100px auto;
        .pan-back-btn {
            background: #008489;
            color: var(--qt-text-inverse);
            border: none !important;
        }
        .pan-gif {
            margin: 0 auto;
            display: block;
        }
        .pan-img {
            display: block;
            margin: 0 auto;
            width: 100%;
        }
        .text-jumbo {
            font-size: 60px;
            font-weight: var(--qt-font-weight-bold);
            color: #484848;
        }
        .list-unstyled {
            font-size: var(--qt-font-size-base);
            li {
                padding-bottom: 5px;
            }
            a {
                color: #008489;
                text-decoration: none;
                &:hover {
                    text-decoration: underline;
                }
            }
        }
    }
</style>
