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
  @file src/views/system/system/message/components/messageList.vue
  @description Implements the system system message components messageList view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div class="message-list">
        <div v-for="(msg, index) in messages" :key="index" class="msg-item">
            <div class="icon">
                <img src="@/assets/common/images/layout/msg/icon1.png" alt="" />
            </div>
            <div class="content">
                <div class="title">{{ msg.title }}</div>
                <div class="time">{{ msg.time }}</div>
            </div>
        </div>
        <div>{{ messages }}</div>
    </div>
</template>

<script setup name="messageList">
    // import Item from "@/views/system/system/message/components/item.vue";
    import { ref, nextTick, onMounted, onBeforeUnmount, watch } from 'vue';

import WebSocketService from '@/api/system/system/message/websocketService';
// 导入服务
    import { getToken } from '../../../../../utils/auth'; // 引入token获取工具

    const messages = ref([
        {
            title: '您有一条新消息',
            time: 'test'
        },
        {
            title: '您有一条新消息',
            time: 'test'
        }
    ]); // 用于保存接收到的站内信

    // 获取当前用户的 token
    const userId = ref('test11111111111');
    const token = ref(getToken());
    let message = ref('');

    // 组件挂载时初始化 WebSocket 连接
    onMounted(() => {
        // messages.value.push({
        //   title: '11111111111111',
        //   time: '11111111111'
        // },)
        // nextTick(() => {
        //   console.log(messages.value,'===messages.value')
        // });
        initWebSocket();
    });
    // const { proxy } = getCurrentInstance();
    // 消息类型
    // const props = defineProps(['msgCategory'])
    // console.log('---------消息列表----------',props.msgCategory)

    const webSocketService = ref(null); // WebSocket 服务实例

    // 获取父组件传递的用户ID
    // const props = defineProps({
    //   userId: String,
    //   token: String,
    // });

    // 初始化 WebSocket
    const initWebSocket = () => {
        webSocketService.value = new WebSocketService(userId.value, token.value);

        if (userId.value) {
            // 初始化 WebSocket 并监听消息
            webSocketService.value.init();
            webSocketService.value.socket.onmessage = (event) => {
                const messageData = JSON.parse(event.data);
                // console.log('-----------监听消息 messageData----------', messageData);
                console.log('-----------原始数据 messages.value----------', messages.value);
                if (messageData) {
                    messages.value.push({
                        title: '11111111111111',
                        time: '11111111111'
                    });
                    // messages.value = [
                    //   {
                    //     title: '11111111111111',
                    //     time: '11111111111'
                    //   },
                    // ]
                    // 在 WebSocket 数据更新后，强制视图更新
                    nextTick(() => {
                        console.log(messages.value, '===messages.value');
                    });
                }
                console.log('-----------数据更新 messages.value----------', messages.value);
            };
        }
    };

    // messageData.time = messageData.createTime;
    // 用新数组替换原数组，触发 Vue 的视图更新
    // messages.value = [...messages.value, {
    //   title: messageData.title,
    //   time: messageData.createTime
    // }];
</script>

<style lang="scss" scoped>
    .message-list {
        display: flex;
        flex-direction: column;
        align-items: center;
        width: 100%;
        height: 100%;
        box-sizing: border-box;
        overflow-y: auto;
        overflow-x: hidden;
    }
    .msg-item {
        display: flex;
        align-items: center;
        width: 100%;
        padding: 10px var(--qt-space-4);
        margin-bottom: 10px;
        background: #f9f9f9;
        border-radius: var(--qt-radius-medium);
    }

    .icon {
        width: 34px;
        height: 34px;
        margin-right: var(--qt-space-3);
        img {
            width: 100%;
            border-radius: 50%;
        }
    }

    .content {
        .title {
            font-size: var(--qt-font-size-base);
            font-weight: var(--qt-font-weight-medium);
            color: rgba(0, 0, 0, 0.85);
            margin-bottom: 6px;
        }

        .time {
            font-size: 12px;
            color: rgba(0, 0, 0, 0.45);
        }
    }
</style>
