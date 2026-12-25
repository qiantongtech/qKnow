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

package tech.qiantong.qknow.module.ext.dal.mapper.extTaskLog;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qknow.common.core.page.PageResult;
import tech.qiantong.qknow.module.ext.controller.admin.extTaskLog.vo.ExtTaskLogPageReqVO;
import tech.qiantong.qknow.module.ext.dal.dataobject.extTaskLog.ExtTaskLogDO;
import tech.qiantong.qknow.mybatis.core.mapper.BaseMapperX;
import tech.qiantong.qknow.mybatis.core.query.LambdaQueryWrapperX;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 抽取任务执行日志Mapper接口
 *
 * @author qknow
 * @date 2025-12-03
 */
public interface ExtTaskLogMapper extends BaseMapperX<ExtTaskLogDO> {

    @Select("""
            <script>
            SELECT task_id AS taskId, start_time AS startTime, end_time AS endTime
            FROM ext_task_log
            WHERE id IN (
                SELECT MAX(id)
                FROM ext_task_log
                WHERE task_type = #{taskType} AND del_flag = 0
                  AND task_id IN
                  <foreach collection="taskIds" item="taskId" open="(" separator="," close=")">
                      #{taskId}
                  </foreach>
                GROUP BY task_id
            )
            </script>
            """)
    List<ExtTaskLogDO> selectLatestByTaskIds(@Param("taskType") Integer taskType,
                                            @Param("taskIds") List<Long> taskIds);

    default PageResult<ExtTaskLogDO> selectPage(ExtTaskLogPageReqVO reqVO) {
        // 定义排序的字段（防止 SQL 注入，与数据库字段名称一致）
        Set<String> allowedColumns = new HashSet<>(Arrays.asList("id", "start_time", "end_time", "create_time"));

        // 构造动态查询条件
        return selectPage(reqVO, new LambdaQueryWrapperX<ExtTaskLogDO>()
                .eqIfPresent(ExtTaskLogDO::getWorkspaceId, reqVO.getWorkspaceId())
                .eqIfPresent(ExtTaskLogDO::getTaskId, reqVO.getTaskId())
                .eqIfPresent(ExtTaskLogDO::getTaskType, reqVO.getTaskType())
                .likeIfPresent(ExtTaskLogDO::getTaskName, reqVO.getTaskName())
                .eqIfPresent(ExtTaskLogDO::getStatus, reqVO.getStatus())
                .eqIfPresent(ExtTaskLogDO::getErrorMsg, reqVO.getErrorMsg())
                .eqIfPresent(ExtTaskLogDO::getStartTime, reqVO.getStartTime())
                .eqIfPresent(ExtTaskLogDO::getEndTime, reqVO.getEndTime())
                .eqIfPresent(ExtTaskLogDO::getCreateTime, reqVO.getCreateTime())
                // 如果 reqVO.getName() 不为空，则添加 name 的精确匹配条件（name = '<name>'）
                // .likeIfPresent(ExtTaskLogDO::getName, reqVO.getName())
                // 按照 createTime 字段降序排序
                .orderBy(reqVO.getOrderByColumn(), reqVO.getIsAsc(), allowedColumns));
    }
}
