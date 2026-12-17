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
  @file src/views/kb/toolCategory/index.vue
  @description Implements the kb toolCategory index view and its page interactions.
  @author fangbiao
  @created 2026-07-07
-->

<template>
  <div ref="app-container" class="app-container">
    <qt-wrap
      v-model:show-search="showSearch"
      :columns="tableStore.columns"
      :table-ref="tableRef"
      :config="{ fullContent: false, searchClass: 'pagecont-top', contentClass: 'pagecont-bottom', actionsClass: 'justify-between mb15' }"
    >
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          :visible-count="4"
          :params="queryParams"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        >
        <template #name="{ params }">
          <el-input
            v-model="params.name"
            placeholder="请输入分类名称"
            clearable
            @keyup.enter="handleQuery"
            class="el-form-input-width"
          />
        </template>
        <template #orderNum="{ params }">
          <el-input-number v-model="params.orderNum" :min="0" :precision="0" controls-position="right" placeholder="请输入显示顺序" class="search-content" />
        </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
 v-hasPermi="['kmc:kmcCategory:kmcCategory:add']"
          type="primary"
          plain
          @click="handleAdd()"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
 type="primary"
          plain
          @click="toggleExpandAll"
          class="toggle-expand-all"
        >
          <qt-svg-icon v-if="isExpandAll" icon-class="toggle" />
          <qt-svg-icon v-else icon-class="expand" />
          <span>{{ isExpandAll ? '折叠' : '展开' }}</span>
        </el-button>
      </template>
      <template #default>
      <qt-table
        ref="tableRef"
        v-bind="tableStore"
      >
        <template #columns>
        <el-table-column
          v-if="getColumnVisibility(1)"
          label="分类名称"
          prop="name"
          align="left"
          min-width="250"
          :show-overflow-tooltip="true"
        >
          <template #default="scope">
            <el-link v-if="checkPermi(['kmc:kmcCategory:kmcCategory:query'])" type="primary" :underline="false" @click="handleDetail(scope.row)">{{ scope.row.name || '-' }}</el-link>
            <span v-else>{{ scope.row.name || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(2)"
          label="显示顺序"
          align="center"
          prop="orderNum"
          width="100px"
        >
          <template #default="scope">
            {{ scope.row.orderNum !== null ? scope.row.orderNum : '-' }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(3)"
          label="备注"
          align="left"
          prop="remark"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.remark || '-' }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(4)"
          label="创建人"
          align="left"
          prop="createBy"
          width="130"
        >
          <template #default="scope">
            {{ scope.row.createBy || '-' }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(5)"
          label="创建时间"
          align="center"
          prop="createTime"
          width="180"
        >
          <template #default="scope">
            <span>{{parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}')}}</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="getColumnVisibility(6)"
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="240"
        >
          <template #default="scope"><kb-row-actions :actions="rowActions(scope.row)" /></template>
        </el-table-column>

        </template>
        <template #empty>
          <div class="empty-bg">
            <img src="@/assets/common/images/empty-state/no-data.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </qt-table>
      </template>
    </qt-wrap>

    <!-- 添加或修改工具分类对话框 -->
    <el-dialog class="kb-standard-dialog"
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header>
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
      </template>
      <el-form
        ref="kmcCategoryRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @submit.prevent
      >
        <el-row v-if="result" :gutter="20">
          <el-col :span="24">
            <el-form-item label="上级类型" prop="parentId">
              <el-tree-select
                v-model="form.parentId"
                :data="categoryOptions"
                :props="{ value: 'id', label: 'name', children: 'children' }"
                value-key="id"
                placeholder="选择上级类型"
                check-strictly
                clearable
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="分类名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入分类名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="显示顺序" prop="orderNum">
              <el-input-number
                v-model="form.orderNum"
                placeholder="请输入显示顺序"
                controls-position="right"
                :min="0"
                class="input-number-size"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input
                v-model="form.remark"
                type="textarea"
                placeholder="请输入备注"
                maxlength="256"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button type="primary" @click="submitForm" :loading="saving">确 定</el-button>
        </div>
      </template>
    </el-dialog>

    <kb-record-detail ref="detailRef" title="工具分类详情" permission="kmc:kmcCategory:kmcCategory:query"
      :fields="[{ key: 'name', label: '分类名称' }, { key: 'parentId', label: '上级分类编号' }, { key: 'orderNum', label: '显示顺序' }, { key: 'remark', label: '备注', multiline: true }]"
/>

  </div>
</template>

<script setup name="kbToolCategory">
const deleting = ref(false);

const saving = ref(false);

import '@/views/kb/components/standard.scss';

import KbRowActions from '@/views/kb/components/KbRowActions.vue';
import KbRecordDetail from '@/views/kb/components/KbRecordDetail.vue';
import { checkPermi } from '@/utils/permission';
const detailRef = ref(null);
function rowActions(row) { return [
 { key: 'detail', label: '详情', icon: 'View', permission: 'kmc:kmcCategory:kmcCategory:query', run: () => handleDetail(row) },
 { key: 'edit', label: '修改', icon: 'Edit', permission: 'kmc:kmcCategory:kmcCategory:edit', run: () => handleUpdate(row) },
 { key: 'addChild', label: '新增下级', icon: 'Plus', permission: 'kmc:kmcCategory:kmcCategory:add', run: () => handleAdd(row) },
 { key: 'remove', label: '删除', icon: 'Delete', permission: 'kmc:kmcCategory:kmcCategory:remove', run: () => handleDelete(row), disabled: deleting.value || !!row.children?.length }
]; }

import {ref} from 'vue';

import moment from 'moment/moment.js';

import {
  getToolCategory,
  delToolCategory,
  addToolCategory,
  updateToolCategory,
  getAllList
} from '@/api/kb/tool/toolCategory';
import {listDocument} from '@/api/kmc/kmcDocument/kmcDocument.js';

const {proxy} = getCurrentInstance();

const tableRef = ref(null);
const searchStore = reactive({
  items: [{ label: '分类名称', prop: 'name', component: { is: 'input' } }, { label: '显示顺序', prop: 'orderNum', component: { is: 'input-number' } }]
});

// 列显隐信息
const columns = ref([
  {prop: 1, label: '分类名称', hide: false},
  {prop: 2, label: '显示顺序', hide: false},
  {prop: 3, label: '备注', hide: false},
  {prop: 4, label: '创建人', hide: false},
  {prop: 5, label: '创建时间', hide: false},
  {prop: 6, label: '操作', hide: false}
]);

const getColumnVisibility = (key) => {
  const column = columns.value.find((col) => col.prop === key);
  // 如果没有找到对应列配置，默认显示
  if (!column) return true;
  return !column.hide;
};

const open = ref(false);
const openDetail = ref(false);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref('');
const router = useRouter();
const route = useRoute();
const categoryOptions = ref([]);
const isExpandAll = ref(true);
const result = ref(true);

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    workspaceId: null,
    parentId: null,
    name: null,
    orderNum: null,
    ancestors: null,
    createTime: null,
    updaterId: null,
    validFlag: undefined
  },
  rules: {
    name: [{required: true, message: '分类名称不能为空', trigger: 'blur'}],
    validFlag: [{required: true, message: '是否有效不能为空', trigger: 'blur'}],
    delFlag: [{required: true, message: '删除标志不能为空', trigger: 'blur'}],
    createTime: [{required: true, message: '创建时间不能为空', trigger: 'blur'}],
    updateTime: [{required: true, message: '更新时间不能为空', trigger: 'blur'}]
  }
});

const {queryParams, form, rules} = toRefs(data);

const tableStore = reactive({
  config: {
    notPagination: true,
    sort: false,
    table: {
      rowKey: 'id',
      treeProps: { children: 'children', hasChildren: 'hasChildren' },
      defaultExpandAll: isExpandAll.value
    }
  },
  columns: columns.value,
  func: (params) => getAllList(params).then((response) => ({
    data: proxy.handleTree(response.data, 'id')
  })),
  params: queryParams
});

// 取消按钮
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    workspaceId: null,
    parentId: null,
    name: null,
    orderNum: 0,
    ancestors: null,
    validFlag: '0',
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null
  };
  proxy.resetForm('kmcCategoryRef');
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  tableRef.value?.resetQuery();
}

/** 搜索按钮操作 */
function handleQueryAdd() {
  let param = {
    pageSize: 10,
    pageNum: 1
  };
  getAllList(param).then((response) => {
    categoryOptions.value = proxy.handleTree(response.data, 'id');
  });
  // 清空已选的上级信息
  form.value.parentId = null;
}

/** 重置按钮操作 */
function resetQuery() {
  queryParams.value.name = null;
  queryParams.value.orderNum = undefined;
  queryParams.value.pageNum = 1;
  tableRef.value?.resetQuery();
}

/** 新增按钮操作 */
function handleAdd(row) {
  reset();
  result.value = true;
  getAllList(queryParams.value).then((response) => {
    categoryOptions.value = proxy.handleTree(response.data, 'id');
  });
  if (row) {
    form.value.parentId = row.id;
  }

  open.value = true;
  title.value = '新增工具分类';
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  getAllList(queryParams.value).then((response) => {
    categoryOptions.value = proxy.handleTree(response.data, 'id');
  });
  const _id = row.id || ids.value;
  getToolCategory(_id).then((response) => {
    form.value = response.data;
    result.value = String(form.value.ancestors || '').includes(',') ? true : false;
    open.value = true;
    title.value = '修改工具分类';
  });
}

/** 详情按钮操作 */
function handleDetail(row) { detailRef.value?.show(row, getToolCategory); }

/** 提交按钮 */
async function submitForm() {
  if (saving.value) return;
  saving.value = true;
  try {
    await proxy.$refs['kmcCategoryRef'].validate();
    if (form.value.createTime) form.value.createTime = moment(form.value.createTime).format('YYYY-MM-DD HH:mm:ss');
    if (form.value.updateTime) form.value.updateTime = moment(form.value.updateTime).format('YYYY-MM-DD HH:mm:ss');
    if (form.value.parentId == null) form.value.parentId = 0;
    const updating = form.value.id != null;
    await (updating ? updateToolCategory(form.value) : addToolCategory(form.value));
    proxy.$modal.msgSuccess(updating ? '修改成功' : '新增成功');
    open.value = false;
    tableRef.value?.getList();
  } catch { /* Keep the current form after validation or API errors. */ }
  finally { saving.value = false; }
}

/** 删除按钮操作 */
async function handleDelete(row) {
  if (deleting.value || row?.id == null || !checkPermi(['kmc:kmcCategory:kmcCategory:remove'])) return;
  deleting.value = true;
  const id = row.id;
  try {
    const documents = await listDocument({ categoryId: id });
    if (documents.data.total !== 0) {
      proxy.$modal.msgWarning('该分类下存有文件，不可删除');
      return;
    }
    const children = await getAllList({ parentId: id });
    if (children.data.length !== 0) {
      proxy.$modal.msgWarning('该分类下存有子分类，不可删除');
      return;
    }
    await proxy.$modal.confirm(`是否确认删除工具分类编号为「${id}」的数据？`);
    if (!checkPermi(['kmc:kmcCategory:kmcCategory:remove'])) return;
    await delToolCategory(id);
    proxy.$modal.msgSuccess('删除成功');
    tableRef.value?.getList();
  } catch { /* Cancellation keeps the tree unchanged; API failures use the interceptor. */ }
  finally { deleting.value = false; }
}

function routeTo(link, row) {
  if (link !== '' && link.indexOf('http') !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== '') {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row.id
        }
      });
    }
  }
}

/** 展开/折叠操作 */
function toggleExpandAll() {
  isExpandAll.value = !isExpandAll.value;
  tableStore.config.table.defaultExpandAll = isExpandAll.value;
  tableRef.value?.reload();
}

</script>

<style scoped>
.toggle-expand-all .svg-icon {
  font-size: 10px;
  margin-right: 6px;
}
</style>

<style scoped>
.input-number-size {
  width: 100%;
}
</style>
