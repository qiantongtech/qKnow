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

package tech.qiantong.qknow.module.kmc.service.knowledgeSegment;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeSegment.vo.KmcDocumentSegmentPageReqVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeSegment.vo.KmcDocumentSegmentRespVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeSegment.vo.KmcDocumentSegmentSaveReqVO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeSegment.KmcDocumentSegmentDO;
import org.springframework.ai.vectorstore.weaviate.WeaviateVectorStore;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qknow.module.kmc.dal.dataobject.document.KmcDocumentDO;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeBase.KmcKnowledgeBaseDO;
import tech.qiantong.qknow.module.kmc.service.knowledgeSegment.bo.DownloadJsonConfigBO;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
/**
 * 文件分段Service接口
 *
 * @author qknow
 * @date 2025-08-28
 */
public interface IKmcDocumentSegmentService extends IService<KmcDocumentSegmentDO> {

    String DOWNLOAD_FILE_ID_FORMAT = "kmc:documentSegment:download:{}";// 下载key
    Integer DOWNLOAD_FILE_TIME_OUT = 30 * 60;// 下载超时时间

    /**
     * 获得文件分段分页列表
     *
     * @param pageReqVO 分页请求
     * @return 文件分段分页列表
     */
    PageResult<KmcDocumentSegmentDO> getKmcDocumentSegmentPage(KmcDocumentSegmentPageReqVO pageReqVO);

    /**
     * 获取下载分页列表
     *
     * @param page     分页数据
     * @param configBO 下载配置
     * @return 文件分段分页列表
     */
    IPage<JSONObject> queryDownloadPage(IPage<JSONObject> page,DownloadJsonConfigBO configBO);

    /**
     * 获得文件分段分页列表树形结构
     *
     * @param pageReqVO 分页请求
     * @return 文件分段分页列表
     */
    PageResult<KmcDocumentSegmentDO> getKmcDocumentSegmentTreePage(KmcDocumentSegmentPageReqVO pageReqVO);

    /**
     * 根据文件id获取所有顶层分段节点
     *
     * @param documentId 文件id
     * @return 顶层分段节点
     */
    List<KmcDocumentSegmentDO> getAllLevelNodes(Long documentId);

    /**
     * 创建文件分段
     *
     * @param createReqVO 文件分段信息
     * @return 文件分段编号
     */
    Long createKmcDocumentSegment(KmcDocumentSegmentSaveReqVO createReqVO);

    /**
     * 创建文段分段
     *
     * @param vectorStore 向量数据库
     * @param knowledgeBaseDO 知识库
     * @param kmcDocument 文件信息
     * @param segmentDO 文件分段信息
     * @return 分段信息id
     */
    Long createKmcDocumentSegment(WeaviateVectorStore vectorStore,
                                  KmcKnowledgeBaseDO knowledgeBaseDO,
                                  KmcDocumentDO kmcDocument,
                                  KmcDocumentSegmentDO segmentDO);

    /**
     * 更新文件分段
     *
     * @param updateReqVO 文件分段信息
     */
    int updateKmcDocumentSegment(KmcDocumentSegmentSaveReqVO updateReqVO);

    /**
     * 删除文件分段
     *
     * @param idList 文件分段编号
     */
    int removeKmcDocumentSegment(Collection<Long> idList);

    /**
     * 获得文件分段详情
     *
     * @param id 文件分段编号
     * @return 文件分段
     */
    KmcDocumentSegmentDO getKmcDocumentSegmentById(Long id);

    /**
     * 获取已上传的索引
     *
     * @param fileMd5 文件md5
     * @return 已上传的索引
     */
    List<Integer> getUploadedIndex(String fileMd5);

    /**
     * 保存分片
     *
     * @param chunk      分片
     * @param fileMd5    文件md5
     * @param chunkIndex 分片索引
     * @return 是否保存成功
     */
    Boolean saveChunk(MultipartFile chunk, String fileMd5, Integer chunkIndex) throws IOException;

    /**
     * 合并分片
     *
     * @param md5      文件md5
     * @param fileName 文件名
     * @param total    分片总数
     * @return 是否合并成功
     */
    String mergeChunk(String md5, String fileName, Integer total) throws IOException;

    /**
     * 生成json文件
     *
     * @param configBO 配置信息
     * @return json文件
     */
    String genJsonFile(DownloadJsonConfigBO configBO);

    /**
     * 获取分段数量
     *
     * @param documentId 文件id
     * @return 分段数量
     */
    Long getSegmentCount(Long documentId);
}
