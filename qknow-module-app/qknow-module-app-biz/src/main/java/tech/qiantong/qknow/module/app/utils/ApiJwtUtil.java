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

package tech.qiantong.qknow.module.app.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtParser;
import org.springframework.stereotype.Component;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2024-04-18 14:07
 **/
@Component
public class ApiJwtUtil {

    //TOKEN过期时间 默认7天
    public static final long TOKEN_EXPIRE_TIME = 1000L * 60 * 60 * 24 * 7;

    //Refresh-Token过期时间 默认30天
    public static final long REFRESH_TOKEN_EXPIRE_TIME = 1000L * 60 * 60 * 24 * 30;

    public static final String TOKEN_KEY = "API_TOKEN";

    public static final String REFRESH_TOKEN_KEY = "REFRESH_API_TOKEN";

    private static JwtParser jwtParser;



    /**
     * 通过token获取username
     *
     * @param token
     * @return
     */
    public static String getUsername(String token) {
        Jws<Claims> jws = jwtParser.parseClaimsJws(token);
        if (jws != null) {
            Claims claims = jws.getBody();
            if (claims != null) {
                return claims.getSubject();
            }
        }
        return null;
    }

}
