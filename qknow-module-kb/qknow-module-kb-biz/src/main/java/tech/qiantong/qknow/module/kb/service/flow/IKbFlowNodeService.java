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

package tech.qiantong.qknow.module.kb.service.flow;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qknow.module.kb.controller.admin.flow.vo.KbFlowVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.flow.KbFlowNodeDO;

import java.util.List;

/**
 * bot流程节点Service接口
 *
 * @author qknow
 * @date 2026-03-18
 */
public interface IKbFlowNodeService extends IService<KbFlowNodeDO> {

    /**
     * 根据 botId 查询流程节点
     *
     * @param botId botId
     * @return 流程节点列表
     */
    List<JSONObject> flowVOByBotId(Long botId);

    /**
     * 批量新增流程节点
     *
     * @param flowVO 流程对象
     * @return 操作是否成功
     */
    boolean submitBatch(KbFlowVO flowVO);

    /**
     * 根据 botId 删除流程节点
     *
     * @param botId botId
     */
    void removeByBotId(Long botId);

    /**
     * 根据 botId 查询流程节点
     *
     * @param botId botId
     * @return 流程节点列表
     */
    List<KbFlowNodeDO> listByBotId(Long botId);
}
