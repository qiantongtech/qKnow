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
  @file src/components/QtSqlEditor/index.vue
  @description Provides the shared QtSqlEditor component.
  @author guchunxiao
  @created 2025-05-26
-->

<!--
  QtSqlEditor shared component.
  @description Provides a SQL editor with completion support.
  @prop {String} value Currently selected or displayed value.
  @prop {String} sqlStyle sql style component property.
  @prop {Boolean|String} readOnly read only component property.
  @emits changeTextarea The changeTextarea event occurs.
-->
<template>
    <div>
        <textarea ref="mycode" className="codesql" :value="value" />
    </div>
</template>

<script setup>
    import { onMounted, ref, shallowRef } from 'vue';

import CodeMirror from 'codemirror/lib/codemirror';
// 导入所需的附加功能和模式
    import 'codemirror/addon/edit/matchbrackets';
import 'codemirror/addon/selection/active-line';
import 'codemirror/mode/sql/sql';
import 'codemirror/addon/hint/show-hint';
import 'codemirror/addon/hint/sql-hint';

import 'codemirror/lib/codemirror.css';
import 'codemirror/theme/blackboard.css';
import 'codemirror/addon/hint/show-hint.css';

    defineOptions({ name: 'QtSqlEditor' });

    const props = defineProps({
        value: {
            type: String,
            default: ''
        },
        sqlStyle: {
            type: String,
            default: 'default'
        },
        readOnly: {
            type: [Boolean, String],
            default: false
        }
    });
    const emit = defineEmits(['changeTextarea']);

    const mycode = ref(null);
    const editor = shallowRef(null);

    onMounted(() => {
        editor.value = CodeMirror.fromTextArea(mycode.value, {
            value: props.value,
            mode: 'text/x-mariadb',
            indentWithTabs: true,
            smartIndent: true,
            lineNumbers: true,
            matchBrackets: true,
            cursorHeight: 1,
            lineWrapping: true,
            readOnly: props.readOnly,
            theme: 'blackboard',
            autofocus: true,
            extraKeys: { Ctrl: 'autocomplete' },
            hintOptions: {
                completeSingle: false
            }
        });

        editor.value.on('blur', () => {
            emit('changeTextarea', editor.value.getValue());
        });
    });

    defineExpose({ editor });
</script>

<style lang="scss" scoped>
    .CodeMirror {
        border: 1px solid black;
        font-size: 13px;
    }

    // 这句为了解决匹配框显示有问题而加
    .CodeMirror-hints {
        z-index: 9999 !important;
    }
</style>
