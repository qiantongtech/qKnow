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

package tech.qiantong.qknow.module.ext.controller.admin.extraction;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qknow.module.ext.service.deepke.DeepkeExtractionService;
import tech.qiantong.qknow.module.ext.service.neo4j.service.ExtNeo4jService;

import jakarta.annotation.Resource;


/**
 * 知识抽取
 */
@Slf4j
@RestController
@RequestMapping("/extExtraction")
public class ExtExtractionController {
    @Resource
    private DeepkeExtractionService kmcExtractionService;
    @Resource
    private ExtNeo4jService kmcNeo4jService;

//    /**
//     * 三元组抽取
//     *
//     * @return
//     */
//    @PostMapping("/extraction")
//    public AjaxResult extraction(@RequestBody ExtExtractionDTO extractionDTO) {
//        return kmcExtractionService.extraction(extractionDTO);
//    }


//    @GetMapping("/getByName")
//    public AjaxResult getByName(String name) {
//        return kmcNeo4jService.getByName(name);
//    }
}
