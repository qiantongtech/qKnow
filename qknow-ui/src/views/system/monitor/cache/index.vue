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
  @file src/views/system/monitor/cache/index.vue
  @description Implements the system monitor cache index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div class="app-container">
        <el-row>
            <el-col :span="24" class="card-box">
                <el-card>
                    <template
                      #header
                    ><monitor class="monitor-alignment" />
                        <span class="span-alignment">基本信息</span></template>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <table cellspacing="0" class="table-size">
                            <tbody>
                                <tr>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">Redis版本</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.redis_version }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">运行模式</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{
                                                cache.info.redis_mode == 'standalone'
                                                    ? '单机'
                                                    : '集群'
                                            }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">端口</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.tcp_port }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">客户端数</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.connected_clients }}
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">运行时间(天)</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.uptime_in_days }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">使用内存</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.used_memory_human }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">使用CPU</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{
                                                parseFloat(
                                                    cache.info.used_cpu_user_children
                                                ).toFixed(2)
                                            }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">内存配置</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.maxmemory_human }}
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">AOF是否开启</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.aof_enabled == '0' ? '否' : '是' }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">RDB是否成功</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.rdb_last_bgsave_status }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">Key数量</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.dbSize" class="cell">
                                            {{ cache.dbSize }}
                                        </div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div class="cell">网络入口/出口</div>
                                    </td>
                                    <td class="el-table__cell is-leaf">
                                        <div v-if="cache.info" class="cell">
                                            {{ cache.info.instantaneous_input_kbps }}kps/{{
                                                cache.info.instantaneous_output_kbps
                                            }}kps
                                        </div>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </el-card>
            </el-col>

            <el-col :span="12" class="card-box">
                <el-card>
                    <template
                      #header
                    ><pie-chart class="monitor-alignment" />
                        <span class="span-alignment">命令统计</span></template>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <div ref="commandstats" class="div-size" />
                    </div>
                </el-card>
            </el-col>

            <el-col :span="12" class="card-box">
                <el-card>
                    <template
                      #header
                    ><odometer class="monitor-alignment" />
                        <span class="span-alignment">内存信息</span></template>
                    <div class="el-table el-table--enable-row-hover el-table--medium">
                        <div ref="usedmemory" class="div-size" />
                    </div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script setup name="Cache">
    import * as echarts from 'echarts';

import { getCache } from '@/api/system/monitor/cache.js';

    const cache = ref([]);
    const commandstats = ref(null);
    const usedmemory = ref(null);
    const { proxy } = getCurrentInstance();

    function getList() {
        proxy.$modal.loading('正在加载缓存监控数据，请稍候！');
        getCache().then((response) => {
            proxy.$modal.closeLoading();
            cache.value = response.data;

            const commandstatsIntance = echarts.init(commandstats.value, 'macarons');
            commandstatsIntance.setOption({
                tooltip: {
                    trigger: 'item',
                    formatter: '{a} <br/>{b} : {c} ({d}%)'
                },
                series: [
                    {
                        name: '命令',
                        type: 'pie',
                        roseType: 'radius',
                        radius: [15, 95],
                        center: ['50%', '38%'],
                        data: response.data.commandStats,
                        animationEasing: 'cubicInOut',
                        animationDuration: 1000
                    }
                ]
            });
            const usedmemoryInstance = echarts.init(usedmemory.value, 'macarons');
            usedmemoryInstance.setOption({
                tooltip: {
                    formatter: '{b} <br/>{a} : ' + cache.value.info.used_memory_human
                },
                series: [
                    {
                        name: '峰值',
                        type: 'gauge',
                        min: 0,
                        max: 1000,
                        detail: {
                            formatter: cache.value.info.used_memory_human
                        },
                        data: [
                            {
                                value: parseFloat(cache.value.info.used_memory_human),
                                name: '内存消耗'
                            }
                        ]
                    }
                ]
            });
            window.addEventListener('resize', () => {
                commandstatsIntance.resize();
                usedmemoryInstance.resize();
            });
        });
    }

    getList();
</script>

<style scoped>
.monitor-alignment {
  width: 1em;
  height: 1em;
  vertical-align: middle;
}

.span-alignment {
  vertical-align: middle;
}

.table-size {
  width: 100%;
}

.div-size {
  height: 420px;
}
</style>
