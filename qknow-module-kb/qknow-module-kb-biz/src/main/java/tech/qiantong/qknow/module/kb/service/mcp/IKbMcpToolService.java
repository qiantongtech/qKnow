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
import io.modelcontextprotocol.spec.McpSchema;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kb.controller.admin.mcp.vo.KbMcpToolPageReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.mcp.KbMcpToolDO;

/**
 * mcp 工具Service接口
 *
 * @author qknow
 * @date 2026-06-16
 */
public interface IKbMcpToolService extends IService<KbMcpToolDO> {

    /**
     * 获得mcp 工具分页列表
     *
     * @param pageReqVO 分页请求
     * @return mcp 工具分页列表
     */
    PageResult<KbMcpToolDO> getKbMcpToolPage(KbMcpToolPageReqVO pageReqVO);

    /**
     * 获得mcp 工具详情
     *
     * @param id mcp 工具编号
     * @return mcp 工具
     */
    KbMcpToolDO getKbMcpToolById(Long id);

    /**
     * 同步工具
     *
     * @param mcpId           mcpId
     * @param listToolsResult 工具列表
     * @return Boolean
     */
    Boolean syncTool(Long mcpId, McpSchema.ListToolsResult listToolsResult);

}
