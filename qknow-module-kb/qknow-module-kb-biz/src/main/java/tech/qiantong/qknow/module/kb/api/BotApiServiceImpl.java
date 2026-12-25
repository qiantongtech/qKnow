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

package tech.qiantong.qknow.module.kb.api;

import com.alibaba.fastjson2.JSONObject;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import tech.qiantong.qknow.common.core.domain.CommonResult;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kb.api.flow.dto.KbRuntimeRespDTO;
import tech.qiantong.qknow.module.kb.api.flow.service.IBotApiService;
import tech.qiantong.qknow.module.kb.controller.admin.flow.vo.KbFlowVO;
import tech.qiantong.qknow.module.kb.controller.admin.runtime.vo.KbRuntimeRespVO;
import tech.qiantong.qknow.module.kb.service.flow.IKbFlowService;
import org.springframework.ai.chat.messages.Message;

import java.util.List;
import java.util.Map;

@Service
public class BotApiServiceImpl implements IBotApiService {

    @Resource
    private IKbFlowService flowService;

    /**
     * 执行工作流
     *
     * @param botId       botId
     * @param workspaceId workspaceId
     * @param paramMap    参数map
     * @return 工作流执行结果
     */
    @Override
    public KbRuntimeRespDTO executeFlow(Long botId, Long workspaceId, Map<String, String> paramMap) {
        return executeFlow(botId, workspaceId, paramMap, null, null);
    }

    @Override
    public KbRuntimeRespDTO executeFlow(Long botId, Long workspaceId, Map<String, String> paramMap,
                                      Long creatorId, String createBy) {
        KbFlowVO kbFlowVO = new KbFlowVO();
        kbFlowVO.setBotId(botId);
        kbFlowVO.setWorkspaceId(workspaceId);
        JSONObject input = JSONObject.from(paramMap);
        KbRuntimeRespVO kbRuntimeRespVO = flowService.executeFlow(kbFlowVO, input, creatorId, createBy);
        return BeanUtils.toBean(kbRuntimeRespVO, KbRuntimeRespDTO.class);
    }

    /**
     * 流式执行工作流
     *
     * @param botId       botId
     * @param workspaceId workspaceId
     * @param paramMap    参数map
     * @return 执行结果
     */
    @Override
    public Flux<CommonResult<String>> executeFlowStream(Long botId, Long workspaceId, Map<String, String> paramMap) {
        KbFlowVO kbFlowVO = new KbFlowVO();
        kbFlowVO.setBotId(botId);
        kbFlowVO.setWorkspaceId(workspaceId);
        JSONObject input = JSONObject.from(paramMap);
        return flowService.executeFlowStream(kbFlowVO, input);
    }

    /**
     * 流式执行工作流
     *
     * @param botId       botId
     * @param workspaceId workspaceId
     * @param paramMap    参数map
     * @return 执行结果
     */
    @Override
    public Flux<CommonResult<String>> executeChatFlow(Long botId,
                                                      Long workspaceId,
                                                      Map<String, String> paramMap,
                                                      List<Message> messageList) {
        KbFlowVO kbFlowVO = new KbFlowVO();
        kbFlowVO.setBotId(botId);
        kbFlowVO.setWorkspaceId(workspaceId);
        JSONObject input = JSONObject.from(paramMap);
        return flowService.executeChatFlow(kbFlowVO, input, messageList);
    }
}
