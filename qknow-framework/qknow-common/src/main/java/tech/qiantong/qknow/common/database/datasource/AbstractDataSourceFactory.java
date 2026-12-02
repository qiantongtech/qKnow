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

package tech.qiantong.qknow.common.database.datasource;


import cn.hutool.db.ds.simple.SimpleDataSource;
import com.mongodb.client.MongoClients;
import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.api.StatefulRedisConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import tech.qiantong.qknow.common.database.DataSourceFactory;
import tech.qiantong.qknow.common.database.DbDialect;
import tech.qiantong.qknow.common.database.DbQuery;
import tech.qiantong.qknow.common.database.DialectFactory;
import tech.qiantong.qknow.common.database.constants.DbQueryProperty;
import tech.qiantong.qknow.common.database.constants.DbType;
import tech.qiantong.qknow.common.database.exception.DataQueryException;
import tech.qiantong.qknow.common.database.query.AbstractDbQueryFactory;
import tech.qiantong.qknow.common.database.query.CacheDbQueryFactoryBean;

import javax.sql.DataSource;

public abstract class AbstractDataSourceFactory implements DataSourceFactory {

    @Override
    public DbQuery createDbQuery(DbQueryProperty property) {
        property.viald();
        DbType dbType = DbType.getDbType(property.getDbType());
        DataSource dataSource = null;
        //判断不为kafka
        if (!dbType.getDb().equals(DbType.KAFKA.getDb())
                && !dbType.getDb().equals(DbType.MONGODB.getDb())
                && !dbType.getDb().equals(DbType.REDIS.getDb())
                && !dbType.getDb().equals(DbType.RABBITMQ.getDb())
                && !dbType.getDb().equals(DbType.HDFS.getDb())
                && !dbType.getDb().equals(DbType.FTP.getDb())
                && !dbType.getDb().equals(DbType.OSS_ALIYUN.getDb())) {
            dataSource = createDataSource(property);
        }
        DbQuery dbQuery = createDbQuery(property, dataSource, dbType);
        return dbQuery;
    }

    public DbQuery createDbQuery(DbQueryProperty dbQueryProperty, DataSource dataSource, DbType dbType) {
        DbDialect dbDialect = DialectFactory.getDialect(dbType);
        if (dbDialect == null) {
            throw new DataQueryException("该数据库类型正在开发中");
        }
        AbstractDbQueryFactory dbQuery = new CacheDbQueryFactoryBean();
        dbQuery.setDbQueryProperty(dbQueryProperty);
        dbQuery.setDataSource(dataSource);
        dbQuery.setDbDialect(dbDialect);
        //判断不为kafka
        if (!dbType.getDb().equals(DbType.KAFKA.getDb())
                && !dbType.getDb().equals(DbType.HDFS.getDb())
                && !dbType.getDb().equals(DbType.MONGODB.getDb())
                && !dbType.getDb().equals(DbType.REDIS.getDb())
                && !dbType.getDb().equals(DbType.RABBITMQ.getDb())
                && !dbType.getDb().equals(DbType.FTP.getDb())
                && !dbType.getDb().equals(DbType.OSS_ALIYUN.getDb())) {
            dbQuery.setJdbcTemplate(new JdbcTemplate(dataSource));
        } else if (dbType.getDb().equals(DbType.MONGODB.getDb())) {
            dbQuery.setMongoClient(MongoClients.create(dbQueryProperty.trainToJdbcUrl()));
        } else if (dbType.getDb().equals(DbType.REDIS.getDb())) {
            RedisURI uri = RedisURI.builder()
                    .withHost(dbQueryProperty.getHost())
                    .withPort(dbQueryProperty.getPort())
                    .withPassword(StringUtils.hasText(dbQueryProperty.getPassword()) ?
                            dbQueryProperty.getPassword().toCharArray() : null)
                    .withDatabase(Integer.parseInt(dbQueryProperty.getDbName()))
                    .build();
            RedisClient client = RedisClient.create(uri);
            StatefulRedisConnection<String, String> conn = client.connect();
            dbQuery.setRedisConnection(conn);
            dbQuery.setRedisClient(client);
        }
        return dbQuery;
    }

    public DataSource createDataSource(DbQueryProperty property) {
        SimpleDataSource dataSource = null;
        if (DbType.HIVE.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "org.apache.hive.jdbc.HiveDriver");
        } else if (DbType.DB2.getDb().equals(property.getDbType())) {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword(), "com.ibm.db2.jcc.DB2Driver");
        } else {
            dataSource = new SimpleDataSource(property.trainToJdbcUrl(), property.getUsername(), property.getPassword());
        }
        return dataSource;
    }
}
