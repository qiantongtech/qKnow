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

<template>
    <div class="dataBody">
        <el-row class="form-container" :gutter="20">
            <!-- Logo 上传 -->
            <el-col :span="24">
                <div class="form-item">
                    <div class="form-label">登录页logo</div>
                    <div class="form-input">
                        <ImageUpload
                            v-model="loginLogoModelValue"
                            :limit="1"
                            :fileSize="10"
                            :isShowTip="true"
                            @update:modelValue="loginLogoUpdate"
                            :platForm="platForm"
                        />
                        <!-- 使用组件 -->
                    </div>
                </div>
            </el-col>

            <el-col :span="24">
                <div class="form-item">
                    <div class="form-label">系统Logo</div>
                    <div class="form-input">
                        <ImageUpload
                            v-model="logoModelValue"
                            :limit="1"
                            :fileSize="10"
                            :isShowTip="true"
                            @update:modelValue="logoUpdate"
                            :platForm="platForm"
                        />
                        <!-- 使用组件 -->
                    </div>
                </div>
            </el-col>

            <el-col :span="24">
                <div class="form-item">
                    <div class="form-label">登录页轮播图</div>
                    <div class="form-input">
                        <ImageUpload
                            v-model="carouselImageModelValue"
                            :limit="3"
                            :fileSize="10"
                            :isShowTip="true"
                            @update:modelValue="carouselImageUpdate"
                            :platForm="platForm"
                        />
                        <!-- 使用组件 -->
                    </div>
                </div>
            </el-col>

            <!-- 联系电话 -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">联系电话</div>
                    <div class="form-input">
                        <div class="form-input-i">
                            <el-input
                                v-model="contentDetail.contactNumber"
                                placeholder="请输入联系电话"
                            ></el-input>
                        </div>
                    </div>
                </div>
            </el-col>

            <!-- 电子邮箱 -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">电子邮箱</div>
                    <div class="form-input">
                        <div class="form-input-i">
                            <el-input
                                v-model="contentDetail.email"
                                placeholder="请输入电子邮箱"
                            ></el-input>
                        </div>
                    </div>
                </div>
            </el-col>

            <!-- 版权方 -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">版权方</div>
                    <div class="form-input">
                        <div class="form-input-i">
                            <el-input
                                v-model="contentDetail.copyright"
                                placeholder="请输入版权方"
                            ></el-input>
                        </div>
                    </div>
                </div>
            </el-col>

            <!-- 备案号 -->
            <el-col :span="24" :xs="24">
                <div class="form-item">
                    <div class="form-label">备案号</div>
                    <div class="form-input">
                        <div class="form-input-i">
                            <el-input
                                v-model="contentDetail.recordNumber"
                                placeholder="请输入备案号"
                            ></el-input>
                        </div>
                    </div>
                </div>
            </el-col>

            <!--            {{contentDetail}}-->
            <div style="margin-top: 20px">
                <!--                <el-button @click="update" v-show="status">修改</el-button>-->
                <!--                <el-button @click="confirm" v-show="!status">保存</el-button>-->
                <el-button type="primary" @click="confirm">保存</el-button>
            </div>
        </el-row>
    </div>
</template>

<script setup>
    import { ref } from 'vue';
    import { getContent, listContent, updateContent } from '@/api/system/system/content';
    import ImageUpload from '@/components/ImageUpload/index.vue';
    const { proxy } = getCurrentInstance();

    const loginLogoModelValue = ref([]);
    const logoModelValue = ref([]);
    const carouselImageModelValue = ref([]);

    //存储平台名称
    const platForm = ref('aliyun-oss-qt');
    //存储到服务器本地
    // const platForm = ref('')

    const status = ref(true);
    // 初始化 contentDetail 数据
    const contentDetail = ref({
        sysName: '',
        loginLogo: '',
        carouselImage: '',
        logo: '',
        contactNumber: '',
        email: '',
        copyright: '',
        recordNumber: ''
    });

    const loginLogoUpdate = (updatedFileList) => {
        contentDetail.value.loginLogo = updatedFileList;
    };

    const logoUpdate = (updatedFileList) => {
        contentDetail.value.logo = updatedFileList;
    };

    const carouselImageUpdate = (updatedFileList) => {
        contentDetail.value.carouselImage = updatedFileList;
    };

    // 使用 getContent 来获取数据，而不是重新定义一个 getContent 函数
    const fetchContent = async () => {
        try {
            contentDetail.value = {};
            // 调用你从 API 导入的 getContent 方法
            const res = await getContent(1); // 假设请求的是 id 为 1 的数据
            if (res.code == 200) {
                const data = res.data;
                if (data.loginLogo) {
                    const loginLogoList = data.loginLogo.split(',');
                    const arr = [];
                    loginLogoList.forEach((e) => {
                        arr.push({ url: e });
                    });
                    loginLogoModelValue.value = arr;
                }
                if (data.logo) {
                    const logoList = data.logo.split(',');
                    const arr = [];
                    logoList.forEach((e) => {
                        arr.push({ url: e });
                    });
                    logoModelValue.value = arr;
                }
                if (data.carouselImage) {
                    const carouselImageList = data.carouselImage.split(',');
                    const arr = [];
                    carouselImageList.forEach((e) => {
                        arr.push({ url: e });
                    });
                    carouselImageModelValue.value = arr;
                }
                contentDetail.value = {
                    id: data.id,
                    sysName: data.sysName,
                    loginLogo: data.loginLogo,
                    logo: data.logo,
                    carouselImage: data.carouselImage,
                    contactNumber: data.contactNumber,
                    email: data.email,
                    copyright: data.copyright,
                    recordNumber: data.recordNumber
                };
                // console.log('------contentDetail.value-------',contentDetail.value)
            }

            // this.$message.success('内容加载成功');
        } catch (error) {
            // 错误处理
            // this.$message.error('内容加载失败');
            console.error('数据加载失败', error);
        }
    };

    // 在页面加载时自动调用 fetchContent
    onMounted(() => {
        fetchContent();
    });

    // 更新按钮点击事件
    const update = () => {
        status.value = !status.value;
    };

    // 确认按钮点击事件
    const confirm = () => {
        proxy.$modal
            .confirm('是否确认保存？')
            .then(function () {})
            .then(async () => {
                status.value = !status.value;
                try {
                    const item = contentDetail.value;
                    const res = await updateContent(item);
                    if (res.code == 200) {
                        fetchContent();
                        proxy.$modal.msgSuccess('保存成功');
                    } else {
                        // 如果响应 code 不是 200，表示请求失败
                        proxy.$modal.msgError('保存失败，请重试！');
                    }
                } catch (error) {
                    // 捕获网络错误或请求失败的情况
                    console.error('请求失败:', error);
                    proxy.$modal.msgError('保存异常:' + error.message);
                }
            })
            .catch(() => {});
    };
</script>

<style scoped>
    .dataBody {
        min-height: calc(100vh - 115px);
        margin: 15px 25px;
    }

    .form-container {
        padding: 20px;
        /*background-color: #f9f9f9;*/
        background-color: #ffffff;
        border-radius: 2px;
        box-shadow: 1px 1px 3px rgba(0, 0, 0, 0.2);
    }

    .form-item {
        margin-bottom: 20px;
        display: flex; /* 使用 Flexbox 布局 */
        align-items: center; /* 垂直居中对齐 */
    }

    .form-label {
        font-size: 14px;
        font-weight: 200;
        color: #333;
        width: 120px; /* 标签的宽度 */
        margin-right: 10px; /* 标签和输入框之间的间距 */
        text-align: right; /* 标签文本右对齐 */
    }

    .form-input {
        display: flex;
        align-items: center; /* 输入框垂直居中对齐 */
        width: 100%; /* 使输入框占满剩余宽度 */
    }
    .form-input-i {
        display: flex;
        align-items: center; /* 输入框垂直居中对齐 */
        width: 30%; /* 使输入框占满剩余宽度 */
    }

    .el-input {
        flex-grow: 1; /* 使输入框占满剩余的空间 */
        width: 30%; /* 确保输入框占据100%宽度 */
    }

    .upload-demo {
        display: inline-block;
        margin-top: 10px;
    }

    .uploaded-img img {
        margin-top: 10px;
        border-radius: 8px;
    }

    .el-button {
        /*background-color: #409eff;*/
        color: white;
    }

    .el-button:hover {
        background-color: #66b1ff;
    }

    @media (max-width: 768px) {
        .form-item {
            flex-direction: column; /* 屏幕较小时，标签和输入框竖排 */
            align-items: flex-start; /* 左对齐 */
        }

        .form-label {
            margin-right: 0;
            margin-bottom: 10px; /* 标签与输入框的垂直间距 */
        }
    }
</style>
