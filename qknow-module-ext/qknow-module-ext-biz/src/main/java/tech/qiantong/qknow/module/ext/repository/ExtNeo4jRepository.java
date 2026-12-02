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

package tech.qiantong.qknow.module.ext.repository;

import org.neo4j.driver.types.Node;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import tech.qiantong.qknow.module.ext.dal.dataobject.extExtraction.ExtExtraction;
import tech.qiantong.qknow.neo4j.repository.BaseRepository;

import java.util.List;

public interface ExtNeo4jRepository extends BaseRepository<ExtExtraction, Long> {

    /**
     * 根据任务id删除节点及其关系 结构化
     *
     * @param taskId
     * @return
     */
    @Query("MATCH (a:ExtUnStruck {dynamic_properties_task_id: $taskId}) " +
            "DETACH DELETE a")
    void deleteExtUnStruck(@Param("taskId") Long taskId);


    /**
     * 根据任务id删除节点及其关系 非结构化
     *
     * @param taskId
     * @return
     */
    @Query("MATCH (a:ExtStruck {dynamic_properties_task_id: $taskId}) " +
            "DETACH DELETE a")
    void deleteExtStruck(@Param("taskId") Long taskId);
}
