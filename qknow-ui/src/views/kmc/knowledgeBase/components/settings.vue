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
  @file src/views/kmc/knowledgeBase/components/settings.vue
  @description Implements the kmc knowledgeBase components settings view and its page interactions.
  @author chuhongen
  @created 2026-05-07
-->

<template>
    <div class="app-container">
        <div class="pagecont-top">
            <!-- 基础设置标题区 -->
            <div class="pagecont-top-title">
                <div class="header-text">
                    <div class="header-left">
                        <div class="blue-bar"></div>
                        {{ title }}
                    </div>
                </div>
                <!--        <el-button type="primary" size="small" plain @click="back">-->
                <!--          <img class="current-image" src="@/assets/modules/kg/icons/back.svg" alt="">-->
                <!--          <img class="act" src="@/assets/modules/kg/icons/back-act.svg" alt="">返回-->
                <!--        </el-button>-->
            </div>

            <!-- 基础设置表单区 -->
            <div class="form-div">
                <el-form
                  ref="knowledgeBaseRef"
                  :model="form"
                  :rules="rules"
                  label-width="auto"
                  @submit.prevent
                >
                    <el-row :gutter="20">
                        <el-col :span="13">
                            <el-form-item label="名称" prop="name" class="name-form-item">
                                <el-input v-model="form.name" placeholder="请输入名称" />
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <el-row :gutter="20">
                        <el-col :span="24">
                            <el-form-item label="封面图" prop="coverImage" class="image-form-item">
                                <qt-image-upload
                                  v-model="form.coverImage"
                                  :limit="1"
                                  :fileSize="10"
                                  :isShowTip="true"
                                  :platForm="platForm"
                                />
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <el-row :gutter="20">
                        <el-col :span="18">
                            <el-form-item label="标签" prop="tags" class="tag-form-item">
                                <div class="flex gap-2">
                                    <el-tag
                                      v-for="(tag, index) in form.items.row"
                                      :key="index"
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
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <el-row :gutter="20">
                        <el-col :span="24">
                            <el-form-item
                              label="状态"
                              prop="validFlag"
                              class="status-form-item form-item-layout"
                            >
                                <el-radio-group v-model="form.validFlag">
                                    <el-radio
                                      v-for="item in kmc_know_valid"
                                      :key="item.value"
                                      :label="item.value === 'true'"
                                    >
                                        {{ item.label }}
                                    </el-radio>
                                </el-radio-group>
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <el-row :gutter="20">
                        <el-col :span="24">
                            <el-form-item label="描述" prop="description" class="desc-form-item">
                                <el-input
                                  type="textarea"
                                  v-model="form.description"
                                  placeholder="请输入描述"
                                  maxlength="256"
                                  show-word-limit
                                />
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <!--          <div class="underline"></div>-->

                    <!-- 索引模式 -->
                    <el-row :gutter="20">
                        <el-col :span="24">
                            <el-form-item
                              label="索引方式"
                              prop="indexingTechnique"
                              class="index-form-item"
                            >
                                <div class="indexing-container">
                                    <div
                                      @click="form.indexingTechnique = 'high_quality'"
                                      :class="[
                                            'indexing-item',
                                            form.indexingTechnique === 'high_quality' ? 'act' : ''
                                        ]"
                                    >
                                        <div class="indexing-title">
                                            <el-icon class="icon"><trophy /></el-icon>
                                            <span>高质量</span>
                                            <el-tag
                                              size="small"
                                              type="primary"
                                              class="recommend-tag"
                                            >推荐</el-tag>
                                        </div>
                                        <p class="indexing-desc">
                                            调用高级模型来处理文本以实现更精确的检索，可以相对大语言模型生成高质量的回答。
                                        </p>
                                    </div>
                                    <el-tooltip
                                      effect="dark"
                                      content="无法从高质量降级为经济"
                                      placement="top"
                                      :disabled="!isDisabled"
                                      class="item"
                                    >
                                        <div
                                          @click="
                                                isDisabled
                                                    ? null
                                                    : (form.indexingTechnique = 'economy')
                                            "
                                          :class="[
                                                'indexing-item',
                                                form.indexingTechnique === 'economy' ? 'act' : '',
                                                isDisabled ? 'disabled' : ''
                                            ]"
                                        >
                                            <div class="indexing-title">
                                                <el-icon class="icon">
                                                    <img
                                                      v-if="form.indexingTechnique !== 'economy'"
                                                      src="@/assets/modules/kmc/images/money-icon.png"
                                                      alt=""
                                                    />
                                                    <img
                                                      v-if="form.indexingTechnique == 'economy'"
                                                      src="@/assets/modules/kmc/images/money-2-icon.png"
                                                      alt=""
                                                    />
                                                </el-icon>
                                                <span>经济</span>
                                            </div>
                                            <p class="indexing-desc">
                                                每个块使用 10
                                                个关键词进行检索，不消耗tokens，但会降低检索准确性。
                                            </p>
                                        </div>
                                    </el-tooltip>
                                </div>
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <!-- Embedding 模型 -->
                    <el-row :gutter="20">
                        <el-col :span="13">
                            <el-form-item
                              label="Embedding模型"
                              prop="embeddingModel"
                              class="emdedding-form-item"
                            >
                                <el-select
                                  v-model="form.embeddingModel"
                                  placeholder="请选择Embedding模型"
                                >
                                    <el-option-group
                                      v-for="group in embeddingModel"
                                      :key="group.label.zh_Hans"
                                      :label="group.label.zh_Hans"
                                    >
                                        <el-option
                                          v-for="item in group.models"
                                          :key="item.model"
                                          :label="item.model"
                                          :value="item.model"
                                        />
                                    </el-option-group>
                                </el-select>
                            </el-form-item>
                        </el-col>
                    </el-row>

                    <div
                      :class="['underline-base', isAdd ? 'underline-add' : 'underline-edit']"
                    ></div>

                    <!-- 检索设置 -->
                    <!--          <el-row :gutter="20">-->
                    <!--            <el-col :span="24">-->
                    <!--              <div class="header-text">-->
                    <!--                <div class="header-left">-->
                    <!--                  <div class="blue-bar"></div>-->
                    <!--                  检索设置-->
                    <!--                </div>-->
                    <!--              </div>-->
                    <!--              <el-form-item prop="searchMethod">-->
                    <!--                <div class="search-container">-->
                    <!--                  &lt;!&ndash; 向量检索 &ndash;&gt;-->
                    <!--                  <div-->
                    <!--                      class="search-item"-->
                    <!--                      :class="{ act: form.searchMethod === 'semantic_search' }"-->
                    <!--                      @click="form.searchMethod = 'semantic_search'"-->
                    <!--                      v-if="form.indexingTechnique !== 'economy'"-->
                    <!--                  >-->
                    <!--                    <div class="search-title">-->
                    <!--                      <el-icon class="icon">-->
                    <!--                        <img src="@/assets/kmc/Search.png" alt="" v-if="form.searchMethod !== 'semantic_search'"/>-->
                    <!--                        <img src="@/assets/kmc/Search2.png" alt="" v-if="form.searchMethod == 'semantic_search'"/>-->
                    <!--                      </el-icon>-->
                    <!--                      <span>向量检索</span>-->
                    <!--                    </div>-->
                    <!--                    <div class="search-desc">-->
                    <!--                      通过生成查询嵌入并查询与其向量表示最相似的文本分段-->
                    <!--                    </div>-->
                    <!--                    <div class="search-options">-->
                    <!--                      <el-form-item class="form-item-inline" prop="rerankingEnable">-->
                    <!--                        <div class="option-label">Rerank 模型</div>-->
                    <!--                        <el-switch v-model="vectorData.rerankingEnable"/>-->
                    <!--                      </el-form-item>-->
                    <!--                      <el-form-item class="form-item-full" prop="rerankingModelName">-->
                    <!--                        <el-select-->
                    <!--                            v-model="vectorData.rerankingModelName"-->
                    <!--                            placeholder="请选择模型"-->
                    <!--                            :disabled="!vectorData.rerankingEnable"-->
                    <!--                        >-->
                    <!--                          <el-option-group-->
                    <!--                              v-for="group in rerankingModel"-->
                    <!--                              :key="group.label.zh_Hans"-->
                    <!--                              :label="group.label.zh_Hans"-->
                    <!--                          >-->
                    <!--                            <el-option-->
                    <!--                                v-for="item in group.models"-->
                    <!--                                :key="item.model"-->
                    <!--                                :label="item.model"-->
                    <!--                                :value="item.model"-->
                    <!--                            />-->
                    <!--                          </el-option-group>-->
                    <!--                        </el-select>-->
                    <!--                      </el-form-item>-->
                    <!--                      <div class="search-config">-->
                    <!--                        <div class="config-item">-->
                    <!--                          <div class="config-label">-->
                    <!--                            <span>Top K</span>-->
                    <!--                            <el-tooltip content="选择返回的相似文本数量">-->
                    <!--                              <img class="icon-question" src="@/assets/kmc/question-filled.png" alt="" />-->
                    <!--                            </el-tooltip>-->
                    <!--                          </div>-->
                    <!--                          <div class="config-content">-->
                    <!--                            <el-input-number-->
                    <!--                                v-model="vectorData.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                controls-position="right"-->
                    <!--                                class="input-number"-->
                    <!--                            />-->
                    <!--                            <el-slider-->
                    <!--                                v-model="vectorData.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                class="slider"-->
                    <!--                                :disabled="form.searchMethod !== 'semantic_search'"-->
                    <!--                            />-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                        <div class="config-item">-->
                    <!--                          <div class="config-label">-->
                    <!--                            <span>Score 阈值</span>-->
                    <!--                            <el-tooltip content="设置相似度分数的最小阈值">-->
                    <!--                              <img class="icon-question" src="@/assets/kmc/question-filled.png" alt="" />-->
                    <!--                            </el-tooltip>-->
                    <!--                            <el-switch v-model="vectorData.scoreThresholdEnabled" class="switch-right"/>-->
                    <!--                          </div>-->
                    <!--                          <div class="config-content">-->
                    <!--                            <el-input-number-->
                    <!--                                v-model="vectorData.scoreThreshold"-->
                    <!--                                :min="0"-->
                    <!--                                :max="1"-->
                    <!--                                :step="0.1"-->
                    <!--                                controls-position="right"-->
                    <!--                                class="input-number"-->
                    <!--                                :disabled="!vectorData.scoreThresholdEnabled"-->
                    <!--                            />-->
                    <!--                            <el-slider-->
                    <!--                                v-model="vectorData.scoreThreshold"-->
                    <!--                                :min="0"-->
                    <!--                                :max="1"-->
                    <!--                                :step="0.1"-->
                    <!--                                class="slider"-->
                    <!--                                :disabled="!vectorData.scoreThresholdEnabled"-->
                    <!--                            />-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                      </div>-->
                    <!--                    </div>-->
                    <!--                  </div>-->

                    <!--                  &lt;!&ndash; 全文检索 &ndash;&gt;-->
                    <!--                  <div-->
                    <!--                      class="search-item"-->
                    <!--                      :class="{ act: form.searchMethod === 'full_text_search' }"-->
                    <!--                      @click="form.searchMethod = 'full_text_search'"-->
                    <!--                      v-if="form.indexingTechnique !== 'economy'"-->
                    <!--                  >-->
                    <!--                    <div class="search-title">-->
                    <!--                      <el-icon class="icon">-->
                    <!--                        <img src="@/assets/kmc/Document.png" alt="" v-if="form.searchMethod !== 'full_text_search'"/>-->
                    <!--                        <img src="@/assets/kmc/Document2.png" alt="" v-if="form.searchMethod == 'full_text_search'"/>-->
                    <!--                      </el-icon>-->
                    <!--                      <span>全文检索</span>-->
                    <!--                    </div>-->
                    <!--                    <div class="search-desc">-->
                    <!--                      通过生成查询嵌入并查询与其向量表示最相似的文本分段-->
                    <!--                    </div>-->
                    <!--                    <div class="search-options">-->
                    <!--                      <el-form-item class="form-item-inline" prop="rerankingEnable">-->
                    <!--                        <div class="option-label">Rerank 模型</div>-->
                    <!--                        <el-switch v-model="fullTextData.rerankingEnable"/>-->
                    <!--                      </el-form-item>-->
                    <!--                      <el-form-item class="form-item-full" prop="rerankingModelName">-->
                    <!--                        <el-select-->
                    <!--                            v-model="fullTextData.rerankingModelName"-->
                    <!--                            placeholder="请选择模型"-->
                    <!--                            :disabled="!fullTextData.rerankingEnable"-->
                    <!--                        >-->
                    <!--                          <el-option-group-->
                    <!--                              v-for="group in rerankingModel"-->
                    <!--                              :key="group.label.zh_Hans"-->
                    <!--                              :label="group.label.zh_Hans"-->
                    <!--                          >-->
                    <!--                            <el-option-->
                    <!--                                v-for="item in group.models"-->
                    <!--                                :key="item.model"-->
                    <!--                                :label="item.model"-->
                    <!--                                :value="item.model"-->
                    <!--                            />-->
                    <!--                          </el-option-group>-->
                    <!--                        </el-select>-->
                    <!--                      </el-form-item>-->
                    <!--                      <div class="search-config">-->
                    <!--                        <div class="config-item">-->
                    <!--                          <div class="config-label">-->
                    <!--                            <span>Top K</span>-->
                    <!--                            <el-tooltip content="选择返回的相似文本数量">-->
                    <!--                              <img class="icon-question" src="@/assets/kmc/question-filled.png" alt="" />-->
                    <!--                            </el-tooltip>-->
                    <!--                          </div>-->
                    <!--                          <div class="config-content">-->
                    <!--                            <el-input-number-->
                    <!--                                v-model="fullTextData.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                controls-position="right"-->
                    <!--                                class="input-number"-->
                    <!--                            />-->
                    <!--                            <el-slider-->
                    <!--                                v-model="fullTextData.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                class="slider"-->
                    <!--                                :disabled="form.searchMethod !== 'full_text_search'"-->
                    <!--                            />-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                        <div class="config-item">-->
                    <!--                          <div class="config-label">-->
                    <!--                            <span>Score 阈值</span>-->
                    <!--                            <el-tooltip content="设置相似度分数的最小阈值">-->
                    <!--                              <img class="icon-question" src="@/assets/kmc/question-filled.png" alt="" />-->
                    <!--                            </el-tooltip>-->
                    <!--                            <el-switch v-model="fullTextData.scoreThresholdEnabled" class="switch-right"/>-->
                    <!--                          </div>-->
                    <!--                          <div class="config-content">-->
                    <!--                            <el-input-number-->
                    <!--                                v-model="fullTextData.scoreThreshold"-->
                    <!--                                :min="0"-->
                    <!--                                :max="1"-->
                    <!--                                :step="0.1"-->
                    <!--                                controls-position="right"-->
                    <!--                                class="input-number"-->
                    <!--                                :disabled="!fullTextData.scoreThresholdEnabled"-->
                    <!--                            />-->
                    <!--                            <el-slider-->
                    <!--                                v-model="fullTextData.scoreThreshold"-->
                    <!--                                :min="0"-->
                    <!--                                :max="1"-->
                    <!--                                :step="0.1"-->
                    <!--                                class="slider"-->
                    <!--                                :disabled="!fullTextData.scoreThresholdEnabled"-->
                    <!--                            />-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                      </div>-->
                    <!--                    </div>-->
                    <!--                  </div>-->

                    <!--                  &lt;!&ndash; 混合检索 &ndash;&gt;-->
                    <!--                  <div-->
                    <!--                      class="search-item"-->
                    <!--                      :class="{ act: form.searchMethod === 'hybrid_search' }"-->
                    <!--                      @click="form.searchMethod = 'hybrid_search'"-->
                    <!--                      v-if="form.indexingTechnique !== 'economy'"-->
                    <!--                  >-->
                    <!--                    <div class="search-title">-->
                    <!--                      <div class="search-recommend">-->
                    <!--                        <el-icon class="icon">-->
                    <!--                          <img src="@/assets/kmc/Files.png" alt="" v-if="form.searchMethod !== 'hybrid_search'"/>-->
                    <!--                          <img src="@/assets/kmc/Files2.png" alt="" v-if="form.searchMethod == 'hybrid_search'"/>-->
                    <!--                        </el-icon>-->
                    <!--                        <span>混合检索</span>-->
                    <!--                        <el-tag size="small" type="primary" class="recommend-tag">推荐</el-tag>-->
                    <!--                      </div>-->
                    <!--                    </div>-->
                    <!--                    <div class="search-desc">-->
                    <!--                      通过生成查询嵌入并查询与其向量表示最相似的文本分段-->
                    <!--                    </div>-->
                    <!--                    <div class="search-options">-->
                    <!--                      <el-form-item class="form-item-full" prop="rerankingMode">-->
                    <!--                        <div class="mode-selector">-->
                    <!--                          <div-->
                    <!--                              class="mode-item"-->
                    <!--                              :class="{ act: mixData.rerankingMode === 'weighted_score' }"-->
                    <!--                              @click="mixData.rerankingMode = 'weighted_score'"-->
                    <!--                          >-->

                    <!--                            <div class="img-title-radio">-->
                    <!--                            <img src="@/assets/kmc/weight.png" alt="" class="mode-icon" />-->
                    <!--                              <div class="text-radio">-->
                    <!--                            <div class="mode-text">-->
                    <!--                              <div class="mode-title">权重设置</div>-->
                    <!--                            </div>-->
                    <!--                            <el-radio-->
                    <!--                                v-model="mixData.rerankingMode"-->
                    <!--                                label="weighted_score"-->
                    <!--                            ></el-radio>-->
                    <!--                              </div>-->
                    <!--                            </div>-->
                    <!--                            <div class="mode-desc">-->
                    <!--                              通过调整分配的权重，重新排序策略确定是优先进行语义匹配还是关键字匹配。-->
                    <!--                            </div>-->
                    <!--                          </div>-->
                    <!--                          <div-->
                    <!--                              class="mode-item"-->
                    <!--                              :class="{ act: mixData.rerankingMode === 'reranking_model' }"-->
                    <!--                              @click="mixData.rerankingMode = 'reranking_model'"-->
                    <!--                          >-->
                    <!--                            <div class="img-title-radio">-->
                    <!--                            <img src="@/assets/kmc/share.png" alt="" class="mode-icon" />-->
                    <!--                            <div class="mode-text">-->
                    <!--                              <div class="mode-title">Rerank模型</div>-->
                    <!--                            </div>-->
                    <!--                            <el-radio-->
                    <!--                                v-model="mixData.rerankingMode"-->
                    <!--                                label="reranking_model"-->
                    <!--                            ></el-radio>-->
                    <!--                            </div>-->
                    <!--                            <div class="mode-desc">-->
                    <!--                              重排序模型将根据候选文档列表与用户问题语义匹配度进行重新排序。-->
                    <!--                            </div>-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                      </el-form-item>-->
                    <!--                      <el-form-item-->
                    <!--                          class="form-item-full"-->
                    <!--                          prop="rerankingModelName"-->
                    <!--                          v-if="mixData.rerankingMode === 'reranking_model'"-->
                    <!--                      >-->
                    <!--                        <div class="option-label">Rerank 模型</div>-->
                    <!--                        <el-select-->
                    <!--                            v-model="mixData.rerankingModelName"-->
                    <!--                            placeholder="请选择模型"-->
                    <!--                            :disabled="!mixData.rerankingEnable"-->
                    <!--                        >-->
                    <!--                          <el-option-group-->
                    <!--                              v-for="group in rerankingModel"-->
                    <!--                              :key="group.label.zh_Hans"-->
                    <!--                              :label="group.label.zh_Hans"-->
                    <!--                          >-->
                    <!--                            <el-option-->
                    <!--                                v-for="item in group.models"-->
                    <!--                                :key="item.model"-->
                    <!--                                :label="item.model"-->
                    <!--                                :value="item.model"-->
                    <!--                            />-->
                    <!--                          </el-option-group>-->
                    <!--                        </el-select>-->
                    <!--                      </el-form-item>-->
                    <!--                      <el-form-item-->
                    <!--                          class="form-item-full"-->
                    <!--                          prop="keywordWeight"-->
                    <!--                          v-if="mixData.rerankingMode !== 'reranking_model'"-->
                    <!--                      >-->
                    <!--                        <div class="option-label">权重分配</div>-->
                    <!--                        <div class="weight-config">-->
                    <!--                          <el-slider-->
                    <!--                              v-model="mixData.keywordWeight"-->
                    <!--                              :min="0"-->
                    <!--                              :max="1.0"-->
                    <!--                              :step="0.1"-->
                    <!--                              class="weight-slider"-->
                    <!--                          ></el-slider>-->
                    <!--                          <div class="weight-desc">-->
                    <!--                            <div>语义 {{ mixData.keywordWeight }}</div>-->
                    <!--                            <div class="keyword-weight">关键词 {{ mixData.vectorWeight }}</div>-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                      </el-form-item>-->
                    <!--                      <div class="search-config">-->
                    <!--                        <div class="config-item">-->
                    <!--                          <div class="config-label">-->
                    <!--                            <span>Top K</span>-->
                    <!--                            <el-tooltip content="选择返回的相似文本数量">-->
                    <!--                              <img class="icon-question" src="@/assets/kmc/question-filled.png" alt="" />-->
                    <!--                            </el-tooltip>-->
                    <!--                          </div>-->
                    <!--                          <div class="config-content">-->
                    <!--                            <el-input-number-->
                    <!--                                v-model="mixData.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                controls-position="right"-->
                    <!--                                class="input-number"-->
                    <!--                            />-->
                    <!--                            <el-slider-->
                    <!--                                v-model="mixData.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                class="slider"-->
                    <!--                                :disabled="form.searchMethod !== 'hybrid_search'"-->
                    <!--                            />-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                        <div class="config-item">-->
                    <!--                          <div class="config-label">-->
                    <!--                            <span>Score 阈值</span>-->
                    <!--                            <el-tooltip content="设置相似度分数的最小阈值">-->
                    <!--                              <img class="icon-question" src="@/assets/kmc/question-filled.png" alt="" />-->
                    <!--                            </el-tooltip>-->
                    <!--                            <el-switch v-model="mixData.scoreThresholdEnabled" class="switch-right"/>-->
                    <!--                          </div>-->
                    <!--                          <div class="config-content">-->
                    <!--                            <el-input-number-->
                    <!--                                v-model="mixData.scoreThreshold"-->
                    <!--                                :min="0"-->
                    <!--                                :max="1"-->
                    <!--                                :step="0.1"-->
                    <!--                                controls-position="right"-->
                    <!--                                class="input-number"-->
                    <!--                                :disabled="!mixData.scoreThresholdEnabled"-->
                    <!--                            />-->
                    <!--                            <el-slider-->
                    <!--                                v-model="mixData.scoreThreshold"-->
                    <!--                                :min="0"-->
                    <!--                                :max="1"-->
                    <!--                                :step="0.1"-->
                    <!--                                class="slider"-->
                    <!--                                :disabled="!mixData.scoreThresholdEnabled"-->
                    <!--                            />-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                      </div>-->
                    <!--                    </div>-->
                    <!--                  </div>-->

                    <!--                  &lt;!&ndash; 经济模式下的倒排索引 &ndash;&gt;-->
                    <!--                  <div-->
                    <!--                      class="search-item"-->
                    <!--                      :class="{ act: form.searchMethod === 'semantic_search' }"-->
                    <!--                      @click="form.searchMethod = 'semantic_search'"-->
                    <!--                      v-if="form.indexingTechnique == 'economy'"-->
                    <!--                  >-->
                    <!--                    <div class="search-title">-->
                    <!--                      <el-icon class="icon">-->
                    <!--                        <img src="@/assets/kmc/Search.png" alt="" v-if="form.searchMethod !== 'semantic_search'"/>-->
                    <!--                        <img src="@/assets/kmc/Search2.png" alt="" v-if="form.searchMethod == 'semantic_search'"/>-->
                    <!--                      </el-icon>-->
                    <!--                      <span>倒排索引</span>-->
                    <!--                    </div>-->
                    <!--                    <div class="search-options">-->
                    <!--                      <div class="search-config">-->
                    <!--                        <div class="config-item">-->
                    <!--                          <div class="config-label">-->
                    <!--                            <span>Top K</span>-->
                    <!--                            <el-tooltip content="选择返回的相似文本数量">-->
                    <!--                              <img class="icon-question" src="@/assets/kmc/question-filled.png" alt="" />-->
                    <!--                            </el-tooltip>-->
                    <!--                          </div>-->
                    <!--                          <div class="config-content">-->
                    <!--                            <el-input-number-->
                    <!--                                v-model="form.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                controls-position="right"-->
                    <!--                                class="input-number"-->
                    <!--                            />-->
                    <!--                            <el-slider-->
                    <!--                                v-model="form.topK"-->
                    <!--                                :min="1"-->
                    <!--                                :max="10"-->
                    <!--                                class="slider"-->
                    <!--                            />-->
                    <!--                          </div>-->
                    <!--                        </div>-->
                    <!--                      </div>-->
                    <!--                    </div>-->
                    <!--                  </div>-->
                    <!--                </div>-->
                    <!--              </el-form-item>-->
                    <!--            </el-col>-->
                    <!--          </el-row>-->
                </el-form>
            </div>

            <!-- 权限设置区域 -->
            <!--      <div class="clearfix header-text">-->
            <!--        <div class="header-left">-->
            <!--          <div class="blue-bar"></div>-->
            <!--          权限设置-->
            <!--        </div>-->
            <!--      </div>-->
            <!--      <div class="table-role">-->
            <!--        <el-table-->
            <!--            stripe-->
            <!--            ref="roleTableRef"-->
            <!--            v-loading="roleLoading"-->
            <!--            :data="roleList"-->
            <!--            @selection-change="handleSelectionChange"-->
            <!--        >-->
            <!--          <el-table-column type="selection" width="55" align="center" />-->
            <!--          <el-table-column label="角色编号" prop="roleId" align="center" />-->
            <!--          <el-table-column-->
            <!--              label="角色名称"-->
            <!--              prop="roleName"-->
            <!--              align="center"-->
            <!--              :show-overflow-tooltip="true"-->
            <!--          />-->
            <!--          <el-table-column-->
            <!--              label="权限字符"-->
            <!--              prop="roleKey"-->
            <!--              align="center"-->
            <!--              :show-overflow-tooltip="true"-->
            <!--          />-->
            <!--          <el-table-column label="显示顺序" prop="roleSort" align="center" />-->
            <!--          <el-table-column label="创建时间" align="center" prop="createTime" width="160">-->
            <!--          </el-table-column>-->
            <!--        </el-table>-->
            <!--      </div>-->

            <!-- 底部操作按钮 -->
            <div class="dialog-footer">
                <el-button
                  type="default"
                  size="small"
                  plain
                  @click="back"
                > 取消 </el-button>
                <el-button type="primary" @click="submitForm"> 保存 </el-button>
            </div>
        </div>
    </div>
</template>

<script setup>
    import { Trophy } from '@element-plus/icons-vue';

import {
        addKnowledgeBase,
        getRerank,
        getTextEmbedding,
        updateKnowledgeBase,
        delKnowledgeBase,
        getKnowledgeBase,
        getRole,
        updateKnowledgeBaseRole,
        changeKnowledgeValid
    } from '@/api/kmc/knowledgeBase/knowledgeBase.js';

    const { proxy } = getCurrentInstance();
    const { kmc_know_valid } = proxy.useDict('kmc_know_valid');

    const data = reactive({
        form: {
            items: { row: [] } // 标签数组容器
        },
        rules: {
            name: [{ required: true, message: '名称不能为空', trigger: 'blur' }],
            validFlag: [{ required: true, message: '状态不能为空', trigger: 'blur' }],
            indexingTechnique: [{ required: true, message: '索引方式不能为空', trigger: 'blur' }],
            searchMethod: [{ required: true, message: '检索方式不能为空', trigger: 'blur' }],
            embeddingModel: [{ required: true, message: '请选择一个模型', trigger: 'change' }]
        }
    });

    const vectorData = ref({
        rerankingEnable: null,
        rerankingModelName: null,
        topK: 1,
        scoreThresholdEnabled: false,
        scoreThreshold: 0
    });
    const fullTextData = ref({
        rerankingEnable: null,
        rerankingModelName: null,
        topK: 1,
        scoreThresholdEnabled: false,
        scoreThreshold: 0
    });
    const mixData = ref({
        rerankingEnable: null,
        rerankingModelName: null,
        topK: 1,
        scoreThresholdEnabled: false,
        scoreThreshold: 0,
        keywordWeight: 0.5,
        vectorWeight: null,
        rerankingMode: 'weighted_score'
    });

    // 标签操作
    const handleClose = (tag) => {
        const index = form.value.items.row.findIndex((t) => t.name === tag.name);
        if (index !== -1) {
            form.value.items.row.splice(index, 1);
            form.value.tags = JSON.stringify(form.value.items.row);
        }
    };

    const handleInputConfirm = () => {
        const value = inputValue.value.trim();
        if (value) {
            form.value.items.row.push({ name: value });
            form.value.tags = JSON.stringify(form.value.items.row);
        }
        inputVisible.value = false;
        inputValue.value = '';
    };

    const showInput = () => {
        inputVisible.value = true;
        nextTick(() => {
            if (InputRef.value && InputRef.value.input) {
                InputRef.value.input.focus();
            }
        });
    };

    // 响应式变量
    const isDisabled = ref(false);
    const { form, rules } = toRefs(data);
    const title = ref('');
    const embeddingModel = ref([]);
    const rerankingModel = ref([]);
    const platForm = ref('local');
    const route = useRoute();
    const open = ref(false);
    const roleLoading = ref(false);
    const roleList = ref([]);
    const roleIds = ref();
    const roleTableRef = ref(null);
    const router = useRouter();
    const inputValue = ref('');
    const inputVisible = ref(false);
    const InputRef = ref(null);
    let kbid;
    const buttonShow = ref(false); // 控制删除按钮显示
    const isAdd = ref(!route.params.kbId); // 无kbId=新增，有=修改
    // 监听路由参数变化
    watch(
        () => route.params.kbId,
        (newKbId) => {
            kbid = newKbId;
            handleUpdate(newKbId);
            const dataScopeKbId = newKbId == undefined ? 0 : newKbId;
            handleDataScope(dataScopeKbId);
        },
        { deep: true, immediate: true }
    );

    // 模型联动逻辑
    watchEffect(() => {
        const selectedModel = form.value.embeddingModel;
        if (!selectedModel) return;
        for (const group of embeddingModel.value) {
            const found = group.models.find((item) => item.model === selectedModel);
            if (found) {
                form.value.embeddingModelProvider = group.provider;
                return;
            }
        }
        form.value.embeddingModelProvider = '';
    });

    watchEffect(() => {
        const selectedModel = form.value.rerankingModelName;
        if (!selectedModel) return;
        for (const group of rerankingModel.value) {
            const found = group.models.find((item) => item.model === selectedModel);
            console.log('found', found);
            if (found) {
                form.value.rerankingProviderName = group.provider;
                return;
            }
        }
        form.value.rerankingProviderName = '';
    });

    // 权重计算
    watch(
        () => mixData.value.keywordWeight,
        (newVal) => {
            mixData.value.vectorWeight = Math.round((1.0 - newVal) * 100) / 100;
        },
        { immediate: true }
    );

    // 表单重置
    function reset() {
        form.value = {
            id: null,
            workspaceId: null,
            qmDatasetId: null,
            name: null,
            items: { row: [] },
            tags: null,
            description: null,
            indexingTechnique: 'high_quality',
            permission: null,
            embeddingModel: null,
            embeddingModelProvider: null,
            searchMethod: 'hybrid_search',
            rerankingEnable: false,
            rerankingProviderName: null,
            rerankingModelName: null,
            topK: 1,
            scoreThresholdEnabled: false,
            scoreThreshold: null,
            validFlag: true,
            delFlag: null,
            createBy: null,
            creatorId: null,
            createTime: null,
            updateBy: null,
            updaterId: null,
            updateTime: null,
            remark: null,
            keywordWeight: null,
            vectorWeight: null,
            rerankingMode: null
        };
        proxy.resetForm('knowledgeBaseRef');
    }

    // 加载数据
    function handleUpdate(_id) {
        reset();
        title.value = _id ? '基础设置' : '新增知识库';
        isAdd.value = !_id; // 核心：无ID=新增(true)，有ID=修改(false)
        if (_id) {
            buttonShow.value = true;
            getKnowledgeBase(_id).then((response) => {
                form.value = response.data;
                // 处理标签数据
                if (form.value.tags) {
                    form.value.items = { row: JSON.parse(form.value.tags) };
                } else {
                    form.value.items = { row: [] };
                }
                // 初始化检索参数
                if (form.value.searchMethod === 'semantic_search') {
                    Object.assign(vectorData.value, {
                        rerankingEnable: form.value.rerankingEnable,
                        rerankingModelName: form.value.rerankingModelName,
                        topK: form.value.topK,
                        scoreThresholdEnabled: form.value.scoreThresholdEnabled,
                        scoreThreshold: form.value.scoreThreshold
                    });
                } else if (form.value.searchMethod === 'full_text_search') {
                    Object.assign(fullTextData.value, {
                        rerankingEnable: form.value.rerankingEnable,
                        rerankingModelName: form.value.rerankingModelName,
                        topK: form.value.topK,
                        scoreThresholdEnabled: form.value.scoreThresholdEnabled,
                        scoreThreshold: form.value.scoreThreshold
                    });
                } else if (form.value.searchMethod === 'hybrid_search') {
                    Object.assign(mixData.value, {
                        rerankingEnable: form.value.rerankingEnable,
                        rerankingModelName: form.value.rerankingModelName,
                        topK: form.value.topK,
                        scoreThresholdEnabled: form.value.scoreThresholdEnabled,
                        scoreThreshold: form.value.scoreThreshold,
                        keywordWeight: form.value.keywordWeight,
                        vectorWeight: form.value.vectorWeight,
                        rerankingMode: form.value.rerankingMode
                    });
                }
                if (form.value.indexingTechnique === 'high_quality') {
                    isDisabled.value = true;
                }
            });
        }
    }

    // 提交表单
    function submitForm() {
        // 同步检索参数到表单
        if (form.value.searchMethod === 'semantic_search') {
            form.value.rerankingEnable = vectorData.value.rerankingEnable;
            form.value.rerankingModelName = vectorData.value.rerankingModelName;
            form.value.topK = vectorData.value.topK;
            form.value.scoreThresholdEnabled = vectorData.value.scoreThresholdEnabled;
            form.value.scoreThreshold = vectorData.value.scoreThreshold;
        } else if (form.value.searchMethod === 'full_text_search') {
            form.value.rerankingEnable = fullTextData.value.rerankingEnable;
            form.value.rerankingModelName = fullTextData.value.rerankingModelName;
            form.value.topK = fullTextData.value.topK;
            form.value.scoreThresholdEnabled = fullTextData.value.scoreThresholdEnabled;
            form.value.scoreThreshold = fullTextData.value.scoreThreshold;
        } else if (form.value.searchMethod === 'hybrid_search') {
            form.value.rerankingEnable = mixData.value.rerankingEnable;
            form.value.rerankingModelName = mixData.value.rerankingModelName;
            form.value.topK = mixData.value.topK;
            form.value.scoreThresholdEnabled = mixData.value.scoreThresholdEnabled;
            form.value.scoreThreshold = mixData.value.scoreThreshold;
            form.value.keywordWeight = mixData.value.keywordWeight;
            form.value.vectorWeight = mixData.value.vectorWeight;
            form.value.rerankingMode = mixData.value.rerankingMode;
        }
        const matchedItem = embeddingModel.value.find((item) =>
            item.models.some((modelObj) => modelObj.model === form.value.embeddingModel)
        );
        form.value.rerankingProviderName = matchedItem ? matchedItem.provider : null;
        // 表单验证与提交
        proxy.$refs['knowledgeBaseRef'].validate((valid) => {
            if (valid) {
                // 区分修改和新增场景
                if (form.value.id) {
                    // 修改场景：已有ID，先更新基础信息，再更新权限
                    updateKnowledgeBase(form.value).then(() => {
                        updateKnowledgeBaseRole({
                            knowledgeId: form.value.id,
                            roleIds: roleIds.value
                        }).then(() => {
                            proxy.$modal.msgSuccess('保存成功');
                        });
                    });
                } else {
                    // 新增场景：先新增知识库，获取ID后再绑定权限
                    addKnowledgeBase(form.value).then((response) => {
                        const newKnowledgeId = response.data;
                        if (newKnowledgeId) {
                            updateKnowledgeBaseRole({
                                knowledgeId: newKnowledgeId,
                                roleIds: roleIds.value
                            }).then(() => {
                                proxy.$modal.msgSuccess('新增成功');
                                const obj = { path: '/kmc/knowledgeBase' };
                                proxy.$tab.closeOpenPage(obj).then(() => {
                                    proxy.$tab.refreshPage();
                                });
                            });
                        } else {
                            proxy.$modal.msgError('新增失败，未获取到知识库ID');
                        }
                    });
                }
            }
        });
    }

    // 权限相关
    function handleDataScope(id) {
        roleLoading.value = true;
        getRole(id).then((response) => {
            roleLoading.value = false;
            roleList.value = response.data.roleList;
            const selectedRoleIds =
                id === 0 ? [] : response.data.knowledgeRoleList.map((item) => item.roleId);
            roleIds.value = selectedRoleIds.join(',');
            nextTick(() => {
                roleList.value.forEach((item) => {
                    if (selectedRoleIds.includes(item.roleId)) {
                        // roleTableRef.value.toggleRowSelection(item, true);
                    } else {
                        // roleTableRef.value.toggleRowSelection(item, false);
                    }
                });
            });
        });
    }

    function handleSelectionChange(selection) {
        roleIds.value = selection.map((item) => item.roleId).join(',');
    }

    // 删除操作
    function handleDelete() {
        const _ids = kbid;
        proxy.$modal
            .confirm(`是否确认删除知识库编号为"${_ids}"的数据项？`)
            .then(() => delKnowledgeBase(_ids))
            .then(() => {
                proxy.$modal.msgSuccess('删除成功');
                router.push({ path: '/kmc/knowledgeBase' });
            })
            .catch(() => {});
    }

    // 返回
    function back() {
        const obj = { path: '/kmc/knowledgeBase' };
        proxy.$tab.closeOpenPage(obj);
    }

    // 初始化模型数据
    function init() {
        getRerank().then((response) => {
            rerankingModel.value = response.data;
            if (rerankingModel.value.length) {
                const defaultModel = rerankingModel.value[0].models[0].model;
                vectorData.value.rerankingModelName = defaultModel;
                fullTextData.value.rerankingModelName = defaultModel;
                mixData.value.rerankingModelName = defaultModel;
                vectorData.value.rerankingEnable = false;
                fullTextData.value.rerankingEnable = false;
                mixData.value.rerankingEnable = true;
            }
        });
        getTextEmbedding().then((response) => {
            embeddingModel.value = response.data;
        });
    }

    // 初始化
    init();
</script>

<style scoped lang="scss">
    // 基础样式对齐目标页面
    :deep(.el-input-number .el-input__inner) {
        text-align: center;
    }
    :deep(.el-slider) {
        margin-top: var(--qt-space-2);
    }
    :deep(.space-between .el-form-item__content) {
        justify-content: space-between;
    }
    :deep(.el-tag) {
        margin-right: 7px;
    }
    :deep(.el-divider__text.is-left) {
        color: #4b7eed;
    }

    // 全局容器样式
    .app-container {
        .pagecont-top {
            padding: 15px;
            height: 100%;
            // 顶部标题栏样式
            .pagecont-top-title {
                display: flex;
                justify-content: space-between;
                align-items: center;
                margin-bottom: 11px;

                .header-text {
                    display: flex;
                    align-items: center;
                    margin-bottom: 3px;
                    margin: 10px 0;

                    .header-left {
                        display: flex;
                        align-items: center;
                        .blue-bar {
                            background-color: var(--qt-title-marker-color);
                            width: var(--qt-title-marker-width);
                            height: var(--qt-title-marker-height);
                            margin-right: 10px;
                            border-radius: var(--qt-title-marker-radius);
                        }
                    }
                }
                .current-image {
                    display: inline-block;
                }
                .act {
                    display: none;
                }

                .el-button {
                    img {
                        margin-right: 6px;
                        width: 12px;
                        height: 12px;
                    }
                    height: 28px;
                    width: 80px;
                    font-size: 12px !important;

                    &:hover {
                        .act {
                            display: inline-block;
                        }
                        .current-image {
                            display: none;
                        }
                    }
                }
            }
        }
    }

    // 表格样式（对齐目标页面）
    .table-role {
        margin: 15px 0;
        border: 1px solid #e5e7eb;
        border-radius: var(--qt-radius-medium);
        overflow: hidden;

        :deep(.el-table) {
            border: none;
            .el-table__header-wrapper {
                background-color: #f9fafb;
                th {
                    background: transparent;
                    border-bottom: 1px solid #e5e7eb;
                    font-weight: var(--qt-font-weight-medium);
                    color: var(--qt-element-fixed-table-header-text);
                }
            }
            .el-table__body-wrapper {
                tr {
                    &:hover > td {
                        background-color: #f9fafb;
                    }
                }
                td {
                    border-bottom: 1px solid #f1f5f9;
                }
            }
        }
    }

    // 底部按钮样式（与目标页面一致）
    .dialog-footer {
        display: flex;
        justify-content: flex-end;

        .el-button {
            img {
                margin-right: 6px;
                width: 11px;
                height: 11px;
            }
            height: 28px;
            width: 80px;
            font-size: 12px !important;
        }
    }

    .flex {
        display: flex;
    }

    // 基础下划线样式（通用）
    .underline-base {
        border-bottom: 2px solid #f4f4f4;
        margin-bottom: 13px; // 通用下间距
    }

    // 新增场景样式
    .underline-add {
        border-bottom: 2px solid #f4f4f4;
        margin-top: 210px; // 新增的上间距
    }

    // 修改场景样式
    .underline-edit {
        border-bottom: 2px solid #f4f4f4;
        margin-top: 166px; // 修改的上间距
    }

    // 索引方式样式（对齐目标页面风格）
    .indexing-container {
        display: flex;
        gap: 15px;
        width: 100%;
    }
    .indexing-item {
        flex: 1;
        padding: 15px;
        border-radius: var(--qt-radius-medium);
        border: 1px solid #e5e7eb;
        cursor: pointer;
        transition: all 0.2s ease;
        background: #f9fafb;

        &.act {
            background-color: #f0f7ff;
            border-color: var(--qt-primary);
            .indexing-title {
                color: var(--qt-primary);
                font-weight: var(--qt-font-weight-medium);
            }
        }
        &.disabled {
            opacity: 0.6;
            cursor: not-allowed;
        }
    }
    .indexing-title {
        display: flex;
        align-items: center;
        margin-bottom: var(--qt-space-2);
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);

        .icon {
            margin-right: var(--qt-space-2);
            font-size: 18px;
            color: #666;
        }
        img {
            width: 18px;
            height: 18px;
            margin-right: var(--qt-space-2);
        }
    }
    .indexing-desc {
        margin: 0;
        font-size: 12px;
        color: #666;
        line-height: 1.5;
    }
    .recommend-tag {
        margin-left: auto;
        height: 20px;
        line-height: 20px;
        padding: 0 6px;
        font-size: 12px;
    }

    // 检索设置样式（统一风格）
    .search-container {
        display: flex;
        flex-wrap: wrap;
        gap: 15px;
        width: 100%;
        padding: 10px 0;
    }
    .search-item {
        flex: 1;
        min-width: 280px;
        padding: 15px;
        border-radius: var(--qt-radius-medium);
        border: 1px solid #e5e7eb;
        cursor: pointer;
        transition: all 0.2s ease;
        background: #f9fafb;

        &.act {
            background-color: #f0f7ff;
            border-color: var(--qt-primary);
            .search-title {
                color: var(--qt-primary);
                font-weight: var(--qt-font-weight-medium);
            }
        }
    }
    .search-title {
        display: flex;
        align-items: center;
        margin-bottom: 10px;
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);

        .icon {
            margin-right: var(--qt-space-2);
            font-size: 18px;
        }
        img {
            width: 18px;
            height: 18px;
            margin-right: var(--qt-space-2);
        }
    }
    .search-recommend {
        display: flex;
        align-items: center;
        width: 100%;
    }
    .search-desc {
        margin: 0 0 15px 0;
        font-size: 12px;
        color: #666;
        line-height: 1.5;
    }
    .search-options {
        margin-top: 10px;
    }

    // 表单项样式统一
    .form-item-inline {
        display: flex;
        align-items: center;
        margin-bottom: var(--qt-space-3);
        :deep(.el-form-item__label) {
            display: none;
        }
        :deep(.el-form-item__content) {
            width: 100%;
        }
    }
    .form-item-full {
        margin-bottom: var(--qt-space-3);
        :deep(.el-form-item__label) {
            display: none;
        }
        :deep(.el-form-item__content) {
            width: 100%;
        }
    }
    .option-label {
        font-size: 12px;
        color: #666;
        margin-right: 10px;
        white-space: nowrap;
    }

    // 检索配置项样式
    .search-config {
        margin-top: 15px;
        border-top: 1px dashed #e5e7eb;
        padding-top: 15px;
    }
    .config-item {
        margin-bottom: 15px;
    }
    .config-label {
        display: flex;
        align-items: center;
        margin-bottom: var(--qt-space-2);
        font-size: 12px;
        color: #666;

        .icon-question {
            width: 14px;
            height: 14px;
            margin-left: 5px;
        }
    }
    .config-content {
        display: flex;
        align-items: center;
        gap: 15px;
    }
    .input-number {
        width: 120px !important;
    }
    .slider {
        flex: 1;
        :deep(.el-slider__runway) {
            height: 6px;
        }
        :deep(.el-slider__button) {
            width: 14px;
            height: 14px;
        }
    }
    .switch-right {
        margin-left: auto;
    }

    // 混合检索模式选择样式
    .mode-selector {
        display: flex;
        gap: 10px;
        width: 100%;
    }
    .mode-item {
        flex: 1;
        display: flex;
        align-items: flex-start;
        gap: 10px;
        padding: 10px;
        border: 1px solid #e5e7eb;
        border-radius: var(--qt-radius-medium);
        cursor: pointer;
        transition: all 0.2s ease;
        flex-direction: column;
        .img-title-radio {
            display: flex;
            margin-bottom: -10px;
            width: 100%;
            .text-radio {
                display: flex;
                justify-content: space-between;
                flex: 1;
            }
        }

        &.act {
            border-color: var(--qt-primary);
            background-color: #f0f7ff;
        }
    }
    .mode-icon {
        width: 24px;
        height: 24px;
        margin-top: 7px;
        margin-right: 15px;
    }
    .mode-text {
        flex: 1;
    }
    .mode-title {
        font-size: 13px;
        color: var(--qt-primary);
        margin-bottom: 5px;
        //margin-right: 60px;
    }
    .mode-desc {
        font-size: 12px;
        color: #666;
        line-height: 1.7;
        margin-left: 40px;
        margin-top: -5px;
        padding-right: var(--qt-space-5);
    }

    // 权重配置样式
    .weight-config {
        width: 100%;
        padding: 10px;
        background: var(--qt-surface-background);
        border: 1px solid #e5e7eb;
        border-radius: var(--qt-radius-medium);
    }
    .weight-slider {
        width: 100%;
        margin-bottom: var(--qt-space-2);
    }
    .weight-desc {
        display: flex;
        justify-content: space-between;
        font-size: 12px;
        color: #666;
    }
    .keyword-weight {
        color: var(--qt-primary);
    }

    // 单选按钮样式统一（对齐目标页面）
    :deep(.el-radio-group) {
        display: flex;
        gap: 15px;
        margin-top: 5px;

        .el-radio {
            display: flex;
            align-items: center;
            gap: 5px;
            font-size: 13px;

            .el-radio__input.is-checked .el-radio__inner {
                border-color: var(--qt-primary);
                background-color: var(--qt-primary);
            }
            .el-radio__input.is-checked + .el-radio__label {
                color: var(--qt-primary);
            }
        }
    }

    // 下拉选择框样式统一
    :deep(.el-select) {
        width: 100%;
        .el-input__inner {
            height: var(--qt-control-height);
            line-height: var(--qt-control-height);
            font-size: 13px;
        }
    }

    //:deep(.el-radio__label) {
    //  display: none !important;
    //}

    :deep(.el-form-item__label) {
        margin-right: var(--qt-space-5); // 自定义右边距（默认一般是 8px/10px）
    }

    //// 穿透修改 el-form-item__label-wrap 的 margin
    //:deep(.name-form-item .el-form-item__label-wrap) {
    //  // 示例1：重置所有 margin（清除默认间距）
    //  margin-left: 20px !important;
    //  margin-right: 16px !important;
    //}
    //
    :deep(.name-form-item .el-form-item__label) {
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);
        font-family: PingFangSC-Regular-;
    }
    //
    //:deep(.image-form-item .el-form-item__label-wrap) {
    //  // 示例1：重置所有 margin（清除默认间距）
    //  margin-left: 30px !important;
    //  margin-right: 1px !important;
    //}
    //
    :deep(.image-form-item .el-form-item__label) {
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);
        font-family: PingFangSC-Regular-;
    }
    //
    //:deep(.tag-form-item .el-form-item__label-wrap) {
    //  // 示例1：重置所有 margin（清除默认间距）
    //  margin-left: 30px !important;
    //  margin-right: 15px !important;
    //}
    //
    :deep(.tag-form-item .el-form-item__label) {
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);
        font-family: PingFangSC-Regular-;
    }
    //
    //
    //:deep(.status-form-item .el-form-item__label-wrap) {
    //  // 示例1：重置所有 margin（清除默认间距）
    //  margin-left: 20px !important;
    //  margin-right: 15px !important;
    //
    //}
    //
    :deep(.status-form-item .el-form-item__label) {
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);
        font-family: PingFangSC-Regular-;
    }
    //
    //
    //:deep(.desc-form-item .el-form-item__label-wrap) {
    //  // 示例1：重置所有 margin（清除默认间距）
    //  margin-left: 30px !important;
    //  margin-right: 15px !important;
    //}
    //
    :deep(.desc-form-item .el-form-item__label) {
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);
        font-family: PingFangSC-Regular-;
    }
    //
    //:deep(.index-form-item .el-form-item__label-wrap) {
    //  // 示例1：重置所有 margin（清除默认间距）
    //  margin-left: 20px !important;
    //
    //  margin-right: -13px !important;
    //}
    :deep(.index-form-item .el-form-item__label) {
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);
        font-family: PingFangSC-Regular-;
    }
    //
    //:deep(.emdedding-form-item .el-form-item__label-wrap) {
    //  // 示例1：重置所有 margin（清除默认间距）
    //  margin-left: 20px !important;
    //}
    //
    :deep(.emdedding-form .el-form-item__label) {
        color: var(--qt-text-primary);
        font-size: var(--qt-font-size-base);
        font-family: PingFangSC-Regular-;
    }
</style>

<style scoped>
.form-item-layout {
  display: flex;
  align-items: center;
}
</style>
