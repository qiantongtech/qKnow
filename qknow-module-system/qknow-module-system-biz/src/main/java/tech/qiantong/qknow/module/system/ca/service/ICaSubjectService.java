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

package tech.qiantong.qknow.module.system.ca.service;

import tech.qiantong.qknow.module.system.ca.domain.CaSubject;

import java.util.List;

/**
 * 主体管理Service接口
 *
 * @author qknow
 * @date 2024-08-18
 */
public interface ICaSubjectService
{
    /**
     * 查询主体管理
     *
     * @param id 主体管理主键
     * @return 主体管理
     */
    public CaSubject selectCaSubjectById(Long id);

    /**
     * 查询主体管理列表
     *
     * @param caSubject 主体管理
     * @return 主体管理集合
     */
    public List<CaSubject> selectCaSubjectList(CaSubject caSubject);

    /**
     * 新增主体管理
     *
     * @param caSubject 主体管理
     * @return 结果
     */
    public int insertCaSubject(CaSubject caSubject);

    /**
     * 修改主体管理
     *
     * @param caSubject 主体管理
     * @return 结果
     */
    public int updateCaSubject(CaSubject caSubject);

    /**
     * 批量删除主体管理
     *
     * @param ids 需要删除的主体管理主键集合
     * @return 结果
     */
    public int deleteCaSubjectByIds(Long[] ids);

    /**
     * 删除主体管理信息
     *
     * @param id 主体管理主键
     * @return 结果
     */
    public int deleteCaSubjectById(Long id);
}
