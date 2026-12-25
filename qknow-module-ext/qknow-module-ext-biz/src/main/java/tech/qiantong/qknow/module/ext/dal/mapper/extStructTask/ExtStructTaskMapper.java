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

package tech.qiantong.qknow.module.ext.dal.mapper.extStructTask;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.neo4j.repository.query.Query;
import tech.qiantong.qknow.module.ext.dal.dataobject.extStructTask.ExtStructTaskDO;
import java.util.Arrays;
import com.github.yulichang.base.MPJBaseMapper;
import tech.qiantong.qknow.common.core.page.PageResult;
import java.util.HashSet;
import java.util.Set;
import tech.qiantong.qknow.module.ext.controller.admin.extStructTask.vo.ExtStructTaskPageReqVO;
import tech.qiantong.qknow.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qknow.mybatis.core.query.LambdaQueryWrapperX;

import jakarta.websocket.server.PathParam;

/**
 * 结构化抽取任务Mapper接口
 *
 * @author qknow
 * @date 2025-02-25
 */
public interface ExtStructTaskMapper extends BaseMapperX<ExtStructTaskDO> {

    default PageResult<ExtStructTaskDO> selectPage(ExtStructTaskPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "publish_time","create_time", "update_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<ExtStructTaskDO>()
                .eqIfPresent(ExtStructTaskDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(ExtStructTaskDO::getId, reqVO.getId())
                .likeIfPresent(ExtStructTaskDO::getName, reqVO.getName())
                .eqIfPresent(ExtStructTaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ExtStructTaskDO::getPublishStatus, reqVO.getPublishStatus())
                .eqIfPresent(ExtStructTaskDO::getPublishTime, reqVO.getPublishTime())
                .eqIfPresent(ExtStructTaskDO::getPublisherId, reqVO.getPublisherId())
                .eqIfPresent(ExtStructTaskDO::getPublishBy, reqVO.getPublishBy())
                .eqIfPresent(ExtStructTaskDO::getDatasourceId, reqVO.getDatasourceId())
                .likeIfPresent(ExtStructTaskDO::getDatasourceName, reqVO.getDatasourceName())
                .eqIfPresent(ExtStructTaskDO::getCreateTime, reqVO.getCreateTime())
                .betweenIfPresent(ExtStructTaskDO::getCreateTime, reqVO.getBeginCreateTime(), reqVO.getEndCreateTime())
                .betweenIfPresent(ExtStructTaskDO::getCreateTime, reqVO.getParamByKey("beginCreateTime"), reqVO.getParamByKey("endCreateTime"))
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(ExtStructTaskDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }

}
