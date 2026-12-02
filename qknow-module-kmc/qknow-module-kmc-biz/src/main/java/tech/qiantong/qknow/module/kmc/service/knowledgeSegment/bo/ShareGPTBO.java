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

import java.util.List;

/**
 * JSON 风格 - ShareGPT
 */
@Data
public class ShareGPTBO implements JsonStyle {

    List<ShareGPTMessageBO> messages;

    /**
     * 转换为 kmcDocumentSegmentDO
     *
     * @return kmcDocumentSegmentDO
     */
    @Override
    public KmcDocumentSegmentDO toKmcDocumentSegmentDO(int position) {
        KmcDocumentSegmentDO result = new KmcDocumentSegmentDO();
        for (ShareGPTMessageBO message : this.getMessages()) {
            if (message.getRole().equals("user")) {
                result.setContent(message.getContent());
                result.setSignContent(message.getContent());
            } else if (message.getRole().equals("assistant")) {
                result.setAnswer(message.getContent());
            }
        }
        result.setPosition((long) position);
        return result;
    }
}
