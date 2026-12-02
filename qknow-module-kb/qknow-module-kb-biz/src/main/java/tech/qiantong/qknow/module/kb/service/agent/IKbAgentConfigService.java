/*
 * This file is part of qKnow.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qKnow logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qknow.tech/business/policy.html
 */

package tech.qiantong.qknow.module.kb.service.agent;

import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.baomidou.mybatisplus.extension.service.IService;
import reactor.core.publisher.Flux;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kb.controller.admin.agent.vo.*;
import tech.qiantong.qknow.module.kb.dal.dataobject.agent.KbAgentConfigDO;

import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * agent配置Service接口
 *
 * @author qknow
 * @date 2026-03-19
 */
public interface IKbAgentConfigService extends IService<KbAgentConfigDO> {

    /**
     * 获得agent配置分页列表
     *
     * @param pageReqVO 分页请求
     * @return agent配置分页列表
     */
    PageResult<KbAgentConfigDO> getKbAgentConfigPage(KbAgentConfigPageReqVO pageReqVO);

    /**
     * 创建agent配置
     *
     * @param createReqVO agent配置信息
     * @return agent配置编号
     */
    Long createKbAgentConfig(KbAgentConfigSaveReqVO createReqVO);

    /**
     * 更新agent配置
     *
     * @param updateReqVO agent配置信息
     */
    int updateKbAgentConfig(KbAgentConfigSaveReqVO updateReqVO);

    /**
     * 删除agent配置
     *
     * @param idList agent配置编号
     */
    int removeKbAgentConfig(Collection<Long> idList);

    /**
     * 获得 agent 配置详情
     *
     * @param id agent 配置编号
     * @return agent 配置
     */
    KbAgentConfigDO getKbAgentConfigById(Long id);
    
    /**
     * 根据 botId 获得 agent 配置详情
     *
     * @param botId bot 编号
     * @return agent 配置
     */
    KbAgentConfigDO getKbAgentConfigByBotId(Long botId);

    /**
     * 获得全部agent配置列表
     *
     * @return agent配置列表
     */
    List<KbAgentConfigDO> getKbAgentConfigList();

    /**
     * 获得全部agent配置 Map
     *
     * @return agent配置 Map
     */
    Map<Long, KbAgentConfigDO> getKbAgentConfigMap();


    /**
     * 导入agent配置数据
     *
     * @param importExcelList agent配置数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    String importKbAgentConfig(List<KbAgentConfigRespVO> importExcelList, boolean isUpdateSupport, String operName);

    /**
     * 运行模型配置
     *
     * @param kbAgentConfig
     * @return
     */
    public Flux<KbChatMessageSendRespVO> chatMessage(KbAgentConfigReqVO kbAgentConfig) throws GraphRunnerException;

    /**
     * 作为主 Agent 的工具执行一级子 Agent。
     */
    String executeSubAgent(Long botId, String question, Long workspaceId);
}
