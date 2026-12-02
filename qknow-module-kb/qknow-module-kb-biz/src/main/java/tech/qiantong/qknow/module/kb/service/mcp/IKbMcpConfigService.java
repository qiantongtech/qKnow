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


package tech.qiantong.qknow.module.kb.service.mcp;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.ai.tool.ToolCallbackProvider;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kb.controller.admin.mcp.vo.KbMcpConfigPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.mcp.vo.KbMcpConfigSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.mcp.KbMcpConfigDO;

import java.util.Collection;

/**
 * mcp 配置Service接口
 *
 * @author qknow
 * @date 2026-06-16
 */
public interface IKbMcpConfigService extends IService<KbMcpConfigDO> {

    /**
     * 获得mcp 配置分页列表
     *
     * @param pageReqVO 分页请求
     * @return mcp 配置分页列表
     */
    PageResult<KbMcpConfigDO> getKbMcpConfigPage(KbMcpConfigPageReqVO pageReqVO);

    /**
     * 创建mcp 配置
     *
     * @param createReqVO mcp 配置信息
     * @return mcp 配置编号
     */
    Long createKbMcpConfig(KbMcpConfigSaveReqVO createReqVO);

    /**
     * 更新mcp 配置
     *
     * @param updateReqVO mcp 配置信息
     */
    int updateKbMcpConfig(KbMcpConfigSaveReqVO updateReqVO);

    /**
     * 删除mcp 配置
     *
     * @param idList mcp 配置编号
     */
    int removeKbMcpConfig(Collection<Long> idList);

    /**
     * 获得mcp 配置详情
     *
     * @param id mcp 配置编号
     * @return mcp 配置
     */
    KbMcpConfigDO getKbMcpConfigById(Long id);

    /**
     * 同步mcp工具列表
     *
     * @param mcpId mcpId
     * @return 操作是否成功
     */
    Boolean syncMcpTool(Long mcpId);

    /**
     * 获取mcp回调提供者(异步，流式接口使用)
     *
     * @param mcpIds mcpIds, 多个用逗号分隔
     * @return mcp回调提供者
     */
    ToolCallbackProvider getMcpAsyncCallbackProvider(String mcpIds);

    /**
     * 获取指定工作区内的 MCP 工具回调提供者。
     *
     * <p>当前开源版的 MCP 服务尚未按工作区拆分实现，默认复用原有逻辑，
     * 同时为 Agent 调用链保留工作区参数，便于后续平滑增强隔离能力。</p>
     *
     * @param mcpIds mcpIds，多个用逗号分隔
     * @param workspaceId 工作区编号
     * @return MCP 回调提供者
     */
    default ToolCallbackProvider getMcpAsyncCallbackProvider(String mcpIds, Long workspaceId) {
        return getMcpAsyncCallbackProvider(mcpIds);
    }

    /**
     * 更新mcp状态
     *
     * @param mcpId mcpId
     * @param newStatus 新状态
     * @return 操作是否成功
     */
    Boolean updateMcpStatus(Long mcpId, Integer newStatus);
}
