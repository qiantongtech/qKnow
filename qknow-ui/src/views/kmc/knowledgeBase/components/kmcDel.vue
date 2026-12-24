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
  @file src/views/kmc/knowledgeBase/components/kmcDel.vue
  @description Implements the kmc knowledgeBase components kmcDel view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="app-container">
        <div class="pagecont-top">
            <!-- 标题 -->
            <div class="panel-header">
                <div class="blue-bar"></div>
                删除设置
            </div>
            <!-- 警告提示 -->
            <div class="warn-container">
                <div class="warn-content">
                    <div class="warn-icon">
                        <img src="@/assets/modules/kmc/icons/knowledge-base/danger.svg" alt="" class="circle-img" />
                    </div>
                    <div class="warn-text">此操作无法恢复！</div>
                </div>

                <div class="warn-detail">
                    <span>危险操作：</span>删除知识库将会连同相关的知识文件、切片、检索配置、召回测试记录等所有数据一起彻底删除。如有应用正在调用，将导致关联应用直接报错，请极其慎重地选择!
                </div>
            </div>
        </div>

        <div class="pagecont-content">
            <!-- 第一行：删除范围概览 + 删除前检查 -->
            <div class="row-wrapper">
                <!-- 左侧：删除范围概览 -->
                <div class="left-panel">
                    <div class="panel-header">
                        <div class="blue-bar"></div>
                        删除范围概览
                    </div>
                    <div class="stats-row">
                        <div class="stat-card-h div-appearance">
                            <div class="stat-icon-h doc-icon">
                                <img
                                  src="@/assets/modules/sys/images/index/knowledge-document-count.png"
                                  class="module-item-t-r"
                                />
                            </div>
                            <div class="stat-info-h">
                                <div class="stat-label-h">知识文件</div>
                                <div class="stat-value-h">
                                    {{ animatedStats.documentCount.toLocaleString() }}
                                </div>
                                <div class="stat-desc-h">将一并删除</div>
                            </div>
                        </div>

                        <div class="stat-card-h div-appearance-2">
                            <div class="stat-icon-h category-icon">
                                <img
                                  src="@/assets/modules/sys/images/index/knowledge-category-count.png"
                                  class="module-item-t-r"
                                />
                            </div>
                            <div class="stat-info-h">
                                <div class="stat-label-h">知识分类</div>
                                <div class="stat-value-h">
                                    {{ animatedStats.categoryCount }}
                                </div>
                                <div class="stat-desc-h">将一并删除</div>
                            </div>
                        </div>

                        <div class="stat-card-h div-appearance-3">
                            <div class="stat-icon-h test-icon">
                                <img
                                  src="@/assets/modules/sys/images/index/recall-test-record.png"
                                  class="module-item-t-r"
                                />
                            </div>
                            <div class="stat-info-h">
                                <div class="stat-label-h">召回测试记录</div>
                                <div class="stat-value-h">{{ animatedStats.testCount }}</div>
                                <div class="stat-desc-h">将一并删除</div>
                            </div>
                        </div>

                        <div class="stat-card-h div-appearance-4">
                            <div class="stat-icon-h index-icon">
                                <img
                                  src="@/assets/modules/sys/images/index/knowledge-segment-count.png"
                                  class="module-item-t-r"
                                />
                            </div>
                            <div class="stat-info-h">
                                <div class="stat-label-h">知识文件分段</div>
                                <div class="stat-value-h">
                                    {{ animatedStats.indexCount.toLocaleString() }}
                                </div>
                                <div class="stat-desc-h">将一并删除</div>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- 右侧：删除前检查 -->
                <div class="right-panel">
                    <div class="panel-header">
                        <div class="blue-bar"></div>
                        删除前检查
                    </div>
                    <div class="precheck-list">
                        <div
                          v-for="item in precheckItems"
                          :key="item"
                          class="precheck-item"
                        >
                            <el-icon class="precheck-icon"><circle-check-filled /></el-icon>
                            <span class="precheck-text">{{ item }}</span>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 第二行：关联数据详情 + 安全校验 -->
            <div class="row-wrapper">
                <!-- 左侧：关联数据详情 -->
                <div class="left-panel">
                    <div class="panel-header">
                        <div class="blue-bar"></div>
                        关联数据详情
                    </div>
                    <div class="data-table-wrapper">
                        <el-table stripe :data="relatedData">
                            <el-table-column label="数据类型" min-width="160">
                                <template #default="{ row }">
                                    <div class="type-cell">
                                        <span class="type-icon" :class="row.type">
                                            <el-icon><component :is="row.icon" /></el-icon>
                                        </span>
                                        <span>{{ row.name }}</span>
                                    </div>
                                </template>
                            </el-table-column>
                            <el-table-column label="数量" prop="count" width="140" />
                            <el-table-column
                              label="最近更新时间"
                              prop="updatedAt"
                              min-width="180"
                              align="center"
                            />
                            <el-table-column label="删除影响" prop="impact" min-width="280" />
                        </el-table>
                        <qt-pagination :total="relatedData.length" />
                    </div>
                </div>

                <!-- 右侧：安全校验 -->
                <div class="right-panel">
                    <div class="panel-header">
                        <div class="blue-bar"></div>
                        安全校验
                    </div>
                    <div class="security-check">
                        <div class="check-item-sc">
                            <div class="check-label-sc">
                                <span class="required">*</span>
                                请输入知识库名称以确认删除
                            </div>
                            <el-input
                              v-model="confirmName"
                              placeholder="请输入：基础医学知识库"
                              class="check-input"
                            />
                        </div>

                        <div class="check-item-sc">
                            <div class="check-label-sc">
                                <span class="required">*</span>
                                删除原因
                            </div>
                            <el-select
                              v-model="deleteReason"
                              placeholder="请选择删除原因"
                              class="check-input"
                            >
                                <el-option label="业务下线" value="business_offline" />
                                <el-option label="数据迁移" value="data_migration" />
                                <el-option label="重复创建" value="duplicate" />
                                <el-option label="其他" value="other" />
                            </el-select>
                        </div>

                        <div class="check-item-sc">
                            <div class="check-label-sc">备注说明（选填）</div>
                            <el-input
                              v-model="remark"
                              type="textarea"
                              :rows="3"
                              placeholder="请输入备注说明..."
                              :maxlength="256"
                              show-word-limit
                              class="check-input"
                            />
                        </div>

                        <div class="confirm-checkbox">
                            <el-checkbox v-model="confirmed">
                                我已知晓该操作不可恢复，并确认继续删除
                            </el-checkbox>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 底部按钮 -->
            <div class="btn-group">
                <el-button @click="back" class="btn-cancel">取消</el-button>
                <!-- <el-button
          type="primary"
          class="btn-export"
          icon="Download"
          :disabled="!canDelete"
          @click="handleExport"
          >导出备份</el-button
        > -->
                <el-button
                  type="danger"
                  icon="Delete"
                  @click.stop="handleDelete()"
                  class="btn-delete"
                >
                    删除知识库
                </el-button>
            </div>
        </div>
    </div>
</template>

<script setup name="RoleDel">
    const { proxy } = getCurrentInstance();
    const route = useRoute();
    const graphId = route.params.kbId;
    const kmcName = ref('');
    import {
        CircleCheckFilled,
        Document,
        Collection,
        Tickets,
        Coin,
        Lock
    } from '@element-plus/icons-vue';

import { delKnowledgeBase, getKnowledgeBase } from '@/api/kmc/knowledgeBase/knowledgeBase.js';

    // 统计数据
    const stats = ref({
        documentCount: 12,
        categoryCount: 15,
        testCount: 128,
        indexCount: 158
    });

    // 数字动画相关
    const animatedStats = ref({
        documentCount: 0,
        categoryCount: 0,
        testCount: 0,
        indexCount: 0
    });

    const isAnimating = ref(false);

    // 安全校验表单
    const confirmName = ref('');
    const deleteReason = ref('');
    const remark = ref('');
    const confirmed = ref(false);

    // 删除前检查项
    const precheckItems = ref([
        '已完成数据备份',
        '已通知相关负责人',
        '已确认该知识库不再被业务依赖'
    ]);

    // 关联数据详情
    const relatedData = ref([
        {
            name: '知识文件',
            count: stats.value.documentCount.toLocaleString(),
            updatedAt: '2024-05-20 14:32:18',
            impact: '所有文件及元数据将被永久删除',
            type: 'doc',
            icon: Document
        },
        {
            name: '知识分类',
            count: stats.value.categoryCount.toLocaleString(),
            updatedAt: '2024-05-18 09:15:05',
            impact: '分类结构及关联关系将被删除',
            type: 'category',
            icon: Collection
        },
        {
            name: '知识文件分段',
            count: stats.value.indexCount.toLocaleString(),
            updatedAt: '2024-05-20 14:35:42',
            impact: '知识文件分段数据将被删除，影响检索与召回',
            type: 'index',
            icon: Coin
        },
        {
            name: '召回测试记录',
            count: stats.value.testCount.toLocaleString(),
            updatedAt: '2024-05-19 17:22:33',
            impact: '测试记录及评估结果将被删除',
            type: 'test',
            icon: Tickets
        },
        {
            name: '权限配置',
            count: '18',
            updatedAt: '2024-05-18 11:08:47',
            impact: '与该知识库相关的权限配置将被删除',
            type: 'permission',
            icon: Lock
        }
    ]);

    // 计算属性：是否可以删除
    const canDelete = computed(() => {
        return confirmName.value === kmcName.value && deleteReason.value && confirmed.value;
    });

    // 数字递增动画函数
    function animateNumber(target, key, duration = 1500) {
        const start = 0;
        const startTime = Date.now();

        function update() {
            const elapsed = Date.now() - startTime;
            const progress = Math.min(elapsed / duration, 1);

            // 使用easeOutExpo缓动函数
            const easeProgress = 1 - Math.pow(2, -10 * progress);
            animatedStats.value[key] = Math.floor(start + (target - start) * easeProgress);

            if (progress < 1) {
                requestAnimationFrame(update);
            } else {
                animatedStats.value[key] = target;
            }
        }

        requestAnimationFrame(update);
    }

    // 启动所有数字动画
    function startAnimation() {
        if (isAnimating.value) return;
        isAnimating.value = true;

        setTimeout(() => {
            animateNumber(stats.value.documentCount, 'documentCount');
            animateNumber(stats.value.categoryCount, 'categoryCount');
            animateNumber(stats.value.testCount, 'testCount');
            animateNumber(stats.value.indexCount, 'indexCount', 2000);
        }, 300);
    }

    // 返回
    function back() {
        const obj = { path: '/kmc/knowledgeBase' };
        proxy.$tab.closeOpenPage(obj);
    }

    function getKmcName() {
        getKnowledgeBase(graphId).then((res) => {
            kmcName.value = res.data.name;
        });
    }

    /** 导出备份 */
    function handleExport() {
        proxy.$modal.msgSuccess('备份导出成功');
    }

    /** 删除按钮操作 */
    function handleDelete() {
        const _ids = graphId;
        proxy.$modal
            .confirm('是否确认删除名称为"' + kmcName.value + '"的知识库？')
            .then(function () {
                return delKnowledgeBase(_ids);
            })
            .then(() => {
                proxy.$modal.msgSuccess('删除成功');
                back();
            })
            .catch(() => {});
    }

    getKmcName();

    // 组件挂载后启动动画
    onMounted(() => {
        startAnimation();
    });
</script>

<style scoped lang="scss">
    .app-container {
        background-color: #f5f7fa;
        min-height: calc(100vh - 84px);

        .pagecont-top {
            padding: 13px 15px;
            width: 100%;
            margin: 0 auto;
        }

        // .pagecont-content {
        //   padding: 24px 24px 24px;
        // }

        .panel-header {
            display: flex;
            align-items: center;
            font-size: 16px;
            font-weight: 600;
            color: #303133;
            margin-bottom: var(--qt-space-4);
            .blue-bar {
                background-color: var(--qt-title-marker-color);
                width: var(--qt-title-marker-width);
                height: var(--qt-title-marker-height);
                margin-right: 10px;
                border-radius: var(--qt-title-marker-radius);
            }
        }

        /* 警告提示 */
        .warn-container {
            background: linear-gradient(135deg, #fff1f0 0%, #fff2f0 100%);
            border: 1px solid #ffa39e;
            border-radius: 12px;
            padding: var(--qt-space-5) 28px;
            margin: 24px 0px;
            position: relative;
            overflow: hidden;

            &::before {
                content: '';
                position: absolute;
                left: 0;
                top: 0;
                bottom: 0;
                width: 4px;
            }

            .warn-content {
                display: flex;
                align-items: center;
            }

            .warn-icon {
                display: flex;
                align-items: center;
                justify-content: center;
                border-radius: 100px;
                background-color: #fe4f4f;
                width: 19px;
                height: 19px;
                padding: var(--qt-space-1);
                margin-right: var(--qt-space-2);

                img {
                    width: 100%;
                    height: 100%;
                }
            }

            .warn-text {
                display: inline-block;
                vertical-align: middle;
                font-size: 15px;
                color: #fe4f4f;
                font-weight: 600;
                letter-spacing: 0.3px;
            }

            .warn-detail {
                margin-top: 14px;
                font-size: 13px;
                color: #fe4f4f;
                line-height: 1.7;
                margin-left: 24px;
                span {
                    font-weight: var(--qt-font-weight-bold);
                    color: #fe4f4f;
                }
            }
        }

        /* 每一行布局：左右面板 + 背景色间距 */
        .row-wrapper {
            display: flex;
            gap: 15px;
            margin: 15px 0px;

            .left-panel {
                flex: 1;
                padding: 13px 15px;
                background-color: var(--qt-surface-background);
                border-radius: var(--qt-radius-small);
            }

            .right-panel {
                width: 360px;
                padding: 13px 15px;
                background-color: var(--qt-surface-background);
                border-radius: var(--qt-radius-small);
            }
        }

        /* 横向统计卡片 */
        .stats-row {
            display: flex;
            gap: var(--qt-space-4);

            .stat-card-h {
                flex: 1;
                background: var(--qt-surface-background);
                border-radius: 12px;
                padding: var(--qt-space-5) var(--qt-space-4);
                display: flex;
                align-items: flex-start;
                gap: var(--qt-space-3);
                border: 1px solid #f0f0f0;
                transition: all var(--qt-motion-duration) cubic-bezier(0.4, 0, 0.2, 1);
                position: relative;
                overflow: hidden;
                opacity: 0;
                transform: translateY(20px);
                animation: cardFadeIn 0.6s ease forwards;

                @keyframes cardFadeIn {
                    to {
                        opacity: 1;
                        transform: translateY(0);
                    }
                }

                &::before {
                    content: '';
                    position: absolute;
                    top: 0;
                    left: 0;
                    right: 0;
                    height: 3px;
                    background: linear-gradient(90deg, var(--qt-primary) 0%, transparent 100%);
                    opacity: 0;
                    transition: opacity var(--qt-motion-duration) ease;
                }

                // &:hover {
                //   transform: translateY(-4px);
                //   border-color: #ffa39e;
                //   box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);

                //   &::before {
                //     opacity: 1;
                //   }
                // }

                .stat-icon-h {
                    width: 44px;
                    height: 44px;
                    border-radius: 10px;
                    .module-item-t-r {
                        width: 100%;
                        height: 100%;
                    }
                }

                .stat-info-h {
                    flex: 1;
                    display: flex;
                    flex-direction: column;
                    gap: var(--qt-space-1);
                    min-width: 0;

                    .stat-label-h {
                        font-size: 12px;
                        color: var(--qt-text-secondary);
                        font-weight: var(--qt-font-weight-medium);
                    }

                    .stat-value-h {
                        font-size: 22px;
                        font-weight: var(--qt-font-weight-bold);
                        color: #303133;
                        line-height: 1.2;
                        letter-spacing: -0.5px;
                    }

                    .stat-desc-h {
                        font-size: 11px;
                        color: #fa8c16;
                        font-weight: var(--qt-font-weight-medium);
                        display: inline-flex;
                        align-items: center;
                        gap: var(--qt-space-1);

                        &::before {
                            content: '⚠';
                            font-size: 10px;
                        }
                    }
                }
            }
        }

        /* 删除前检查 */
        .precheck-list {
            background: var(--qt-surface-background);
            border-radius: 12px;
            padding: 0px 24px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

            .precheck-item {
                display: flex;
                align-items: center;
                gap: 10px;
                padding: var(--qt-space-3) 0;
                border-bottom: 1px solid #f0f0f0;

                &:last-child {
                    border-bottom: none;
                }

                .precheck-icon {
                    color: var(--qt-status-success);
                    font-size: 16px;
                    flex-shrink: 0;
                }

                .precheck-text {
                    font-size: 13px;
                    color: var(--qt-text-regular);
                }
            }
        }

        /* 关联数据详情表格 */
        .data-table-wrapper {
            background: var(--qt-surface-background);
            border-radius: 12px;
            padding: var(--qt-space-5);
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

            .data-table {
                :deep(.el-table__header-wrapper) {
                    th {
                        background-color: #f5f7fa;
                        color: var(--qt-text-regular);
                        font-weight: 600;
                        font-size: 13px;
                        padding: var(--qt-space-3) 0;
                    }
                }

                :deep(.el-table__row) {
                    td {
                        padding: 14px 0;
                        font-size: 13px;
                    }
                }
            }

            .type-icon {
                width: 24px;
                height: 24px;
                display: inline-flex;
                align-items: center;
                justify-content: center;
                border-radius: 50%;
                font-size: var(--qt-font-size-base);

                &.doc,
                &.index,
                &.permission {
                    color: var(--qt-primary);
                    background: #eaf1ff;
                }

                &.category {
                    color: #10b981;
                    background: #e8f8f1;
                }

                &.test {
                    color: #7c5cff;
                    background: #f0edff;
                }
            }

            .data-type-cell {
                display: flex;
                align-items: center;
                gap: var(--qt-space-2);

                .data-type-icon {
                    width: 20px;
                    height: 20px;
                }
            }

            .data-count {
                font-weight: 600;
                color: #303133;
            }

            .data-time {
                color: var(--qt-text-secondary);
                font-size: 12px;
            }

            .data-impact {
                color: var(--qt-text-regular);
                font-size: 12px;
            }

            .table-footer {
                text-align: center;
                padding: var(--qt-space-3) 0 0;
                font-size: 12px;
                color: var(--qt-text-secondary);
                border-top: 1px solid var(--qt-element-fixed-table-border);
                margin-top: var(--qt-space-2);
            }
        }

        /* 安全校验 */
        .security-check {
            background: var(--qt-surface-background);
            border-radius: 12px;
            padding: var(--qt-space-5) 24px;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

            .check-item-sc {
                margin-bottom: var(--qt-space-5);

                &:last-of-type {
                    margin-bottom: 0;
                }

                .check-label-sc {
                    font-size: 13px;
                    color: var(--qt-text-regular);
                    margin-bottom: var(--qt-space-2);
                    font-weight: var(--qt-font-weight-medium);

                    .required {
                        color: #fe4f4f;
                        margin-right: var(--qt-space-1);
                    }
                }

                .check-input {
                    width: 100%;
                }
            }

            .confirm-checkbox {
                margin-top: var(--qt-space-5);
                padding-top: var(--qt-space-4);
                border-top: 1px solid #ebeef5;

                :deep(.el-checkbox__label) {
                    font-size: 13px;
                    color: var(--qt-text-regular);
                }
            }
        }

        /* 按钮区域 */
        .btn-group {
            display: flex;
            padding: 13px 15px;
            border-top: 1px solid #ebeef5;
            justify-content: flex-end;
            gap: var(--qt-space-3);
            background-color: var(--qt-surface-background);

            .btn-cancel {
                min-width: 88px;
            }

            .btn-export {
                min-width: 100px;
            }

            .btn-delete {
                min-width: 120px;
            }
        }
    }
</style>

<style scoped>
.div-appearance {
  animation-delay: 0s;
}

.div-appearance-2 {
  animation-delay: 0.1s;
}

.div-appearance-3 {
  animation-delay: 0.2s;
}

.div-appearance-4 {
  animation-delay: 0.3s;
}
</style>
