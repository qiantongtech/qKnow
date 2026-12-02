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

package tech.qiantong.qknow.thirdparty.domain.dify.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 工作流执行状态枚举
 * @author : wang
 */
@Getter
public enum ExecutionStatusEnum {

    /**
     * 运行中
     */
    RUNNING("running"),

    /**
     * 执行成功
     */
    SUCCEEDED("succeeded"),

    /**
     * 执行失败
     */
    FAILED("failed"),

    /**
     * 手动停止
     */
    STOPPED("stopped");

    private final String value;

    ExecutionStatusEnum(String value) {
        this.value = value;
    }

    /**
     * Jackson 反序列化：将字符串转换为枚举（支持忽略大小写）
     * 例如：JSON中的"Running"或"RUNNING"均可转为RUNNING
     */
    @JsonCreator
    public static ExecutionStatusEnum fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (ExecutionStatusEnum status : ExecutionStatusEnum.values()) {
            if (status.value.equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("无效的执行状态: " + value);
    }

    /**
     * Jackson 序列化：将枚举转换为字符串（直接使用value）
     */
    @JsonValue
    public String getValue() {
        return value;
    }

    /**
     * 判断是否为终态（执行结束，不再变更）
     */
    public boolean isTerminal() {
        return this == SUCCEEDED || this == FAILED || this == STOPPED;
    }

    /**
     * 判断是否运行中
     */
    public boolean isRunning() {
        return this == RUNNING;
    }

    /**
     * 获取中文描述（可选，用于前端展示）
     */
    public String getDesc() {
        switch (this) {
            case RUNNING:
                return "运行中";
            case SUCCEEDED:
                return "成功";
            case FAILED:
                return "失败";
            case STOPPED:
                return "已停止";
            default:
                return "未知状态";
        }
    }
}
