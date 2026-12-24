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

package tech.qiantong.qknow.module.kg.service.knowledge.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qknow.common.config.AniviaConfig;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.enums.DocumentTrackEnum;
import tech.qiantong.qknow.common.exception.ServiceException;
import tech.qiantong.qknow.common.utils.StringUtils;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kg.api.knowledge.IKgKnowledgeApiService;
import tech.qiantong.qknow.module.kg.api.knowledge.dto.KgKnowledgeDocumentRespDTO;
import tech.qiantong.qknow.module.kg.controller.admin.knowledge.vo.*;
import tech.qiantong.qknow.module.kg.dal.dataobject.knowledge.KgKnowledgeCategoryDO;
import tech.qiantong.qknow.module.kg.dal.dataobject.knowledge.KgKnowledgeDocumentDO;
import tech.qiantong.qknow.module.kg.dal.dataobject.knowledge.KgKnowledgeDocumentLogDO;
import tech.qiantong.qknow.module.kg.dal.mapper.knowledge.KgKnowledgeDocumentMapper;
import tech.qiantong.qknow.module.kg.service.knowledge.IKgKnowledgeCategoryService;
import tech.qiantong.qknow.module.kg.service.knowledge.IKgKnowledgeDocumentLogService;
import tech.qiantong.qknow.module.kg.service.knowledge.IKgKnowledgeDocumentService;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;
import java.util.stream.Collectors;
/**
 * 知识文件Service业务层处理
 *
 * @author qknow
 * @date 2025-10-20
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class KgKnowledgeDocumentServiceImpl  extends ServiceImpl<KgKnowledgeDocumentMapper,KgKnowledgeDocumentDO> implements IKgKnowledgeDocumentService, IKgKnowledgeApiService {
    @Resource
    private KgKnowledgeDocumentMapper kgKnowledgeDocumentMapper;
    @Resource
    private IKgKnowledgeCategoryService kgKnowledgeCategoryService;
    @Resource
    private IKgKnowledgeDocumentLogService kgKnowledgeDocumentLogService;

    @Override
    public PageResult<KgKnowledgeDocumentDO> getKgKnowledgeDocumentPage(KgKnowledgeDocumentPageReqVO pageReqVO) {
        PageResult<KgKnowledgeDocumentDO> page = kgKnowledgeDocumentMapper.selectPage(pageReqVO);
        fillFileSizes(page.getList());
        return page;
    }

    @Override
    public Long createKgKnowledgeDocument(KgKnowledgeDocumentSaveReqVO createReqVO) {
        //KgKnowledgeDocumentDO dictType = BeanUtils.toBean(createReqVO, KgKnowledgeDocumentDO.class);
        //kgKnowledgeDocumentMapper.insert(dictType);

        String[] names = createReqVO.getName().split(",");
        String[] paths = createReqVO.getPath().split(",");
        String fileType = resolveFileType(createReqVO.getFileType(), names);
        List<KgKnowledgeDocumentDO> documentList = new ArrayList<>();
        for (int i = 0; i < paths.length; i++) {
            KgKnowledgeDocumentDO dictType = BeanUtils.toBean(createReqVO, KgKnowledgeDocumentDO.class);
            dictType.setName(names[i]);
            dictType.setPath(paths[i]);
            dictType.setFileType(fileType);
            documentList.add(dictType);
        }
        //批量添加
        boolean success =  kgKnowledgeDocumentMapper.insertBatch(documentList);
        return success ? documentList.size() : 0L;
    }

    @Override
    public int updateKgKnowledgeDocument(KgKnowledgeDocumentSaveReqVO updateReqVO) {
        // 相关校验

        String[] names = updateReqVO.getName().split(",");
        String[] paths = updateReqVO.getPath().split(",");
        String fileType = resolveFileType(updateReqVO.getFileType(), names);
        List<KgKnowledgeDocumentDO> documentList = Lists.newArrayList();
        for (int i = 0; i < paths.length; i++) {
            KgKnowledgeDocumentDO dictType = BeanUtils.toBean(updateReqVO, KgKnowledgeDocumentDO.class);
            dictType.setName(names[i]);
            dictType.setPath(paths[i]);
            dictType.setFileType(fileType);
            if (i != 0) {
                dictType.setId(null);
            }
            documentList.add(dictType);
        }
        // 第一条记录更新
        KgKnowledgeDocumentDO kgDocument = documentList.get(0);
        documentList.remove(0);

        // 其他记录作为新增
        if (!documentList.isEmpty()) {
            //批量添加
            kgKnowledgeDocumentMapper.insertBatch(documentList);
        }

        return kgKnowledgeDocumentMapper.updateById(kgDocument);
    }

    private String resolveFileType(String fileType, String[] names) {
        if ("json".equalsIgnoreCase(fileType)) {
            return "json";
        }
        for (String name : names) {
            String lowerName = name.toLowerCase(Locale.ROOT);
            if (lowerName.endsWith(".json") || lowerName.endsWith(".jsonl")) {
                return "json";
            }
        }
        return "text";
    }

    @Override
    public int removeKgKnowledgeDocument(Collection<Long> idList) {
        // 批量删除知识文件
        return kgKnowledgeDocumentMapper.deleteBatchIds(idList);
    }

    @Override
    public KgKnowledgeDocumentDO getKgKnowledgeDocumentById(Long id) {
        KgKnowledgeDocumentDO document = kgKnowledgeDocumentMapper.selectById(id);
        if (document != null) {
            fillFileSizes(List.of(document));
        }
        return document;
    }

    private void fillFileSizes(List<KgKnowledgeDocumentDO> documents) {
        if (documents.isEmpty() || StringUtils.isEmpty(AniviaConfig.getProfile())) {
            return;
        }
        Path storageRoot;
        try {
            storageRoot = Path.of(AniviaConfig.getProfile()).toRealPath();
        } catch (IOException | InvalidPathException e) {
            return;
        }
        documents.forEach(document -> document.setFileSize(getFileSize(storageRoot, document.getPath())));
    }

    private Long getFileSize(Path storageRoot, String filePath) {
        if (StringUtils.isEmpty(filePath)) {
            return null;
        }
        try {
            Path file = storageRoot.resolve(filePath.replaceFirst("^/+", "")).normalize();
            if (!file.startsWith(storageRoot)) {
                return null;
            }
            Path realFile = file.toRealPath();
            if (!realFile.startsWith(storageRoot)) {
                return null;
            }
            BasicFileAttributes attributes = Files.readAttributes(realFile, BasicFileAttributes.class);
            return attributes.isRegularFile() ? attributes.size() : null;
        } catch (IOException | InvalidPathException e) {
            return null;
        }
    }

    @Override
    public List<KgKnowledgeDocumentDO> getKgKnowledgeDocumentList() {
        return kgKnowledgeDocumentMapper.selectList();
    }

    @Override
    public Map<Long, KgKnowledgeDocumentDO> getKgKnowledgeDocumentMap() {
        List<KgKnowledgeDocumentDO> kgKnowledgeDocumentList = kgKnowledgeDocumentMapper.selectList();
        return kgKnowledgeDocumentList.stream()
                .collect(Collectors.toMap(
                        KgKnowledgeDocumentDO::getId,
                        kgKnowledgeDocumentDO -> kgKnowledgeDocumentDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public List<KgKnowledgeDocumentRespDTO> getKgDocumentListByIds(List<Long> ids){
        if (ids.isEmpty()) {
            return Lists.newArrayList();
        }
        return BeanUtils.toBean(this.listByIds(ids), KgKnowledgeDocumentRespDTO.class);
    }

    @Override
    public KgKnowledgeDocumentRespDTO getKgDocumentById(Long id) {
        return BeanUtils.toBean(this.getById(id), KgKnowledgeDocumentRespDTO.class);
    }


    /**
     * 导入知识文件数据
     *
     * @param importExcelList 知识文件数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importKgKnowledgeDocument(List<KgKnowledgeDocumentRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (KgKnowledgeDocumentRespVO respVO : importExcelList) {
                try {
                    KgKnowledgeDocumentDO kgKnowledgeDocumentDO = BeanUtils.toBean(respVO, KgKnowledgeDocumentDO.class);
                    Long kgKnowledgeDocumentId = respVO.getId();
                    if (isUpdateSupport) {
                        if (kgKnowledgeDocumentId != null) {
                            KgKnowledgeDocumentDO existingKgKnowledgeDocument = kgKnowledgeDocumentMapper.selectById(kgKnowledgeDocumentId);
                            if (existingKgKnowledgeDocument != null) {
                                kgKnowledgeDocumentMapper.updateById(kgKnowledgeDocumentDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + kgKnowledgeDocumentId + " 的知识文件记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + kgKnowledgeDocumentId + " 的知识文件记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<KgKnowledgeDocumentDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", kgKnowledgeDocumentId);
                        KgKnowledgeDocumentDO existingKgKnowledgeDocument = kgKnowledgeDocumentMapper.selectOne(queryWrapper);
                        if (existingKgKnowledgeDocument == null) {
                            kgKnowledgeDocumentMapper.insert(kgKnowledgeDocumentDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + kgKnowledgeDocumentId + " 的知识文件记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + kgKnowledgeDocumentId + " 的知识文件记录已存在。");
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
    public List<Map<String, Object>> getFileTypes() {
        // 1. 获取所有未删除的分类数据
        KgKnowledgeCategoryReqVO kgCategoryReq = new KgKnowledgeCategoryReqVO();
        List<KgKnowledgeCategoryDO> allCategories = kgKnowledgeCategoryService.getKgKnowledgeCategoryList(kgCategoryReq);

        // 2. 获取文档统计信息（按分类名称分组计数）
        List<Map<String, Object>> docStats = kgKnowledgeDocumentMapper.getFileTypes();
        // 将统计结果转换为Map<分类名称, 文档数量>方便后续查询
        Map<Long, Integer> statsMap = docStats.stream()
                .collect(Collectors.toMap(
                        // 分类名称作为key
                        stat -> Long.parseLong(stat.get("category_id").toString()),
                        // 文档数量作为value
                        stat -> Integer.parseInt(stat.get("count").toString())
                ));

        // 3. 按父ID分组所有子分类（parentId ≠ 0的才是子分类）
        Map<Long, List<KgKnowledgeCategoryDO>> childrenMap = allCategories.stream()
                // 过滤掉顶级分类（parentId=0的）
                .filter(c -> c.getParentId() != 0)
                // 按parentId分组
                .collect(Collectors.groupingBy(KgKnowledgeCategoryDO::getParentId));

        // 4. 准备最终返回的结果列表
        List<Map<String, Object>> result = Lists.newArrayList();

        // 5. 处理所有顶级分类（parentId=0的）
        allCategories.stream()
                // 筛选顶级分类
                .filter(c -> c.getParentId() == 0)
                .forEach(topCategory -> {
                    // 创建当前顶级分类的节点
                    Map<String, Object> categoryNode = Maps.newLinkedHashMap();
                    categoryNode.put("id", topCategory.getId()); // 分类ID
                    categoryNode.put("name", topCategory.getName()); // 分类名称

                    // 递归构建子分类树，并计算总文档数
                    // 使用数组来传递引用，便于在递归中修改值
                    int[] totalCount = new int[]{statsMap.getOrDefault(topCategory.getId(), 0)};
                    List<Map<String, Object>> children = buildCategoryTree(
                            topCategory.getId(), // 当前分类ID作为父ID
                            childrenMap, // 子分类分组数据
                            statsMap, // 分类文档统计
                            totalCount // 用于累计总文档数
                    );

                    // 设置子分类列表
                    categoryNode.put("children", children);
                    // 当前分类的直接文档数（不包含子分类）
                    categoryNode.put("count", statsMap.getOrDefault(topCategory.getId(), 0));
                    // 当前分类及其所有子分类的总文档数
                    categoryNode.put("totalCount", totalCount[0]);

                    // 将当前顶级分类添加到结果列表
                    result.add(categoryNode);
                });

        return result;
    }

    /**
     * 递归构建分类树结构并累计文档总数
     * @param parentId 当前父分类ID
     * @param childrenMap 所有子分类的分组映射（按parentId分组）
     * @param statsMap 分类文档统计信息（分类名称 -> 文档数）
     * @param parentTotalCount 父分类的总文档数数组（使用数组以便在递归中修改值）
     * @return 当前父分类下的子分类树结构
     */
    private List<Map<String, Object>> buildCategoryTree(
            Long parentId,
            Map<Long, List<KgKnowledgeCategoryDO>> childrenMap,
            Map<Long, Integer> statsMap,
            int[] parentTotalCount
    ) {
        // 如果当前父ID没有子分类，返回空列表
        if (!childrenMap.containsKey(parentId)) {
            return Lists.newArrayList();
        }

        // 处理当前父ID下的所有子分类
        return childrenMap.get(parentId).stream()
                .map(child -> {
                    // 创建当前子分类节点
                    Map<String, Object> childNode = Maps.newHashMap();
                    childNode.put("id", child.getId()); // 分类ID
                    childNode.put("name", child.getName()); // 分类名称

                    // 获取当前分类的直接文档数
                    int currentCount = statsMap.getOrDefault(child.getId(), 0);
                    childNode.put("count", currentCount);

                    // 递归处理子分类的子分类（孙分类）
                    // 使用数组来累计当前分类及其所有子分类的总文档数
                    int[] childTotalCount = new int[]{currentCount};
                    List<Map<String, Object>> grandchildren = buildCategoryTree(
                            child.getId(), // 当前分类作为父分类
                            childrenMap,
                            statsMap,
                            childTotalCount // 用于累计当前分类树的总文档数
                    );

                    // 设置子分类列表
                    childNode.put("children", grandchildren);
                    // 设置当前分类及其所有子分类的总文档数
                    childNode.put("totalCount", childTotalCount[0]);

                    // 将当前分类树的总文档数累加到父分类的总数中
                    parentTotalCount[0] += childTotalCount[0];

                    return childNode;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Boolean trackCount(List<KgKnowledgeDocumentTrackReqVO> documentTrackList, Long userId, String userName) {
        Set<Long> idSet = documentTrackList.stream().map(KgKnowledgeDocumentTrackReqVO::getDocumentId).collect(Collectors.toSet());
        List<KgKnowledgeDocumentDO> kgDocumentDOList = kgKnowledgeDocumentMapper.selectBatchIds(idSet);
        Map<Long, KgKnowledgeDocumentDO> documentMap = kgDocumentDOList.stream()
                .collect(Collectors.toMap(KgKnowledgeDocumentDO::getId, kmcDocumentDO -> kmcDocumentDO));

        List<KgKnowledgeDocumentLogDO> documentLogList = Lists.newArrayList();
        documentTrackList.forEach(documentTrack -> {
            KgKnowledgeDocumentDO kmcDocumentDO = documentMap.get(documentTrack.getDocumentId());
            KgKnowledgeDocumentLogDO documentLog = new KgKnowledgeDocumentLogDO();
            documentLog.setWorkspaceId(kmcDocumentDO.getWorkspaceId());
            documentLog.setUserId(userId);
            documentLog.setUserName(userName);
            documentLog.setDocumentId(kmcDocumentDO.getId());
            documentLog.setDocumentName(kmcDocumentDO.getName());
            documentLog.setType(DocumentTrackEnum.getCode(documentTrack.getType()));
            documentLogList.add(documentLog);
        });
        kgKnowledgeDocumentMapper.updateBatch(documentMap.values());
        return kgKnowledgeDocumentLogService.saveBatch(documentLogList);
    }
}
