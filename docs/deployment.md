# Soy Plus deployment guide

本指南覆盖已验证的 JVM 交付路径。native 产物仍由 CI 容器构建并执行就绪探针；本机没有 native 工具链，不能把本地 JVM 结果当作 native 验收。

## 1. 环境要求

- JDK 21
- MySQL 8，数据库 `soy_plus`
- Redis 6+，database `0`
- RuoYi 前端及反向代理（生产环境推荐同源部署）
- 进程管理器或容器平台

后端默认监听 `0.0.0.0:8080`，不包含全局 `/api` 前缀。

## 2. 初始化数据库

只对空库执行一次：

```bash
mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u <db-user> -p soy_plus < script/sql/ry_vue.sql
```

脚本包含 RuoYi 种子账号、菜单和权限。首次登录后立即修改默认管理员密码。后续升级先备份数据库；本项目当前不提供自动 schema migration。

## 3. 准备密钥

生产环境必须通过密钥管理设施或进程管理器注入以下变量，不要把真实值写入仓库、镜像层或命令行历史。

```bash
export SOY_DB_USERNAME='<db-user>'
export SOY_DB_PASSWORD='<db-password>'
export SOY_DB_JDBC_URL='jdbc:mysql://<db-host>:3306/soy_plus?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai'
export SOY_REDIS_ADDRESS='redis://<redis-host>:6379'
export SOY_JWT_SECRET_KEY='<high-entropy-secret>'
export SOY_API_DECRYPT_PRIVATE_KEY='<base64-pkcs8-private-key>'
```

- `SOY_JWT_SECRET_KEY`：使用高熵随机值，例如 `openssl rand -base64 48` 的输出。
- `SOY_API_DECRYPT_PRIVATE_KEY`：Base64 编码的 PKCS#8 RSA 私钥 DER 内容，不含 PEM 头尾。必须与前端加密公钥成对。
- 生成一对新的 2048 位 RSA 密钥时，可执行：

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
openssl pkey -in private.pem -pubout -outform DER | openssl base64 -A
openssl pkcs8 -topk8 -nocrypt -in private.pem -outform DER | openssl base64 -A
```

第一行 Base64 输出作为前端公钥，第二行作为 `SOY_API_DECRYPT_PRIVATE_KEY`。开发/测试 profile 内置的 RuoYi 公钥仅用于本地联调，生产环境必须替换。生产 profile 没有 JWT 或 RSA 私钥回退值，缺少任一必需变量都会在启动阶段失败。更换密钥后需同步更新前端配置并使旧登录态失效。

`api-decrypt.enabled` 默认开启。关闭加密会破坏现有 RuoYi 登录契约，只应在明确调整前端后使用。

## 4. 构建 JVM 交付物

```bash
export JAVA_HOME='/path/to/jdk-21'
./gradlew :soy-admin:clean :soy-admin:build -Dquarkus.profile=prod --console=plain
```

构建产物：

```text
soy-admin/build/quarkus-app/
├── quarkus-run.jar
├── app/
├── lib/
└── quarkus/
```

必须部署整个 `quarkus-app` 目录；`quarkus-run.jar` 不是 uber-jar。可用归档保存可执行权限：

```bash
tar -C soy-admin/build -czf soy-admin-jvm.tar.gz quarkus-app
```

目标机解压后启动：

```bash
mkdir -p /opt/soyplus
tar -xzf soy-admin-jvm.tar.gz -C /opt/soyplus
java -Dquarkus.profile=prod -jar /opt/soyplus/quarkus-app/quarkus-run.jar
```

不要在源码目录中直接运行生产 profile。为进程配置独立用户、只读应用目录、受限的日志目录和自动重启策略。

## 5. 启动与健康检查

```bash
curl --fail http://127.0.0.1:8080/q/health/ready
```

就绪检查通过后再接入前端流量。生产 profile 输出 JSON 格式的 WARN 级别日志；登录、权限和审计接口均需要有效令牌，监控接口还要求对应权限。

反向代理应保留 `Authorization`、`clientid` 和 `encrypt-key` 请求头，并按前端配置去除 `/dev-api` 等代理前缀。启用 TLS，限制管理接口的网络访问范围，并确保代理超时长于普通 API 请求。

## 6. 对象存储配置

OSS 凭证保存在 `sys_oss_config`，不使用 `SOY_*` 环境变量注入。部署前准备 S3 API endpoint、access key、secret key、已创建的 bucket 和网络访问权限；敏感配置只通过受控管理入口写入数据库，不要提交到仓库。

MinIO 示例：

| 配置项 | 示例 / 说明 |
|---|---|
| `configKey` | `minio-local`，客户端缓存和文件记录的存储标识 |
| `endpoint` | `127.0.0.1:9000`，填主机和端口，不要重复填写协议 |
| `isHttps` | 本地 HTTP 实例选 `N`；生产 TLS 实例选 `Y` |
| `bucketName` | 预先创建且应用账号有权读写的桶 |
| `accessKey` / `secretKey` | 最小权限的 MinIO 访问凭证 |
| `region` | 可留空，AWS SDK 默认使用 `us-east-1` |
| `accessPolicy` | `0` private、`1` public、`2` custom；private 返回 120 秒有效的预签名 URL |
| `status` | 仅一个配置为 `Y`，作为默认上传配置 |

非云厂商 endpoint 默认启用 path-style 访问，适配 `http://host:9000/bucket/key`。启动时会读取数据库配置并初始化 Redis 默认配置 key；修改或切换默认配置后，当前实例在事务提交后同步清理旧缓存与客户端，下一次调用按新配置重建。配置变更不会跨实例自动传播，多实例部署时其他实例需主动刷新缓存/客户端或重启。

上线前至少验证配置列表/详情、默认状态切换、文件上传、列表与 ID 查询、私有 URL 过期、下载和删除。现有本地验证仅覆盖 11 项单元/S3 协议测试与 JVM 打包，未连接真实 MinIO，也未执行浏览器 OSS 主路径；不能把协议 fixture 结果视为 MinIO 验收。

## 7. 回归与发布检查

发布前至少完成：

```bash
./gradlew test --console=plain
git diff --check
```

完整后端 JVM 回归需要可用的 MySQL/Redis。前端还需单独验证：

- 验证码、加密登录、退出、令牌过期和权限不足。
- 系统管理 CRUD、导入导出、树形选择与批量操作。
- 审计日志、在线用户强退和缓存监控。
- 重复提交及关键写操作并发行为。

2026-11-26 的本地回归结果：完整 JVM 测试 34 个套件、259 项全部通过；专项回归 31 项全部通过。`plus-ui` 6.1.0 已完成参数、字典、岗位、部门、角色、菜单、通知和用户的浏览器 CRUD，以及审计/监控页面、用户导入更新/导出、重复提交与非法 token 拒绝。角色权限树变更和真实 `test1` 浏览器登录未执行，权限不足由 JVM 集成测试覆盖；SSE 消息仍暂缓并存在 MIME 类型告警。

2026-11-27 OSS 迁移后的专项结果为 11 项测试全部通过，`soy-system` 编译和 Quarkus JVM 打包成功。新增启动初始化后已尝试完整 admin 回归，但测试在 Redisson `RedisConnectionException` 处连续失败，因此停止本次运行；完整回归必须在恢复 Redis 后补跑，见第 6 节的 MinIO 与浏览器验收边界。

## 8. Native 交付

CI 使用以下参数构建 native runner：

```bash
./gradlew :soy-admin:quarkusBuild -x test --console=plain \
  -Dquarkus.native.enabled=true \
  -Dquarkus.native.container-build=true \
  -Dquarkus.native.native-image-xmx=6g \
  -Dquarkus.package.jar.enabled=false
```

runner 位于 `soy-admin/build/*-runner`。CI 会启动 runner 并请求 `/q/health/ready`，但当前流水线只上传冒烟日志，不发布 runner 或容器镜像。生产 native 镜像、性能/内存基线及干净环境部署仍需后续交付，不能仅凭 JVM 测试声明完成。

2026-11-26 已确认本地 Docker VM（`192.168.88.129`）为 2 核、约 8 GiB 内存，资源满足上述 6g native-image 堆及系统开销要求。VM 内容器启动正常，但 IDEA 托管的 Docker CLI 29.6.2 通过远程 API 执行 `docker run` 时附加输出流不返回，Quarkus 的 GraalVM 版本检查因此停滞。需将 CLI 更新到与服务端一致的 29.10.1，或改在 VM 内执行构建；CI 仍是正式交付路径。

## 9. 回滚

回滚应用前停止写入并保留数据库备份。由于没有自动迁移，应用回滚不等于数据库回滚；先确认旧版本能读取升级后的表结构，再恢复旧 `quarkus-app`。JWT 密钥变更会使已有令牌失效，RSA 密钥变更会要求前端同步更新。
