# RuoYi-Vue-Plus → Quarkus 迁移计划

> 状态：v1.13（2026-11-27）。阶段 0～5 已完成；注解式数据权限、阶段 6 common-push 实时消息模块与阶段 7 common-oss 对象存储模块已补齐。推送基线完整 JVM 回归 41 套件、289 项全绿；OSS 专项 11 项测试全绿，系统模块编译与 Quarkus JVM 打包成功。新增 OSS 启动初始化后的完整 admin 回归已尝试，但连续出现 Redisson `RedisConnectionException` 后停止；真实 MinIO、浏览器 OSS 主路径与 native 执行仍未验收，native 工具链按既定方案在 CI 验证。

## 1. 目标与范围

把 RuoYi-Vue-Plus（v6.1.0，Java 21 / Spring Boot 4.1.2）的**最小管理后端**迁移到 Quarkus，项目代号 soy-plus：

- **首期范围**（与 README 一致）：登录/个人中心、系统管理（用户、角色、菜单、部门、岗位、字典、参数、通知）、基础审计与会话监控（操作日志、登录日志、在线用户）、SSE/WebSocket 实时消息与消息盒子。
- **暂缓**：workflow（Warm-Flow）、代码生成、SnailJob、SMS/邮件、AI/MCP、ES、多租户插件、ruoyi-extend 独立服务。
- **验收基准**：RuoYi-Vue-Plus 现有前端（plus-ui）**零改动**直连 soy-admin，首期功能全部可用；native 可执行文件构建通过并冒烟测试。

## 2. 已确认的技术决策

| 事项 | 决策 | 备注 |
|---|---|---|
| 框架 | Quarkus 3.40.1.1 + Kotlin 2.4.10 + Gradle 多模块 | 骨架已就绪 |
| ORM | `io.quarkiverse.mybatis:quarkus-mybatis-plus` **2.4.3（已验证）** | CRUD/QueryWrapper/分页/自动填充/逻辑删除集成测试通过；分页拦截器由扩展默认注册，勿重复注册 |
| 认证 | **vendor 方案落地**：`soy-common-satoken` 模块 + `sa-token-core`/`sa-token-jwt` **1.46.0（最新版）**，参考 quarkus-sa-token 运行时源码重写适配层；JWT 简单模式（同 RuoYi） | 登录/注解鉴权/Redis Dao/权限拒绝/登出/LoginHelper extras 集成测试通过；见 R1 结论 |
| Redis | Redisson 官方 Quarkus 扩展 `org.redisson:redisson-quarkus-30` **4.8.0（已验证）** | RBucket/RLock/RMapCache 测试通过；Redisson 4.x API 与 3.x 有差异（RMapCache.put 用 TimeUnit、RLock 无 delete） |
| API | **完全兼容 RuoYi 前端**：路径、`R{code,msg,data}`、列表 `R<PageResult{total,rows}>`（6.x 已无 TableDataInfo）、验证码、加密登录、clientid 头 | 旧骨架 ApiResponse{code=0} 已删除替换 |
| 运行形态 | **从一开始以 native 为目标**；已定：**native 构建放 CI（Linux + container-build），本地仅 JVM 验证** | 本机无 Docker/GraalVM/MSVC，不装本地工具链；workflow 见 `.github/workflows/ci.yml` |
| 数据库 | 复用 RuoYi 的 sys_* 表结构与初始数据（库名 soy_plus），不引入 Flyway（现阶段） | 密码 BCrypt 哈希直接兼容 |

## 3. 关键风险与对策

- **R1（已解决）quarkus-sa-token 无法直接用于 Quarkus 3**：Maven Central 最新 release 1.31.x（2022-12）；main 分支 pom 仍为 **Quarkus 2.13.3.Final + sa-token 1.31.0 + Redisson 3.17.6**（javax 命名空间），2024 年后的提交仅 CI 工作流。其 deployment 构件依赖 `quarkus-resteasy-reactive-jackson-deployment`（Quarkus 3.40 中已不存在），**作为依赖引入不可行**；"重写同名类覆盖"也无法修复构建期（deployment）类，故不采用。
  **结论：vendor 运行时源码**。已建 `soy-common-satoken` 模块，直接依赖 `sa-token-core` 1.46.0（满足"用最新版 sa-token、排除旧依赖"），参考上游 resteasy-reactive 模块重写约 10 个适配类：
  - `SaTokenContextForQuarkus`：继承 `SaTokenContextForThreadLocal`，Web 请求内从 `CurrentRequestManager` 构建 ModelBox；注意 1.46 的 `Staff.getModelBox()` 为空时**抛异常**，须用 `getModelBoxOrNull()`；
  - `SaRequest/SaResponse/SaStorageForQuarkus`：对接 RESTEasy Reactive 内部 API（3.40 仍可用）；1.46 新增 `getParamNames/getParamMap/getHost` 等已实现；
  - `SaTokenDaoRedisJackson`：Redisson + JsonJacksonCodec，语义对齐 RuoYi `PlusSaTokenDao`（TTL 毫秒→秒 +1 补偿）；`SaSession` 注册反射；
  - 构建期注册改为运行时 CDI：`StartupEvent` 装配 SaManager、`@Provider` 过滤器 + `ResourceInfo` 做注解鉴权（替代 InterceptorBindingRegistrarBuildItem）、`@ConfigMapping(prefix="sa-token")`；
  - `SaTokenExceptionMapper`：NotLogin→401、NotRole/NotPermission→403（body code），HTTP 状态与 R 信封的最终对齐放阶段 1。
  验证：`SaTokenIntegrationTest` 全绿（登录发 token、无 token 401、注解鉴权、Redis key 持久化、无权限 403、登出失效）。
  **补充（2026-11-11，#11 产品化）**：sa-token-core 的 `StpUtil.getExtra` 默认抛 `ApiDisabledException`，extra 能力必须集成 `sa-token-jwt`。与 RuoYi 一致接入 `StpLogicJwtForSimple`（JWT 简单模式：token 为 JWT 携带 extra，会话仍存 Redis），`SaTokenSetup` 启动时 `StpUtil.setStpLogic(...)`；`sa-token.jwt-secret-key` 走环境变量 `SOY_JWT_SECRET_KEY`（dev/test 默认同 RuoYi 开发值）。dao codec 启用 `DefaultTyping.NON_FINAL`（allow-all，同 RuoYi RedisConfig；注意 Jackson 2.22 的 TypeMatcher 是抽象类，用 `allowIfSubType(Object.class)`）。LoginUser/LoginHelper/RoleDTO/PostDTO/SaPermissionImpl 均为 Kotlin；`LoginHelperTest` 验证 extras 与 TokenSession 经 Redis 往返。
- **R2（高）native 兼容**：MyBatis-Plus、Sa-Token、Hutool、Caffeine、验证码字体、ip2region 等反射点需注册。对策：每阶段跑 native 构建 + 冒烟；反射配置集中放 `soy-admin/src/main/resources/META-INF/native-image/`；优先选纯库、少用动态代理。
- **R3（中）前端契约细节**：RuoYi 6.x 登录走 RSA+AES 加密、`clientid` 头、Bearer token、i18n 错误消息。对策：第 2 阶段用真实前端逐接口联调，维护契约清单（见 §6）。
- **R4（中）Spring 机制无对应物**：44 处自动装配、Spring Event、@Async、@ConfigurationProperties。对策：CDI（`@ApplicationScoped` + Event + Interceptor）、`@ConfigMapping`、`ManagedExecutor` 逐项替换，不做 Spring 兼容层。
- **R5（已解决）分页插件**：quarkus-mybatis-plus 默认注册 `MybatisPlusInterceptor`（`quarkus.mybatis-plus.pagination.enabled=true`），**再手动注册会产生双重 `LIMIT ? LIMIT ?`**。正确做法：启动时找到扩展已注册的拦截器，补 `DbType.MYSQL`；`MetaObjectHandler` 经 `GlobalConfigUtils` 装配（自动填充测试通过）。
- **R6（已修订 2026-11-11）Kotlin × LambdaQueryWrapper 不兼容**：Kotlin 属性引用编译为合成 lambda，MP 解析 `SerializedLambda` 报错。**原决策实体/Mapper 用 Java；用户明确偏好 Kotlin，修订为：全部优先 Kotlin**，类型安全查询改用 MP 的 `KtQueryWrapper`/`KtUpdateWrapper`（基于 KProperty，不依赖 SerializedLambda）；现有 4 个 Kotlin 实体保留不转 Java。注意：CDI Bean 类须 open（或 allopen）；Redis 会话模型（LoginUser）须非 final（dao 用 DefaultTyping.NON_FINAL）。
  **补充（2026-11-12，全量 Kotlin 化）**：应用户要求，剩余 37 个 Java 文件（core 契约/常量/工具、web ExceptionMapper/Jackson、satoken 适配层、RedisUtils）全部转为 Kotlin，源码 100% Kotlin；`soy-common-security` 废弃模块（CurrentUser/PermissionChecker 旧包装）已删除。要点：Kotlin `Long::class.java` 得到的是原始 `long.TYPE`，装箱类型须 `javaObjectType`（BigNumberSerializer 曾因此漏注册 boxed Long，大数→String 失效）；Java 平台类型转 Kotlin 后显式可空，`R.fail(msg)` 系列改 `String?`、调用方补 `!!`/安全调用；ServiceException 用 `override val message` + 流式 setter 保持 RuoYi API；常量 interface→object（const val / @JvmField），静态工具→object + @JvmStatic；库模块 CDI bean 显式 open（allopen 仅 soy-admin）。全量 48 测试绿（admin 39 + core 9）。

## 4. 阶段计划

### 阶段 0：基础设施验证（spike，先行攻关）
产出：可运行的技术验证分支 + 结论记录（更新本文档）。
- [x] quarkus-mybatis-plus 2.4.3 + MySQL：SysUser CRUD、QueryWrapper、分页拦截器、自动填充（MetaObjectHandler）、逻辑删除验证（`SysUserMapperTest` 通过）。LambdaQueryWrapper 见 R6。
- [x] Sa-Token 按 R1 vendor 方案攻关：登录、注解鉴权、Redis Dao、权限拒绝、登出在 quarkus-rest 下跑通（`SaTokenIntegrationTest` 通过）。token 续期随阶段 2 登录闭环验证。
- [x] redisson-quarkus-30 4.8.0：注入 RedissonClient、RBucket/RLock/RMapCache 验证（`RedissonClientTest` 通过）。
- [ ] native 基线：**改由 CI 执行**（用户决策：本地不装 Docker/GraalVM）。workflow 已含 native 构建（container-build）+ health 冒烟；待建远程仓库首跑，反射问题在 CI 迭代修复。
- [x] CI 雏形：`.github/workflows/ci.yml` 已建（JVM 测试 + native 构建/冒烟两条 job，MySQL/Redis service 容器，`script/sql/ry_vue.sql` 初始化）；待远程仓库落地后验证。
**验收**：三项扩展 JVM 下已验证可用 ✅；R1 路线已确定（vendor）✅；CI workflow 就绪 ✅；native 首跑与冒烟顺延到远程仓库建立后（阶段 1 开工的前置门禁）。

### 阶段 1：common 基础设施
产出：soy-common 各模块可用，风格与 RuoYi 契约对齐。
- [x] core：`R`/`PageResult` 替换现有 ApiResponse（**6.x 列表契约为 R<PageResult>，非 TableDataInfo**）；ServiceException/HttpStatus 对齐 RuoYi；PageQuery 归 mybatis 模块。
- [x] web：全局 ExceptionMapper（业务/校验/鉴权/兜底）、Jackson 配置（时间格式、Long→String 防精度丢失）；XSS/重复提交/限流另列（见下）。
- [x] satoken：阶段 0 成果产品化；LoginUser/LoginHelper（Kotlin）+ JWT 简单模式；直接以 StpUtil/LoginHelper 为准，不再保留 PermissionChecker/CurrentUserProvider 包装（soy-common-security 已从构建移除）。
- [x] mybatis：`soy-common-mybatis` 模块（Kotlin）：BaseEntity/BaseMapperPlus（selectVo 系列用 Jackson convertValue 替代 MapStruct，避免注解处理器；批量用 MP Db）/PageQuery（@BeanParam 可用）/InjectionMetaObjectHandler（登录用户或 -1）/MybatisExceptionMapper（唯一冲突→409、NotLogin→401）/拦截器补齐（DbType+overflow+乐观锁）。实体继承 BaseEntity；Mapper 泛型 V 暂用实体占位，阶段 2 引入 VO。KtQueryWrapper 验证通过（需 kotlin-reflect）。数据权限拦截首期不做。
- [x] redis：RedisUtils 等价工具（Redisson 4.8 API）、缓存常量 key 对齐 RuoYi（前端/监控页依赖 key 命名）。
- [x] push：独立 `soy-common-push` 模块（Kotlin/Quarkus），迁移 SSE、WebSocket、Redis 分布式消息与 `PushHelper`；复用 Sa-Token、Redisson 和 Jackson，消息服务接入见阶段 6。
- [x] oss：独立 `soy-common-oss` 模块（Kotlin/Quarkus），基于 AWS SDK v2 支持 S3/MinIO、上传下载删除、GET/PUT 预签名、默认与显式桶、配置缓存与客户端热重建；系统 OSS 服务/资源接入见阶段 7。
- [x] log：`soy-common-log` 模块（Kotlin）：`@Log` 注解 + `LogInterceptor`（CDI Interceptor 替代 Spring AOP LogAspect）+ `Event.fireAsync`/`@ObservesAsync` 异步落库（替代 AsyncManager），`OperLogRecorder`（soy-system）经 Jackson convertValue 转 SysOperLog 入库。要点：Jakarta Interceptors 2.2 已删除 `@Nonbinding`，改用 CDI 4.1 的 `jakarta.enterprise.util.Nonbinding`（仅 METHOD target，Kotlin 注解成员须 `@get:Nonbinding`），ArC 3.40 正常解析；方法名取 `ctx.method.declaringClass`（ArC target 是 `_Subclass`）；匿名请求 `LoginHelper.getLoginUser()` 改走 token 重载空值分支（`getTokenSession()` 对空 token 抛 SaTokenException 而非 NotLoginException）；sys_oper_log 多数字段 DB 默认 `''`，null 字段入库后为空串（同 RuoYi）。LoginInfoEvent（登录日志）与 operLocation（IP 归属地）顺延阶段 2/4。`OperLogTest` 3 例验证：登录用户采集/异常日志/匿名+不存响应。
- [x] web 防护：XSS/重复提交/限流（Kotlin）。XSS：quarkus-rest 无 Servlet API，改用 `XssRequestFilter`（ContainerRequestFilter @Priority(1)，反序列化前清洗 JSON 请求体）+ `XssParamConverterProvider`（String @QueryParam/@FormParam/@RestForm 经 ParamConverter 清洗，RESTEasy Reactive 对 String 参数确实走 provider）；GET/DELETE 与 Ant 风格 excludeUrls 放行（core 移植 Spring AntPathMatcher，3 单测）；core 提供 `@Xss` 校验注解 + XssValidator；清洗语义对齐 hutool RE_HTML_MARK（只删标签保留内容）。重复提交/限流：soy-common-redis CDI 拦截器（@RepeatSubmit APPLICATION+10 / @RateLimiter APPLICATION+20，LogInterceptor 最外层可记录拒绝），语义对齐 RuoYi（interval<1s 报错、key=REPEAT_SUBMIT_KEY+url+md5(token+":"+argsJson)、业务失败/异常释放 key；限流 combineKey 含 IP/集群客户端 id，SpEL 以最小 #param/#{#param}/#param.prop 解析器替代，依赖 -parameters）。i18n 顺延阶段 2，GuardMessages 内置中文默认文案。要点：库模块 @ConfigMapping 接口 Arc 能发现但 SmallRye 运行期注册缺失（SRCFG00027，Kotlin/Java 均复现）→ 改 @ConfigProperty 构造注入；自定义约束校验器所在模块必须 Jandex 索引（soy-common-core 未索引时 HV 静默 0 违规，补 index-dependency 修复）。`WebProtectionTest` 10 例验证：请求体/参数清洗、GET 放行、排除路径、@Xss 校验、重复提交拦截与失败/异常释放、限流计数与 IP 模板 key。
- [x] json：独立 `soy-common-json` 模块，迁入 Jackson 定制、`JsonUtils` 与 `@JsonPattern` 校验；时间、Long→String 等序列化语义与 RuoYi 对齐。
- [x] excel：独立 `soy-common-excel` 模块，基于 fesod-sheet 2.1.0，提供注解、转换器、合并单元格、监听器及导入导出封装；完整边界覆盖与 native 兼容验证仍按阶段验收推进。
- [x] core 树工具：迁移 `TreeBuildUtils` 至 `soy-common-core`，支持单根/多根树构建，部门树已实际接入。
**验收**：JVM 单元与集成测试通过；native 构建随 CI 首跑，见阶段 0。

### 阶段 2：认证与登录闭环（前端首次联调）
> 路径以 RuoYi 6.1.0 源码为准（2026-11-12 调研修正，旧稿 `/captchaImage` `/login` 有误）。
- [x] `/auth/code`（GET 验证码，math/char）：`WaveAndCircleCaptcha`（Kotlin 移植，hutool-captcha 5.8.47）+ `CaptchaMathEvaluator`（替代 Spring SpEL）+ `CaptchaResource`；Redis `global:captcha_codes:{uuid}` TTL 2min；`@RateLimiter` IP 60s/10。native 字体/AWT 注册待 CI。
- [x] `/auth/login`（POST，RSA+AES 解密、clientid/grantType 校验、验证码、密码 BCrypt、失败计数锁定、发 token）、`/auth/logout`（POST）：`AuthResource` + `PasswordAuthStrategy`（soy-admin）；`CryptoFilter`/`EncryptUtils`/`@ApiEncrypt`（soy-common-web，仅请求解密，响应加密暂缓）；`SysLoginService`/`ISysPermissionService`（soy-system）+ `SysClient`/`SysPost`/`SysLoginInfo`/`SysRoleMenuPermVo` 实体+Mapper、`LoginInfoEvent`+`SysLoginInfoRecorder` 异步落库；`LoginBody`/`PasswordLoginBody`/`LoginVo`（snake_case）。登录成功日志与最近登录信息内联处理（替代 RuoYi 登录成功监听器）；在线用户跟踪/欢迎推送/浏览器OS解析/IP归属地暂缓；i18n 用内置中文文案。
- [x] `/system/user/getInfo`（user/roles/permissions）、`/system/menu/getRouters`（菜单树→RouterVo 前端路由结构）：`SysUserResource`/`SysMenuResource`（soy-admin，`@SaCheckLogin`）；`ISysUserService.selectUserById`（复用 `BaseMapperPlus.selectVoById`+角色映射）、`ISysMenuService.selectMenuTreeByUserId/buildMenus`（soy-system）；`SysUserVo`/`SysRoleVo`/`UserInfoVo`/`RouterVo`/`MetaVo`；`SysMenu` 补 `activeMenu`/`ext`/`children` 与路由 helper（getRouteName/getRouterPath/getComponentInfo/isMenuFrame/isInnerLink/isParentView/innerLinkReplaceEach）；`SysMenuMapper.selectMenuTreeAll/selectMenuTreeByUserId`（raw SQL，`is_frame as frame`/`is_cache as cache` 别名对齐实体属性）；`StringUtils` 补 capitalize/ishttp/startWithAnyIgnoreCase/replaceEach。脱敏/翻译（avatarUrl/deptName）、数据权限忽略暂缓。
- [x] 个人中心（#22）：`GET /system/user/profile`（用户信息+角色组+岗位组）、`PUT /system/user/profile`（改资料，手机/邮箱唯一校验）、`PUT /system/user/profile/updatePwd`（改密，旧密码校验+新旧不同）。`SysProfileResource`（soy-admin，类级 `@SaCheckLogin` + `@RepeatSubmit`/`@Log(UPDATE)`，updatePwd 加 `@ApiEncrypt`）；`ISysUserService` 补 selectUserRoleGroup/selectUserPostGroup/checkPhoneUnique/checkEmailUnique/updateUserProfile/resetUserPwd；`ProfileUserVo`/`SysUserProfileBo`（soy-system）+ 控制器内嵌 `ProfileVo`/`SysUserPasswordBo`。头像上传/OSS、数据权限忽略、翻译字段暂缓。
**验收**：plus-ui 登录→首页→退出全流程真实浏览器通过；错误提示与原版一致；native 冒烟。
**进度（2026-11-12）**：#19 验证码完成，JVM 51 测试绿（admin 42 + core 9）。修复 `SaAnnotationFilter` 未捕获 `StopMatchException` 致 `@SaIgnore` 匿名接口 500 的缺陷（首个 `@SaIgnore` 资源暴露）。引入 hutool 5.8.47（core/captcha 已入 soy-common-web，crypto 随 #20；同版本保证 `getImageBase64()` 前端契约一致）。
**进度（2026-11-13）**：#20 登录闭环完成（`/auth/login` + `/auth/logout`），JVM 65 测试绿（admin 56 + core 9；新增 AuthLoginTest 9 + AuthLoginCaptchaTest 3 + AuthLoginEncryptTest 2）。覆盖：成功发 token/登出失效、最近登录更新、密码失败计数与锁定、用户不存在/停用、client 不存在/grantType 不匹配/不支持/停用、验证码错误/失效/正确、RSA+AES 加密体登录、缺加密头 403。修复 `SysDept` 多映射 `remark` 列（sys_dept 无此列）致超管登录 dept 查询 500 的缺陷。soy-admin 补 `quarkus-jackson`（ObjectMapper 编译期可见）。
**进度（2026-11-13）**：#21 getInfo/getRouters 完成，JVM 71 测试绿（admin 62 + core 9；新增 GetInfoTest 3 + GetRoutersTest 3）。覆盖：超管 getInfo（userId 字符串序列化、password 不泄露、permissions=`*:*:*`/roles=`superadmin`）、无角色用户 getInfo（空 permissions/roles）、未认证 401；超管 getRouters 菜单树（目录 Layout/alwaysShow/noRedirect、子菜单 component/name/meta.noCache、外链 meta.link）、无角色用户空路由、未认证 401。要点：菜单树查询用 raw SQL 并以 `is_frame as frame`/`is_cache as cache` 别名对齐实体属性（raw `@Select` 自动映射不走 `@TableField`）；`SysMenu.children` 标 `@TableField(exist=false)`；新 VO 经 `@RegisterForReflection`+`NativeReflectionConfig` 双注册。
**进度（2026-11-13）**：#22 个人中心完成（`/logout` 已随 #20 交付），JVM 79 测试绿（admin 70 + core 9；新增 ProfileTest 8）。覆盖：超管 profile（roleGroup=`超级管理员`/postGroup=`董事长`、userId 字符串序列化）、未认证 401、改资料并回读校验、手机号重复拒绝、邮箱格式校验失败、改密后新密码可登录/旧密码失败、旧密码错误、新旧密码相同。要点：`SysUserVo.password` 由 `@JsonIgnore` 改 `@JsonProperty(WRITE_ONLY)`——soyplus 用 Jackson `convertValue`（非 RuoYi MapStruct）做实体→VO 拷贝，`@JsonIgnore` 会连同反序列化一并跳过致改密拿不到密码哈希，`WRITE_ONLY` 保证 `selectUserById` 回填 password 而 getInfo 响应仍不泄露（对齐 RuoYi `@JsonIgnore+@JsonProperty` 写_only 语义）；`SysUserProfileBo.phoneNumber` 复用 hutool `RegexPool.MOBILE`（不新增 RegexConstants 包装）；`updateUserProfile` 以 `KtUpdateWrapper.set(非空)` 对齐 RuoYi `setIfPresent`；唯一校验用 `selectCount==0`（排除自身 userId）；类级 `@SaCheckLogin` 经 `SaAnnotationFilter.checkElementAnnotation` 生效；`@Log` 操作日志按 `EXCLUDE_PROPERTIES` 屏蔽 password/oldPassword/newPassword。头像上传/OSS、数据权限忽略、翻译字段（avatarUrl/deptName）暂缓。

### 阶段 3：系统管理 CRUD
按依赖顺序：参数/字典 → 岗位 → 部门 → 角色 → 菜单 → 用户 → 通知。
- [x] 参数配置（#32）：`SysConfigResource`（`/system/config`，类级 `@SaCheckLogin` + 方法级 `@SaCheckPermission`）list/getInfo/getConfigKey/add/edit/updateByKey/remove/refreshCache；`SysConfig`/`SysConfigMapper`/`SysConfigBo`/`SysConfigVo` + `ISysConfigService`/`SysConfigServiceImpl`（KtQueryWrapper/KtUpdateWrapper，RedisUtils 缓存 `sys_config:{configKey}` 永久 ttl=0，内置 Y 禁删，物理删除）。`ConfigTest` 14 项，全量回归 84 绿。Excel 导出/数据权限/字典翻译暂缓。
  - 关键适配（后续聚合复用）：① 请求体 BO 不得带 `@QueryParam` 字段，否则 RESTEasy Reactive 把请求体误判为 `@BeanParam` 致全字段为空；列表过滤改由 Resource 显式 `@QueryParam` 装配 BO。② 删除路径 `{configIds}` 用 `String` 手动 `split(",")`，不依赖 `List<Long>` 路径转换。③ 单对象可空返回用 `R.ok<Vo>().apply { data = vo }`。④ 实体含非空字段（如 `SysDictType.dictName/dictType` 默认 `""`）时，`KtQueryWrapper(Entity())` 会把非空实体字段拼成 `WHERE dict_name='' AND dict_type=''` 致查询恒空;改用 `KtQueryWrapper(Entity::class.java)` 仅传类型不传实例（全可空实体不受影响）。⑤ `in` 是 Kotlin 硬关键字，调用 MP 的 `.in(...)` 须反引号转义 `` .`in`(...) ``。
- [x] 字典管理（#33）：`SysDictTypeResource`（`/system/dict/type`）list/getInfo/add/edit/remove/refreshCache/optionselect + `SysDictDataResource`（`/system/dict/data`）list/getInfo/dictType/add/edit/remove；`SysDictData`/`SysDictDataMapper`（default `selectDictDataByType`）/`SysDictTypeBo`/`SysDictDataBo`/`SysDictTypeVo`/`SysDictDataVo` + `ISysDictTypeService`/`SysDictTypeServiceImpl`、`ISysDictDataService`/`SysDictDataServiceImpl`。RedisUtils 缓存 `sys_dict:{dictType}`（数据列表，Kryo5 序列化 `List<SysDictDataVo>` 往返已验证）与 `sys_dict_type:{dictType}`，永久 ttl=0;新增类型缓存空列表防穿透，改名同步迁移 data 并逐出旧键，已分配类型禁删（`{}已分配,不能删除`）。`dictType` 校验 `^[a-z][a-z0-9_]*$`。`DictTest` 22 项，全量回归 106 绿。Excel 导出/字典翻译/`@Lock4j`/`@Transactional` 暂缓。
- [x] 岗位管理（#34）：`SysPostResource`（`/system/post`）list/getInfo/add/edit/remove/optionselect；复用既有 `SysPost`（含非空字段 + `@TableLogic del_flag` 逻辑删除）/`SysPostMapper`（新增 `countUserPostById` @Select），扩展 `ISysPostService`/`SysPostServiceImpl`，新增 `SysPostBo`/`SysPostVo`。名称按部门唯一、编码全局唯一;禁用已分配用户岗位拦截（`该岗位下存在已分配用户，不能禁用!`）、删除已分配岗位拦截（`{}已分配，不能删除!`）;`toAjax(rows)` 语义。`PostTest` 16 项，全量回归 122 绿。`belongDeptId` 部门树搜索/`deptTree`/Excel 导出/`deptName` 翻译随部门聚合与相应功能补充。
- [x] 部门管理（#35）：`SysDeptResource`（`/system/dept`）list/getInfo/add/edit/remove/treeselect/roleDeptTreeselect + `SysDeptServiceImpl`，复用并扩展 `SysDept`/`SysDeptMapper`，新增 `SysDeptBo`/`SysDeptVo`。支持祖级路径维护、移动部门时批量更新子节点、父部门状态校验、数据范围校验、名称按父级唯一、子节点/用户占用禁删；部门树接入 `TreeBuildUtils`。`DeptTest` 覆盖树、CRUD、层级调整与删除约束。完整 `@DataPermission` 仍暂缓。
- [x] 角色管理（#40）：`SysRoleResource`（`/system/role`）list/getInfo/add/edit/remove/changeStatus + `SysRoleServiceImpl`，完成角色、角色菜单、角色部门关联维护，提供用户授权/取消授权、已/未分配用户分页查询。角色写操作加事务，超级管理员保护，列级权限更新避免空字段覆盖，逗号分隔 ID 按 RuoYi 契约解析；用户权限/自定义数据权限缓存同步失效。`RoleTest` 23 项通过。完整 `@DataPermission` 不在本次完成范围。
- [x] 菜单管理（#42～#44）：`SysMenuResource`（`/system/menu`）补齐 list/getInfo/treeselect/roleMenuTreeselect/add/edit/单删/cascade 删除与 getRouters；`SysMenuServiceImpl`/`SysMenuMapper` 补齐用户与角色菜单、权限查询、严格父节点过滤、路由元数据归一化及级联删除事务。修复 Kotlin `isFrame/isCache` 的 Jackson 字段映射、GET 查询参数绑定和逗号分隔 ID 转换，恢复 JSON 路由参数与权限格式校验。`MenuTest` 14 项覆盖 CRUD、过滤、树、角色授权、删除保护、级联关联清理及未认证请求；完整后端 JVM 回归 28 套件、207 项全部通过。
- [x] 系统管理 BO 请求绑定修复（#41）：参数、字典、岗位、部门、Client 的共享 BO 移除字段级 `@QueryParam`，恢复 add/edit/changeStatus 的 JSON 反序列化；列表与 POST 导出过滤在 Resource 方法显式绑定 `@QueryParam`，保留前端 query 契约。
- [x] 字典缓存一致性修正：字典类型/数据的读取、写入、逐出、刷新统一使用 `CacheUtils` 与 Redis key（`sys_dict:{dictType}`、`sys_dict_type:{dictType}`），不再混用 Quarkus `@CacheResult` 与 Redis 失效；22 项字典测试全部通过。
- [ ] 每个聚合：实体/Mapper/Service/Resource、`@SaCheckPermission`、`@Log`、校验、数据权限（部门树）、字典翻译。
- [x] 用户管理（#45～#47）：`SysUserResource`/`ISysUserService`/`SysUserServiceImpl` 补齐列表、详情、新增、修改、删除、启停、重置密码、解锁、角色授权、岗位选择与部门树；`SysUserMapper` 补齐导出查询，列表/详情回填部门名；用户、角色和岗位关系写操作恢复事务。GET 列表/导出/部门树显式绑定查询参数，逗号分隔 ID 统一使用 `StringUtils.splitTo`，空密码字段不覆盖原密码，响应不泄露密码。Excel 导入使用 RESTEasy Reactive `@RestForm` 接收文件并主动关闭上传流；动态部门下拉提供者以 `@Unremovable` 保留 CDI Bean。`UserTest` 20 项通过，覆盖过滤分页、密码安全、唯一校验、事务回滚、关联维护、超管保护、授权替换、导入导出、未认证拒绝与新增初始化路由尾斜杠兼容。完整 `@DataPermission`、手机/邮箱脱敏、OSS 头像翻译与昵称缓存失效仍暂缓；部门树懒加载暂缓。
- [x] 通知公告（#48～#50）：`SysNoticeResource` 补齐登录与权限保护、GET 列表显式查询参数绑定、分页及逗号分隔 ID 批量删除；`SysNoticeServiceImpl` 恢复标题/类型/创建人过滤、公告 ID 升序与创建人名称回填，复用 `UserService.selectUserNameById`。标题校验补齐字段级 `@Size`，保留 HTML 公告内容；新增、修改、删除沿用 `@Log`/`@RepeatSubmit`。`NoticeTest` 9 项通过，覆盖过滤分页、创建人翻译、详情、增改删、校验、富文本内容与未认证拒绝；完整后端 JVM 回归 30 个套件、234 项全部通过。实时 SSE/WebSocket 推送与消息盒子已在阶段 6 补齐。
**验收**：前端系统管理全部页面 CRUD + 导入导出可用；每聚合完成即跑一轮 native 构建。

### 阶段 4：审计与监控
- [x] 操作日志（#51～#53）：新增 `SysOperLogResource`（`/monitor/operlog`），对齐列表、POST 导出、逗号分隔 ID 批量删除与清空接口及 `monitor:operlog:*` 权限；导出、删除、清空接入 `@Log`。`SysOperLogServiceImpl` 补齐 CDI 作用域与类型安全查询，修复 `businessTypes` 数组被整体作为单个 IN 值的问题；Resource 显式绑定全部筛选参数，并同时支持 `businessTypes=1,2` 与重复参数。`SysOperLogBo`/`SysOperLogVo` 补 native 反射注册。`MonitorOperLogTest` 7 项覆盖分页排序、完整筛选与时间区间、多业务类型、Excel 字典翻译、删除/清空及登录/权限拒绝；连同既有异步落库测试共 10 项通过，完整 JVM 回归 31 套件、241 项全绿。`@Lock4j` 并发锁与 IP 归属地仍暂缓。
- [x] 登录日志（#54～#56）：新增 `SysLoginInfoResource`（`/monitor/loginInfo`），对齐列表、POST 导出、逗号分隔 ID 批量删除、清空及 `GET /unlock/{userName}` 账户解锁；列表/导出显式绑定 IP、账号、状态与时间区间，写操作接入权限与 `@Log`，解锁复用 `pwd_err_cnt:{username}` 和 `@RepeatSubmit`。`SysLoginInfoServiceImpl` 补齐 CDI 作用域、分页查询与默认 `info_id DESC` 排序，批量删除/清空改用类型安全包装器；BO/VO 补 native 反射注册。`MonitorLoginInfoTest` 7 项覆盖分页排序、筛选与时间边界、Excel 字典翻译、删除/清空、解锁幂等及全部接口登录/权限拒绝；完整 JVM 回归 32 套件、248 项全绿。`@Lock4j` 并发锁、IP 归属地与浏览器/OS 解析仍暂缓。
- [x] 在线用户（#57～#59）：新增 `SysUserOnlineResource`（`/monitor/online`），对齐管理员列表、IP/账号精确过滤、单条强退、当前账号设备列表及本人设备强退；`OnlineUserRecorder` 通过 CDI 注册到 Sa-Token 事件中心，登录时按原版 `online_tokens:{token}` 与 TTL 写入会话，注销、强退、顶号时同步清理。复用 Hutool 解析浏览器/OS，登录客户端信息从 `SaLoginParameter` extras 获取；`LoginHelper` 对失效 Token-Session 统一返回 null，避免本人强退后的审计拦截异常。VO 补 native 反射注册。`MonitorOnlineUserTest` 5 项覆盖缓存字段、精确过滤、设备隔离、强退/登出清理及登录权限拒绝。
- [x] 缓存监控（#60～#62）：新增 `CacheResource`（`/monitor/cache`）与 `CacheListInfoVo`，`GET /monitor/cache` 返回 Redis info、dbSize 和 `cmdstat_*` 调用次数饼图数据；`GET /monitor/cache/getKeys/{cacheName}` 按原版前缀规则返回键名，统一要求 `monitor:cache:list`。复用 Redisson 节点与 `RedisUtils.keys`，VO 补 native 反射注册。`MonitorCacheTest` 3 项覆盖信息结构、Long 字符串序列化、前缀匹配/空结果及登录权限拒绝。截至阶段 4 的完整 JVM 回归为 34 套件、256 项全绿；阶段 5 回归见下节。
**验收**：监控页全部可用；日志异步落库不阻塞请求。

### 阶段 5：收尾与交付
- [x] 已迁移模块全量浏览器回归：参数、字典、岗位、部门、角色、菜单、通知和用户完成创建/修改/删除；用户列表/详情、启停、重置密码、导入更新/导出与审计记录通过；`/system/log/operlog`、`/system/log/logininfo`、在线用户和缓存监控页面可用。
- [x] 关键边界：并发相同 POST 一次成功、一次返回「不允许重复提交，请稍候再试」；非法 token 返回 401；`MonitorOperLogTest` 覆盖无权限账号的 403。角色权限树变更未执行；真实 `test1` 浏览器登录未执行，原因是自动化 CAPTCHA 存储解码被安全策略阻止，不作为通过项。
- [x] 前端联调缺陷修复：用户导入 `updateSupport` 改为 `@QueryParam`，匹配 plus-ui 上传 URL；补齐 `GET /system/user/` 尾斜杠初始化路由；操作日志对 Jakarta `Response` 仅记录 HTTP 状态，避免把 Excel Base64 写入 `json_result`。专项回归 `UserTest` 20 项、`OperLogTest` 4 项、`MonitorOperLogTest` 7 项，共 31 项全部通过。
- [ ] native 性能/内存基线，反射配置清理；Dockerfile（native 微镜像）与部署脚本。四种 Dockerfile 已存在；2026-11-26 已确认本地 Docker VM（`192.168.88.129`）为 2 核、约 8 GiB 内存，资源满足 6 GB native-image 堆要求。native builder 镜像已拉取；VM 内容器启动正常，但 IDEA 托管的 Docker CLI 29.6.2 通过远程 API 执行 `docker run` 时附加输出流不返回，Quarkus 版本检查因此停滞。需更新 CLI 或改用 VM 内构建后重试。
- [x] 文档：README 更新、部署指南、架构说明与 RuoYi 差异清单；基础配置移除数据库账号默认值，生产密钥改为外部注入。消息模块的 SSE/WebSocket 适配、固定路由与验收边界见阶段 6。
- [x] 交付自检：`git diff --check` 通过；生产 profile JVM 包构建成功，使用 JDK 21 启动后 `/q/health/ready` 返回 UP。临时业务数据已通过 API 扫描确认清理。2026-11-27 推送模块迁移后完整 JVM 回归 41 套件、289 项全绿，0 失败/错误/跳过。
**验收边界**：已迁移模块的 JVM 与浏览器主路径通过；native 产物在干净环境部署、角色权限树变更、真实 `test1` 浏览器登录及浏览器端 SSE/WebSocket 消费仍待后续验收。

### 阶段 6：实时消息 common-push
- [x] 新建 `soy-common-push`，迁移 `PushPayloadDTO`/`PushDTO`、消息枚举/常量/配置、`PushHelper` 与传输分发；保留 RuoYi 静态调用风格和 `global:message` Redis topic。
- [x] SSE/WebSocket 会话注册表、同 token 顶号、身份安全的断开清理、SSE 背压/心跳/超时、WebSocket 发送超时/缓冲限制与禁用模式。
- [x] REST SSE 资源、Jakarta WebSocket Endpoint、WebSocket 显式 token 认证与 Origin 校验；补齐 `soy-admin` CDI 索引及 DTO native 反射注册。
- [x] `SysMessageServiceImpl` 恢复消息发送、消息 ID、消息盒子入库、通知/工作流分类与列表排序；消息盒子查询接口保持 `/resource/message/box`。
- [x] 单元与真实 JVM 集成验证：SSE 广播与主动断开、WebSocket 认证、ping/pong、定向 Redis 投递及缺失 token 拒绝；完整回归 41 套件、289 项全绿。
- [ ] 浏览器端 SSE/WebSocket 消费与消息中心验收；native 消息链路继续随 CI 验证。

### 阶段 7：对象存储 common-oss
- [x] 新建 `soy-common-oss`，基于 AWS SDK v2 `S3AsyncClient`/`S3TransferManager`/`S3Presigner` 实现 S3 兼容访问，支持 MinIO、默认/显式桶、上传下载删除及 GET/PUT 预签名。
- [x] `OssFactory` 按 `configKey` 缓存客户端并比较配置；启动加载 `sys_oss_config` 与 Redis 默认 key，配置变更在事务提交后同步清理缓存、关闭并懒重建客户端。
- [x] `SysOssResource`/`ISysOssService`/`SysOssServiceImpl` 保留文件列表、嵌套日期过滤、ID 查询、multipart 上传、下载、删除和 `ossExt`；private 桶返回 120 秒预签名 URL。
- [x] `SysOssConfigResource`/`SysOssConfigServiceImpl` 恢复配置 CRUD、默认状态切换、内置配置保护、缓存事件、nullable 字段更新语义和逗号分隔 ID 删除；启动观察器执行配置初始化。
- [x] Quarkus CDI 索引及 OSS 配置/实体/扩展 VO 的 native 反射注册；11 项单元与本地 S3 协议测试覆盖 URL、配置转换、对象键、选项、上传下载删除、缺失对象、显式桶、流/元数据及自定义域名预签名，全部通过。
- [x] `soy-system:compileKotlin` 与 `soy-admin:quarkusBuild -x test` 成功；README、架构、差异、迁移计划与部署文档已更新。
- [ ] 恢复本地 Redis 后补跑完整 admin JVM 回归（2026-11-27 已尝试，因连续 Redisson `RedisConnectionException` 停止）；连接真实 MinIO 验证互操作、私有 URL 过期、配置热更新及浏览器文件/配置主路径；native OSS 执行继续随 CI 验证。

## 5. 模块映射（RuoYi → soy）

| RuoYi | soy | 说明 |
|---|---|---|
| ruoyi-common/core | soy-common-core | R/PageResult、异常、常量与共享工具 |
| ruoyi-common/web + json + excel | soy-common-web / soy-common-json / soy-common-excel | Web 防护、Jackson 与 fesod 导入导出 |
| ruoyi-common/satoken + security | soy-common-satoken | Sa-Token vendor 适配层；无独立 soy-common-security |
| ruoyi-common/mybatis + redis | soy-common-mybatis / soy-common-redis | 类型安全持久化与 Redisson 缓存 |
| ruoyi-common/log | soy-common-log | 注解审计与异步事件落库 |
| ruoyi-common/push | soy-common-push | SSE/WebSocket 会话、Redis 分发与 PushHelper |
| ruoyi-common/oss | soy-common-oss | AWS S3 兼容客户端、预签名、缓存与热重建 |
| ruoyi-modules/system | soy-modules/soy-system | 系统管理与监控资源/服务 |
| ruoyi-api | soy-api/soy-api-system | 跨模块系统契约 |
| ruoyi-admin | soy-admin | Quarkus 应用组装、配置与 native 注册 |

## 6. 前端契约清单（阶段 2 起逐项核对）

- 响应：`R{code,msg,data}`；列表接口 `R<PageResult{total,rows}>`（**6.x 契约，无 TableDataInfo**）；code=200 成功、401 未认证、403 无权限、500 业务失败、601 警告。
- 认证头：`Authorization: Bearer <token>` + `clientid`；登录体 RSA 加密 AES key、AES 加密业务体（对齐 api-encrypt 约定）。
- 关键路径：`/auth/code` `/auth/login` `/auth/logout` `/auth/register` `/system/user/getInfo` `/system/menu/getRouters` `/system/user/*` `/system/role/*` `/system/menu/*` `/system/dept/*` `/system/post/*` `/system/dict/*` `/system/config/*` `/system/notice/*` `/monitor/*` `/resource/message` `/resource/message/close` `/resource/message/box` `/resource/oss/*` `/resource/oss/config/*`。
- 细节：Long  ID 序列化为字符串、日期 `yyyy-MM-dd HH:mm:ss`、字典翻译字段、菜单路由 meta 结构、i18n 错误消息。

### 6.1 阶段 2 登录闭环契约（2026-11-12 源码调研）

**验证码 `GET /auth/code`**（`@SaIgnore`，`@RateLimiter` IP 60s/10 次）
- 开关 `captcha.enable`；关闭→`R.ok({captchaEnabled:false,uuid:null,img:null})`。
- 开启：`uuid=simpleUUID()`，key=`global:captcha_codes:{uuid}`（`GlobalConstants.CAPTCHA_CODE_KEY`），TTL=`Constants.CAPTCHA_EXPIRATION`(2) 分钟。
- `type=math`→`MathGenerator(numberLength=1,false)`，code 经 SpEL 求值（去 `=`）；否则 `RandomGenerator(charLength=4)`。渲染 `WaveAndCircleCaptcha(160,60)`+`Font("Arial",BOLD,45)`（AWT，native 需字体注册）。
- 响应 record `CaptchaVo{captchaEnabled:Boolean, uuid:String, img:String(base64)}`。

**登录 `POST /auth/login`**（`@SaIgnore` `@ApiEncrypt`，body 为原始 String）
- 解密：`api-decrypt.enabled=true` 时，PUT/POST 带 `encrypt-key` 头→RSA 私钥解头得 AES key（base64）→AES 解 body；`@ApiEncrypt` 无头→403「没有访问权限，请联系管理员授权」。
- `LoginBody{clientId,grantType,code,uuid}` 校验→`clientService.queryByClientId(clientId)`；client 为空或 `grantType` 不在 `client.grantType`→`R.fail("auth.grant.type.error")`；`status!=0`→`R.fail("auth.grant.type.blocked")`。
- 策略 `IAuthStrategy.login(body,client,grantType)`（bean=`{grantType}AuthStrategy`）。`PasswordAuthStrategy`：解析 `PasswordLoginBody{username(2-30),password(5-30),code,uuid,clientId,grantType}`→验证码一次性校验（取后即删，过期/错误记登录失败日志）→`loadUserByUsername`（不存在`user.not.exists`/停用`user.blocked`）→`checkLogin` BCrypt+失败计数锁定→`buildLoginUser`→`LoginHelper.login`。
- 失败锁定：key=`pwd_err_cnt:{username}`（`CacheNames.PWD_ERR_CNT_KEY`），`maxRetryCount=5`、`lockTime=10` 分钟；达上限抛 `user.password.retry.limit.exceed`，未达抛 `user.password.retry.limit.count`；成功清计数。
- `buildLoginParameter(client)`：deviceType/timeout/activeTimeout + extra `clientid`/`clientAccessPath`/`clientIpWhitelist`。
- 响应 `LoginVo`（**snake_case** `@JsonProperty`）：`access_token`、`expire_in`、`client_id`（refresh_token/refresh_expire_in/scope/openid 预留）。
- 登录成功后 5s 延迟欢迎推送（`messageService`，**阶段 2 暂缓**）。

**登出 `POST /auth/logout`**：`loginService.logout()`→记 `sys_login_info`(LOGOUT)→`StpUtil.logout()`；`R.ok("退出成功")`。

**`GET /system/user/getInfo`**：`UserInfoVo{user:SysUserVo, permissions:Set<String>(menuPermission), roles:Set<String>(rolePermission)}`；user 经 `DataPermissionHelper.ignore(selectUserById)`，空→`R.fail("没有权限访问用户数据!")`。

**`GET /system/menu/getRouters`**：`menuService.selectMenuTreeByUserId(userId)`→`buildMenus`→`List<RouterVo>`。`RouterVo{name,path,hidden,redirect,component,query,ext,alwaysShow,meta:MetaVo,children}`（`@JsonInclude(NON_EMPTY)`）；`MetaVo{title,icon,noCache,link,activeMenu}`。

**个人中心 `/system/user/profile`**（类级 `@SaCheckLogin`）：`GET`→`ProfileVo{user:ProfileUserVo, roleGroup, postGroup}`（roleGroup/postGroup 为角色名/岗位名逗号拼接，空→`""`）；`PUT`（`@RepeatSubmit`/`@Log(UPDATE)`）改资料，`SysUserProfileBo{nickName(@Xss,≤30),email(@Email,≤50),phoneNumber(@Pattern MOBILE),gender,avatar}`，手机/邮箱非空时唯一校验（排除自身），冲突→「修改用户'{username}'失败，手机号码/邮箱账号已存在」；`PUT /updatePwd`（`@RepeatSubmit`/`@ApiEncrypt`/`@Log(UPDATE)`）`SysUserPasswordBo{oldPassword,newPassword(@NotBlank)}`，旧密码 BCrypt 校验、新旧不同，失败→「修改密码失败，旧密码错误」/「新密码不能与旧密码相同」。`ProfileUserVo` 不含 password/roles（避免脱敏），avatarUrl/deptName 翻译暂缓。

**权限来源**（`ISysPermissionService`）：超管(`userId=1761100000000000001`)→role=`SUPER_ADMIN_ROLE_KEY`、menu=`*:*:*`；否则 `roleService.selectRolePermissionByUserId` / `menuService.selectMenuPermsByUserId`。`dataScopeRoleMap` 由 `menuService.selectMenuPermsByRoleIds` 汇总。

**soyplus 现状（2026-11-13）**：登录闭环已建——`LoginUser`/`RoleDTO`/`PostDTO`/`LoginHelper`/`SaPermissionImpl`；实体 User/Role/Menu/Dept/DictType/OperLog + `SysClient`/`SysPost`/`SysLoginInfo`/`SysRoleMenuPermVo` 及 Mapper；`LoginBody`/`PasswordLoginBody`/`LoginVo`；encrypt 模块（`CryptoFilter`+`EncryptUtils`+`@ApiEncrypt`，仅请求解密）；`AuthResource`/`CaptchaResource`/`PasswordAuthStrategy`/`ISysLoginService`/`ISysPermissionService`；登录日志（`LoginInfoEvent`+`SysLoginInfoRecorder`）。#21 已建——`SysUserVo`/`SysRoleVo`/`UserInfoVo`/`RouterVo`/`MetaVo`、`SysUserResource`/`SysMenuResource`、`ISysUserService`/`ISysMenuService`、菜单树→路由（`SysMenu` 路由 helper + `selectMenuTreeAll`/`selectMenuTreeByUserId`）。#22 已建——个人中心 `SysProfileResource`（profile/改资料/改密）、`ProfileUserVo`/`SysUserProfileBo` + 内嵌 `ProfileVo`/`SysUserPasswordBo`、`ISysUserService` 角色组/岗位组/手机邮箱唯一校验/改资料/改密。**待建**：头像上传/OSS、响应加密、i18n 消息（现用内置 zh 默认）、在线用户/欢迎推送/浏览器OS/IP归属地、数据权限忽略、翻译字段（avatarUrl/deptName）。DB `sys_client` 已含 pc/app 种子。

## 7. 待定问题（逐步完善时确认）

1. ~~Excel 库选型~~ **已定（2026-11-24）**：使用 fesod-sheet 2.1.0，与 RuoYi 6.x 对齐；JVM 导入导出和动态下拉已验证，native 兼容继续随 CI 验证。
2. 验证码实现：easy-captcha（纯库）还是自绘；native 下 AWT/字体注册方案。
3. 数据权限是否首期启用（RuoYi 默认注解式，前端部门数据范围依赖它）。
4. soy-common-security 现有契约保留还是直接以 Sa-Token API 为准（倾向后者，减少包装）。
5. ip2region 登录地解析是否首期纳入。
6. 数据库初始化脚本来源与入库方式。**已落地**：RuoYi `script/sql/ry_vue.sql` 已复制到本仓库 `script/sql/ry_vue.sql`（934 行，24 表+种子数据），本地与 CI 均用它初始化；是否改库名/裁剪暂缓表待定。
7. ~~native 工具链选型~~ **已定（2026-11-07）**：native 放 CI（GitHub Actions，Linux runner + container-build），本地仅 JVM。待办：建远程仓库并首跑 workflow（默认按 GitHub Actions 编写，若托管 Gitee/其他需适配）。
8. ~~Kotlin × LambdaQueryWrapper（R6）~~ **已修订（2026-11-11）**：用户偏好 Kotlin，全部优先 Kotlin；类型安全查询用 `KtQueryWrapper`/`KtUpdateWrapper` 替代 LambdaQueryWrapper，实体保留 Kotlin。

## 8. 阶段 0 验证记录（2026-11-07）

**环境事实**：
- JDK 21 位于 `D:\Program Files\Java\jdk-21.0.11`（系统默认 java 是 1.8，gradlew 前必须 `export JAVA_HOME`）。
- MySQL 8.0.33 为 Windows 服务（root/password，库 soy_plus）；Redis 6.2.6 位于 `D:\dev\redis`，Git Bash 下 cygwin DLL 冲突，须经 `cmd /c start` 启动，redis-cli 同理。
- Maven Central 直连缓慢：`~/.gradle/init.d/aliyun-mirror.gradle` 将 Central 重定向到阿里云 public 仓库。
- 无 Docker/Podman/GraalVM；`C:\Program Files (x86)\Microsoft Visual Studio` 为空目录。

**关键结论**：
- quarkus-mybatis-plus 2.4.3：扩展默认注册分页拦截器，重复注册 → `LIMIT ? LIMIT ?`；MetaObjectHandler 可在 StartupEvent 经 GlobalConfigUtils 装配；`@TableLogic` 裸注解语义 = RuoYi 6.x 一致（**0 存在 / 1 删除**，不是旧版的 2）。
- Kotlin 属性引用不能用于 LambdaQueryWrapper（R6）；spike 用 QueryWrapper 字符串列名。
- redisson-quarkus-30 4.8.0：配置前缀 `quarkus.redisson.single-server-config.*`；Redisson 4.x API 变化（RMapCache.put(k,v,ttl,TimeUnit)、RLock 无 delete()、RBucket.set(v,Duration)）。
- sa-token-core 1.46.0 适配要点见 R1；依赖模块需 `quarkus.index-dependency."<name>".group-id/artifact-id` 才能被 CDI 发现（soy-system、soy-common-satoken 均已配置）。
- 测试基线：`:soy-admin:test` 三套件全绿（SysUserMapperTest / RedissonClientTest / SaTokenIntegrationTest），日志在 `build/spike/test-spike*.log`。
- CI/冒烟基建：新增 `quarkus-smallrye-health`（`/q/health/ready` 自动含 JDBC 数据源就绪检查，作为 native 冒烟探针）与 `quarkus-logging-json`（打包应用默认 prod profile，使 application-prod.properties 的 JSON 日志配置生效）；四实体补 `@RegisterForReflection`（扩展只注册 methods，MP TableInfo 初始化还需 fields）；`SaSession`+`SaTerminalInfo` 注册反射；`.github/workflows/ci.yml` 双 job（jvm-tests / native-build+冒烟）；`gradlew` 已补可执行位。
- JVM 冒烟已通过：`java -jar quarkus-run.jar`（SOY_DB_PASSWORD=password）→ `/q/health/ready` 返回 UP（含数据源检查）。
- sa-token 1.46 配置更名：`activity-timeout` → `active-timeout`（映射与装配已改）。
- 注意：本地 `gradle-wrapper.properties` 改为阿里云镜像（未提交）；提交到远程前建议保留官方 services.gradle.org URL，以免 CI 下载绕远。

## 9. 参考

- quarkus-sa-token 仓库：https://github.com/quarkiverse/quarkus-sa-token（已核实停留在 Quarkus 2.13.3 / sa-token 1.31.0；本项目 vendor 其运行时思路，源码克隆在 `build/quarkus-sa-token`）
- Redisson Quarkus 集成：https://redisson.pro/blog/advanced-redis-integration-with-quarkus.html（artifact: `org.redisson:redisson-quarkus-30`）
- quarkus-mybatis-plus：https://github.com/quarkiverse/quarkus-mybatis（Maven Central 最新 2.4.3）
- Redisson×Quarkus native 构建问题记录：https://m.blog.csdn.net/gitblog_00111/article/details/151548551