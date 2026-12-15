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
  @file src/views/system/system/content/index.vue
  @description Implements the system system content index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <main class="system-config app-container">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="110px"
          class="settings-card"
        >
            <section class="settings-section">
                <header class="section-heading">
                    <span aria-hidden="true" class="section-heading__mark"></span>
                    <div>
                        <h3>网站基础信息</h3>
                        <p>配置浏览器标题、版权展示和备案信息。</p>
                    </div>
                </header>
                <el-row :gutter="24" class="settings-fields">
                    <el-col :xs="24" :md="12"><el-form-item label="浏览器title" prop="sysName"><el-input v-model="form.sysName" maxlength="255" placeholder="请输入浏览器title" /></el-form-item></el-col>
                    <el-col :xs="24" :md="12"><el-form-item label="版权方" prop="copyright"><el-input v-model="form.copyright" maxlength="255" placeholder="请输入版权方" /></el-form-item></el-col>
                    <el-col :xs="24" :md="12"><el-form-item label="版权方网址" prop="copyrightHttp"><el-input v-model="form.copyrightHttp" maxlength="500" placeholder="请输入版权方网址" /></el-form-item></el-col>
                    <el-col :xs="24" :md="12"><el-form-item label="备案号" prop="recordNumber"><el-input v-model="form.recordNumber" maxlength="255" placeholder="请输入备案号" /></el-form-item></el-col>
                </el-row>
            </section>
            <section class="settings-section">
                <header class="section-heading">
                    <span aria-hidden="true" class="section-heading__mark"></span>
                    <div>
                        <h3>品牌与登录页</h3>
                        <p>上传用于登录页、导航栏和浏览器的品牌图像。</p>
                    </div>
                </header>
                <el-row :gutter="16" class="upload-grid">
                    <el-col
                      v-for="item in uploadItems"
                      :key="item.key"
                      :xs="24"
                      :sm="12"
                      :xl="8"
                    >
                        <div class="upload-field">
                            <div class="upload-field__label">{{ item.label }}</div>
                            <div class="upload-field__hint">建议尺寸：{{ item.size }}</div>
                            <div class="upload-field__uploader">
                                <qt-image-upload
                                  v-model="form[item.key]"
                                  :limit="item.limit"
                                  :file-size="10"
                                  :file-type="item.fileTypes || imageFileTypes"
                                  :plat-form="STORAGE_PLATFORM"
                                />
                            </div>
                        </div>
                    </el-col>
                </el-row>
            </section>
            <footer class="settings-actions">
                <el-button
                  v-hasPermi="['system:system:content:edit']"
                  type="primary"
                  :loading="saveLoading"
                  @click="save"
                >
                    保存
                </el-button>
            </footer>
        </el-form>
    </main>
</template>

<script setup>
    import { getCurrentInstance, onMounted, ref } from 'vue';

import { getContent, updateContent } from '@/api/system/system/content';
import QtImageUpload from '@/components/QtImageUpload/index.vue';
import { normalizeResourceUrl } from '@/utils/resource';

    const { proxy } = getCurrentInstance();
    const formRef = ref(null);
    const saveLoading = ref(false);
    const STORAGE_PLATFORM = 'local';
    const imageFileTypes = ['png', 'jpg', 'jpeg'];
    const uploadItems = [
        { key: 'loginBanner', label: '登录页banner', size: '2112 × 1952', limit: 3 },
        { key: 'loginLogo', label: '登录页logo', size: '206 × 36', limit: 1 },
        { key: 'systemMenuFullLogo', label: '系统Logo(展开)', size: '274 × 48', limit: 1 },
        { key: 'systemMenuLogo', label: '系统Logo(未展开)', size: '55 × 42', limit: 1 },
        { key: 'logo', label: '浏览器ico', size: '128 × 128', limit: 1, fileTypes: ['png', 'jpg', 'jpeg', 'ico'] }
    ];
    const form = ref({ id: 1, sysName: '', copyright: '', copyrightHttp: '', recordNumber: '', loginBanner: '', loginLogo: '', systemMenuFullLogo: '', systemMenuLogo: '', logo: '' });
    const rules = {
        sysName: [{ required: true, whitespace: true, message: '请输入浏览器title', trigger: 'blur' }],
        copyright: [{ required: true, whitespace: true, message: '请输入版权方', trigger: 'blur' }],
        copyrightHttp: [{ type: 'url', message: '请输入以 http:// 或 https:// 开头的网址', trigger: 'blur' }]
    };

    function parseConfig(value) {
        try { return value ? JSON.parse(value) : {}; } catch { return {}; }
    }

    function applyBrowserInfo(data) {
        const title = data.sysName || 'qKnow智能体构建平台';
        const iconUrl = normalizeResourceUrl(data.logo) || '/favicon.ico';
        localStorage.setItem('icoTitle', title);
        localStorage.setItem('icoUrl', iconUrl);
        document.title = title;
        const icon = document.querySelector("link[rel*='icon']") || document.createElement('link');
        icon.rel = 'shortcut icon';
        icon.href = iconUrl;
        document.head.appendChild(icon);
    }

    async function fetchContent() {
        try {
            const res = await getContent(1);
            if (res.code !== 200 || !res.data) throw new Error('系统配置加载失败');
            form.value = { ...form.value, ...res.data, ...parseConfig(res.data.configJson) };
            form.value.loginBanner ||= res.data.carouselImage || '';
            applyBrowserInfo(form.value);
        } catch (error) {
            proxy.$modal.msgError(error.message || '系统配置加载失败');
        }
    }

    async function save() {
        if (!await formRef.value.validate().catch(() => false)) return;
        try { await proxy.$modal.confirm('是否确认保存？'); } catch { return; }
        saveLoading.value = true;
        try {
            const data = { ...form.value,
                carouselImage: form.value.loginBanner,
                configJson: JSON.stringify({ copyrightHttp: form.value.copyrightHttp, loginBanner: form.value.loginBanner, systemMenuFullLogo: form.value.systemMenuFullLogo, systemMenuLogo: form.value.systemMenuLogo })
            };
            const res = await updateContent(data);
            if (res.code !== 200) throw new Error(res.msg || '保存失败');
            applyBrowserInfo(data);
            window.dispatchEvent(new Event('system-content-updated'));
            proxy.$modal.msgSuccess('保存成功');
            await fetchContent();
        } catch (error) {
            proxy.$modal.msgError(error.message || '保存失败，请重试');
        } finally { saveLoading.value = false; }
    }

    onMounted(fetchContent);
</script>

<style scoped lang="scss">
    .system-config {
        display: block;
        width: calc(100% - 30px);
        min-height: calc(100% - 30px);
        margin: 15px;
        padding: 0;
        overflow: visible;
        background: var(--qt-page-background);
    }

    .settings-card {
        min-height: calc(100vh - 250px);
        margin-top: 0 !important;
        padding: 22px 24px 24px;
        border-radius: var(--qt-radius-small);
        background: var(--qt-surface-background);
        box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
    }

    .settings-section {
        padding: var(--qt-space-5) 0 22px;
        border-top: 1px solid #ebeef5;
    }

    .settings-section:first-child {
        padding-top: 0;
        border-top: 0;
    }

    .section-heading {
        display: flex;
        align-items: flex-start;
    }

    .section-heading__mark {
        display: inline-block;
        content: "";
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        margin: 3px 10px 0 0;
        border-radius: var(--qt-title-marker-radius);
        background: var(--el-color-primary);
        margin-right: var(--qt-title-marker-gap);
    }

    .section-heading h3,
    .section-heading p {
        margin: 0;
    }

    .section-heading h3 {
        color: #303133;
        font-size: 16px;
        font-weight: 600;
        line-height: 22px;
    }

    .section-heading p {
        margin-top: var(--qt-space-1);
        color: var(--qt-text-secondary);
        font-size: 13px;
    }

    .settings-fields,
    .upload-grid {
        margin-top: 18px;
    }

    .upload-grid :deep(.el-col) {
        margin-bottom: var(--qt-space-4);
    }

    .upload-field {
        min-height: 162px;
        padding: var(--qt-space-4);
        border: 1px solid #e8edf5;
        border-radius: var(--qt-radius-small);
        background: #fafcff;
        box-sizing: border-box;
        transition: border-color 0.2s ease, box-shadow 0.2s ease;
    }

    .upload-field:hover {
        border-color: #bfd0fb;
        box-shadow: 0 4px 10px rgba(var(--qt-primary-rgb), 0.08);
    }

    .upload-field__label {
        color: #303133;
        font-size: var(--qt-font-size-base);
        font-weight: var(--qt-font-weight-medium);
        line-height: 20px;
    }

    .upload-field__hint {
        margin-top: var(--qt-space-1);
        color: var(--qt-text-secondary);
        font-size: 12px;
        line-height: 18px;
    }

    .upload-field__uploader {
        margin-top: var(--qt-space-3);
    }

    .upload-field__uploader :deep(.el-upload--picture-card) {
        border-color: #cfd8e8;
        background-color: var(--qt-surface-background) !important;
    }

    .settings-actions {
        display: flex;
        justify-content: flex-end;
        padding-top: var(--qt-space-1);
        border-top: 1px solid #ebeef5;
    }

    .settings-actions :deep(.el-button) {
        border-radius: var(--qt-radius-small) !important;
    }

    @media (max-width: 768px) {
        .settings-section {
            padding: 18px 0;
        }

        .settings-actions {
            padding-top: var(--qt-space-3);
        }

        .settings-actions .el-button {
            width: 100%;
        }
    }
</style>
