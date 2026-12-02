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

package tech.qiantong.qknow.module.kb.convert.flow;

import cn.hutool.core.collection.CollUtil;
import tech.qiantong.qknow.module.kb.controller.admin.flow.vo.KbFlowVO;
import tech.qiantong.qknow.module.kb.service.flow.bo.KbFlowBO;

/**
 * bot流程节点 Convert
 *
 * @author qknow
 * @date 2026-03-18
 */
public class KbFlowConvert {

    /**
     * 转换为运行时对象
     *
     * @param flowVO 流程 vo 对象
     * @return 流程运行对象
     */
    public static KbFlowBO toFlowBO(KbFlowVO flowVO) {
        KbFlowBO result = new KbFlowBO();
        result.setBotId(flowVO.getBotId());
        result.setWorkspaceId(flowVO.getWorkspaceId());
        if (CollUtil.isNotEmpty(flowVO.getNodes())) {
            result.setNodeList(KbFlowNodeConvert.toDOList(flowVO));
        }
        if (CollUtil.isNotEmpty(flowVO.getEdges())) {
            result.setEdgeList(KbFlowEdgeConvert.toDOList(flowVO));
        }
        return result;
    }
}
