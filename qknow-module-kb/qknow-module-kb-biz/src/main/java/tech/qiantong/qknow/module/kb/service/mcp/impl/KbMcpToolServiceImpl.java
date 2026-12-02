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

package tech.qiantong.qknow.module.kb.service.mcp.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kb.controller.admin.mcp.vo.KbMcpToolPageReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.mcp.KbMcpToolDO;
import tech.qiantong.qknow.module.kb.dal.mapper.mcp.KbMcpToolMapper;
import tech.qiantong.qknow.module.kb.service.mcp.IKbMcpToolService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * mcp 工具Service业务层处理
 *
 * @author qknow
 * @date 2026-06-16
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class KbMcpToolServiceImpl extends ServiceImpl<KbMcpToolMapper, KbMcpToolDO> implements IKbMcpToolService {

    @Override
    public PageResult<KbMcpToolDO> getKbMcpToolPage(KbMcpToolPageReqVO pageReqVO) {
        if (Objects.isNull(pageReqVO.getMcpId())) {
            return new PageResult<>();
        }
        return baseMapper.selectPage(pageReqVO);
    }

    @Override
    public KbMcpToolDO getKbMcpToolById(Long id) {
        return baseMapper.selectById(id);
    }

    /**
     * 同步工具
     *
     * @param mcpId           mcpId
     * @param listToolsResult 工具列表
     * @return Boolean
     */
    @Override
    public Boolean syncTool(Long mcpId, McpSchema.ListToolsResult listToolsResult) {
        List<McpSchema.Tool> toolList = listToolsResult.tools();
        if (CollUtil.isEmpty(toolList)) {
            return true;
        }
        super.remove(Wrappers.<KbMcpToolDO>lambdaQuery().eq(KbMcpToolDO::getMcpId, mcpId));
        List<KbMcpToolDO> kbMcpToolDOList = new ArrayList<>(toolList.size());
        for (McpSchema.Tool tool : toolList) {
            KbMcpToolDO kbMcpToolDO = new KbMcpToolDO();
            kbMcpToolDO.setMcpId(mcpId);
            kbMcpToolDO.setName(tool.name());
            kbMcpToolDO.setDescription(tool.description());
            kbMcpToolDOList.add(kbMcpToolDO);
        }
        return super.saveBatch(kbMcpToolDOList);
    }
}
