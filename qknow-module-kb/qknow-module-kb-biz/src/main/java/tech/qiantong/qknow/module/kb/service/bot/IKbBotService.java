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

package tech.qiantong.qknow.module.kb.service.bot;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.bot.KbBotDO;

import java.util.Collection;

/**
 * bot 管理Service接口
 *
 * @author qknow
 * @date 2026-03-18
 */
public interface IKbBotService extends IService<KbBotDO> {

    /**
     * 获得bot 管理分页列表
     *
     * @param pageReqVO 分页请求
     * @return bot 管理分页列表
     */
    PageResult<KbBotDO> getKbBotPage(KbBotPageReqVO pageReqVO);

    /**
     * 创建bot 管理
     *
     * @param createReqVO bot 管理信息
     * @return bot 管理编号
     */
    Long createKbBot(KbBotSaveReqVO createReqVO);

    /**
     * 更新bot 管理
     *
     * @param updateReqVO bot 管理信息
     */
    int updateKbBot(KbBotSaveReqVO updateReqVO);

    /**
     * 删除bot 管理
     *
     * @param idList bot 管理编号
     */
    int removeKbBot(Collection<Long> idList);

    /**
     * 获得bot 管理详情
     *
     * @param id bot 管理编号
     * @return bot 管理
     */
    KbBotDO getKbBotById(Long id);


    /**
     * 复制bot 管理
     *
     * @param createReqVO bot 管理信息
     * @return bot 管理编号
     */
    Long copyKbBot(KbBotSaveReqVO createReqVO);
}
