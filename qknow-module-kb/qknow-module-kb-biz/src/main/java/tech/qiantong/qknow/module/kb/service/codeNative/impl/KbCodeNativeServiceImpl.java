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

package tech.qiantong.qknow.module.kb.service.codeNative.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kb.controller.admin.codeNative.vo.KbCodeNativeSaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.codeNative.KbCodeNativeDO;
import tech.qiantong.qknow.module.kb.dal.mapper.codeNative.KbCodeNativeMapper;
import tech.qiantong.qknow.module.kb.service.codeNative.IKbCodeNativeService;

import java.util.Collection;
import java.util.List;

/**
 * 白盒化开发Service业务层处理
 *
 * @author qknow
 * @date 2026-04-09
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class KbCodeNativeServiceImpl  extends ServiceImpl<KbCodeNativeMapper,KbCodeNativeDO> implements IKbCodeNativeService {

    @Override
    public int removeKbCodeNative(Collection<Long> idList) {
        // 批量删除白盒化开发
        return baseMapper.deleteByIds(idList);
    }

    @Override
    public KbCodeNativeDO getKbCodeNativeByBotId(Long botId) {
        LambdaQueryWrapper<KbCodeNativeDO> queryWrapper = Wrappers.<KbCodeNativeDO>lambdaQuery()
                .eq(KbCodeNativeDO::getBotId, botId);
        List<KbCodeNativeDO> doList = baseMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(doList)){
            return new KbCodeNativeDO();
        }
        return doList.get(0);
    }

    /**
     * 提交白盒化开发数据
     *
     * @param kbCodeNative 白盒化开发数据
     * @return 操作是否成功
     */
    @Override
    public Boolean submit(KbCodeNativeSaveReqVO kbCodeNative) {
        LambdaQueryWrapper<KbCodeNativeDO> queryWrapper = Wrappers.<KbCodeNativeDO>lambdaQuery()
                .eq(KbCodeNativeDO::getBotId, kbCodeNative.getBotId());
        List<KbCodeNativeDO> doList = baseMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(doList)){
            // 新增
            KbCodeNativeDO kbCodeNativeDO = BeanUtils.toBean(kbCodeNative, KbCodeNativeDO.class);
            return baseMapper.insert(kbCodeNativeDO) > 0;
        }
        KbCodeNativeDO kbCodeNativeDO = doList.get(0);
        kbCodeNativeDO.setCode(kbCodeNative.getCode());
        return baseMapper.updateById(kbCodeNativeDO) > 0;
    }
}
