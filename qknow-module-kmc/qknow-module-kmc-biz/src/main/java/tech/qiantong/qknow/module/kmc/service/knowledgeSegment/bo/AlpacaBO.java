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

package tech.qiantong.qknow.module.kmc.service.knowledgeSegment.bo;

import lombok.Data;
import tech.qiantong.qknow.module.kmc.dal.dataobject.knowledgeSegment.KmcDocumentSegmentDO;

/**
 * JSON 风格 - Alpaca
 */
@Data
public class AlpacaBO implements JsonStyle {

    /**
     * 问题
     */
    private String instruction;
    private String input;

    /**
     * 回答
     */
    private String output;
    private String system;

    /**
     * 转换为 kmcDocumentSegmentDO
     *
     * @return kmcDocumentSegmentDO
     */
    @Override
    public KmcDocumentSegmentDO toKmcDocumentSegmentDO(int position) {
        KmcDocumentSegmentDO result = new KmcDocumentSegmentDO();
        result.setContent(this.getInstruction());
        result.setSignContent(this.getInstruction());
        result.setAnswer(this.getOutput());
        result.setPosition((long) position);
        return result;
    }
}
