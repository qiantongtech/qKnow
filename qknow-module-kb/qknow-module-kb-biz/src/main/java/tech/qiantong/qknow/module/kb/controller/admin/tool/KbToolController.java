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

package tech.qiantong.qknow.module.kb.controller.admin.tool;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qknow.common.annotation.Log;
import tech.qiantong.qknow.common.core.controller.BaseController;
import tech.qiantong.qknow.common.core.domain.CommonResult;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.enums.BusinessType;
import tech.qiantong.qknow.common.utils.object.BeanUtils;
import tech.qiantong.qknow.module.kb.controller.admin.tool.vo.KbToolPageReqVO;
import tech.qiantong.qknow.module.kb.controller.admin.tool.vo.KbToolRespVO;
import tech.qiantong.qknow.module.kb.controller.admin.tool.vo.KbToolSaveReqVO;
import tech.qiantong.qknow.module.kb.convert.tool.KbToolConvert;
import tech.qiantong.qknow.module.kb.dal.dataobject.tool.KbToolDO;
import tech.qiantong.qknow.module.kb.service.tool.IKbToolCategoryService;
import tech.qiantong.qknow.module.kb.service.tool.IKbToolService;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 工具管理Controller
 *
 * @author qknow
 * @date 2026-03-19
 */
@Tag(name = "工具管理")
@RestController
@RequestMapping("/kb/tool")
@Validated
public class KbToolController extends BaseController {
    @Resource
    private IKbToolService kbToolService;
    @Resource
    private IKbToolCategoryService toolCategoryService;

    @Operation(summary = "查询工具管理列表")
    @PreAuthorize("@ss.hasPermi('kb:tool:tool:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<KbToolRespVO>> list(KbToolPageReqVO kbTool) {
        PageResult<KbToolDO> page = kbToolService.getKbToolPage(kbTool);
        List<KbToolDO> list = page.getList();
        Map<Long, String> categoryMap = toolCategoryService.getCategoryMap();
        // 填充属性名字段
        List<KbToolRespVO> voList = list.stream().map(entity -> BeanUtils.toBean(entity, KbToolRespVO.class))
                .peek(entity -> entity.setCategoryName(categoryMap.get(entity.getCategoryId())))
                .toList();

        return CommonResult.success(new PageResult<>(voList, page.getTotal()));
    }

    @Operation(summary = "获取工具管理详细信息")
    @PreAuthorize("@ss.hasPermi('kb:tool:tool:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<KbToolRespVO> getInfo(@PathVariable("id") Long id) {
        KbToolDO kbToolDO = kbToolService.getKbToolById(id);
        return CommonResult.success(KbToolConvert.INSTANCE.convertToRespVO(kbToolDO));
    }

    @Operation(summary = "新增工具管理")
    @PreAuthorize("@ss.hasPermi('kb:tool:tool:add')")
    @Log(title = "工具管理", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody KbToolSaveReqVO kbTool) {
        kbTool.setWorkspaceId(super.getWorkSpaceId());
        kbTool.setCreatorId(getUserId());
        kbTool.setCreateBy(getUsername());
        return CommonResult.toAjax(kbToolService.createKbTool(kbTool));
    }

    @Operation(summary = "修改工具管理")
    @PreAuthorize("@ss.hasPermi('kb:tool:tool:edit')")
    @Log(title = "工具管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody KbToolSaveReqVO kbTool) {
        kbTool.setUpdateBy(getUsername());
        kbTool.setUpdaterId(getUserId());
        return CommonResult.toAjax(kbToolService.updateKbTool(kbTool));
    }


    @Operation(summary = "修改启用状态")
    @PreAuthorize("@ss.hasPermi('kb:tool:tool:edit')")
    @Log(title = "修改启用状态", businessType = BusinessType.UPDATE)
    @PostMapping("updateStatus")
    public CommonResult<Boolean> updateStatus(@RequestBody KbToolSaveReqVO kbTool) {
        kbTool.setUpdateBy(getUsername());
        kbTool.setUpdaterId(getUserId());
        return CommonResult.toAjax(kbToolService.updateStatus(kbTool));
    }

    @Operation(summary = "删除工具管理")
    @PreAuthorize("@ss.hasPermi('kb:tool:tool:remove')")
    @Log(title = "工具管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(kbToolService.removeKbTool(Arrays.asList(ids)));
    }

}
