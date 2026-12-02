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

import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qknow.module.kb.controller.admin.flow.vo.KbFlowVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.flow.KbFlowEdgeDO;

import java.util.ArrayList;
import java.util.List;

/**
 * bot流程关系 Convert
 *
 * @author qknow
 * @date 2026-03-18
 */
public class KbFlowEdgeConvert {
    /**
     * JSONObject 转 KbFlowEdgeDO
     *
     * @param edgeJson edgeJson 的 json 数据
     * @return KbFlowEdgeDO
     */
    public static KbFlowEdgeDO toDO(JSONObject edgeJson) {
        KbFlowEdgeDO edge = new KbFlowEdgeDO();
        edge.setSourceNodeUuid(edgeJson.getString("source"));
        edge.setTargetNodeUuid(edgeJson.getString("target"));
        edge.setSourceHandle(edgeJson.getString("sourceHandle"));
        edge.setStyle(edgeJson.toJSONString());
        return edge;
    }

    /**
     * KbFlowVO 转 KbFlowEdgeDO 列表
     *
     * @param flowVO flowVO
     * @return KbFlowEdgeDO
     */
    public static List<KbFlowEdgeDO> toDOList(KbFlowVO flowVO) {
        List<KbFlowEdgeDO> resultList = new ArrayList<>(flowVO.getEdges().size());
        for (JSONObject edgeJson : flowVO.getEdges()) {
            KbFlowEdgeDO edge = toDO(edgeJson);
            edge.setBotId(flowVO.getBotId());
            edge.setWorkspaceId(flowVO.getWorkspaceId());
            resultList.add(edge);
        }
        return resultList;
    }
}
