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
  @file src/views/kac/plugin/index.vue
  @description Implements the kac plugin index view and its page interactions.
  @author guchunxiao
  @created 2025-05-26
-->

<template>
    <div ref="app-container" class="app-container">
        <qt-wrap :columns="columns" :table-ref="tableRef">
            <template #search>
                <qt-search-bar
                  v-model:params="queryParams"
                  :items="searchItems"
                  :config="{ form: { class: 'btn-style' } }"
                  @query="handleQuery"
                  @reset="resetQuery"
                />
            </template>
            <template #actions-data>
                <el-button
                  v-if="checkPermi(['kac:plugin:plugin:add'])"
                  type="primary"
                  plain
                  @click="handleAdd"
                  @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-xinzeng mr5"></i>新增
                </el-button>
                <el-button
                  v-if="checkPermi(['kac:plugin:plugin:remove'])"
                  type="danger"
                  plain
                  :disabled="deleting || selectedRows.length === 0"
                  :loading="deleting"
                  @click="handleBatchDelete()"
                  @mousedown="(e) => e.preventDefault()"
                >
                    <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
                </el-button>
                <div class="search-desc">
                    <qt-svg-icon icon-class="remind" class="desc-icon" />
                    上传插件后，插件自启动，系统会短暂加载，期间无法正常使用，请谨慎操作！
                </div>
            </template>
            <qt-table ref="tableRef" v-bind="tableStore">
                <template #columns>
                    <el-table-column
                      v-for="column in tableColumns"
                      :key="column.prop"
                      v-bind="column"
                      :show-overflow-tooltip="column.showOverflowTooltip ?? { effect: 'light' }"
                    >
                        <template v-if="column.slot" #default="{ row }">
                            <div v-if="column.slot === 'pluginInfo'" class="qt-table-info">
                                <div class="qt-table-info__main">
                                    <img :src="getImage(row)" alt="插件图标" class="plugin-icon" />
                                    <el-link
                                      v-if="canView()"
                                      type="primary"
                                      :underline="false"
                                      :title="displayValue(row.name)"
                                      class="info-title text-ellipsis"
                                      @click="handleDetail(row)"
                                    >
                                        {{ displayValue(row.name) }}
                                    </el-link>
                                    <span v-else class="info-title text-ellipsis">
                                        {{ displayValue(row.name) }}
                                    </span>
                                </div>
                                <div :title="displayValue(row.description)" class="info-desc">
                                    {{ displayValue(row.description) }}
                                </div>
                            </div>
                            <template v-else-if="column.slot === 'author'">
                                {{ pluginAuthor }}
                            </template>
                            <template v-else-if="column.slot === 'fileName'">
                                {{ getFileName(row) }}
                            </template>
                            <template v-else-if="column.slot === 'fileSize'">
                                {{ getFileSize(row) }}
                            </template>
                            <el-switch
                              v-else-if="column.slot === 'status'"
                              :model-value="row.status"
                              :active-value="1"
                              :inactive-value="0"
                              :loading="changingIds.has(row.id)"
                              :disabled="!canView() || ![0, 1].includes(row.status)"
                              @change="(value) => handleStatusChange(row, value)"
                            />
                            <template v-else-if="column.slot === 'creator'">
                                {{ displayValue(row.createBy) }}
                            </template>
                            <qt-row-actions
                              v-else-if="column.slot === 'handle'"
                              :actions="rowActions(row)"
                            />
                        </template>
                    </el-table-column>
                </template>
            </qt-table>
        </qt-wrap>

        <qt-record-detail
          ref="detailRef"
          title="插件详情"
          top="6vh"
          permission="kac:plugin:plugin:list"
          :fields="detailFields"
        />

        <!-- 新增插件对话框 -->
        <el-dialog
          v-model="open"
          title="新增插件"
          width="800px"
          top="6vh"
          :append-to="$refs['app-container']"
          :close-on-click-modal="!saving"
          :close-on-press-escape="!saving"
          :before-close="handleFormClose"
          draggable
          destroy-on-close
        >
            <el-form
              ref="pluginRef"
              :model="form"
              :rules="rules"
              :disabled="saving"
              label-width="87px"
              @submit.prevent
            >
                <el-form-item label="插件路径" prop="path">
                    <qt-file-upload-plugin
                      v-model="form.path"
                      :fileName="form.fileName || ''"
                      :fileSize="10"
                      :limit="1"
                      :fileType="['jar']"
                      :platForm="platForm"
                      @update:fileName="updateFormFileName"
                    />
                </el-form-item>
                <el-form-item label="图标" prop="coverImage" class="image-form-item">
                    <qt-image-upload
                      v-model="form.coverImage"
                      :limit="1"
                      :fileSize="300"
                      :isShowTip="true"
                      :platForm="platImageForm"
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button :disabled="saving" @click="cancel">取 消</el-button>
                    <el-button type="primary" :loading="saving" @click="submitForm">
                        确 定
                    </el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="Plugin">
    import { useQtTableParams } from '@/composables/useQtTableParams';
    import { useRecordDelete } from '@/composables/useRecordDelete';
    import { checkPermi } from '@/utils/permission';
    import { parseTime } from '@/utils/anivia';
    import { delPlugin } from '@/api/kac/plugin/plugin';
    import QtRowActions from '@/components/QtRowActions/index.vue';
    import QtRecordDetail from '@/components/QtRecordDetail/index.vue';
    import QtFileUploadPlugin from '@/components/QtFileUploadPlugin/index.vue';
    import GraphCover from '@/assets/modules/app/images/wzbx.png';

    const { proxy } = getCurrentInstance();
    const platForm = ref('aliyun-oss-qt');
    const platImageForm = ref('local');

    function createIcon({ bgStart, bgEnd, accent, symbol }) {
        const symbols = {
            wrench: `
      <path d="M42 18a13 13 0 0 0 15 18L36 57a8 8 0 0 1-11-11l21-21a13 13 0 0 0-4-7Z" fill="white" opacity=".96"/>
      <path d="M25 51l7 7" stroke="${accent}" stroke-width="4" stroke-linecap="round"/>
    `,
            health: `
      <rect x="18" y="24" width="44" height="32" rx="8" fill="white" opacity=".95"/>
      <path d="M40 31v18M31 40h18" stroke="${accent}" stroke-width="5" stroke-linecap="round"/>
      <path d="M22 20c8-9 28-9 36 0" stroke="white" stroke-width="5" stroke-linecap="round" opacity=".75"/>
    `,
            rain: `
      <path d="M25 35a12 12 0 0 1 23-5 10 10 0 1 1 4 19H25a7 7 0 0 1 0-14Z" fill="white" opacity=".95"/>
      <path d="M27 58l-3 6M39 58l-3 6M51 58l-3 6" stroke="${accent}" stroke-width="4" stroke-linecap="round"/>
    `,
            checklist: `
      <rect x="18" y="17" width="44" height="46" rx="8" fill="white" opacity=".95"/>
      <path d="m27 31 4 4 8-9M27 47l4 4 8-9" stroke="${accent}" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
      <path d="M45 33h8M45 49h8" stroke="${accent}" stroke-width="4" stroke-linecap="round" opacity=".75"/>
    `,
            medicine: `
      <rect x="18" y="34" width="44" height="18" rx="9" fill="white" opacity=".95"/>
      <path d="M40 34v18" stroke="${accent}" stroke-width="4"/>
      <path d="M40 17v13M33 24h14" stroke="white" stroke-width="5" stroke-linecap="round"/>
    `,
            folder: `
      <path d="M16 25a7 7 0 0 1 7-7h12l6 7h16a7 7 0 0 1 7 7v24a7 7 0 0 1-7 7H23a7 7 0 0 1-7-7V25Z" fill="white" opacity=".95"/>
      <path d="M28 42h24M28 52h17" stroke="${accent}" stroke-width="4" stroke-linecap="round"/>
    `,
            water: `
      <path d="M40 15c10 13 18 24 18 34a18 18 0 1 1-36 0c0-10 8-21 18-34Z" fill="white" opacity=".95"/>
      <path d="M31 50c5 5 13 5 18 0" stroke="${accent}" stroke-width="4" stroke-linecap="round"/>
    `,
            image: `
      <rect x="17" y="19" width="46" height="42" rx="8" fill="white" opacity=".95"/>
      <circle cx="30" cy="32" r="5" fill="${accent}"/>
      <path d="m22 55 13-14 8 8 7-8 10 14" fill="${accent}" opacity=".82"/>
    `
        };
        const svg = `
    <svg xmlns="http://www.w3.org/2000/svg" width="80" height="80" viewBox="0 0 80 80">
      <defs>
        <linearGradient id="bg" x1="12" y1="10" x2="68" y2="70" gradientUnits="userSpaceOnUse">
          <stop stop-color="${bgStart}"/>
          <stop offset="1" stop-color="${bgEnd}"/>
        </linearGradient>
      </defs>
      <rect x="0" y="0" width="80" height="80" rx="16" fill="url(#bg)"/>
      <circle cx="66" cy="14" r="9" fill="white" opacity=".24"/>
      <circle cx="15" cy="66" r="12" fill="white" opacity=".14"/>
      ${symbols[symbol]}
    </svg>
  `;
        return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`;
    }

    const mockPluginList = ref([
        {
            id: 4,
            workspaceId: 1001,
            pluginKey: 'writing-plugin',
            name: '文章编写',
            description:
                '文章编写插件是一类旨在辅助用户更高效、更高质量地完成文本创作任务的软件工具或扩展程序。',
            path: '/69ea0859e4b077552f280c95.jar',
            category: '0',
            fileName: 'qknow-writing-2.7.1.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01a88de4b0d389f4f52e8e.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-23 19:54:04',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-23 19:54:04',
            remark: null
        },
        {
            id: 5,
            workspaceId: 1001,
            pluginKey: 'batch-search-plugin',
            name: '批量检索',
            description:
                '支持一次性上传多个查询条件并行处理，汇总输出结果，大幅提升效率，适用于多项目数据对比或大规模文献调研场景。',
            path: '/8f2c4a9b7d6e1f305c92b8a4.jar',
            category: '0',
            fileName: 'qknow-batch-search-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01a9a0e4b0d389f4f52e90.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-24 09:18:32',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-24 09:18:32',
            remark: null
        },
        {
            id: 6,
            workspaceId: 1001,
            pluginKey: 'accurate-search-plugin',
            name: '精确检索',
            description:
                '严格字符匹配，精准查找代码、条款或参数，无模糊干扰，适合高准确度定位与核验。',
            path: '/4b71d9e6c8a20f35d19a7c62.jar',
            category: '0',
            fileName: 'qknow-accurate-search-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01a9d8e4b0d389f4f52e91.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-24 10:06:15',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-24 10:06:15',
            remark: null
        },
        {
            id: 7,
            workspaceId: 1001,
            pluginKey: 'entity-relation-search-plugin',
            name: '实体关系检索',
            description: '智能识别实体与深层关系，辅助知识图谱与情报分析，快速发现关键关联线索。',
            path: '/a06d3b8e9f41275c60d9a134.jar',
            category: '0',
            fileName: 'qknow-entity-relation-search-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01a9e9e4b0d389f4f52e92.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-24 11:22:48',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-24 11:22:48',
            remark: null
        },
        {
            id: 8,
            workspaceId: 1001,
            pluginKey: 'semantic-search-plugin',
            name: '语义检索',
            description:
                '利用深度学习理解查询意图与上下文，突破关键词匹配限制，即使词汇不完全一致，也能通过语义关联精准定位内容。',
            path: '/c52a91f4e8b7036d2a4f9c18.jar',
            category: '0',
            fileName: 'qknow-semantic-search-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01a9f9e4b0d389f4f52e93.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-24 14:35:20',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-24 14:35:20',
            remark: null
        },
        {
            id: 9,
            workspaceId: 1001,
            pluginKey: 'knowledge-qa-plugin',
            name: '知识问答',
            description:
                '基于海量数据理解并回答各类事实性或解释性问题，提供准确简洁的答案，满足即时信息获取需求。',
            path: '/d9e14c73a5f826b0c48a2f91.jar',
            category: '0',
            fileName: 'qknow-knowledge-qa-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01aa0ae4b0d389f4f52e94.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-24 15:12:09',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-24 15:12:09',
            remark: null
        },
        {
            id: 10,
            workspaceId: 1001,
            pluginKey: 'report-template-plugin',
            name: '模板报告生成',
            description: '提供多场景标准模板，引导填充并自动排版，确保企业级文档专业规范。',
            path: '/e63f8a10c4b72d59a91e5f03.jar',
            category: '0',
            fileName: 'qknow-report-template-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01aa17e4b0d389f4f52e95.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-24 16:28:44',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-24 16:28:44',
            remark: null
        },
        {
            id: 11,
            workspaceId: 1001,
            pluginKey: 'periodic-article-plugin',
            name: '日报/周报/月报文章编写',
            description:
                '简化周期性工作汇报撰写，输入关键事项后自动扩展为结构完整、语气专业的报告，并智能识别成果与计划。',
            path: '/f47b2c90d6a15e83c29a7b04.jar',
            category: '0',
            fileName: 'qknow-periodic-article-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: '/2026/05/11/6a01a8f6e4b0d389f4f52e8f.png',
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-04-24 17:40:16',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-04-24 17:40:16',
            remark: null
        },
        {
            id: 12,
            workspaceId: 1001,
            pluginKey: 'fault-maintenance-guide-plugin',
            name: '故障快速排查与维修指导',
            description:
                '面向设备运维场景，结合故障现象、报警代码和历史维修记录，快速定位可能原因并生成维修步骤建议。',
            path: '/b15e8d4a7c9032f6a1d9e240.jar',
            category: '1',
            fileName: 'qknow-fault-maintenance-guide-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#ff9f43',
                bgEnd: '#f45b69',
                accent: '#f97316',
                symbol: 'wrench'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        },
        {
            id: 13,
            workspaceId: 1001,
            pluginKey: 'device-health-report-plugin',
            name: '设备健康诊断与报告编写',
            description:
                '汇总巡检、运行、告警和检修数据，自动评估设备健康状态，输出结构化诊断结论和专业分析报告。',
            path: '/c20a9f5e1d8746b3a8f2d091.jar',
            category: '1',
            fileName: 'qknow-device-health-report-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#35d0ba',
                bgEnd: '#0ea5e9',
                accent: '#0ea5e9',
                symbol: 'health'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        },
        {
            id: 14,
            workspaceId: 1001,
            pluginKey: 'rainfall-brief-report-plugin',
            name: '水雨情数据统计与简报编写',
            description:
                '自动统计降雨、水位、流量等水雨情数据，生成趋势分析、异常提示和可直接发布的业务简报。',
            path: '/d34b6e8f9012a75c4e0b9f13.jar',
            category: '1',
            fileName: 'qknow-rainfall-brief-report-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#60a5fa',
                bgEnd: '#2563eb',
                accent: '#2563eb',
                symbol: 'rain'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        },
        {
            id: 15,
            workspaceId: 1001,
            pluginKey: 'inspection-ledger-plugin',
            name: '巡查规范答疑与隐患台账生成',
            description:
                '基于巡查规范和隐患分类标准，解答现场检查问题，并将发现项自动整理为隐患台账。',
            path: '/e48c7a1d0f9352b6c4a8d017.jar',
            category: '1',
            fileName: 'qknow-inspection-ledger-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#a78bfa',
                bgEnd: '#7c3aed',
                accent: '#7c3aed',
                symbol: 'checklist'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        },
        {
            id: 16,
            workspaceId: 1001,
            pluginKey: 'medicine-consult-plugin',
            name: '智能用药咨询',
            description:
                '围绕药品适应症、用法用量、禁忌和相互作用提供智能咨询，辅助形成安全、规范的用药建议。',
            path: '/f59d2b8a6e1047c3b0a9d524.jar',
            category: '1',
            fileName: 'qknow-medicine-consult-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#34d399',
                bgEnd: '#059669',
                accent: '#059669',
                symbol: 'medicine'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        },
        {
            id: 17,
            workspaceId: 1001,
            pluginKey: 'chronic-health-followup-plugin',
            name: '慢病健康档案与随访报告编写',
            description:
                '整合慢病患者基础信息、检查结果和随访记录，自动生成健康档案摘要与随访报告。',
            path: '/a62e9c5b7d0134f8b2c6e905.jar',
            category: '1',
            fileName: 'qknow-chronic-health-followup-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#fbbf24',
                bgEnd: '#f97316',
                accent: '#f97316',
                symbol: 'folder'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        },
        {
            id: 18,
            workspaceId: 1001,
            pluginKey: 'water-resource-permit-qa-plugin',
            name: '水资源调度与取水许可问答',
            description:
                '围绕水资源调度规则、取水许可流程和政策条款提供问答服务，辅助业务人员快速研判办理要求。',
            path: '/b73f0d6a9c8125e4f1a8b390.jar',
            category: '1',
            fileName: 'qknow-water-resource-permit-qa-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#22d3ee',
                bgEnd: '#0284c7',
                accent: '#0284c7',
                symbol: 'water'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        },
        {
            id: 19,
            workspaceId: 1001,
            pluginKey: 'medical-image-report-plugin',
            name: '影像报告解读',
            description:
                '结合医学影像报告文本，提取关键检查结论、异常描述和随访建议，生成通俗易懂的解读内容。',
            path: '/c84a1e7f0b9236d5a9e2f418.jar',
            category: '1',
            fileName: 'qknow-medical-image-report-1.0.0.jar',
            version: 'v1.0.0',
            status: 1,
            coverImage: createIcon({
                bgStart: '#fb7185',
                bgEnd: '#be123c',
                accent: '#e11d48',
                symbol: 'image'
            }),
            validFlag: true,
            delFlag: false,
            createBy: '吴同',
            creatorId: 2,
            createTime: '2026-05-12 09:20:00',
            updateBy: '吴同',
            updaterId: null,
            updateTime: '2026-05-12 09:20:00',
            remark: null
        }
    ]);
    const tableRef = ref(null);
    const detailRef = ref(null);
    const selectedRows = ref([]);
    const open = ref(false);
    const saving = ref(false);
    const changingIds = ref(new Set());
    // 沿用原页面的演示作者与禁止删除限制，不根据其他模块的状态推断删除资格。
    const pluginAuthor = '小桐';
    const canView = () => checkPermi(['kac:plugin:plugin:list']);
    const canDelete = () => false;
    const displayValue = (value) => (value == null || value === '' ? '-' : value);
    const statusOptions = [
        { label: '启用', value: 1, elTagType: 'success' },
        { label: '停用', value: 0, elTagType: 'info' }
    ];
    const searchItems = [
        {
            label: '名称',
            prop: 'name',
            component: { is: 'input', class: 'el-form-input-width' }
        },
        {
            label: '状态',
            prop: 'status',
            component: { is: 'select', options: statusOptions }
        }
    ];

    // 同一份列配置驱动显隐；表格只接收可见列，保持排序索引与实际列一致。
    const columns = ref([
        {
            type: 'selection',
            prop: 'selection',
            width: 55,
            minWidth: 55,
            align: 'center',
            showOverflowTooltip: false
        },
        {
            label: '编号',
            prop: 'id',
            width: 60,
            minWidth: 60,
            align: 'center',
            sortable: 'custom',
            formatter: (row) => displayValue(row.id)
        },
        {
            label: '名称',
            prop: 'name',
            slot: 'pluginInfo',
            minWidth: 250,
            align: 'left',
            showOverflowTooltip: false
        },
        {
            label: '作者',
            prop: 'author',
            slot: 'author',
            width: 80,
            minWidth: 80,
            align: 'center'
        },
        {
            label: '文件名称',
            prop: 'fileName',
            slot: 'fileName',
            minWidth: 180,
            align: 'left'
        },
        {
            label: '文件大小',
            prop: 'fileSize',
            slot: 'fileSize',
            width: 90,
            minWidth: 90,
            align: 'center'
        },
        {
            label: '状态',
            prop: 'status',
            slot: 'status',
            width: 80,
            minWidth: 80,
            align: 'center',
            showOverflowTooltip: false
        },
        {
            label: '创建人',
            prop: 'createBy',
            slot: 'creator',
            width: 80,
            minWidth: 80,
            align: 'center'
        },
        {
            label: '创建时间',
            prop: 'createTime',
            minWidth: 150,
            align: 'center',
            sortable: 'custom',
            sortOrders: ['descending', 'ascending'],
            formatter: (row) =>
                row.createTime == null || row.createTime === ''
                    ? '-'
                    : parseTime(row.createTime, '{y}-{m}-{d} {h}:{i}')
        },
        {
            label: '操作',
            prop: 'handle',
            slot: 'handle',
            width: 160,
            minWidth: 160,
            align: 'center',
            fixed: 'right',
            showOverflowTooltip: false
        }
    ]);
    const tableColumns = computed(() => columns.value.filter((column) => !column.hide));
    const detailFields = [
        { key: 'id', label: '编号' },
        { key: 'name', label: '名称' },
        { key: 'description', label: '描述', multiline: true },
        { key: 'pluginKey', label: '插件标识' },
        { key: 'version', label: '版本' },
        { key: 'author', label: '作者', format: () => pluginAuthor },
        {
            key: 'fileName',
            label: '文件名称',
            format: (_value, row) => getFileName(row)
        },
        { key: 'path', label: '插件路径', multiline: true },
        {
            key: 'fileSize',
            label: '文件大小',
            format: (_value, row) => getFileSize(row)
        },
        { key: 'status', label: '状态', options: statusOptions }
    ];
    const mockFileSizeMap = {
        4: '5.6MB',
        5: '7.2MB',
        6: '4.8MB',
        7: '8.5MB',
        8: '6.1MB',
        9: '9.4MB',
        10: '3.9MB',
        11: '6.8MB',
        12: '12.3MB',
        13: '10.7MB',
        14: '5.2MB',
        15: '4.6MB',
        16: '7.9MB',
        17: '11.5MB',
        18: '6.4MB',
        19: '8.1MB'
    };
    const data = reactive({
        form: {},
        queryParams: {
            pageNum: 1,
            pageSize: 10,
            workspaceId: null,
            pluginKey: null,
            name: null,
            description: null,
            fileName: null,
            path: null,
            version: null,
            status: null,
            createTime: null,
            orderByColumn: null,
            isAsc: null
        },
        rules: {
            path: [{ required: true, message: '插件路径不能为空', trigger: 'change' }]
        }
    });
    const { queryParams, form, rules } = toRefs(data);
    const tableStore = reactive({
        config: {
            sort: true,
            table: {
                stripe: true,
                rowKey: 'id',
                defaultSort: { prop: 'createTime', order: 'descending' },
                onSelectionChange: handleSelectionChange
            }
        },
        columns: tableColumns,
        func: (params) => {
            const keyword = params.name?.trim().toLowerCase();
            const hasStatus = params.status != null && params.status !== '';
            let list = mockPluginList.value.filter((item) => {
                if (hasStatus && item.status !== Number(params.status)) return false;
                if (!keyword) return true;
                return [item.name, item.description, item.pluginKey, item.fileName]
                    .filter(Boolean)
                    .some((value) => String(value).toLowerCase().includes(keyword));
            });
            if (params.orderByColumn) {
                list = [...list].sort((a, b) => {
                    const aValue = a[params.orderByColumn] ?? '';
                    const bValue = b[params.orderByColumn] ?? '';
                    const result = String(aValue).localeCompare(String(bValue), 'zh-CN', {
                        numeric: true
                    });
                    return ['ascending', 'asc'].includes(params.isAsc) ? result : -result;
                });
            }
            const total = list.length;
            const pageNum = Number(params.pageNum) || 1;
            const pageSize = Number(params.pageSize) || 10;
            const start = (pageNum - 1) * pageSize;
            return Promise.resolve({
                data: {
                    rows: list.slice(start, start + pageSize).map((row) => ({ ...row })),
                    total
                }
            });
        },
        params: useQtTableParams(() => queryParams, true),
        events: {
            onPageCurrentChange: syncTableParams,
            onPageSizeChange: syncTableParams,
            onSortChange: syncTableParams,
            onDataLoaded: () => handleSelectionChange([])
        }
    });
    const { deleting, removeRows } = useRecordDelete({
        proxy,
        permission: 'kac:plugin:plugin:remove',
        noun: '插件',
        canDelete,
        loadRecords: async () => mockPluginList.value,
        remove: (ids) => delPlugin(ids.join(',')),
        refresh: handleQuery
    });
    let formVersion = 0;
    watch(
        open,
        (value) => {
            if (!value) formVersion++;
        },
        { flush: 'sync' }
    );

    function rowActions(row) {
        return [
            {
                key: 'detail',
                label: '详情',
                icon: 'View',
                permission: 'kac:plugin:plugin:list',
                run: () => handleDetail(row)
            },
            {
                key: 'remove',
                label: '删除',
                icon: 'Delete',
                permission: 'kac:plugin:plugin:remove',
                disabled: !canDelete(row) || deleting.value,
                reason: '演示数据，不可删除',
                run: () => handleDelete(row)
            }
        ];
    }

    function syncTableParams(params) {
        queryParams.value.pageNum = params.pageNum;
        queryParams.value.pageSize = params.pageSize;
        queryParams.value.orderByColumn = params.orderByColumn;
        queryParams.value.isAsc = params.isAsc;
    }

    /** 搜索和重置均回到第一页，由页面统一发起一次查询。 */
    async function handleQuery() {
        queryParams.value.pageNum = 1;
        tableStore.config.pagination = {
            params: { pageNum: 1, pageSize: queryParams.value.pageSize || 10 }
        };
        handleSelectionChange([]);
        tableRef.value?.elTableRef?.clearSelection();
        // 等待筛选参数传入表格，避免重置时仍使用上一次的条件。
        await nextTick();
        tableRef.value?.resetQuery();
    }

    function resetQuery() {
        queryParams.value.name = null;
        queryParams.value.status = null;
        handleQuery();
    }

    function handleSelectionChange(selection) {
        selectedRows.value = [...selection];
    }

    /** 新增使用独立草稿，关闭后使旧的校验结果失效。 */
    function reset() {
        formVersion++;
        form.value = {
            id: null,
            workspaceId: null,
            pluginKey: null,
            name: null,
            description: null,
            fileName: null,
            path: null,
            version: null,
            status: null,
            validFlag: null,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null
        };
        proxy.resetForm('pluginRef');
    }

    function handleAdd() {
        if (saving.value || !checkPermi(['kac:plugin:plugin:add'])) return;
        reset();
        open.value = true;
    }

    function cancel() {
        if (saving.value) return;
        open.value = false;
    }

    function handleFormClose(done) {
        if (!saving.value) done();
    }

    function updateFormFileName(value) {
        form.value.fileName = value;
    }

    function handleDetail(row) {
        if (!canView()) return;
        detailRef.value?.show(row);
    }

    /** 保留当前演示数据的新增流程，提交锁覆盖异步校验。 */
    async function submitForm() {
        if (saving.value || !open.value || !checkPermi(['kac:plugin:plugin:add'])) {
            return;
        }
        const current = formVersion;
        saving.value = true;
        try {
            const valid = await proxy.$refs.pluginRef.validate().catch(() => false);
            if (
                !valid || current !== formVersion || !open.value ||
                !checkPermi(['kac:plugin:plugin:add'])
            ) return;
            const draft = { ...form.value };
            const now = parseTime(new Date(), '{y}-{m}-{d} {h}:{i}:{s}');
            mockPluginList.value.unshift({
                ...draft,
                id: Math.max(...mockPluginList.value.map((item) => item.id), 0) + 1,
                workspaceId: 1001,
                status: 1,
                category: 0,
                validFlag: true,
                delFlag: false,
                createBy: '吴同',
                creatorId: 2,
                createTime: now,
                updateBy: '吴同',
                updaterId: null,
                updateTime: now,
                remark: null
            });
            proxy.$modal.msgSuccess('新增成功');
            open.value = false;
            handleQuery();
        } finally {
            saving.value = false;
        }
    }

    function getFileName(row) {
        return row.fileName || row.path?.split(/[\\/]/).pop() || '-';
    }

    function getFileSize(row) {
        return row.fileSize ?? mockFileSizeMap[row.id] ?? '-';
    }

    function getImage(row) {
        if (!row.coverImage) return GraphCover;
        if (/^(data:image|https?:\/\/)/.test(row.coverImage)) return row.coverImage;
        return import.meta.env.VITE_APP_BASE_API + '/profile' + row.coverImage;
    }

    /** 确认之前只显示加载状态，不提前修改演示列表。 */
    async function handleStatusChange(row, status) {
        if (!canView() || changingIds.value.has(row.id) || ![0, 1].includes(status)) {
            return;
        }
        const current = mockPluginList.value.find((item) => item.id === row.id);
        if (!current || current.status === status) return;
        const previousStatus = current.status;
        const text = status === 0 ? '停用' : '启用';
        changingIds.value.add(row.id);
        try {
            await proxy.$modal.confirm(
                '确认要' + text + '「' + displayValue(row.name) + '」插件吗？'
            );
            const latest = mockPluginList.value.find((item) => item.id === row.id);
            if (!canView() || !latest || latest.status !== previousStatus) return;
            latest.status = status;
            proxy.$modal.msgSuccess(text + '成功');
            handleQuery();
        } catch {
            // 取消或关闭确认框时，保留原状态。
        } finally {
            changingIds.value.delete(row.id);
        }
    }

    function handleDelete(row) {
        return removeRows([row]);
    }

    function handleBatchDelete() {
        return removeRows(selectedRows.value);
    }
</script>

<style scoped lang="scss">
    .app-container {
        :deep(.el-dialog) {
            display: flex;
            flex-direction: column;
            max-width: calc(100vw - 32px);
            max-height: 88vh;
        }

        :deep(.el-dialog__header),
        :deep(.el-dialog__footer) {
            flex-shrink: 0;
        }

        :deep(.el-dialog__body) {
            min-height: 0;
            overflow-y: auto;
        }
    }

    .search-desc {
        display: flex;
        align-items: center;
        flex: 1;
        min-width: 0;
        font-size: var(--qt-font-size-base);
        line-height: 22px;
        font-family: Microsoft YaHei-Regular;
        color: var(--qt-status-warning);

        .desc-icon {
            flex-shrink: 0;
            margin-right: 3px;
        }
    }

    .plugin-icon {
        flex-shrink: 0;
        width: 32px;
        height: 32px;
        border-radius: var(--qt-radius-small);
        object-fit: cover;
    }
</style>
