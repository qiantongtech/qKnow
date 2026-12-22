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
  @file src/views/system/system/menu/index.vue
  @description Implements the system system menu index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
        >
            <template #search>
                <qt-search-bar
                  :config="{ form: { class: 'btn-style' } }"
                  :params="queryParams"
                  @query="handleQuery"
                  @reset="resetQuery"
                >
                    <template #fields>
                <el-form-item label="菜单名称" prop="menuName">
                    <el-input
                      v-model="queryParams.menuName"
                      placeholder="请输入菜单名称"
                      clearable
                      @keyup.enter="handleQuery"
                      class="el-form-input-width"
                    />
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-select
                      v-model="queryParams.status"
                      placeholder="菜单状态"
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
                    </template>
                    <template #actions>
                        <el-form-item class="search-btns">
                            <el-button type="primary" @click="handleQuery">
                                <i class="iconfont-mini icon-a-chaxunxianxing mr5"></i>查询
                            </el-button>
                            <el-button @click="resetQuery">
                                <i class="iconfont-mini icon-a-shuaxinxianxing mr5"></i>重置
                            </el-button>
                        </el-form-item>
                    </template>
                </qt-search-bar>
            </template>
            <template #actions-data>
                <el-button
                  v-hasPermi="['system:menu:add']"
                  type="primary"
                  plain
                  @click="handleAdd"
                >
                    <i class="iconfont-mini icon-xinzeng"></i>
                    新增</el-button>
                <el-button type="info" plain @click="toggleExpandAll">
                    <i class="iconfont-mini icon-paixubiaozhi"></i>
                    展开/折叠</el-button>
            </template>
            <qt-table
              ref="tableRef"
              v-bind="tableStore"
            >
                <template #columns="{ isColumnVisible }">
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'menuName')"
                  prop="menuName"
                  label="菜单名称"
                  :show-overflow-tooltip="true"
                  width="160"
                ></el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'icon')"
                  prop="icon"
                  label="图标"
                  align="center"
                  width="100"
                >
                    <template #default="scope">
                        <qt-svg-icon :icon-class="scope.row.icon" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'orderNum')"
                  prop="orderNum"
                  label="排序"
                  align="center"
                  width="60"
                ></el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'perms')"
                  prop="perms"
                  label="权限标识"
                  align="center"
                  :show-overflow-tooltip="true"
                >
                    <template #default="scope">
                        <span>{{ scope.row.perms || '-' }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'component')"
                  prop="component"
                  label="组件路径"
                  align="center"
                  :show-overflow-tooltip="true"
                >
                    <template #default="scope">
                        <span>{{ scope.row.component || '-' }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'status')"
                  prop="status"
                  label="状态"
                  width="80"
                  align="center"
                >
                    <template #default="scope">
                        <qt-dict-tag :options="sys_normal_disable" :value="scope.row.status" />
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'createTime')"
                  label="创建时间"
                  align="center"
                  width="160"
                  prop="createTime"
                >
                    <template #default="scope">
                        <span>{{ parseTime(scope.row.createTime) }}</span>
                    </template>
                </el-table-column>
                <el-table-column
                  v-if="isColumnVisible(tableStore.columns, 'actions')"
                  label="操作"
                  align="center"
                  class-name="small-padding fixed-width"
                  fixed="right"
                  width="240"
                >
                    <template #default="scope">
                        <el-button
                          v-hasPermi="['system:menu:edit']"
                          link
                          type="primary"
                          @click="handleUpdate(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-xiugaixianxing"></i>
                            修改</el-button>
                        <el-button
                          v-hasPermi="['system:menu:add']"
                          link
                          type="primary"
                          @click="handleAdd(scope.row)"
                        >
                            <i class="iconfont-mini icon-xinzeng"></i>
                            新增</el-button>
                        <el-button
                          v-hasPermi="['system:menu:remove']"
                          link
                          type="danger"
                          @click="handleDelete(scope.row)"
                        >
                            <i class="iconfont-mini icon-a-shanchuxianxing"></i>
                            删除</el-button>
                    </template>
                </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <!-- 添加或修改菜单对话框 -->
        <el-dialog
          :title="title"
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-form
              ref="menuRef"
              :model="form"
              :rules="rules"
              label-width="100px"
            >
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item label="上级菜单">
                            <el-tree-select
                              v-model="form.parentId"
                              :data="menuOptions"
                              :props="{
                                    value: 'menuId',
                                    label: 'menuName',
                                    children: 'children'
                                }"
                              value-key="menuId"
                              placeholder="选择上级菜单"
                              check-strictly
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="菜单类型" prop="menuType">
                            <el-radio-group v-model="form.menuType">
                                <el-radio value="M">目录</el-radio>
                                <el-radio value="C">菜单</el-radio>
                                <el-radio value="F">按钮</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType != 'F'" :span="12">
                        <el-form-item label="菜单图标" prop="icon">
                            <el-popover placement="bottom-start" :width="540" trigger="click">
                                <template #reference>
                                    <el-input
                                      v-model="form.icon"
                                      placeholder="点击选择图标"
                                      readonly
                                      @blur="showSelectIcon"
                                    >
                                        <template #prefix>
                                            <qt-svg-icon
                                              v-if="form.icon"
                                              :icon-class="form.icon"
                                              class="el-input__icon qt-svg-icon-size"
                                            />
                                            <el-icon
                                              v-else
                                              class="qt-svg-icon-size"
                                            ><search /></el-icon>
                                        </template>
                                    </el-input>
                                </template>
                                <qt-icon-select
                                  ref="iconSelectRef"
                                  :active-icon="form.icon"
                                  @selected="selected"
                                />
                            </el-popover>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="显示排序" prop="orderNum">
                            <el-input-number
                              v-model="form.orderNum"
                              controls-position="right"
                              :min="0"
                              class="input-number-size"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="菜单名称" prop="menuName">
                            <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType == 'C'" :span="12">
                        <el-form-item prop="routeName">
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="默认不填则和路由地址相同：如地址为：`user`，则名称为`User`（注意：因为router会删除名称相同路由，为避免名字的冲突，特殊情况下请自定义，保证唯一性）"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    路由名称
                                </span>
                            </template>
                            <el-input v-model="form.routeName" placeholder="请输入路由名称" />
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType != 'F'" :span="12">
                        <el-form-item prop="path">
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="访问的路由地址，如：`user`，如外网地址需内链访问则以`http(s)://`开头"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    路由地址
                                </span>
                            </template>
                            <el-input v-model="form.path" placeholder="请输入路由地址" />
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType != 'F'" :span="12">
                        <el-form-item>
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="选择是外链则路由地址需要以`http(s)://`开头"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    是否外链
                                </span>
                            </template>
                            <el-radio-group v-model="form.isFrame">
                                <el-radio value="0">是</el-radio>
                                <el-radio value="1">否</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>

                    <el-col v-if="form.menuType == 'C'" :span="12">
                        <el-form-item prop="component">
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="访问的组件路径，如：`system/user/index`，默认在`views`目录下"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    组件路径
                                </span>
                            </template>
                            <el-input v-model="form.component" placeholder="请输入组件路径" />
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType != 'M'" :span="12">
                        <el-form-item>
                            <el-input
                              v-model="form.perms"
                              placeholder="请输入权限标识"
                              maxlength="100"
                            />
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="控制器中定义的权限字符，如：@PreAuthorize(`@ss.hasPermi('system:user:list')`)"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    权限字符
                                </span>
                            </template>
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType == 'C'" :span="12">
                        <el-form-item>
                            <el-input
                              v-model="form.query"
                              placeholder="请输入路由参数"
                              maxlength="255"
                            />
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content='访问路由的默认传递参数，如：`{"id": 1, "name": "ry"}`'
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    路由参数
                                </span>
                            </template>
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType == 'C'" :span="12">
                        <el-form-item>
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="选择是则会被`keep-alive`缓存，需要匹配组件的`name`和地址保持一致"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    是否缓存
                                </span>
                            </template>
                            <el-radio-group v-model="form.isCache">
                                <el-radio value="0">缓存</el-radio>
                                <el-radio value="1">不缓存</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                    <el-col v-if="form.menuType != 'F'" :span="12">
                        <el-form-item>
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="选择隐藏则路由将不会出现在侧边栏，但仍然可以访问"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    显示状态
                                </span>
                            </template>
                            <el-radio-group v-model="form.visible">
                                <el-radio
                                  v-for="dict in sys_show_hide"
                                  :key="dict.value"
                                  :value="dict.value"
                                >{{ dict.label }}</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item>
                            <template #label>
                                <span>
                                    <el-tooltip
                                      content="选择停用则路由将不会出现在侧边栏，也不能被访问"
                                      placement="top"
                                    >
                                        <el-icon class="icon-text"><info-filled /></el-icon>
                                    </el-tooltip>
                                    菜单状态
                                </span>
                            </template>
                            <el-radio-group v-model="form.status">
                                <el-radio
                                  v-for="dict in sys_normal_disable"
                                  :key="dict.value"
                                  :value="dict.value"
                                >{{ dict.label }}</el-radio>
                            </el-radio-group>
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
    </div>
</template>

<script setup name="Menu">
import { useQtTableParams } from '@/composables/useQtTableParams';

    import { addMenu, delMenu, getMenu, listMenu, updateMenu } from '@/api/system/system/menu.js';
import QtSvgIcon from '@/components/QtSvgIcon/index.vue';
import QtIconSelect from '@/components/QtIconSelect/index.vue';

    const { proxy } = getCurrentInstance();
    const { sys_show_hide, sys_normal_disable } = proxy.useDict(
        'sys_show_hide',
        'sys_normal_disable'
    );

    const open = ref(false);
    const tableRef = ref(null);
    const title = ref('');
    const menuOptions = ref([]);
    const isExpandAll = ref(false);
    const iconSelectRef = ref(null);

    const data = reactive({
        form: {},
        queryParams: {
            menuName: undefined,
            visible: undefined
        },
        rules: {
            menuName: [{ required: true, message: '菜单名称不能为空', trigger: 'blur' }],
            orderNum: [{ required: true, message: '菜单顺序不能为空', trigger: 'blur' }],
            path: [{ required: true, message: '路由地址不能为空', trigger: 'blur' }]
        }
    });

    const { queryParams, form, rules } = toRefs(data);

    const tableStore = reactive({
        config: {
            notPagination: true,
            table: {
                rowKey: 'menuId',
                defaultExpandAll: isExpandAll.value,
                treeProps: { children: 'children', hasChildren: 'hasChildren' }
            }
        },
        columns: [
            { prop: 'menuName', label: '菜单名称', width: 160, minWidth: 160, showOverflowTooltip: true },
            { prop: 'icon', label: '图标', width: 100, minWidth: 100 },
            { prop: 'orderNum', label: '排序', width: 60, minWidth: 60 },
            { prop: 'perms', label: '权限标识', showOverflowTooltip: true },
            { prop: 'component', label: '组件路径', showOverflowTooltip: true },
            { prop: 'status', label: '状态', width: 80, minWidth: 80 },
            { prop: 'createTime', label: '创建时间', width: 160, minWidth: 160 },
            { prop: 'actions', label: '操作', width: 240, minWidth: 240, fixed: 'right' }
        ],
        func: (params) => listMenu(params).then((response) => ({
            data: { rows: proxy.handleTree(response.data, 'menuId') }
        })),
        params: useQtTableParams(() => queryParams)
    });

    /** 查询菜单下拉树结构 */
    function getTreeselect() {
        menuOptions.value = [];
        listMenu().then((response) => {
            const menu = { menuId: 0, menuName: '主类目', children: [] };
            menu.children = proxy.handleTree(response.data, 'menuId');
            menuOptions.value.push(menu);
        });
    }

    /** 取消按钮 */
    function cancel() {
        open.value = false;
        reset();
    }

    /** 表单重置 */
    function reset() {
        form.value = {
            menuId: undefined,
            parentId: 0,
            menuName: undefined,
            icon: undefined,
            menuType: 'M',
            orderNum: 0,
            isFrame: '1',
            isCache: '0',
            visible: '0',
            status: '0'
        };
        proxy.resetForm('menuRef');
    }

    /** 展示下拉图标 */
    function showSelectIcon() {
        iconSelectRef.value.reset();
    }

    /** 选择图标 */
    function selected(name) {
        form.value.icon = name;
    }

    /** 搜索按钮操作 */
    function handleQuery() {
        tableRef.value?.resetQuery();
    }

    /** 重置按钮操作 */
    function resetQuery() {
        tableRef.value?.resetQuery();
    }

    /** 新增按钮操作 */
    function handleAdd(row) {
        reset();
        getTreeselect();
        if (row != null && row.menuId) {
            form.value.parentId = row.menuId;
        } else {
            form.value.parentId = 0;
        }
        open.value = true;
        title.value = '添加菜单';
    }

    /** 展开/折叠操作 */
    function toggleExpandAll() {
        isExpandAll.value = !isExpandAll.value;
        tableStore.config.table.defaultExpandAll = isExpandAll.value;
        tableRef.value?.reload();
    }

    /** 修改按钮操作 */
    async function handleUpdate(row) {
        reset();
        await getTreeselect();
        getMenu(row.menuId).then((response) => {
            form.value = response.data;
            open.value = true;
            title.value = '修改菜单';
        });
    }

    /** 提交按钮 */
    function submitForm() {
        proxy.$refs['menuRef'].validate((valid) => {
            if (valid) {
                if (form.value.menuId != undefined) {
                    updateMenu(form.value).then(() => {
                        proxy.$modal.msgSuccess('修改成功');
                        open.value = false;
                        tableRef.value?.getList();
                    });
                } else {
                    addMenu(form.value).then(() => {
                        proxy.$modal.msgSuccess('新增成功');
                        open.value = false;
                        tableRef.value?.getList();
                    });
                }
            }
        });
    }

    /** 删除按钮操作 */
    function handleDelete(row) {
        proxy.$modal
            .confirm('是否确认删除名称为"' + row.menuName + '"的数据项?')
            .then(function () {
                return delMenu(row.menuId);
            })
            .then(() => {
                tableRef.value?.getList();
                proxy.$modal.msgSuccess('删除成功');
            })
            .catch(() => {});
    }

</script>

<style scoped>
.el-input .qt-svg-icon-size {
  height: 32px;
  width: 16px;
}

.input-number-size {
  width: 100%;
}

.icon-text {
  color: #909399;
}
</style>
