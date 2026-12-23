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
  @file src/views/ext/extStructTask/mapping.vue
  @description Implements the ext extStructTask mapping view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
  <!-- 结构化抽取任务 数据映射 -->
  <el-dialog
    :title="title"
    v-model="visible"
    width="1200px"
    top="5vh"
    draggable
    destroy-on-close
    @close="handleClose"
    class="mapping-dialog"
  >
    <div class="mapping-dialog__content">
      <section class="mapping-section">
        <div class="h2-titles mb15">基础信息</div>
        <el-form
          ref="mappingRef"
          :model="form"
          :rules="rules"
          label-width="110px"
          class="column-form"
          @submit.prevent
        >
          <el-form-item label="对象类型" prop="concept">
            <el-tree-select
              v-model="form.concept"
              @change="conceptChange"
              :data="conceptTree"
              :props="{ label: 'name', value: 'id', children: 'children' }"
              value-key="id"
              placeholder="请选择对象类型"
              check-strictly
              filterable
              clearable
            />
          </el-form-item>
          <el-form-item label="实体名称字段" prop="entityNameField">
            <el-select
              v-model="form.entityNameField"
              placeholder="请选择实体名称字段"
            >
              <el-option
                v-for="item in attributeMappingList"
                :key="item.field"
                :label="item.field"
                :value="item.field"
              >
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="主键" prop="primaryKey">
            <el-select v-model="form.primaryKey" placeholder="请选择主键">
              <el-option
                v-for="item in attributeMappingList"
                :key="item.field"
                :label="item.field"
                :value="item.field"
              >
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item
            v-if="timeFieldShow"
            label="增量依据字段"
            prop="entityTimeField"
          >
            <el-select
              v-model="form.entityTimeField"
              placeholder="请选择增量依据字段"
            >
              <el-option
                v-for="item in timeMappingList"
                :key="item.field"
                :label="item.field"
                :value="item.field"
              >
              </el-option>
            </el-select>
          </el-form-item>
        </el-form>
      </section>
      <section class="mapping-section mapping-section--table">
        <div class="h2-titles mb15">属性映射</div>
        <qt-table v-bind="attributeTableStore" ref="attributeTableRef">
          <template #conceptId="{ row }">
            <el-select
              v-model="row.conceptId"
              placeholder="请选择对象类型属性"
              clearable
              @change="rowConceptClick(row)"
            >
              <el-option
                v-for="item in conceptualAttributeList"
                :key="parseInt(item.id)"
                :label="item.name"
                :value="parseInt(item.id)"
              />
            </el-select>
          </template>
        </qt-table>
      </section>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">取 消</el-button>
        <el-button type="primary" @click="handleAdd">确 定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
// import {getTableData} from "@/api/ext/extDatasource/datasource";
import { getColumnsList } from "@/api/da/datasource/daDatasource";
import { getExtSchemaAllList } from "@/api/ext/taskMapping";
import { listAttribute } from "@/api/ext/taskMapping";
import { listRelation } from "@/api/ext/taskMapping";

const title = ref("数据映射");
const visible = ref(false);
const conceptList = ref([]);
const conceptTree = computed(() => buildTree(conceptList.value));

/** 扁平列表按 parentId 构树 */
function buildTree(items) {
  const nodes = new Map(
    items.map((item) => [String(item.id), { ...item, children: [] }])
  );
  const roots = [];
  for (const node of nodes.values()) {
    const parent = nodes.get(String(node.parentId));
    if (parent && parent !== node) parent.children.push(node);
    else roots.push(node);
  }
  return roots;
}
const attributeMappingList = ref([]);
const attributeTableRef = ref();
const attributeTableStore = reactive({
  config: { initResquest: false, notPagination: true, table: { height: 360, stripe: true } },
  columns: [
    { label: "数据表字段", prop: "field", align: "left", showOverflowTooltip: { effect: "light" } },
    { label: "字段描述", prop: "fieldDescription", align: "left", showOverflowTooltip: { effect: "light" } },
    { label: "对象类型属性", slot: "conceptId", align: "left" },
  ],
  func: () => Promise.resolve({ data: attributeMappingList.value }),
});
const timeMappingList = ref([]);
const conceptualAttributeList = ref([]);
const associationTables = ref([]);
const relationshipMappingList = ref([]);
const customMappingList = ref([]);
const queryParams = ref(null);
const { proxy } = getCurrentInstance();
const loading = ref(false);

const timeFieldShow = ref(false);

const form = reactive({
  dataSourceId: null,
  concept: null,
  conceptName: null,
  tableName: null,
  entityNameField: null,
  primaryKey: null,
  entityTimeField: null,
});

const rules = reactive({
  concept: [{ required: true, message: "对象类型不能为空", trigger: "blur" }],
  entityNameField: [
    { required: true, message: "实体名称不能为空", trigger: "blur" },
  ],
  primaryKey: [{ required: true, message: "主键不能为空", trigger: "blur" }],
  entityTimeField: [
    { required: true, message: "增量依据字段不能为空", trigger: "blur" },
  ],
});

const emit = defineEmits(["ok", "closeDialog"]);

const handleClose = () => {
  emit("closeDialog");
};

/** 查询参数列表 */
async function show(val) {
  timeFieldShow.value = val.timeFieldShow; // 时间字段是否显示
  queryParams.value = val;
  form.dataSourceId = val.dataSourceId;
  form.tableName = val.tableName;
  form.concept = null;
  form.conceptName = null;
  form.entityNameField = null;
  form.primaryKey = null;
  form.entityTimeField = null;
  associationTables.value = val.tables;
  attributeMappingList.value = [];
  timeMappingList.value = [];
  relationshipMappingList.value = [];
  customMappingList.value = [];
  conceptList.value = [];
  conceptualAttributeList.value = [];
  //获取对象类型列表
  await getSchemaList();
  await getTableDetail();

  title.value = val.title;
  visible.value = true;

  //如果添加过映射
  if (val.status == 1) {
    form.concept = val.mappingData.concept;
    form.conceptName = val.mappingData.conceptName;
    form.entityNameField = val.mappingData.entityNameField;
    form.primaryKey = val.mappingData.primaryKey;
    form.entityTimeField = val.mappingData.entityTimeField;
    //查询对应对象类型的属性
    await conceptChange();

    //属性映射
    attributeMappingList.value.forEach((e) => {
      val.mappingData.attributeList.forEach((v) => {
        if (e.field == v.field) {
          e.conceptId = v.conceptId;
          e.conceptName = v.conceptName;
        }
      });
    });

    //时间
    timeMappingList.value.forEach((e) => {
      val.mappingData.attributeList.forEach((v) => {
        if (e.field == v.field) {
          e.conceptId = v.conceptId;
          e.conceptName = v.conceptName;
        }
      });
    });

    relationshipMappingList.value.forEach((e) => {
      (val.mappingData.relationshipList || []).forEach((v) => {
        if (e.relation == v.relation && e.field == null) {
          e.field = v.field;
          e.associationTable = v.relationTable;
          e.associationTableField = v.relationField;
          e.associationTableEntityField = v.relationNameField;
          changeAssociationTable(e);
        }
      });
    });

    customMappingList.value = val.mappingData.customList || [];
  }
  await nextTick();
  attributeTableRef.value?.getList();

}

/**
 * 获取对象类型列表
 */
const getSchemaList = async () => {
  await getExtSchemaAllList({ versionId: queryParams.value.versionId }).then(
    (res) => {
      if (res && res.code === 200) {
        conceptList.value = res.data;
      }
    }
  );
};

/**
 * 获取数据库信息
 */
const getTableDetail = async () => {
  if (loading.value) {
    return;
  }
  loading.value = true;

  attributeMappingList.value = [];
  await getColumnsList({
    id: queryParams.value.dataSourceId,
    tableName: queryParams.value.tableName,
    // type: "MYSQL",
  }).then((res) => {
    if (res && res.code == 200) {
      res.data.forEach((e) => {
        attributeMappingList.value.push({
          field: e.engName,
          fieldDescription: e.cnName,
          conceptId: null,
          conceptName: null,
        });
        // 判断字段类型是否是日期类型
        if (
          e.columnType === "DATE" ||
          e.columnType === "DATETIME" ||
          e.columnType === "TIMESTAMP"
        ) {
          // 将日期类型字段加入 timeMappingList
          timeMappingList.value.push({
            field: e.engName,
            fieldDescription: e.cnName,
            conceptId: null,
            conceptName: null,
          });
        }
      });
    }
  });

  loading.value = false;
};

//获取关联表的字段
const changeAssociationTable = async (row) => {
  if (loading.value) {
    return;
  }
  loading.value = true;

  await getColumnsList({
    id: queryParams.value.dataSourceId,
    tableName: row.associationTable,
    // type: "MYSQL",
  }).then((res) => {
    if (res && res.code == 200) {
      let temp = [];
      res.data.forEach((e) => {
        temp.push(e);
      });
      relationshipMappingList.value.forEach((e) => {
        if (e.id == row.id) {
          e.associationTableDetail = temp;
        }
      });
    }
  });

  loading.value = false;
};
//切换对象类型  根据对象类型id获取对象类型属性
const conceptChange = async () => {
  conceptList.value.find((e) => {
    if (form.concept == e.id) {
      form.conceptName = e.name;
    }
  });
  attributeMappingList.value.forEach((e) => {
    e.conceptId = null;
    e.conceptName = null;
  });
  //根据对象类型获取对应属性
  const res = await listAttribute({
    schemaId: form.concept,
    versionId: queryParams.value.versionId,
  });
  if (res && res.code == 200) {
    conceptualAttributeList.value = res.data.list;
  }
  //根据对象类型获取对应关系
  const result = await listRelation({
    startSchemaId: form.concept,
    versionId: queryParams.value.versionId,
  });
  if (result && result.code == 200) {
    let temp = [];
    result.data.list.forEach((e) => {
      temp.push({
        id: e.id,
        field: null,
        relation: e.relation,
        associationTable: null,
        associationTableField: null,
        associationTableEntityField: null,
        associationTableDetail: null,
      });
    });
    relationshipMappingList.value = temp;
  }
};

// 选择对象类型属性
const rowConceptClick = (row) => {
  if (row.conceptId != null) {
    attributeMappingList.value.forEach((e) => {
      if (e.field == row.field) {
        let temp = conceptualAttributeList.value.find(
          (c) => c.id == row.conceptId
        );
        // 确保找到了匹配项，并且 temp 不为 undefined
        if (temp) {
          e.conceptName = temp.name;
        } else {
          // 如果没有找到对应项，可以选择赋一个默认值
          e.conceptName = "未找到对象类型";
        }
      }
    });
  }
};

//确定
const handleAdd = () => {
  proxy.$refs["mappingRef"].validate((valid) => {
    if (valid) {
      //属性映射
      let attributeList = attributeMappingList.value;
      // //对象类型关系映射
      // let relationshipList = relationshipMappingList.value;
      //自定义映射
      let customList = customMappingList.value;
      let mappingData = {
        ...form,
        attributeList,
        relationshipList: String(queryParams.value.mappingData?.concept) === String(form.concept)
          ? queryParams.value.mappingData?.relationshipList || [] : [],
        customList,
      };
      emit("ok", mappingData);
      visible.value = false;
    }
  });
};

defineExpose({
  show,
});
</script>
<style scoped lang="scss">
.mapping-dialog__content {
  max-height: calc(90vh - 150px);
  overflow-y: auto;
  padding: 0 4px;
}

.mapping-section + .mapping-section {
  margin-top: 24px;
}

.mapping-section--table {
  padding-bottom: 4px;
}

:deep(.mapping-dialog .el-dialog__body) {
  padding-top: 16px;
}
</style>
