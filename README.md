# 节点管理服务
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg?style=flat-square)](https://webasedoc.readthedocs.io/zh_CN/latest/docs/WeBASE/CONTRIBUTING.html)
[![CodeFactor](https://www.codefactor.io/repository/github/webankblockchain/webase-node-manager/badge)](https://www.codefactor.io/repository/github/webankblockchain/webase-node-manager)
[![Code Lines](https://tokei.rs/b1/github/WeBankBlockchain/WeBASE-Node-Manager?category=code)](https://github.com/WeBankBlockchain/WeBASE-Node-Manager)
[![license](http://img.shields.io/badge/license-Apache%20v2-blue.svg)](http://www.apache.org/licenses/)
[![GitHub (pre-)release](https://img.shields.io/github/release/WeBankBlockchain/WeBASE-Node-Manager/all.svg)](https://github.com/WeBankBlockchain/WeBASE-Node-Manager/releases)

## 简介
WeBASE-Node-Manager处理前端页面所有web请求，管理各个节点的状态，管理链上所有智能合约，对区块链的数据进行统计、分析，对异常交易的审计，私钥管理等。 详细介绍请查看[WeBASE-Node-Manager在线文档](https://webasedoc.readthedocs.io/zh_CN/latest/docs/WeBASE-Node-Manager/index.html)

## 数据库配置

在 `conf/application.yml` 的 `spring.datasource` 下配置数据库。省略 `db-type` 时默认使用 MySQL，设为 `dm` 时使用达梦 DM8。MyBatis 根据实际 JDBC 连接选择 SQL。达梦启动日志中应出现 `MyBatis databaseId=dm`。以下是节点管理服务的达梦配置示例。

```yaml
spring:
  datasource:
    db-type: dm
    url: jdbc:dm://127.0.0.1:5236
    username: WEBASE_NODE
    password: ${WEBASE_DB_PWD}
```

升级前备份 `conf`。更新配套的 `apps`、`lib`。打包运行时只加载当前 JAR 内的 `mapper/*.xml`，旧版 `conf/mapper/` 不再生效。启动日志中可核对加载的 XML 数量和 JAR 路径。移除旧的 `database` 配置段、`spring.datasource.driver-class-name` 和 `mybatis.configuration.database-id`。也可保留模板默认值，通过以下环境变量配置普通部署和 Docker。直接填写 `url` 时，连接地址、端口和库名以该 URL 为准。

| 参数 | 说明 |
| --- | --- |
| `WEBASE_DB_TYPE` | `mysql` 或 `dm`，默认 `mysql` |
| `WEBASE_DB_IP` | 数据库地址，默认 127.0.0.1 |
| `WEBASE_DB_PORT` | 达梦默认 5236，MySQL 默认 3306 |
| `WEBASE_DB_UNAME`、`WEBASE_DB_PWD` | 当前服务的数据库用户名和密码 |
| `WEBASE_DB_NAME` | 仅 MySQL 使用，默认 webasenodemanager |

### 达梦首次部署

1. 使用 DM8 的 MySQL 兼容模式（`COMPATIBLE_MODE=4`），保留字符串大小写。为节点管理服务分配专用用户和默认模式。与 Sign 分开，两者的 `tb_user` 结构不同。该用户需能在自己的模式内创建表和索引、读写数据及删除群组表。
2. 使用上述用户连接空模式。依次执行 `script/dm/webase-ddl.sql`、`script/dm/webase-dml.sql`，再执行 `script/dm/webase-check.sql`。两个检查结果都应为 `OK`。初始化数据只执行一次。原 `script/webase.sh` 仅用于 MySQL。
3. 在新目录解压服务包，执行 `cp -r conf_template conf`，设置数据库参数。核对端口、链的加密类型、签名服务地址和其他原有配置。使用新包配套的 `apps` 和 `lib`，不要混入旧依赖。
4. 使用 JDK 8 执行 `bash start.sh`，查看 `log/node-manager.out`。默认版本接口为 `http://127.0.0.1:5001/WeBASE-Node-Manager/config/version`。首次登录后修改初始管理员密码。
5. 在验收环境接入前置服务，核对群组、区块高度、交易列表、合约保存及重复同步。每个群组会创建区块、交易哈希、交易监管三张表。达梦监管表使用普通索引，不沿用旧版 MySQL 的固定日期分区。

### 已有数据升级

已有达梦库可用节点管理服务的数据库用户运行只读脚本 `script/dm/webase-schema-check.sql`。两个查询分别检查基础表和各群组的动态表，只列出缺表或缺列的项目。先确认基础表 TB_GROUP 存在，再运行第二个查询。脚本不校验列类型、索引和约束。

切换参数不会搬迁已有数据。升级前备份原目录和数据库。继续使用 MySQL 时保留原库。迁往达梦时，先在独立模式迁移基础表及群组表，核对角色、账户、合约、区块高度和各表自增起点，避免重放空库初始化数据。切换前保留可回退的旧服务与原库。

## 贡献说明
请阅读我们的贡献文档，了解如何贡献代码，并提交你的贡献。

希望在您的参与下，WeBASE会越来越好！

## 社区
联系我们：webase@webank.com
