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

package tech.qiantong.qknow.module.kb.controller.admin.mcp;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qknow.common.core.controller.BaseController;
import tech.qiantong.qknow.common.core.domain.CommonResult;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.core.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kb.controller.admin.mcp.vo.KbMcpToolPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.mcp.vo.KbMcpToolRespVO;
import tech.qiantong.qknow.module.kb.dal.dataobject.mcp.KbMcpToolDO;
import tech.qiantong.qknow.module.kb.service.mcp.IKbMcpToolService;

/**
 * mcp 工具Controller
 *
 * @author qknow
 * @date 2026-06-16
 */
@Tag(name = "mcp 工具")
@RestController
@RequestMapping("/kb/mcpTool")
@Validated
public class KbMcpToolController extends BaseController {

    @Resource
    private IKbMcpToolService kbMcpToolService;

    @Operation(summary = "查询mcp 工具列表")
//    @PreAuthorize("@ss.hasPermi('kb:mcp:mcptool:list')")
    @GetMapping("/mcpToolPage")
    public CommonResult<PageResult<KbMcpToolRespVO>> mcpToolPage(KbMcpToolPageReqVO kbMcpTool) {
        PageResult<KbMcpToolDO> page = kbMcpToolService.getKbMcpToolPage(kbMcpTool);
        return CommonResult.success(BeanUtils.toBean(page, KbMcpToolRespVO.class));
    }

    @Operation(summary = "获取mcp 工具详细信息")
//    @PreAuthorize("@ss.hasPermi('kb:mcp:mcptool:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<KbMcpToolRespVO> getInfo(@PathVariable("id") Long id) {
        KbMcpToolDO kbMcpToolDO = kbMcpToolService.getKbMcpToolById(id);
        return CommonResult.success(BeanUtils.toBean(kbMcpToolDO, KbMcpToolRespVO.class));
    }

}
