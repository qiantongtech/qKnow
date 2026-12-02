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

package tech.qiantong.qknow.thirdparty.domain.dify.studio;

import com.alibaba.fastjson2.JSONArray;
import lombok.Data;

/**
 * 参数类型
 * @author wang
 * @date 2025/04/23 16:42
 **/
@Data
public class ChatParameter {

    /** 参数名称 */
    private String type;

    /** 字段名称 */
    private String fieldName;

    /** 显示名称 */
    private String label;

    /** 是否必填 */
    private Boolean required;

    /** 默认值 */
    private String defaultValue;

    /** 最大长度 */
    private Integer maxLength;

    /** 文件类型 */
    private JSONArray fileTypes;

    /** 文件格式 */
    private JSONArray fileExtensions;
}
