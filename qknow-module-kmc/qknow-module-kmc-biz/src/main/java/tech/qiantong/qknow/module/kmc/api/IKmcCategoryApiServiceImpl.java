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

package tech.qiantong.qknow.module.kmc.api;

import org.springframework.stereotype.Service;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kmc.api.kmcCategory.dto.KmcCategoryRespDTO;
import tech.qiantong.qknow.module.kmc.api.service.IKmcCategoryApiService;
import tech.qiantong.qknow.module.kmc.dal.dataobject.kmcCategory.KmcCategoryDO;
import tech.qiantong.qknow.module.kmc.service.kmcCategory.IKmcCategoryService;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author zyg
 * @version 1.0.0
 * <p>
 * class description goes here
 * descritpion:
 * @date 2025/12/11 11:02
 */
@Service
public class IKmcCategoryApiServiceImpl implements IKmcCategoryApiService {
    @Resource
    private IKmcCategoryService categoryService;

    /**
     * 获取知识库文件分类列表
     */

    public List<KmcCategoryRespDTO> kmcCategoryList(){
        List<KmcCategoryDO> kmcCategoryList = categoryService.getKmcCategoryList();
        List<KmcCategoryRespDTO> dtos = BeanUtils.toBean(kmcCategoryList, KmcCategoryRespDTO.class);
        return dtos;
    }
}
