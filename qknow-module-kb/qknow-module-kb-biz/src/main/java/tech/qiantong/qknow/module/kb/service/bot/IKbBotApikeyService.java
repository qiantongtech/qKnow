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
import tech.qiantong.qknow.common.core.domain.model.LoginUser;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotApikeyPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotApikeySaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.bot.KbBotApikeyDO;

import java.util.Collection;

/**
 * bot访问密钥Service接口
 *
 * @author qknow
 * @date 2026-04-24
 */
public interface IKbBotApikeyService extends IService<KbBotApikeyDO> {

    /**
     * 获得bot访问密钥分页列表
     *
     * @param pageReqVO 分页请求
     * @return bot访问密钥分页列表
     */
    PageResult<KbBotApikeyDO> getKbBotApikeyPage(KbBotApikeyPageReqVO pageReqVO);

    /**
     * 删除bot访问密钥
     *
     * @param idList bot访问密钥编号
     */
    int removeKbBotApikey(Collection<Long> idList);

    /**
     * 生成bot访问密钥
     *
     * @param kbBotApikey bot访问密钥信息
     * @param currentUser 当前用户
     * @return 生成的bot访问密钥
     */
    Boolean generate(KbBotApikeySaveReqVO kbBotApikey, LoginUser currentUser);
}
