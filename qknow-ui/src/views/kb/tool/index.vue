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
  <div ref="app-container" class="app-container">
    <el-container>
      <qt-tree
        ref="deptTreeRef"
        :deptOptions="KcOptions"
        :leftWidth="leftWidth"
        :placeholder="'请输入分类名称'"
        @node-click="handleNodeClick"
      />
      <el-main>
        <div v-show="showSearch" class="pagecont-top">
          <el-form
            v-show="showSearch"
            :model="queryParams"
            ref="queryRef"
            :inline="true"
            @submit.prevent
            class="btn-style"
          >
            <el-form-item label="名称" prop="name">
              <el-input
                v-model="queryParams.name"
                placeholder="请输入名称"
                clearable
                @keyup.enter="handleQuery"
                class="el-form-input-width"
              />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select
                v-model="queryParams.status"
                placeholder="状态"
                clearable
                class="el-form-input-width"
              >
                <el-option
                  v-for="dict in statusDict"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>

            <el-form-item>
              <el-button
                plain
                type="primary"
                @click="handleQuery"
                @mousedown="(e) => e.preventDefault()"
              >
                <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
              </el-button>
              <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="pagecont-bottom">
          <div class="justify-between mb15">
            <el-row :gutter="15" class="btn-style">
              <el-col :span="1.5">
                <el-button
                  type="primary"
                  plain
                  v-hasPermi="['kb:tool:tool:add']"
                  @click="handleAdd"
                  @mousedown="(e) => e.preventDefault()"
                >
                  <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
              </el-col>
              <el-col :span="1.5">
                <el-button
                  type="danger"
                  icon="Delete"
                  plain
                  :disabled="multiple"
                  v-hasPermi="['kb:tool:tool:remove']"
                  @click="handleDelete"
                  @mousedown="(e) => e.preventDefault()"
                >删除
                </el-button>
              </el-col>
            </el-row>
            <div class="justify-end top-right-btn">
              <qt-right-toolbar
                v-model:showSearch="showSearch"
                :columns="columns"
                @queryTable="getList"
              ></qt-right-toolbar>
            </div>
          </div>
          <el-table
            stripe
            v-loading="loading"
            :data="toolList"
            :default-sort="defaultSort"
            @selection-change="handleSelectionChange"
            @sort-change="handleSortChange"
          >
            <el-table-column type="selection" width="55" align="center"/>
            <el-table-column
              v-if="getColumnVisibility(0)"
              label="编号"
              prop="id"
              align="center"
              width="80"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            />
            <el-table-column
              v-if="getColumnVisibility(1)"
              label="名称"
              prop="name"
              align="left"
              width="160"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.name || '-' }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(2)"
              label="描述"
              prop="description"
              width="300"
              align="left"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.description || '-' }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(3)"
              label="分类"
              prop="categoryName"
              width="160"
              align="center"
              :show-overflow-tooltip="{ effect: 'light' }"
            >
              <template #default="scope">
                {{ scope.row.categoryName || '-' }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(4)"
              label="标签"
              prop="tags"
              align="left"
              min-width="120"
            >
              <template #default="scope">
                <div class="multiline-ellipsis">
                  <el-tag
                    v-for="(tag, tagIndex) in getTags(scope.row)"
                    :key="tagIndex"
                    size="medium"
                    class="card-tag"
                  >
                    {{ tag.name }}
                  </el-tag>
                  <span v-if="getTags(scope.row).length <= 0">-</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(5)"
              label="状态"
              prop="status"
              align="center"
              width="60"
            >
              <template #default="scope">
                <div>
                  <el-switch
                    v-model="scope.row.status"
                    :active-value="1"
                    :inactive-value="0"
                    @change="handleValidFlagChange(scope.row)"
                  ></el-switch>
                </div>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(6)"
              label="创建人"
              align="center"
              prop="createBy"
              width="100"
            >
              <template #default="scope">
                {{ scope.row.createBy || '-' }}
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(7)"
              label="创建时间"
              align="center"
              prop="createTime"
              width="140"
              sortable="custom"
              :sort-orders="['descending', 'ascending']"
            >
              <template #default="scope">
                <span>{{ parseTime(scope.row.createTime, '{y}-{m}-{d} {h}:{i}') }}</span>
              </template>
            </el-table-column>
            <el-table-column
              v-if="getColumnVisibility(8)"
              label="操作"
              align="center"
              width="240"
              class-name="small-padding fixed-width"
              fixed="right"
            >
              <template #default="scope">
                <el-button
                  link
                  icon="VideoPlay"
                  type="primary"
                  @click="handleDebug"
                >调试</el-button>
                <el-button
                  link
                  type="primary"
                  icon="Edit"
                  v-hasPermi="['kb:tool:tool:edit']"
                  :disabled="scope.row.status === 1"
                  @click="handleUpdate(scope.row)"
                >修改
                </el-button>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  v-hasPermi="['kb:tool:tool:remove']"
                  :disabled="scope.row.status === 1"
                  @click="handleDelete(scope.row)"
                >删除
                </el-button>
              </template>
            </el-table-column>

            <template #empty>
              <div class="empty-bg">
                <img src="@/assets/system/images/noData/noData.png" alt=""/>
                <p>暂无记录</p>
              </div>
            </template>
          </el-table>

          <qt-pagination
            v-show="total > 0"
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"
          />
        </div>
      </el-main>
    </el-container>

    <!-- 添加或修改工具管理对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      width="1000px"
      height="700px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header="{ close, titleId, titleClass }">
                <span role="heading" aria-level="2" class="el-dialog__title">
                    {{ title }}
                </span>
      </template>
      <el-scrollbar max-height="600px" :noresize="true" class="only-y-scroll">
        <el-form
          ref="toolRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          @submit.prevent
        >
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="名称" prop="name">
                <el-input v-model="form.name" placeholder="请输入名称"/>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="标签" prop="tags">
                <div class="flex gap-2">
                  <el-tag
                    v-for="tag in form.items.row"
                    :key="tag"
                    closable
                    :disable-transitions="false"
                    @close="handleClose(tag)"
                  >
                    {{ tag.name }}
                  </el-tag>
                  <el-input
                    v-if="inputVisible"
                    ref="InputRef"
                    v-model="inputValue"
                    size="small"
                    @keyup.enter="handleInputConfirm"
                    @blur="handleInputConfirm"
                    class="w-20"
                  />
                  <el-button
                    v-else
                    size="small"
                    @click="showInput"
                    class="button-new-tag"
                  >
                    + 添加标签
                  </el-button>
                </div>
                <!--                <el-input v-model="form.tags" placeholder="请输入标签" />-->
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="分类" prop="categoryId">
                <el-tree-select
                  v-model="form.categoryId"
                  :data="categoryOptions"
                  :props="{ value: 'id', label: 'name', children: 'children' }"
                  value-key="id"
                  placeholder="选择分类"
                  check-strictly
                  clearable
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="描述" prop="description">
                <el-input
                  v-model="form.description"
                  placeholder="请输入描述"
                  type="textarea"
                  maxlength="512个字符"
                  show-word-limit
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="输入参数" prop="url">
                <el-button
                  type="primary"
                  plain
                  @click="addItem"
                  style="margin-bottom: 15px"
                >
                  <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
                <el-table :data="form.paramList" style="width: 100%">
                  <el-table-column
                    label="参数名"
                    width="150"
                    align="left"
                    prop="name"
                  >
                    <template #default="scope">
                      <el-input v-model="scope.row.name" type="text" placeholder="请输入参数名"/>
                    </template>
                  </el-table-column>
                  <el-table-column
                    label="数据类型"
                    width="120"
                    align="center"
                    prop="type"
                  >
                    <template #default="scope">
                      <el-select
                        v-model="scope.row.type"
                        :filterable="true"
                        placeholder="请选择类型"
                        style="width: 100%"
                      >
                        <el-option
                          v-for="dict in param_data_type"
                          :key="dict.value"
                          :label="dict.label"
                          :value="dict.value"
                        />
                      </el-select>
                    </template>
                  </el-table-column>
                  <el-table-column label="描述" align="left" prop="description">
                    <template #default="scope">
                      <el-input v-model="scope.row.description" type="text" placeholder="请输入描述"/>
                    </template>
                  </el-table-column>
                  <el-table-column
                    label="是否必填"
                    width="100"
                    align="center"
                    prop="isRequired"
                  >
                    <template #default="scope">
                      <el-switch
                        v-model="scope.row.isRequired"
                        :active-value="true"
                        :inactive-value="false"
                      ></el-switch>
                    </template>
                  </el-table-column>
                  <el-table-column align="center" width="120" label="操作">
                    <template #default="scope">
                      <el-button
                        link
                        icon="Delete"
                        size="mini"
                        type="danger"
                        plain
                        @click="deleteItem(scope.$index, scope.row)"
                      >删除
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="24">
              <el-form-item label="工具内容" prop="description">
                <div style="height: 400px; display: flex;flex-direction: column;align-items: center;width: 100%;">


                  <div
                    style="height: 3vh;display: flex;width: 100%;flex-direction: row;align-items: center;justify-content: space-between;"
                  >
                    <div class="tip-content">
                      <el-icon>
                        <info-filled/>
                      </el-icon>
                      <span>添加 Groovy 执行脚本，Groovy 语法可以参考</span>
                      <el-button
                        link
                        type="primary"
                        plain
                        @click="showGtoovyDoc"
                      >
                        <p style="font-size: 12px;">官方文档</p>
                      </el-button>
                    </div>

                    <el-button
                      link
                      icon="MagicStick"
                      type="primary"
                      plain
                      @click="aiGenGroovy"
                    >AI 生成</el-button>
                  </div>



                  <monaco-editor :code="form.content" ref="monacoEditor"/>
                </div>

              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </el-scrollbar>

      <template #footer>
        <div class="dialog-footer">
          <el-button size="mini" @click="cancel">取 消</el-button>
          <el-button type="primary" size="mini" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="KbTool">
import {listTool, getTool, delTool, addTool, updateTool, updateMcpStatus} from '@/api/kb/tool/tool';
import {getAllList} from '@/api/kb/tool/toolCategory';
import QtTree from '@/components/QtTree';
import {ref} from "vue";
import {categoryTree} from "@/api/kb/tool/toolCategory.js";
import MonacoEditor from './toolEditor.vue'
import {ElMessage} from "element-plus";

const {proxy} = getCurrentInstance();
const toolList = ref([]);

// 列显隐信息
const columns = ref([
  {key: 0, label: '编号', visible: true},
  {key: 1, label: '名称', visible: true},
  {key: 2, label: '描述', visible: true},
  {key: 3, label: '分类', visible: true},
  {key: 4, label: '标签', visible: true},
  {key: 5, label: '状态', visible: true},
  {key: 6, label: '创建人', visible: true},
  {key: 7, label: '创建时间', visible: true},
  {key: 8, label: '操作', visible: true}
]);

const getColumnVisibility = (key) => {
  const column = columns.value.find((col) => col.key === key);
  // 如果没有找到对应列配置，默认显示
  if (!column) return true;
  // 如果找到对应列配置，根据visible属性来控制显示
  return column.visible;
};

const open = ref(false);
const openDetail = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref('');
const defaultSort = ref({prop: 'createTime', order: 'desc'});
const router = useRouter();
const leftWidth = ref(300); // 初始左侧宽度
let startX = 0; // 鼠标按下时的初始位置
const KcOptions = ref(undefined);
const deptTreeRef = ref(null);
const categoryOptions = ref([]);
const monacoEditor = ref(null);

const inputValue = ref('');
const inputVisible = ref(false);
const InputRef = ref(null);
const statusDict = [
  {
    "label": "正常",
    "value": "1",
  },
  {
    "remark": "停用状态",
    "label": "停用",
    "value": "0",
  }
]

const param_data_type = [
  {
    label: '字符串',
    value: 'string'
  },
  {
    label: '整数',
    value: 'int'
  },
  {
    label: '小数',
    value: 'float'
  }
];

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    workspaceId: null,
    name: null,
    description: null,
    tags: null,
    type: null,
    source: null,
    createTime: null,
    orderByColumn: 'createTime',
    isAsc: 'desc'
  },
  rules: {
    name: [{required: true, message: '名称不能为空', trigger: 'blur'}],
    categoryId: [{required: true, message: '分类不能为空', trigger: 'blur'}]
  }
});

const {queryParams, form, rules} = toRefs(data);

function getTags(row) {
  if (!row.tags) {
    return [];
  }
  return JSON.parse(row.tags);
}

function getCategoryOptions() {
  getAllList(queryParams.value).then((response) => {
    categoryOptions.value = proxy.handleTree(response.data, 'id');
  });
}

// 删除指定的 tag
const handleClose = (tag) => {
  const index = form.value.items.row.findIndex((t) => t.name === tag.name);
  if (index !== -1) {
    form.value.items.row.splice(index, 1);
  }
};

// 显示输入框并自动聚焦
const showInput = () => {
  inputVisible.value = true;
  nextTick(() => {
    if (InputRef.value && InputRef.value.input) {
      InputRef.value.input.focus();
    }
  });
};

// 处理输入确认（回车或失去焦点）
const handleInputConfirm = () => {
  const value = inputValue.value.trim();
  if (value) {
    form.value.items.row.push({name: value});
  }
  inputVisible.value = false;
  inputValue.value = '';
};

/** 查询工具管理列表 */
function getList() {
  loading.value = true;
  listTool(queryParams.value).then((response) => {
    toolList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
}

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
    name: null,
    description: null,
    tags: null,
    items: {
      row: []
    },
    type: null,
    source: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
    paramList: [],
    content:' '
  };
  proxy.resetForm('toolRef');
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  console.log(queryParams.value);
  getList();
}

/** 重置按钮操作 */
function resetQuery() {
  if (deptTreeRef.value) {
    deptTreeRef.value.resetTree();
  }
  proxy.resetForm('queryRef');
  queryParams.value.categoryIdList = [];
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

async function treeQuery() {
  await getKmcCategoryTree();
}

/** 查询部门下拉树结构 */
function getKmcCategoryTree() {
  categoryTree(queryParams.value.knowledgeBaseId).then((response) => {
    const children = response.data || [];
    KcOptions.value = [
      {
        id: 0,
        name: '工具分类',
        children,
        count: children.length,
        totalCount: children.reduce((sum, item) => sum + (item.totalCount || 0), 0)
      }
    ];
  });
}

/** 节点单击事件 */
function handleNodeClick(data) {
  let ids = [];
  collectIds(data, ids);
  queryParams.value.categoryIdList = ids;
  handleQuery();
}

function collectIds(node, ids) {
  ids.push(node.id);
  if (node.children && Array.isArray(node.children)) {
    node.children.forEach((child) => collectIds(child, ids));
  }
}

/** 排序触发事件 */
function handleSortChange(column, prop, order) {
  queryParams.value.orderByColumn = column.prop;
  queryParams.value.isAsc = column.order;
  getList();
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = '新增工具';
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  getTool(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = '修改工具';

    if (form.value.tags) {
      form.value.items = {
        row: JSON.parse(form.value.tags)
      };
    } else {
      form.value.items = {
        row: []
      };
    }
    if (form.value.paramSchema) {
      form.value.paramList = JSON.parse(form.value.paramSchema);
    } else {
      form.value.paramList = [];
    }
  });
}

/** 提交按钮 */
function submitForm() {
  form.value.content = monacoEditor.value.getCurrentCode();
  proxy.$refs['toolRef'].validate((valid) => {
    if (valid) {
      if (form.value.items.row) {
        form.value.tags = JSON.stringify(form.value.items.row);
      }
      if (form.value.paramList) {
        form.value.paramSchema = JSON.stringify(form.value.paramList);
      }
      if (form.value.id != null) {
        updateTool(form.value)
            .then((response) => {
              proxy.$modal.msgSuccess('修改成功');
              open.value = false;
              getList();
            })
            .catch((error) => {
            });
      } else {
        addTool(form.value)
            .then((response) => {
              proxy.$modal.msgSuccess('新增成功');
              open.value = false;
              getList();
            })
            .catch((error) => {
            });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
      .confirm('是否确认删除工具管理编号为"' + _ids + '"的数据项？')
      .then(function () {
        return delTool(_ids);
      })
      .then(() => {
        getList();
        proxy.$modal.msgSuccess('删除成功');
      })
      .catch(() => {
      });
}

function addItem() {
  form.value.paramList.push(itemData());
}

const itemData = () => {
  return {
    name: "",
    type: "",
    description: "",
    isRequired: false
  };
};

// 删除操作
function deleteItem(index, row) {
  if (row.id) {
    proxy.$modal
        .confirm(`是否确认删除名称为【${row.name}】的密钥？`)
        .then(() => {
          // 根据索引删除数据
          form.value.paramList.splice(index, 1);
          ids.value.push(row.id);
          // 最后一条清空不删掉
          form.value.paramList.length === 0 && form.value.paramList.push(itemData());
        })
        .catch(() => {
        });
  } else {
    // 根据索引删除数据
    form.value.paramList.splice(index, 1);
    // 最后一条清空不删掉
    form.value.tableData.length === 0 && form.value.tableData.push(itemData());
  }
}

/** 状态修改 */
function handleValidFlagChange(row) {
  let newStatus = row.status;
  let text = newStatus === 0 ? "停用" : "启用";
  const mcpId = row.id
  proxy.$modal.confirm('确认要' + text + '"' + row.name + '"工具吗?')
      .then(function () {
        return updateMcpStatus(mcpId, newStatus);
      })
      .then(() => {
        proxy.$modal.msgSuccess(text + "成功");
        handleQuery();
      })
      .catch(function () {
        row.status = newStatus === 0 ? 1 : 0;
      });
}

function showGtoovyDoc(){
  const url = "https://www.groovy-lang.org/syntax.html"
  if (!url) {
    return { code: -1, msg: "缺少url跳转地址参数" }
  }
  window.open(url, "_blank")
  return { code: 0, msg: "新标签页打开地址成功", targetUrl: url }
}

function handleDebug(){
  ElMessage({
    message: '功能正在开发中',
    type: 'warning'
  });
}

function aiGenGroovy(){
  ElMessage({
    message: '功能正在开发中',
    type: 'warning'
  });
}

/** ---------------------------------**/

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

getList();
treeQuery();
getCategoryOptions();
</script>

<style lang="scss" scoped>
.gap-2 {
  gap: 0.5rem;
}

.flex {
  display: flex;
}

.card-tag {
  margin: 2px;
}

.multiline-ellipsis {
  display: -webkit-box;
  -webkit-line-clamp: 2; /* 限制为2行 */
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.el-main {
  padding: 2px 0px;
}
.tip-content {
  display: flex;
  gap: 2px;
  color: #888;
  font-size: 12px;
  line-height: 1.5;
  align-items: center;
}
/* 外层容器限制横向溢出隐藏 */
.only-y-scroll :deep(.el-scrollbar__wrap) {
  overflow-x: hidden !important;
  overflow-y: auto;
}
/* 隐藏横向滚动条DOM节点 */
.only-y-scroll :deep(.el-scrollbar__bar.is-horizontal) {
  display: none !important;
}
.only-y-scroll :deep(.el-scrollbar__bar.is-vertical) {
  right: -6px !important;
  border-radius: 3px;
  background: rgba(0,0,0,0.05);
}
</style>
