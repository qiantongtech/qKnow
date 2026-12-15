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
  @file src/components/QtTreeSelect/index.vue
  @description Provides the shared QtTreeSelect component.
  @author gpz
  @created 2026-12-09
-->

<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<!--
  QtTreeSelect shared component.
  @description Selects a node from a searchable hierarchy.
  @prop {Object} objMap obj map component property.
  @prop {Boolean} accordion accordion component property.
  @prop {String|Number} value Currently selected or displayed value.
  @prop {Array} options Available options or dictionary entries.
  @prop {String} placeholder Text displayed while the value is empty.
  @emits update:value The update value event occurs.
-->
<template>
  <div class="el-tree-select">
    <el-select
      v-model="valueId"
      ref="treeSelect"
      :filterable="true"
      :clearable="true"
      :filter-method="selectFilterData"
      :placeholder="placeholder"
      popper-class="qt-tree-select-dropdown"
      @clear="clearHandle"
      class="select-size"
    >
      <el-option :value="valueId" :label="valueTitle">
        <el-tree
          ref="selectTree"
          :accordion="accordion"
          :data="options"
          :props="objMap"
          :node-key="objMap.value"
          :expand-on-click-node="false"
          :default-expanded-keys="defaultExpandedKey"
          :filter-node-method="filterNode"
          @node-click="handleNodeClick"
        ></el-tree>
      </el-option>
    </el-select>
  </div>
</template>

<script setup name="QtTreeSelect">

const { proxy } = getCurrentInstance();

const props = defineProps({
  /* Configuration items */
  objMap: {
    type: Object,
    default: () => {
      return {
        value: 'id', // ID field name
        label: 'label', // display name
        children: 'children' // Child field name
      }
    }
  },
  /* Automatically fold */
  accordion: {
    type: Boolean,
    default: () => {
      return false
    }
  },
  /**The current value of the two-way data binding */
  value: {
    type: [String, Number],
    default: ''
  },
  /**current data */
  options: {
    type: Array,
    default: () => []
  },
  /**Text inside the input box */
  placeholder: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:value']);

const valueId = computed({
  get: () => props.value,
  set: (val) => {
    emit('update:value', val)
  }
});
const valueTitle = ref('');
const defaultExpandedKey = ref([]);

function initHandle() {
  nextTick(() => {
    const selectedValue = valueId.value;
    if(selectedValue !== null && typeof (selectedValue) !== 'undefined') {
      const node = proxy.$refs.selectTree.getNode(selectedValue)
      if (node) {
        valueTitle.value = node.data[props.objMap.label]
        proxy.$refs.selectTree.setCurrentKey(selectedValue) // Set default selected
        defaultExpandedKey.value = [selectedValue] // Set default expansion
      }
    } else {
      clearHandle()
    }
  })
}
function handleNodeClick(node) {
  valueTitle.value = node[props.objMap.label]
  valueId.value = node[props.objMap.value];
  defaultExpandedKey.value = [];
  proxy.$refs.treeSelect.blur()
  selectFilterData('')
}
function selectFilterData(val) {
  proxy.$refs.selectTree.filter(val)
}
function filterNode(value, data) {
  if (!value) return true
  return data[props.objMap['label']].indexOf(value) !== -1
}
function clearHandle() {
  valueTitle.value = ''
  valueId.value = ''
  defaultExpandedKey.value = [];
  clearSelected()
}
function clearSelected() {
  const treeRoot = proxy.$refs.selectTree?.$el || proxy.$refs.selectTree
  const allNode = treeRoot?.querySelectorAll('.el-tree-node') || []
  allNode.forEach((element) => element.classList.remove('is-current'))
}

onMounted(() => {
  initHandle()
})

watch(valueId, () => {
  initHandle();
})
</script>

<style lang='scss' scoped>
:global(.qt-tree-select-dropdown .el-select-dropdown__item) {
  padding: 0;
  background-color: var(--qt-surface-background, #fff);
  height: auto;
}

:global(.qt-tree-select-dropdown .el-select-dropdown__item.selected) {
  font-weight: var(--qt-font-weight-regular, normal);
}

:deep(.el-tree-node__content) {
  height: auto;
  padding: 0 var(--qt-space-5, 20px);
  box-sizing: border-box;
}

:deep(.el-tree-node__content:hover),
:deep(.el-tree-node__content:active),
:deep(.is-current > div:first-child),
:deep(.el-tree-node__content:focus) {
  background-color: var(--qt-table-row-hover-background, #ecf5ff);
  color: var(--qt-primary, #409eff);
}
</style>

<style scoped>
.select-size {
  width: 100%;
}
</style>
