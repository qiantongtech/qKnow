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

package tech.qiantong.qknow.module.app.controller.admin.appGraph;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qknow.common.core.controller.BaseController;
import tech.qiantong.qknow.common.core.domain.AjaxResult;
import tech.qiantong.qknow.common.core.domain.CommonResult;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.common.utils.DateUtils;
import tech.qiantong.qknow.module.app.controller.admin.appGraph.vo.AppGraphPageReqVO;
import tech.qiantong.qknow.module.app.controller.admin.appGraph.vo.AppGraphRelationshipSaveReqVO;
import tech.qiantong.qknow.module.app.controller.admin.appGraph.vo.AppGraphVO;
import tech.qiantong.qknow.module.app.controller.admin.appGraph.vo.DeleteNodeAttributeVO;
import tech.qiantong.qknow.module.app.service.appGraph.AppGraphService;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 图谱controller
 *
 * @author qknow
 * @date 2025-03-17
 */
@RestController
@RequestMapping("/app/graph")
public class AppGraphController extends BaseController {

    @Resource
    private AppGraphService appGraphService;

    /**
     * 获取图谱数据
     *
     * @param appGraphVO
     * @return
     */
    @GetMapping("/getGraph")
    public CommonResult<Map<String, Object>> getGraph(AppGraphVO appGraphVO) {
        return CommonResult.success(appGraphService.getGraph(appGraphVO));
    }

    /**
     * 获取实体分页
     *
     * @param appGraphVO
     * @return
     */
    @GetMapping("/getGraphPage")
    public CommonResult<PageResult<JSONObject>> getGraph(AppGraphPageReqVO appGraphVO) {
        return CommonResult.success(appGraphService.getGraphPage(appGraphVO));
    }

    /**
     * 统计 (实体数量,关系类型数量,三元组数量)
     *
     * @param appGraphVO
     * @return
     */
    @GetMapping("/getGraphDataStatistics")
    public CommonResult<Map<String, Object>> getGraphDataStatistics(AppGraphVO appGraphVO) {
        return CommonResult.success(appGraphService.getGraphDataStatistics(appGraphVO));
    }


    /**
     * 新增实体 TODO
     *
     * @param jsonArray
     * @return
     */
    @PostMapping("/addNode")
    public CommonResult<Boolean> addNode(@RequestBody JSONArray jsonArray) {
        Date date = DateUtils.getNowDate();
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            if (jsonObject.get("id") != null) {
                //jsonObject.put("workspaceId", super.getWorkSpaceId());
                //jsonObject.put("creatorId", super.getUserId());
                //jsonObject.put("createBy", super.getUsername());
                jsonObject.put("createTime", date);
            }
        }
        return CommonResult.success(appGraphService.addNode(jsonArray));
    }

    /**
     * 根据起点id和结点id创建关系 TODO
     *
     * @param graphRelationshipSaveReqVOList
     * @return
     */
    @PostMapping("/addTripletRel")
    public CommonResult<Boolean> addTripletRel(@RequestBody List<AppGraphRelationshipSaveReqVO> graphRelationshipSaveReqVOList) {
        return CommonResult.success(appGraphService.addTripletRel(graphRelationshipSaveReqVOList));
    }

    /**
     * 根据节点id和属性的key删除属性
     *
     * @param deleteNodeAttributeVO
     * @return
     */
    @DeleteMapping("/deleteNodeAttributeById")
    public AjaxResult deleteNodeAttributeById(@RequestBody DeleteNodeAttributeVO deleteNodeAttributeVO) {
        return appGraphService.deleteNodeAttributeById(deleteNodeAttributeVO);
    }

    /**
     * 发布 / 取消发布
     *
     * @param appGraphVO
     * @return
     */
    @PostMapping("/updateReleaseStatus")
    public AjaxResult updateReleaseStatus(@RequestBody AppGraphVO appGraphVO) {
        return appGraphService.updateReleaseStatus(appGraphVO);
    }

    /**
     * 根据节点id删除对应的节点
     *
     * @param id
     * @return
     */
    @DeleteMapping("/deleteNode/{id}")
    public AjaxResult deleteNode(@PathVariable Long id) {
        return appGraphService.deleteNode(id);
    }

    /**
     * 根据节点ids删除对应的节点
     * @param ids
     * @return
     */
    @DeleteMapping("/deleteNodeByIds/{ids}")
    public CommonResult<Boolean> deleteNodeByIds(@PathVariable Long[] ids) {
        return CommonResult.success(appGraphService.deleteNodeByIds(ids));
    }

    /**
     * 删除关系
     *
     * @param id
     * @return
     */
    @DeleteMapping("/deleteRelationshipById/{id}")
    public AjaxResult deleteRelationshipById(@PathVariable Long id) {
        return appGraphService.deleteRelationshipById(id);
    }

    /**
     * 根据关系ids删除关系
     *
     * @param ids
     * @return
     */
    @DeleteMapping("/deleteRelationshipsByIds/{ids}")
    public AjaxResult deleteRelationshipsByIds(@PathVariable Long[] ids) {
        return appGraphService.deleteRelationshipsByIds(ids);
    }
}
