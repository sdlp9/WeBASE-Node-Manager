/**
 * Copyright 2014-2021 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */
package com.webank.webase.node.mgr.table;

import com.webank.webase.node.mgr.base.code.ConstantCode;
import com.webank.webase.node.mgr.base.enums.TableName;
import com.webank.webase.node.mgr.base.exception.NodeMgrException;
import com.webank.webase.node.mgr.table.entity.TbInfo;
import com.webank.webase.node.mgr.tools.NodeMgrTools;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * service of table
 */
@Log4j2
@Service
public class TableService {

    @Autowired
    private TableMapper tableMapper;
    @Autowired
    private SqlSessionFactory sqlSessionFactory;
    @Value("${spring.datasource.url}")
    private String dbUrl;
    @Value("${spring.datasource.username}")
    private String dbUser;
    @Value("${spring.datasource.password}")
    private String dbPwd;

    private boolean isDm() {
        return "dm".equals(sqlSessionFactory.getConfiguration().getDatabaseId());
    }

    /**
     * create table by groupId
     */
    public void newTableByGroupId(int groupId) {
        if (groupId == 0) {
            return;
        }

        String block = TableName.BLOCK.getTableName(groupId);
        String trans = TableName.TRANS.getTableName(groupId);
        String monitor = TableName.MONITOR.getTableName(groupId);
        tableMapper.createTbBlock(block);
        tableMapper.createTransHash(trans);
        tableMapper.createUserTransactionMonitor(monitor);
        if (isDm()) {
            // DM index names must be unique across all groups in the schema.
            tableMapper.createIndex(block, "block_number");
            tableMapper.createIndex(trans, "statistics_flag");
            tableMapper.createIndex(trans, "block_number");
            tableMapper.createIndex(trans, "trans_number");
            tableMapper.createIndex(monitor, "user_name");
            tableMapper.createIndex(monitor, "contract_name");
            tableMapper.createIndex(monitor, "create_time");
            tableMapper.createIndex(monitor, "modify_time");
        }
    }

    /**
     * deop table.
     */
    public void dropTableByGroupId(int groupId) {
        Instant startTime = Instant.now();
        log.info("start dropTableByGroupId. startTime:{}", startTime.toEpochMilli());
        if (groupId == 0) {
            return;
        }
        for (TableName enumName : TableName.values()) {
            dropTableByName(enumName.getTableName(groupId));
        }
    }

    /**
     * drop table by tableName.
     */
    private void dropTableByName(String tableName) {
        log.info("start drop table. name:{}", tableName);
        if (StringUtils.isBlank(tableName)) {
            return;
        }
        List<String> tableNameList = tableMapper.queryTables(getDbName(), tableName);
        if (tableNameList == null || tableNameList.isEmpty()) {
            log.warn("fail dropTableByName. not found this table, tableName:{}", tableName);
            return;
        }
//        int affectedRow = 1;
//        while (affectedRow > 0) {
//            affectedRow = tableMapper.deleteByTableName(tableName);
//            log.debug("delete table:{} affectedRow:{}", tableName, affectedRow);
//        }

        // drop table
        tableMapper.dropTable(getDbName(), tableName);
        log.info("end dropTableByName. name:{}", tableName);
    }

    /**
     * get db name.
     */
    private String getDbName() {
        if (StringUtils.isBlank(dbUrl)) {
            log.error("fail getDbName. dbUrl is null");
            throw new NodeMgrException(ConstantCode.SYSTEM_EXCEPTION);
        }
        if (isDm()) {
            return dbUser;
        }
        String subUrl = StringUtils.substringBefore(dbUrl, "?");
        String dbName = subUrl.substring(subUrl.lastIndexOf("/") + 1);
        return dbName;
    }

    /**
     * get db info.
     */
    public TbInfo getDbInfo() {
        if (StringUtils.isBlank(dbUrl)) {
            log.error("fail getDbName. dbUrl is null");
            throw new NodeMgrException(ConstantCode.SYSTEM_EXCEPTION);
        }
        URI uri = URI.create(StringUtils.substringBefore(StringUtils.removeStart(dbUrl, "jdbc:"), "?"));
        return new TbInfo(uri.getHost(), uri.getPort(), dbUser, NodeMgrTools.encodedBase64Str(dbPwd));
    }
}
