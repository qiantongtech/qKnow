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

package tech.qiantong.qknow.module.kb.service.codeNative;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qknow.module.kb.controller.admin.codeNative.vo.KbCodeNativeSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.codeNative.KbCodeNativeDO;

import java.util.Collection;

/**
 * 白盒化开发Service接口
 *
 * @author qknow
 * @date 2026-04-09
 */
public interface IKbCodeNativeService extends IService<KbCodeNativeDO> {

    /**
     * 删除白盒化开发
     *
     * @param idList 白盒化开发编号
     */
    int removeKbCodeNative(Collection<Long> idList);

    /**
     * 获得白盒化开发详情
     *
     * @param botId 白盒化开发编号
     * @return 白盒化开发
     */
    KbCodeNativeDO getKbCodeNativeByBotId(Long botId);

    /**
     * 提交白盒化开发数据
     * @param kbCodeNative 白盒化开发数据
     * @return 操作是否成功
     */
    Boolean submit(KbCodeNativeSaveReqVO kbCodeNative);
}
