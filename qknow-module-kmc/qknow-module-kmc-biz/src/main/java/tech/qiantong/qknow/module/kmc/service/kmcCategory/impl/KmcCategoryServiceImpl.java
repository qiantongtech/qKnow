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

package tech.qiantong.qknow.module.kmc.service.kmcCategory.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.exception.ServiceException;
import tech.qiantong.qknow.common.utils.StringUtils;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.common.utils.spring.SpringUtils;
import tech.qiantong.qknow.module.kmc.controller.admin.kmcCategory.vo.KmcCategoryPageReqVO;
import tech.qiantong.qknow.module.kmc.controller.admin.kmcCategory.vo.KmcCategoryRespVO;
import tech.qiantong.qknow.module.kmc.controller.admin.kmcCategory.vo.KmcCategorySaveReqVO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.kmcCategory.KmcCategoryDO;
import tech.qiantong.qknow.module.kmc.dal.mapper.kmcCategory.KmcCategoryMapper;
import tech.qiantong.qknow.module.kmc.domain.TreeSelects;
import tech.qiantong.qknow.module.kmc.service.kmcCategory.IKmcCategoryService;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识分类Service业务层处理
 *
 * @author qknow
 * @date 2025-02-13
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class KmcCategoryServiceImpl extends ServiceImpl<KmcCategoryMapper, KmcCategoryDO> implements IKmcCategoryService {
    @Resource
    private KmcCategoryMapper kmcCategoryMapper;

    @Override
    public PageResult<KmcCategoryDO> getKmcCategoryPage(KmcCategoryPageReqVO pageReqVO) {
        return kmcCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createKmcCategory(KmcCategorySaveReqVO createReqVO) {
        //判断祖级列表字段是否为空串
        if (StringUtils.isEmpty(createReqVO.getAncestors())) {
            createReqVO.setAncestors(String.valueOf(createReqVO.getParentId()));
        }
        //获取到父级id的详细数据
        KmcCategoryDO categoryById = kmcCategoryMapper.selectKmcCategoryById(createReqVO.getParentId());
        //如果不为空，拼接已有的祖级列表字段 +  传入的父级id
        if (categoryById != null) {
            createReqVO.setAncestors(categoryById.getAncestors() + "," + createReqVO.getParentId());
        }
        //插入知识分类
        KmcCategoryDO createObj = BeanUtils.toBean(createReqVO, KmcCategoryDO.class);
        kmcCategoryMapper.insert(createObj);
        return createObj.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateKmcCategory(KmcCategorySaveReqVO updateReqVO) {
        // 获取当前要更新的分类原始数据
        KmcCategoryDO originalCategory = kmcCategoryMapper.selectById(updateReqVO.getId());
        if (originalCategory == null) {
            throw new ServiceException("要更新的知识分类不存在");
        }

        //获取到父级id的详细数据
        KmcCategoryDO categoryById = kmcCategoryMapper.selectKmcCategoryById(updateReqVO.getParentId());
        //如果不为空，拼接已有的祖级列表字段 +  传入的父级id
        if (categoryById != null) {
            updateReqVO.setAncestors(categoryById.getAncestors() + "," + updateReqVO.getParentId());
        }
        // 更新知识分类
        KmcCategoryDO updateObj = BeanUtils.toBean(updateReqVO, KmcCategoryDO.class);

        // 检查knowledgeBaseId是否发生变化，如果变化则需要更新所有子分类
        if (originalCategory.getKnowledgeBaseId() != null &&
                !originalCategory.getKnowledgeBaseId().equals(updateObj.getKnowledgeBaseId())) {
            updateChildrenKnowledgeBaseId(updateReqVO.getId(), updateObj.getKnowledgeBaseId());
        }

        return kmcCategoryMapper.updateById(updateObj);
    }


    /**
     * 更新指定分类的所有子分类的knowledgeBaseId
     * @param parentId 父分类ID
     * @param knowledgeBaseId 新的知识库ID
     */
    private void updateChildrenKnowledgeBaseId(Long parentId, Long knowledgeBaseId) {
        // 获取所有子分类
        List<KmcCategoryDO> children = kmcCategoryMapper.selectChildrenCategoryById(parentId);
        if (StringUtils.isNotEmpty(children)) {
            for (KmcCategoryDO child : children) {
                child.setKnowledgeBaseId(knowledgeBaseId);
            }
            kmcCategoryMapper.updateBatch(children);
        }
    }
    @Override
    public int removeKmcCategory(Collection<Long> idList) {
        // 批量删除知识分类
        return kmcCategoryMapper.deleteBatchIds(idList);
    }

    @Override
    public KmcCategoryDO getKmcCategoryById(Long id) {
        return kmcCategoryMapper.selectById(id);
    }

    @Override
    public List<KmcCategoryDO> getKmcCategoryList() {
        return kmcCategoryMapper.selectList();
    }

    @Override
    public Map<Long, KmcCategoryDO> getKmcCategoryMap() {
        List<KmcCategoryDO> kmcCategoryList = kmcCategoryMapper.selectList();
        return kmcCategoryList.stream()
                .collect(Collectors.toMap(
                        KmcCategoryDO::getId,
                        kmcCategoryDO -> kmcCategoryDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入知识分类数据
     *
     * @param importExcelList 知识分类数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importKmcCategory(List<KmcCategoryRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (KmcCategoryRespVO respVO : importExcelList) {
            try {
                KmcCategoryDO kmcCategoryDO = BeanUtils.toBean(respVO, KmcCategoryDO.class);
                Long kmcCategoryId = respVO.getId();
                if (isUpdateSupport) {
                    if (kmcCategoryId != null) {
                        KmcCategoryDO existingKmcCategory = kmcCategoryMapper.selectById(kmcCategoryId);
                        if (existingKmcCategory != null) {
                            kmcCategoryMapper.updateById(kmcCategoryDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + kmcCategoryId + " 的知识分类记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + kmcCategoryId + " 的知识分类记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<KmcCategoryDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", kmcCategoryId);
                    KmcCategoryDO existingKmcCategory = kmcCategoryMapper.selectOne(queryWrapper);
                    if (existingKmcCategory == null) {
                        kmcCategoryMapper.insert(kmcCategoryDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + kmcCategoryId + " 的知识分类记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + kmcCategoryId + " 的知识分类记录已存在。");
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            resultMsg.append("很抱歉，导入失败！共 ").append(failureNum).append(" 条数据格式不正确，错误如下：");
            resultMsg.append("<br/>").append(String.join("<br/>", failureMessages));
            throw new ServiceException(resultMsg.toString());
        } else {
            resultMsg.append("恭喜您，数据已全部导入成功！共 ").append(successNum).append(" 条。");
        }
        return resultMsg.toString();
    }

    @Override
    public List<KmcCategoryDO> getKmcCategoryAllList(KmcCategoryDO kmcCategoryDO) {
        KmcCategoryDO dictType = BeanUtils.toBean(kmcCategoryDO, KmcCategoryDO.class);
        return kmcCategoryMapper.getKmcCategoryAllList(dictType);
    }

    @Override
    public List<TreeSelects> selectCategoryTreeList(KmcCategoryDO kmcCategoryDO) {
        kmcCategoryDO.setDelFlag(false);
        List<KmcCategoryDO> list = SpringUtils.getAopProxy(this).getKmcCategoryAllList(kmcCategoryDO);
        return buildKmcCategoryTreeSelect(list);
    }

    @Override
    public List<TreeSelects> buildKmcCategoryTreeSelect(List<KmcCategoryDO> kmcCategoryResp)
    {
        List<KmcCategoryDO> KmcCategoryTrees = buildKmcCategoryTree(kmcCategoryResp);
        return KmcCategoryTrees.stream().map(TreeSelects::new).collect(Collectors.toList());
    }

    public List<KmcCategoryDO> buildKmcCategoryTree(List<KmcCategoryDO> KmcCategorys)
    {
        List<KmcCategoryDO> returnList = new ArrayList<KmcCategoryDO>();
        List<Long> tempList = KmcCategorys.stream().map(KmcCategoryDO::getId).collect(Collectors.toList());
        for (KmcCategoryDO type : KmcCategorys)
        {
            // 如果是顶级节点, 遍历该父节点的所有子节点
            if (!tempList.contains(type.getParentId()))
            {
                recursionFn(KmcCategorys, type);
                returnList.add(type);
            }
        }
        if (returnList.isEmpty())
        {
            returnList = KmcCategorys;
        }
        return returnList;
    }

    private void recursionFn(List<KmcCategoryDO> list, KmcCategoryDO t)
    {
        // 得到子节点列表
        List<KmcCategoryDO> childList = getChildList(list, t);
        t.setChildren(childList);
        for (KmcCategoryDO tChild : childList)
        {
            if (hasChild(list, tChild))
            {
                recursionFn(list, tChild);
            }
        }
    }

    private List<KmcCategoryDO> getChildList(List<KmcCategoryDO> list, KmcCategoryDO t)
    {
        List<KmcCategoryDO> tlist = new ArrayList<KmcCategoryDO>();
        Iterator<KmcCategoryDO> it = list.iterator();
        while (it.hasNext())
        {
            KmcCategoryDO n = (KmcCategoryDO) it.next();
            if (StringUtils.isNotNull(n.getParentId()) && n.getParentId().longValue() == t.getId().longValue())
            {
                tlist.add(n);
            }
        }
        return tlist;
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<KmcCategoryDO> list, KmcCategoryDO t)
    {
        return getChildList(list, t).size() > 0;
    }

}
