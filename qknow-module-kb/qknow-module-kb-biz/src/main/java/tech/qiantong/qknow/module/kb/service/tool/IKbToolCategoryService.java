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

package tech.qiantong.qknow.module.kb.service.tool;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qknow.module.kb.controller.admin.tool.vo.KbToolCategorySaveReqVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.tool.KbToolCategoryDO;
import tech.qiantong.qknow.module.kb.domain.TreeSelectsTool;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 知识分类Service接口
 *
 * @author qknow
 * @date 2025-02-13
 */
public interface IKbToolCategoryService extends IService<KbToolCategoryDO> {

    /**
     * 创建知识分类
     *
     * @param createReqVO 知识分类信息
     * @return 知识分类编号
     */
    Long createToolCategory(KbToolCategorySaveReqVO createReqVO);

    /**
     * 更新知识分类
     *
     * @param updateReqVO 知识分类信息
     */
    int updateToolCategory(KbToolCategorySaveReqVO updateReqVO);

    /**
     * 删除知识分类
     *
     * @param idList 知识分类编号
     */
    int removeToolCategory(Collection<Long> idList);

    /**
     * 获得知识分类详情
     *
     * @param id 知识分类编号
     * @return 知识分类
     */
    KbToolCategoryDO getToolCategoryById(Long id);

    /**
     * 获得全部知识分类列表
     *
     * @return 知识分类列表
     */
    List<KbToolCategoryDO> getToolCategoryAllList(KbToolCategoryDO KbToolCategoryDO);

    /**
     * 获取知识分类树列表
     *
     * @return 知识分类树列表
     */
    List<TreeSelectsTool> selectCategoryTreeList(KbToolCategoryDO KbToolCategoryDO);

    /**
     * 构建工具分类树
     *
     * @param kmcCategoryDO 工具分类列表
     * @return 树列表
     */
    List<TreeSelectsTool> buildToolCategoryTreeSelect(List<KbToolCategoryDO> kmcCategoryDO);

    /**
     * 获取工具分类树列表
     *
     * @return 工具分类树列表
     */
    List<Map<String, Object>> getTreeList();

    /**
     * 获取工具分类Map
     *
     * @return 工具分类Map
     */
    Map<Long, String> getCategoryMap();
}
