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

package tech.qiantong.qknow.module.ai.dal.mapper.modelMarket;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import tech.qiantong.qknow.module.ai.controller.admin.modelMarket.vo.AiApiKeyPageReqVO;
import tech.qiantong.qknow.module.ai.dal.dataobject.modelMarket.AiApiKeyDO;
import tech.qiantong.qknow.mybatis.core.mapper.BaseMapperX;

/**
 * API秘钥Mapper接口
 *
 * @author qknow
 * @date 2025-12-23
 */
public interface AiApiKeyMapper extends BaseMapperX<AiApiKeyDO> {
    @Select({"""
            <script>
            select aak.platform
            from ai_api_key aak
            where aak.del_flag = 0
            	and aak.valid_flag = 1
            	and aak .status <![CDATA[ <> ]]> 0
            <if test='reqVO.name != null and reqVO.name != "" ' >
                and aak.name like concat('%',#{reqVO.name},'%') \s
            </if>
            group by aak.platform
            </script>
            """})
    Page<AiApiKeyPageReqVO> selectPage(IPage<AiApiKeyPageReqVO> page,
                                @Param("reqVO") AiApiKeyPageReqVO reqVO);
}
