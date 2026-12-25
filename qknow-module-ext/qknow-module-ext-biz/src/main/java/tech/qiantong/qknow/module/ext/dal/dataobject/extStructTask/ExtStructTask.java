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

package tech.qiantong.qknow.module.ext.dal.dataobject.extStructTask;

import lombok.Data;
import tech.qiantong.qknow.common.core.domain.BaseEntity;

import java.util.List;

/**
 * 结构化抽取
 */
@Data
public class ExtStructTask extends BaseEntity {

    private Long workspaceId;
    private Long taskId;// 任务id,修改的时候传
    private Long responsibleUserId;
    private String responsiblePersonName;
    private String taskName;// 任务名称
    private String remark;// 任务备注
    private Long dataSourceId;// 数据库id
    private List<TableData> tableData;// 数据映射表内容
    private Long graphId;
    private Integer updateType;// 更新类型
    private String updateFrequency; // 更新频率
    private Integer updateStatus; //定时更新状态
    private List<Relationship> relationshipList;// 数据映射表内容

    /**
     * 数据映射表内容
     */
    @Data
    public static class TableData {
        private String tableName;// 表名
        private String tableComment;// 表显示名称
        private String operate;// 对应概念
        private String status;// 状态 0:未映射 1:已映射
        private MappingData mappingData;// 映射数据
    }

    /**
     * 映射数据
     */
    @Data
    public static class MappingData {
        private Long dataSourceId;// 数据库id
        private Long concept;// 概念id
        private String conceptName;// 概念名称
        private String tableName;// 表名
        private String entityNameField;// 实体名称字段
        private String primaryKey;// 主键
        private String entityTimeField;// 实体时间字段
        private List<Attribute> attributeList;// 属性映射
        private List<Relationship> relationshipList;// 关系映射
        private List<Custom> customList;// 自定义映射
    }

    /**
     * 属性映射
     */
    @Data
    public static class Attribute {
        private String field;// 列
        private String fieldDescription;// 列描述
        private Long conceptId;// 属性id
        private String conceptName;// 属性名称
    }

    /**
     * 关系映射
     */
    @Data
    public static class Relationship {
        private Long id;// 关系id
        //        private String field;//列
//        private String relation;// 关系
//        private String associationTable;// 关联表
//        private String associationTableField;// 关联列
//        private String associationTableEntityField;// 关联实体名称列
        private String tableName; //源表
        private String fieldName;//源表字段名
        private String relation;// 关系
        private String relationTable;// 关联表
        private String relationField;// 关联列
        private String relationNameField;// 关联实体名称列

        private List<RelationMappingMiddle> relationMappingMiddle;


    }

    /**
     * 关系中间表映射
     */
    @Data
    public static class RelationMappingMiddle {
        private Long relationId;// 关系表id
        private String tableName;// 中间表名称
        private String tableField; //关联源表字段
        private String relationField;//关联目标表字段



    }

    /**
     * 自定义映射
     */
    @Data
    public static class Custom {
        private String field;// 列
        private String customSQL;// 自定义sql
    }

}
