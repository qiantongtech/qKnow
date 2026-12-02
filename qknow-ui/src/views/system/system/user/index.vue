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
    <div class="app-container" ref="app-container">
        <el-container style="90%">
            <!-- 左侧可调整的部分 -->
            <DeptTree
                :deptOptions="treeDeptOptions"
                :leftWidth="leftWidth"
                :placeholder="'请输入部门名称'"
                :defaultExpand="true"
                @node-click="handleNodeClick"
                ref="deptTreeRef"
            />

            <!-- 右侧部分 -->
            <el-main>
                <!--用户数据-->
                <div class="pagecont-top" v-show="showSearch">
                    <el-form
                        class="btn-style"
                        :model="queryParams"
                        ref="queryRef"
                        :inline="true"
                        label-width="68px"
                    >
                        <el-form-item label="用户名称" prop="userName">
                            <el-input
                                v-model="queryParams.userName"
                                placeholder="请输入用户名称"
                                clearable
                                class="el-form-input-width"
                                @keyup.enter="handleQuery"
                            />
                        </el-form-item>
                        <el-form-item label="手机号码" prop="phonenumber">
                            <el-input
                                v-model="queryParams.phonenumber"
                                placeholder="请输入手机号码"
                                clearable
                                class="el-form-input-width"
                                @keyup.enter="handleQuery"
                            />
                        </el-form-item>
                        <el-form-item label="状态" prop="status">
                            <el-select
                                v-model="queryParams.status"
                                placeholder="用户状态"
                                clearable
                                class="el-form-input-width"
                            >
                                <el-option
                                    v-for="dict in sys_normal_disable"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="dict.value"
                                />
                            </el-select>
                        </el-form-item>
                        <el-form-item label="创建时间">
                            <el-date-picker
                                class="el-form-input-width"
                                v-model="dateRange"
                                value-format="YYYY-MM-DD"
                                type="daterange"
                                range-separator="-"
                                start-placeholder="开始日期"
                                end-placeholder="结束日期"
                            >
                            </el-date-picker>
                        </el-form-item>
                        <el-form-item>
                            <el-button
                                type="primary"
                                @click="handleQuery"
                                @mousedown="(e) => e.preventDefault()"
                            >
                                <i class="iconfont-mini icon-a-chaxunxianxing mr5"></i>查询
                            </el-button>
                            <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                                <i class="iconfont-mini icon-a-shuaxinxianxing mr5"></i>重置
                            </el-button>
                        </el-form-item>
                    </el-form>
                </div>
                <div class="pagecont-bottom">
                    <div class="justify-between mb15">
                        <el-row :gutter="10" class="btn-style">
                            <el-col :span="1.5">
                                <el-button
                                    type="primary"
                                    plain
                                    @click="handleAdd"
                                    v-hasPermi="['system:user:add']"
                                >
                                    <i class="iconfont-mini icon-xinzeng"></i>
                                    新增
                                </el-button>
                            </el-col>
                            <el-col :span="1.5">
                                <el-button
                                    type="primary"
                                    plain
                                    :disabled="single"
                                    @click="handleUpdate"
                                    v-hasPermi="['system:user:edit']"
                                >
                                    <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                                    修改
                                </el-button>
                            </el-col>
                            <el-col :span="1.5">
                                <el-button
                                    type="danger"
                                    plain
                                    :disabled="multiple"
                                    @click="handleDelete"
                                    v-hasPermi="['system:user:remove']"
                                >
                                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                                    删除
                                </el-button>
                            </el-col>
                            <el-col :span="1.5">
                                <el-button
                                    type="info"
                                    plains
                                    @click="handleImport"
                                    v-hasPermi="['system:user:import']"
                                >
                                    <i class="iconfont-mini icon-daoru"></i>
                                    导入
                                </el-button>
                            </el-col>
                            <el-col :span="1.5">
                                <el-button
                                    type="warning"
                                    plain
                                    @click="handleExport"
                                    v-hasPermi="['system:user:export']"
                                >
                                    <i class="iconfont-mini icon-daochu"></i>
                                    导出
                                </el-button>
                            </el-col>
                        </el-row>
                        <right-toolbar
                            v-model:showSearch="showSearch"
                            @queryTable="getList"
                            :columns="columns"
                        ></right-toolbar>
                    </div>

                    <el-table
                        stripe
                        v-loading="loading"
                        :data="userList"
                        @selection-change="handleSelectionChange"
                    >
                        <el-table-column type="selection" width="50" align="center" />
                        <el-table-column
                            label="用户编号"
                            align="center"
                            key="userId"
                            prop="userId"
                            v-if="columns[0].visible"
                        />
                        <el-table-column
                            label="用户名称"
                            align="center"
                            key="userName"
                            prop="userName"
                            v-if="columns[1].visible"
                            :show-overflow-tooltip="true"
                        />
                        <el-table-column
                            label="用户昵称"
                            align="center"
                            key="nickName"
                            prop="nickName"
                            v-if="columns[2].visible"
                            :show-overflow-tooltip="true"
                        />
                        <el-table-column
                            label="部门"
                            align="center"
                            key="deptName"
                            prop="dept.deptName"
                            v-if="columns[3].visible"
                            :show-overflow-tooltip="true"
                        />
                        <el-table-column
                            label="手机号码"
                            align="center"
                            key="phonenumber"
                            prop="phonenumber"
                            v-if="columns[4].visible"
                            width="120"
                        />
                        <el-table-column
                            label="状态"
                            align="center"
                            key="status"
                            v-if="columns[5].visible"
                        >
                            <template #default="scope">
                                <el-switch
                                    v-model="scope.row.status"
                                    active-value="0"
                                    inactive-value="1"
                                    @change="handleStatusChange(scope.row)"
                                ></el-switch>
                            </template>
                        </el-table-column>
                        <el-table-column
                            label="创建时间"
                            align="center"
                            prop="createTime"
                            v-if="columns[6].visible"
                            width="160"
                        >
                            <template #default="scope">
                                <span>{{ parseTime(scope.row.createTime) }}</span>
                            </template>
                        </el-table-column>
                        <el-table-column
                            label="操作"
                            align="center"
                            class-name="small-padding fixed-width"
                            fixed="right"
                            width="240"
                        >
                            <template #default="scope">
                                <!-- <el-tooltip content="修改" placement="top" v-if="scope.row.userId !== 1">
                   <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:user:edit']"></el-button>
                </el-tooltip>
                <el-tooltip content="删除" placement="top" v-if="scope.row.userId !== 1">
                   <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:user:remove']"></el-button>
                </el-tooltip>
                <el-tooltip content="重置密码" placement="top" v-if="scope.row.userId !== 1">
                   <el-button link type="primary" icon="Key" @click="handleResetPwd(scope.row)" v-hasPermi="['system:user:resetPwd']"></el-button>
                </el-tooltip>
                <el-tooltip content="分配角色" placement="top" v-if="scope.row.userId !== 1">
                   <el-button link type="primary" icon="CircleCheck" @click="handleAuthRole(scope.row)" v-hasPermi="['system:user:edit']"></el-button>
                </el-tooltip> -->
                                <el-button
                                    link
                                    type="primary"
                                    @click="handleUpdate(scope.row)"
                                    v-hasPermi="['system:user:edit']"
                                    v-if="scope.row.userId !== 1"
                                >
                                    <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                                    修改
                                </el-button>
                                <el-button
                                    link
                                    type="danger"
                                    @click="handleDelete(scope.row)"
                                    v-hasPermi="['system:user:remove']"
                                    v-if="scope.row.userId !== 1"
                                >
                                    <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                                    删除
                                </el-button>
                                <el-popover
                                    placement="bottom"
                                    :width="150"
                                    trigger="click"
                                    v-if="scope.row.userId !== 1"
                                >
                                    <template #reference>
                                        <el-button link type="primary" icon="More">更多</el-button>
                                    </template>
                                    <div style="width: 90px" class="butgdlist">
                                        <el-button
                                            style="padding-left: 14px"
                                            link
                                            type="primary"
                                            @click="handleResetPwd(scope.row)"
                                            v-hasPermi="['system:user:resetPwd']"
                                        >
                                            <i class="iconfont-mini icon-a-mimaxianxing"></i
                                            >重置密码
                                        </el-button>
                                        <el-button
                                            link
                                            type="primary"
                                            @click="handleAuthRole(scope.row)"
                                            v-hasPermi="['system:user:edit']"
                                        >
                                            <i
                                                class="iconfont-mini icon-a-yonghuzhanghaoxianxing"
                                            ></i
                                            >分配角色
                                        </el-button>
                                    </div>
                                </el-popover>
                            </template>
                        </el-table-column>
                    </el-table>
                    <pagination
                        v-show="total > 0"
                        :total="total"
                        v-model:page="queryParams.pageNum"
                        v-model:limit="queryParams.pageSize"
                        @pagination="getList"
                    />
                </div>
            </el-main>
        </el-container>

        <!-- 添加或修改用户配置对话框 -->
        <el-dialog
            :title="title"
            v-model="open"
            width="58vh"
            :append-to="$refs['app-container']"
            draggable
            destroy-on-close
        >
            <el-form :model="form" :rules="rules" ref="userRef" label-width="80px">
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="用户昵称" prop="nickName">
                            <el-input
                                v-model="form.nickName"
                                placeholder="请输入用户昵称"
                                maxlength="30"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="归属部门" prop="deptId">
                            <el-tree-select
                                v-model="form.deptId"
                                :data="deptOptions"
                                :props="{ value: 'id', label: 'label', children: 'children' }"
                                value-key="id"
                                placeholder="请选择归属部门"
                                check-strictly
                            />
                            <!--                     <treeselect v-model="form.deptId" :options="deptOptions" :flat="true" :show-count="true" placeholder="请选择归属部门"-->
                            <!--                                 noResultsText="暂无数据" :multiple="true"-->
                            <!--                     />-->
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="手机号码" prop="phonenumber">
                            <el-input
                                v-model="form.phonenumber"
                                placeholder="请输入手机号码"
                                maxlength="11"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="邮箱" prop="email">
                            <el-input
                                v-model="form.email"
                                placeholder="请输入邮箱"
                                maxlength="50"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item
                            v-if="form.userId == undefined"
                            label="用户名称"
                            prop="userName"
                        >
                            <el-input
                                v-model="form.userName"
                                placeholder="请输入用户名称"
                                maxlength="30"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item
                            v-if="form.userId == undefined"
                            label="用户密码"
                            prop="password"
                        >
                            <el-input
                                v-model="form.password"
                                placeholder="请输入用户密码"
                                type="password"
                                maxlength="20"
                                show-password
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="用户性别">
                            <el-select v-model="form.sex" placeholder="请选择">
                                <el-option
                                    v-for="dict in sys_user_sex"
                                    :key="dict.value"
                                    :label="dict.label"
                                    :value="dict.value"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="状态">
                            <el-radio-group v-model="form.status">
                                <el-radio
                                    v-for="dict in sys_normal_disable"
                                    :key="dict.value"
                                    :value="dict.value"
                                    >{{ dict.label }}
                                </el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="岗位">
                            <el-select
                                v-model="form.postIds"
                                multiple
                                placeholder="请选择"
                                class="selectlist"
                            >
                                <el-option
                                    v-for="item in postOptions"
                                    :key="item.postId"
                                    :label="item.postName"
                                    :value="item.postId"
                                    :disabled="item.status == 1"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="角色">
                            <el-select
                                v-model="form.roleIds"
                                multiple
                                placeholder="请选择"
                                class="selectlist"
                            >
                                <el-option
                                    v-for="item in roleOptions"
                                    :key="item.roleId"
                                    :label="item.roleName"
                                    :value="item.roleId"
                                    :disabled="item.status == 1"
                                ></el-option>
                            </el-select>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="备注">
                            <el-input
                                v-model="form.remark"
                                type="textarea"
                                placeholder="请输入内容"
                            ></el-input>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="cancel">取 消</el-button>
                    <el-button type="primary" @click="submitForm">确 定</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- 用户导入对话框 -->
        <el-dialog
            :title="upload.title"
            v-model="upload.open"
            width="800px"
            :append-to="$refs['app-container']"
            draggable
            destroy-on-close
        >
            <el-upload
                ref="uploadRef"
                :limit="1"
                accept=".xlsx, .xls"
                :headers="upload.headers"
                :action="upload.url + '?updateSupport=' + upload.updateSupport"
                :disabled="upload.isUploading"
                :on-progress="handleFileUploadProgress"
                :on-success="handleFileSuccess"
                :auto-upload="false"
                drag
            >
                <el-icon class="el-icon--upload">
                    <upload-filled />
                </el-icon>
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
                <template #tip>
                    <div class="el-upload__tip text-center">
                        <div class="el-upload__tip">
                            <el-checkbox v-model="upload.updateSupport" />
                            是否更新已经存在的用户数据
                        </div>
                        <span>仅允许导入xls、xlsx格式文件。</span>
                        <el-link
                            type="primary"
                            :underline="false"
                            style="font-size: 12px; vertical-align: baseline"
                            @click="importTemplate"
                            >下载模板
                        </el-link>
                    </div>
                </template>
            </el-upload>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="upload.open = false">取 消</el-button>
                    <el-button type="primary" @click="submitFileForm">确 定</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="User">
    import { getToken } from '@/utils/auth.js';
    import Cookies from 'js-cookie';
    import DeptTree from '@/components/DeptTree';
    import {
        changeUserStatus,
        listUser,
        resetUserPwd,
        delUser,
        getUser,
        updateUser,
        addUser,
        deptTreeSelect
    } from '@/api/system/system/user.js';

    const router = useRouter();
    const { proxy } = getCurrentInstance();
    const { sys_normal_disable, sys_user_sex } = proxy.useDict(
        'sys_normal_disable',
        'sys_user_sex'
    );

    const deptTreeRef = ref(null);
    const userList = ref([]);
    const open = ref(false);
    const loading = ref(true);
    const showSearch = ref(true);
    const ids = ref([]);
    const single = ref(true);
    const multiple = ref(true);
    const total = ref(0);
    const title = ref('');
    const dateRange = ref([]);
    const deptOptions = ref(undefined); // 用于表单的 el-tree-select
    const treeDeptOptions = ref(undefined); // 用于 DeptTree 组件
    const initPassword = ref(undefined);
    const postOptions = ref([]);
    const roleOptions = ref([]);
    const leftWidth = ref(300);

    /*** 用户导入参数 */
    const upload = reactive({
        // 是否显示弹出层（用户导入）
        open: false,
        // 弹出层标题（用户导入）
        title: '',
        // 是否禁用上传
        isUploading: false,
        // 是否更新已经存在的用户数据
        updateSupport: 0,
        // 设置上传的请求头部
        headers: { Authorization: 'Bearer ' + getToken() },
        // 上传的地址
        url: import.meta.env.VITE_APP_BASE_API + '/system/user/importData'
    });
    // 列显隐信息
    const columns = ref([
        { key: 0, label: `用户编号`, visible: true },
        { key: 1, label: `用户名称`, visible: true },
        { key: 2, label: `用户昵称`, visible: true },
        { key: 3, label: `部门`, visible: true },
        { key: 4, label: `手机号码`, visible: true },
        { key: 5, label: `状态`, visible: true },
        { key: 6, label: `创建时间`, visible: true }
    ]);

    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            userName: undefined,
            phonenumber: undefined,
            status: undefined,
            deptId: undefined
        },
        rules: {
            userName: [
                { required: true, message: '用户名称不能为空', trigger: 'blur' },
                {
                    min: 2,
                    max: 20,
                    message: '用户名称长度必须介于 2 和 20 之间',
                    trigger: 'blur'
                }
            ],
            nickName: [{ required: true, message: '用户昵称不能为空', trigger: 'blur' }],
            password: [
                { required: true, message: '用户密码不能为空', trigger: 'blur' },
                { min: 8, max: 20, message: '用户密码长度必须介于 8 和 20 之间', trigger: 'blur' },
                {
                    pattern: /^[^<>"'|\\]+$/,
                    message: '不能包含非法字符：< > " \' \\\ |',
                    trigger: 'blur'
                },
                {
                    validator: (rule, value, callback) => {
                        // 验证密码强度
                        const strengthRegex = {
                            minLength: /^.{8,}$/, // 至少8个字符
                            upperCase: /[A-Z]/, // 至少一个大写字母
                            lowerCase: /[a-z]/, // 至少一个小写字母
                            number: /\d/, // 至少一个数字
                            specialChar: /[!@#$%^&*(),.?":{}|<>]/ // 至少一个特殊字符
                        };

                        if (!strengthRegex.minLength.test(value)) {
                            callback(new Error('密码长度必须至少 8 个字符'));
                        } else if (!strengthRegex.upperCase.test(value)) {
                            callback(new Error('密码必须包含至少一个大写字母'));
                        } else if (!strengthRegex.lowerCase.test(value)) {
                            callback(new Error('密码必须包含至少一个小写字母'));
                        } else if (!strengthRegex.number.test(value)) {
                            callback(new Error('密码必须包含至少一个数字'));
                        } else if (!strengthRegex.specialChar.test(value)) {
                            callback(new Error('密码必须包含至少一个特殊字符'));
                        } else {
                            callback(); // 密码符合要求
                        }
                    },
                    trigger: 'blur'
                }
            ],
            email: [
                { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
            ],
            phonenumber: [
                { required: true, message: '用户昵称不能为空', trigger: 'blur' },
                {
                    pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
                    message: '请输入正确的手机号码',
                    trigger: 'blur'
                }
            ]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    /** 查询部门下拉树结构 */
    function getDeptTree() {
        deptTreeSelect().then((response) => {
            // 保存原始数据用于表单的 el-tree-select（使用 label 字段）
            deptOptions.value = response.data;

            // 将 label 字段转换为 name 字段，适配 DeptTree 组件
            const transformData = (items) => {
                return items.map((item) => ({
                    ...item,
                    name: item.label,
                    children: item.children ? transformData(item.children) : []
                }));
            };
            treeDeptOptions.value = transformData(response.data);
        });
    }

    /** 查询用户列表 */
    function getList() {
        loading.value = true;
        listUser(proxy.addDateRange(queryParams.value, dateRange.value)).then((res) => {
            loading.value = false;
            userList.value = res.rows;
            total.value = res.total;
        });
    }

    /** 节点单击事件 */
    function handleNodeClick(data) {
        queryParams.value.deptId = data.id;
        handleQuery();
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        queryParams.value.pageNum = 1;
        getList();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        dateRange.value = [];
        proxy.resetForm('queryRef');
        queryParams.value.deptId = undefined;
        if (deptTreeRef.value) {
            deptTreeRef.value?.resetTree();
        }
        handleQuery();
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        const userIds = row.userId || ids.value;
        proxy.$modal
            .confirm('是否确认删除用户编号为"' + userIds + '"的数据项？')
            .then(function () {
                return delUser(userIds);
            })
            .then(() => {
                getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

    /** 导出按钮操作 */
    function handleExport() {
        proxy.download(
            'system/user/export',
            {
                ...queryParams.value
            },
            `user_${new Date().getTime()}.xlsx`
        );
    }

    /** 用户状态修改  */
    function handleStatusChange(row) {
        let text = row.status === '0' ? '启用' : '停用';
        proxy.$modal
            .confirm('确认要"' + text + '""' + row.userName + '"用户吗?')
            .then(function () {
                return changeUserStatus(row.userId, row.status);
            })
            .then(() => {
                proxy.$modal.msgSuccess(text + '成功');
            })
            .catch(function () {
                row.status = row.status === '0' ? '1' : '0';
            });
    }

    /** 更多操作 */
    function handleCommand(command, row) {
        switch (command) {
            case 'handleResetPwd':
                handleResetPwd(row);
                break;
            case 'handleAuthRole':
                handleAuthRole(row);
                break;
            default:
                break;
        }
    }

    /** 跳转角色分配 */
    function handleAuthRole(row) {
        const userId = row.userId;
        router.push('/system/user-auth/role/' + userId);
    }

    /** 重置密码按钮操作 */
    function handleResetPwd(row) {
        proxy
            .$prompt('请输入"' + row.userName + '"的新密码', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                closeOnClickModal: false,
                inputPattern: /^.{8,20}$/, // 密码长度要求在 8 到 20 之间
                inputErrorMessage: '用户密码长度必须介于 8 和 20 之间',
                inputValidator: (value) => {
                    // 校验密码包含的非法字符
                    if (/<|>|"|'|\||\\/.test(value)) {
                        return '不能包含非法字符：< > " \' \\\ |';
                    }
                    // 校验密码强度
                    const strengthRegex = {
                        upperCase: /[A-Z]/, // 至少一个大写字母
                        lowerCase: /[a-z]/, // 至少一个小写字母
                        number: /\d/, // 至少一个数字
                        specialChar: /[!@#$%^&*(),.?":{}|<>]/ // 至少一个特殊字符
                    };

                    if (!strengthRegex.upperCase.test(value)) {
                        return '密码必须包含至少一个大写字母';
                    }
                    if (!strengthRegex.lowerCase.test(value)) {
                        return '密码必须包含至少一个小写字母';
                    }
                    if (!strengthRegex.number.test(value)) {
                        return '密码必须包含至少一个数字';
                    }
                    if (!strengthRegex.specialChar.test(value)) {
                        return '密码必须包含至少一个特殊字符';
                    }
                }
            })
            .then(({ value }) => {
                resetUserPwd(row.userId, value).then((response) => {
                    proxy.$modal.msgSuccess('修改成功，新密码是：' + value);
                });
            })
            .catch(() => {
                // 处理取消操作
            });
    }

    /** 选择条数  */
    function handleSelectionChange(selection) {
        ids.value = selection.map((item) => item.userId);
        single.value = selection.length != 1;
        multiple.value = !selection.length;
    }

    /** 导入按钮操作 */
    function handleImport() {
        upload.title = '用户导入';
        upload.open = true;
    }

    /** 下载模板操作 */
    function importTemplate() {
        proxy.download(
            'system/user/importTemplate',
            {},
            `user_template_${new Date().getTime()}.xlsx`
        );
    }

    /**文件上传中处理 */
    const handleFileUploadProgress = (event, file, fileList) => {
        upload.isUploading = true;
    };

    /** 文件上传成功处理 */
    const handleFileSuccess = (response, file, fileList) => {
        upload.open = false;
        upload.isUploading = false;
        proxy.$refs['uploadRef'].handleRemove(file);
        proxy.$alert(
            "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
                response.msg +
                '</div>',
            '导入结果',
            { dangerouslyUseHTMLString: true }
        );
        getList();
    };

    /** 提交上传文件 */
    function submitFileForm() {
        proxy.$refs['uploadRef'].submit();
    }

    /** 重置操作表单 */
    function reset() {
        form.value = {
            userId: undefined,
            deptId: undefined,
            userName: undefined,
            nickName: undefined,
            password: undefined,
            phonenumber: undefined,
            email: undefined,
            sex: undefined,
            status: '0',
            remark: undefined,
            postIds: [],
            roleIds: []
        };
        proxy.resetForm('userRef');
    }

    /** 取消按钮 */
    function cancel() {
        open.value = false;
        reset();
    }

    /** 新增按钮操作 */
    function handleAdd() {
        reset();
        getUser().then((response) => {
            postOptions.value = response.posts;
            roleOptions.value = response.roles;
            open.value = true;
            title.value = '添加用户';
            form.value.password = initPassword.value;
        });
    }

    /** 修改按钮操作 */
    function handleUpdate(row) {
        reset();
        const userId = row.userId || ids.value;
        getUser(userId).then((response) => {
            form.value = response.data;
            postOptions.value = response.posts;
            roleOptions.value = response.roles;
            form.value.postIds = response.postIds;
            form.value.roleIds = response.roleIds;
            open.value = true;
            title.value = '修改用户';
            form.password = '';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['userRef'].validate((valid) => {
            if (valid) {
                if (form.value.userId != undefined) {
                    updateUser(form.value).then((response) => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        getList();
                    });
                } else {
                    addUser(form.value).then((response) => {
                        proxy.$modal.msgSuccess('新增成功');
                        open.value = false;
                        getList();
                    });
                }
            }
        });
    }

    getDeptTree();
    getList();
</script>
<style scoped lang="scss">
    .pagecont-bottom {
        flex: 1;
        min-height: calc(100vh - 250px);
        padding: 13px 15px;
        background-color: #ffffff;
        border-radius: 2px;
        box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
    }

    ::v-deep {
        .selectlist .el-tag.el-tag--info {
            background: #f3f8ff !important;
            border: 0px solid #6ba7ff !important;
            color: #2666fb !important;
        }
    }

    .el-main {
        padding: 2px 0px;
    }

    //上传附件样式调整
    :deep {
        .el-upload-list__item {
            width: 100%;
            height: 25px;
        }

        .el-tree--highlight-current .el-tree-node.is-current > .el-tree-node__content {
            background-color: var(--el-color-primary-light-9) !important;
            border-right: 2px solid var(--el-color-primary);
            color: var(--el-color-primary);
        }
    }
</style>
