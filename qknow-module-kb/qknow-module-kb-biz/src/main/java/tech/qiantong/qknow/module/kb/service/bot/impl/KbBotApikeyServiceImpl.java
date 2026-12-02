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

package tech.qiantong.qknow.module.kb.service.bot.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qknow.common.core.domain.model.LoginUser;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotApikeyPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.bot.vo.KbBotApikeySaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.bot.KbBotApikeyDO;
import tech.qiantong.qknow.module.kb.dal.mapper.bot.KbBotApikeyMapper;
import tech.qiantong.qknow.module.kb.service.bot.IKbBotApikeyService;

import java.util.Collection;
import java.util.UUID;

/**
 * bot访问密钥Service业务层处理
 *
 * @author qknow
 * @date 2026-04-24
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class KbBotApikeyServiceImpl extends ServiceImpl<KbBotApikeyMapper, KbBotApikeyDO> implements IKbBotApikeyService {
    @Resource
    private KbBotApikeyMapper kbBotApikeyMapper;

    private static final String API_KEY_FORMAT = "bot-{}";

    @Override
    public PageResult<KbBotApikeyDO> getKbBotApikeyPage(KbBotApikeyPageReqVO pageReqVO) {
        return kbBotApikeyMapper.selectPage(pageReqVO);
    }

    @Override
    public int removeKbBotApikey(Collection<Long> idList) {
        // 批量删除bot访问密钥
        return kbBotApikeyMapper.deleteByIds(idList);
    }

    /**
     * 生成bot访问密钥
     *
     * @param kbBotApikey bot访问密钥信息
     * @param currentUser 当前用户
     * @return 生成的bot访问密钥
     */
    @Override
    public Boolean generate(KbBotApikeySaveReqVO kbBotApikey, LoginUser currentUser) {
        KbBotApikeyDO kbBotApikeyDO = BeanUtils.toBean(kbBotApikey, KbBotApikeyDO.class);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        kbBotApikeyDO.setApiKey(StrUtil.format(API_KEY_FORMAT,uuid));
        return baseMapper.insert(kbBotApikeyDO) > 0;
    }

}
