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
  @file ssoLogin/index.vue
  @description Implements the single sign-on entry and page.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container div-size">
        <sys-info-two ref="sysInfoTwo"> </sys-info-two>
    </div>
</template>

<script setup>
    import SysInfoTwo from './loginPages/loginPage.vue';

    defineOptions({ name: 'Login' });
</script>

<style lang="scss" scoped>
    .app-container {
        padding: 0px;
        margin: 0px;
        background-color: #ffffff;
        min-height: 100%;
    }
</style>

<style scoped>
.div-size {
  height: 100%;
}
</style>
