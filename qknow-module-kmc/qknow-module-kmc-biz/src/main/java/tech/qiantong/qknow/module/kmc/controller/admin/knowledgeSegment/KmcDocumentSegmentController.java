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

package tech.qiantong.qknow.module.kmc.controller.admin.knowledgeSegment;

import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qknow.common.annotation.Log;
import tech.qiantong.qknow.common.enums.BusinessType;
import tech.qiantong.qknow.common.core.controller.BaseController;
import tech.qiantong.qknow.common.core.domain.AjaxResult;
import tech.qiantong.qknow.common.core.domain.CommonResult;
import tech.qiantong.qknow.common.core.page.PageParam;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.common.core.utils.poi.ExcelUtil;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeSegment.vo.KmcDocumentSegmentPageReqVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeSegment.vo.KmcDocumentSegmentRespVO;
import tech.qiantong.qknow.module.kmc.controller.admin.knowledgeSegment.vo.KmcDocumentSegmentSaveReqVO;
import tech.qiantong.qknow.module.kmc.convert.knowledgeSegment.KmcDocumentSegmentConvert;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeSegment.KmcDocumentSegmentDO;
import tech.qiantong.qknow.module.kmc.service.knowledgeSegment.IKmcDocumentSegmentService;
import tech.qiantong.qknow.module.kmc.service.knowledgeSegment.bo.DownloadJsonConfigBO;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 文件分段Controller
 *
 * @author qknow
 * @date 2025-08-28
 */
@Tag(name = "文件分段")
@RestController
@RequestMapping("/kmc/knowledgeSegment")
@Validated
public class KmcDocumentSegmentController extends BaseController {
    @Resource
    private IKmcDocumentSegmentService kmcDocumentSegmentService;

    @Operation(summary = "查询文件分段列表")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<KmcDocumentSegmentRespVO>> list(KmcDocumentSegmentPageReqVO kmcDocumentSegment) {
        PageResult<KmcDocumentSegmentDO> page = kmcDocumentSegmentService.getKmcDocumentSegmentPage(kmcDocumentSegment);
        return CommonResult.success(BeanUtils.toBean(page, KmcDocumentSegmentRespVO.class));
    }

    @Operation(summary = "查询文件分段列表树形结构")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:list')")
    @GetMapping("/listTree")
    public CommonResult<PageResult<KmcDocumentSegmentRespVO>> listTree(KmcDocumentSegmentPageReqVO kmcDocumentSegment) {
        PageResult<KmcDocumentSegmentDO> page = kmcDocumentSegmentService.getKmcDocumentSegmentTreePage(kmcDocumentSegment);
        return CommonResult.success(BeanUtils.toBean(page, KmcDocumentSegmentRespVO.class));
    }

    @Operation(summary = "根据文件id获取所有顶层分段节点")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:list')")
        @GetMapping("/getAllLevelNodes")
    public CommonResult<List<KmcDocumentSegmentDO>> getAllLevelNodes(KmcDocumentSegmentPageReqVO kmcDocumentSegment) {
        List<KmcDocumentSegmentDO> allLevelNodes = kmcDocumentSegmentService.getAllLevelNodes(kmcDocumentSegment.getDocumentId());
        return CommonResult.success(allLevelNodes);
    }

    @Operation(summary = "导出文件分段列表")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:export')")
    @Log(title = "文件分段", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, KmcDocumentSegmentPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<KmcDocumentSegmentDO> list = (List<KmcDocumentSegmentDO>) kmcDocumentSegmentService.getKmcDocumentSegmentPage(exportReqVO).getRows();
        ExcelUtil<KmcDocumentSegmentRespVO> util = new ExcelUtil<>(KmcDocumentSegmentRespVO.class);
        util.exportExcel(response, KmcDocumentSegmentConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "获取文件分段详细信息")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<KmcDocumentSegmentRespVO> getInfo(@PathVariable("id") Long id) {
        KmcDocumentSegmentDO kmcDocumentSegmentDO = kmcDocumentSegmentService.getKmcDocumentSegmentById(id);
        return CommonResult.success(BeanUtils.toBean(kmcDocumentSegmentDO, KmcDocumentSegmentRespVO.class));
    }

    @Operation(summary = "新增文件分段")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:add')")
    @Log(title = "文件分段", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody KmcDocumentSegmentSaveReqVO kmcDocumentSegment) {
        kmcDocumentSegment.setWorkspaceId(super.getWorkSpaceId());
        return CommonResult.toAjax(kmcDocumentSegmentService.createKmcDocumentSegment(kmcDocumentSegment));
    }

    @Operation(summary = "修改文件分段")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:edit')")
    @Log(title = "文件分段", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody KmcDocumentSegmentSaveReqVO kmcDocumentSegment) {
        kmcDocumentSegment.setWorkspaceId(super.getWorkSpaceId());
        return CommonResult.toAjax(kmcDocumentSegmentService.updateKmcDocumentSegment(kmcDocumentSegment));
    }

    @Operation(summary = "删除文件分段")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:remove')")
    @Log(title = "文件分段", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long ids) {
        int i = kmcDocumentSegmentService.removeKmcDocumentSegment(Collections.singletonList(ids));
        return CommonResult.success(i);
    }

    @Operation(summary = "查询文件已上传的分片下标")
    @PreAuthorize("@ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:export')")
    @GetMapping("/upload/check")
    public CommonResult<List<Integer>> checkChunk(@RequestParam("fileMd5") String fileMd5) {
        return CommonResult.success(kmcDocumentSegmentService.getUploadedIndex(fileMd5));
    }

    @Operation(summary = "上传文件分片")
    @PostMapping("/upload/chunk")
    public CommonResult<Boolean> uploadChunk(@RequestParam("chunk") MultipartFile chunk,
                                             @RequestParam("fileMd5") String fileMd5,
                                             @RequestParam("chunkIndex") Integer chunkIndex) throws IOException {
        return CommonResult.success(kmcDocumentSegmentService.saveChunk(chunk, fileMd5, chunkIndex));
    }

    @Operation(summary = "合并文件分片")
    @PostMapping("/upload/merge")
    public CommonResult<String> mergeChunk(@RequestBody JSONObject request) throws IOException {
        return CommonResult.success(kmcDocumentSegmentService.mergeChunk(
                request.getString("fileMd5"),
                request.getString("fileName"),
                request.getInteger("chunkTotal")));
    }

    @Operation(summary = "生成要下载的 JSON 文件")
    @PreAuthorize("(#idType == 'document' and @ss.hasPermi('kmcDocument:kmcDocument:document:export')) " +
            "or (#idType == 'segment' and @ss.hasPermi('kmc:knowledgeSegment:knowledgesegment:export'))")
    @GetMapping("/gen/jsonFile")
    public CommonResult<String> genJsonFile(@RequestParam("documentIds") String documentIds,
                                            @RequestParam("fileType") String fileType,
                                            @RequestParam("jsonStyle") String jsonStyle,
                                            @RequestParam("idType") String idType) {
        List<Long> documentIdList = Arrays.stream(documentIds.split(",")).map(Long::parseLong).toList();
        DownloadJsonConfigBO configBO = new DownloadJsonConfigBO();
        configBO.setDocumentIdList(documentIdList);
        configBO.setWorkspaceId(super.getWorkSpaceId());
        configBO.setJsonStyle(jsonStyle);
        configBO.setFileType(fileType);
        configBO.setIdType(idType);
        return CommonResult.success(kmcDocumentSegmentService.genJsonFile(configBO));
    }
}
