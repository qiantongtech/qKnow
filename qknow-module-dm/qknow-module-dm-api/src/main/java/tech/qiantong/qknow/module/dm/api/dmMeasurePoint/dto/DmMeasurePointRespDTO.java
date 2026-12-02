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

package tech.qiantong.qknow.module.dm.api.dmMeasurePoint.dto;

import lombok.Data;

/**
 * 物联网测点 DTO 对象 dm_measure_point
 *
 * @author qknow
 * @date 2025-02-20
 */
@Data
public class DmMeasurePointRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 工作区id */
    private Long workspaceId;

    /** 测点名称 */
    private String name;

    /** 测点号 */
    private String code;

    /** 设备名称 */
    private String deviceName;

    /** 测点类型 */
    private Integer type;

    /** 设备key */
    private String deviceKey;

    /** 前缀 */
    private String prefix;

    /** 是否实时获取 */
    private Integer realtimeFlag;

    /** 同步频率（分钟） */
    private Long frequency;

    /** 单位 */
    private String unit;

    /** 是否为故障诊断 */
    private Integer failureFlag;

    /** 是否有效 */
    private Boolean validFlag;

    /** 删除标志 */
    private Boolean delFlag;


}
