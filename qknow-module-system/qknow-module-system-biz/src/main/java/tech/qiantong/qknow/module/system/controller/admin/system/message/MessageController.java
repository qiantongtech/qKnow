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

package tech.qiantong.qknow.module.system.controller.admin.system.message;

import com.google.common.collect.Maps;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qknow.common.annotation.Log;
import tech.qiantong.qknow.common.core.controller.BaseController;
import tech.qiantong.qknow.common.core.domain.CommonResult;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.enums.BusinessType;
import tech.qiantong.qknow.common.utils.object.BeanUtils;
import tech.qiantong.qknow.common.utils.poi.ExcelUtil;
import tech.qiantong.qknow.module.system.controller.admin.system.message.vo.MessagePageReqVO;
import tech.qiantong.qknow.module.system.controller.admin.system.message.vo.MessageRespVO;
import tech.qiantong.qknow.module.system.controller.admin.system.message.vo.MessageSaveReqVO;
import tech.qiantong.qknow.module.system.controller.admin.system.message.websocket.WebSocketMessageServer;
import tech.qiantong.qknow.module.system.convert.message.MessageConvert;
import tech.qiantong.qknow.module.system.dal.dataobject.message.MessageDO;
import tech.qiantong.qknow.module.system.dal.dataobject.message.enums.MessageHasReadEnums;
import tech.qiantong.qknow.module.system.service.message.IMessageService;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 消息Controller
 *
 * @author qknow
 * @date 2024-10-31
 */
@Tag(name = "消息")
@RestController
@RequestMapping("/system/message")
@Validated
public class MessageController extends BaseController {
    @Resource
    private IMessageService messageService;
    @Resource
    private WebSocketMessageServer webSocketMessageServer;

    @Operation(summary = "查询消息列表")
//    @PreAuthorize("@ss.hasPermi('system:message:message:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MessageRespVO>> list(MessagePageReqVO message) {
        // 消息列表只允许查询当前登录用户收到的消息，避免把其他用户或无接收人的消息展示到顶部通知中。
        message.setReceiverId(getUserId());
        startPage();
        PageResult<MessageDO> page = messageService.getMessagePage(message);
        return CommonResult.success(BeanUtils.toBean(page, MessageRespVO.class));
    }

    @Operation(summary = "导出消息列表")
    @PreAuthorize("@ss.hasPermi('system:message:message:export')")
    @Log(title = "消息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MessagePageReqVO message) {
        List<MessageDO> list = (List<MessageDO>) messageService.getMessagePage(message).getRows();
        ExcelUtil<MessageRespVO> util = new ExcelUtil<>(MessageRespVO.class);
        util.exportExcel(response, MessageConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "获取消息详细信息")
    @PreAuthorize("@ss.hasPermi('system:message:message:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<MessageRespVO> getInfo(@PathVariable("id") Long id) {
            MessageDO messageDO = messageService.getById(id);
        return CommonResult.success(BeanUtils.toBean(messageDO, MessageRespVO.class));
    }

    @Operation(summary = "新增消息")
    @PreAuthorize("@ss.hasPermi('system:message:message:add')")
    @Log(title = "消息", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Boolean> add(@Valid @RequestBody MessageSaveReqVO message) {
        MessageDO messageDO = BeanUtils.toBean(message, MessageDO.class);
        messageDO.setCreatorId(getUserId());
        messageDO.setCreateBy(getNickName());
        //通知在线用户有新消息
//        MessagePageReqVO messagePageReqVO = new MessagePageReqVO();
//        messagePageReqVO.setContent(messageDO.getContent());
//        messagePageReqVO.setTitle(messageDO.getTitle());
//        messagePageReqVO.setEntityType(null);
//        messagePageReqVO.setCreateTime(new Date());
//        webSocketMessageServer.broadcastMessage(messagePageReqVO);
        return CommonResult.toAjax(messageService.save(messageDO));
    }

    @Operation(summary = "修改消息")
    @PreAuthorize("@ss.hasPermi('system:message:message:edit')")
    @Log(title = "消息", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Boolean> edit(@Valid @RequestBody MessageSaveReqVO message) {
        MessageDO messageDO = BeanUtils.toBean(message, MessageDO.class);
        messageDO.setUpdaterId(getUserId());
        messageDO.setUpdateBy(getNickName());
        messageDO.setUpdateTime(new Date());
        //通知在线用户有新消息
//        MessagePageReqVO messagePageReqVO = new MessagePageReqVO();
//        messagePageReqVO.setContent(messageDO.getContent());
//        messagePageReqVO.setTitle(messageDO.getTitle());
//        messagePageReqVO.setEntityType(null);
//        messagePageReqVO.setCreateTime(new Date());
//        webSocketMessageServer.broadcastMessage(messagePageReqVO);
        return CommonResult.toAjax(messageService.updateById(messageDO));
    }

    @Operation(summary = "删除消息")
    @PreAuthorize("@ss.hasPermi('system:message:message:remove')")
    @Log(title = "消息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Boolean> remove(@PathVariable Long[] ids) {
        boolean b = messageService.removeByIds(Arrays.asList(ids));
        messageService.getReceiverWDNum(getUserId());
        return CommonResult.toAjax(b);
    }

    @Operation(summary = "查询消息数量")
    //@PreAuthorize("@ss.hasPermi('system:message:message:list')")
    @GetMapping("/getNum")
    public CommonResult<Long> getNum(MessagePageReqVO message) {
        message.setHasRead(MessageHasReadEnums.WD.code);
        message.setReceiverId(getUserId());
        return CommonResult.success(messageService.getNum(message));
    }

    @Operation(summary = "已读消息")
    @PostMapping("/read")
    public CommonResult<Boolean> read(Long id) {
        return CommonResult.toAjax(messageService.read(id));
    }

    @Operation(summary = "全部消息已读")
    @PostMapping("/readAll")
    public CommonResult<Boolean> readAll(Integer category, Integer module) {
        return CommonResult.toAjax(messageService.readAll(getUserId(), category, module));
    }

    @Operation(summary = "测试添加消息")
    @GetMapping("/test")
    public CommonResult<Boolean> test(MessageSaveReqVO message, Long templateId, String context ) {
        Map<String, Object> map  = Maps.newLinkedHashMap();
        map.put("test", context);
        return CommonResult.success(messageService.send(templateId, message, map));
    }
}
