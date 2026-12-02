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

package tech.qiantong.qknow.module.kb.service.tool;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.ai.tool.ToolCallbackProvider;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kb.controller.admin.tool.vo.KbToolPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.tool.vo.KbToolSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.tool.KbToolDO;

import java.util.Collection;

/**
 * 工具管理Service接口
 *
 * @author qknow
 * @date 2026-03-19
 */
public interface IKbToolService extends IService<KbToolDO> {

    /**
     * 获得工具管理分页列表
     *
     * @param pageReqVO 分页请求
     * @return 工具管理分页列表
     */
    PageResult<KbToolDO> getKbToolPage(KbToolPageReqVO pageReqVO);

    /**
     * 创建工具管理
     *
     * @param createReqVO 工具管理信息
     * @return 工具管理编号
     */
    Long createKbTool(KbToolSaveReqVO createReqVO);

    /**
     * 更新工具管理
     *
     * @param updateReqVO 工具管理信息
     */
    int updateKbTool(KbToolSaveReqVO updateReqVO);

    /**
     * 删除工具管理
     *
     * @param idList 工具管理编号
     */
    int removeKbTool(Collection<Long> idList);

    /**
     * 获得工具管理详情
     *
     * @param id 工具管理编号
     * @return 工具管理
     */
    KbToolDO getKbToolById(Long id);

    /**
     * 获取工具回调提供者
     *
     * @param toolIds 工具ID
     * @return 工具回调提供者
     */
    ToolCallbackProvider getToolCallbackProvider(String toolIds);

    /**
     * 获取指定工作区内的工具回调提供者。
     *
     * <p>当前开源版工具服务沿用原有查询逻辑，默认忽略工作区参数，
     * 同时兼容新版 Agent 调用接口。</p>
     *
     * @param toolIds 工具 ID，多个用逗号分隔
     * @param workspaceId 工作区编号
     * @return 工具回调提供者
     */
    default ToolCallbackProvider getToolCallbackProvider(String toolIds, Long workspaceId) {
        return getToolCallbackProvider(toolIds);
    }

    /**
     * 更新工具状态
     *
     * @param kbTool 工具信息
     * @return 更新结果
     */
    Boolean updateStatus(KbToolSaveReqVO kbTool);
}
