# 反编译说明（DECOMPILE-NOTES.md）

## 输入与工具

- 输入：`../server-backup-20261202/blog-1.0.0.jar`（58M，md5 与服务器端一致），
  Spring Boot 3.3.5 / Java 17，`com.mengweizhan.blog`，Maven 打包。
- 反编译器：CFR 0.152（https://github.com/leibnitz27/cfr/releases/download/0.152/cfr-0.152.jar）。
  本机原本没有 Java；从 Adoptium 下载 Temurin JDK 17.0.21.1（`/opt/jdk17`，仅本机工具，
  不在交付物内）完成反编译与编译验证。apt update 在本机网络下卡住未用。
- 数据库结构：`../server-backup-20261202/mengweizhan_new-20261202.sql` 的 CREATE TABLE 部分。

## 反编译结果

- jar 内应用类 **94 个**（`BOOT-INF/classes/com/mengweizhan/blog/`），CFR 产出 **87 个 .java 文件**
  （`src/com/mengweizhan/blog/`）：差额 7 个是内部类，CFR 在 jar 模式下会丢弃内部类声明，
  已逐个单独反编译找回并插回外层文件（见下）。
- 依赖 jar **74 个**（`BOOT-INF/lib/`，清单见 `BOOT-INF-lib.txt`），pom.xml 草稿据此反推。
- **编译验证：全部 94 个类可编译通过**（javac 17，classpath 为 jar 内全部依赖，
  `-encoding UTF-8`；仅剩 unchecked 警告，无错误）。
  验证命令：`javac -nowarn -encoding UTF-8 -cp "/tmp/mwz-jar/BOOT-INF/lib/*" -d <out> $(find src -name "*.java")`。

## 反编译后做过的人工整理（共 7 类改动）

1. **Java record 展开还原**（30 个 DTO 文件）：CFR 把 record 展开成“字段 + 显式构造器 + 访问器”，
   其中字段声明在 record 里是非法的。已删去冗余字段、显式标准构造器与平凡访问器，
   只留 record 头与真正的业务方法（如 `BlogDetail.from(...)`、`AdminBlogItem.from(...)`）。
   `PageResponse<T>` 是泛型 record，需单独处理（见下）。
2. **内部类找回**（CFR jar 模式的坑）：以下 5 个内部类在 jar 模式输出里完全缺失，
   已逐个对 `$Outer$Inner.class` 单独反编译并插回外层文件：
   - `LoginResponse.UserInfo(uid, username, nickName)`
   - `TokenService.TokenInfo(uid, username, expiresAt)`
   - `AuthService.AuthException extends RuntimeException{code, httpStatus}`（GlobalExceptionHandler
     用 `e.code` / `e.httpStatus` 两个公开字段，与找回的定义一致）
   - `SubjectController.SubjectDetail(subject, items)` 与
     `SubjectController.SubjectBlogItem(item_uid, blog_uid, blog_oid, title, sort, cover_url)`
   - `TaxonomyController$1/$2` 是 `new TypeReference<List<...>>() {}` 匿名类，CFR 输出为
     `new /* Unavailable Anonymous Inner Class!! */`，已按上下文还原为两个 TypeReference 匿名类。
3. **`(Object)` 强制转换剥离**（16 个文件）：CFR 在泛型调用处插入的 `(Object)` 会破坏类型推断
   （如 `findById((Object)id)` 导致 ID 类型被推断为 Object）。已全部去掉；
   唯一例外是日志 varargs 处的 `(Object)` 去掉后同样可编译，故统一去掉。
4. **泛型补全**（约 20 处）：CFR 丢失了局部变量的泛型参数（如 `Page result = ...`、
   `List candidates = ...`），导致 lambda 里 `b.file_uid` 等字段访问报错。
   已按被调 Repository 方法的返回类型补全：`Page<Blog>`、`Page<Question>`、`Page<Comment>`、
   `Page<User>`、`Page<Picture>`、`Page<SysLog>`、`Page<WebVisit>`、`List<Subject>`、
   `List<SubjectItem>`、`List<Blog>`、`List<String>`、`List<User>`、`List<Object[]>` 等。
5. **RedisTokenStore.revokeAllForUser 重写**：CFR 把带标签的 try-with-resources 循环
   还原成一段带 `block12:`/`finally` 的非法结构（`'finally' without 'try'`）。
   已按原意重写为等价的 try-with-resources：SCAN `mwz:token:*`（每次 200 个），
   逐条解析 JSON，uid 匹配则删除；单条解析失败跳过。
6. **AdminAuditInterceptor.deriveOp 修复**：CFR 把 switch 里对 `base` 的赋值还原成
   无用的局部变量 `String string2 = "BLOG";`，导致 `base` 可能未初始化。
   已按分支含义还原为 `base = "BLOG"` / `"SORT"` / … / `"ADMIN"`。
7. **其他小修**：`BlogService` 里 `char_count`（Long）赋值 `String.length()`（int）处加 `(long)` 转换；
   `CommentService` 里 raw Map 的 `getOrDefault` 结果加 `(String)` 转换；
   `CommunityController` 的 raw `Optional` 改为 `Optional<Question>`；
   `AdminAuditInterceptor` 里 `Object object` 改为 `String object`；
   `PageResponse` 泛型 record 的冗余体单独重写为空 record。

## 未能完全还原的部分（反编译固有限制）

- **原始注释、局部变量名**：全部丢失。CFR 生成的变量名多为 `var1`/`string2` 风格
  （Repository 接口的方法参数名即为 `var1`、`var2`），已按可读性保留原样；
  重建时如需改名，以 `@Param` 注解与调用点为准。
- **AuthService / BlogService / LoginGuard 头部的
  `Exception performing whole class analysis ignored`**：CFR 的分析提示，
  不是错误；这两个类的代码完整且已编译通过。
- **Lambda 与 switch 表达式**：个别复杂表达式由 CFR 还原为带标签的块结构，
  语义与原字节码一致，但可读性一般；重建时可按 DECOMPILE-NOTES 与源码对照重写。
- **application.yml**：jar 内原文件已原样复制到本目录（`application.yml`），
  密钥全部走环境变量，文件内无敏感值。
- **未反编译的内容**：Spring Boot 启动加载器类（`org/springframework/boot/loader/`）与
  74 个依赖 jar 均未反编译——它们是公开依赖，用 Maven 重新拉取即可。

## 目录结构

```
backend-decompiled/
  src/com/mengweizhan/blog/   # 反编译 + 整理后的源码（87 个 .java，94 个类，可编译）
    BlogApplication.java
    config/  controller/  dto/  entity/  repository/  service/
  pom.xml                     # 反推的 pom 草稿（Spring Boot 3.3.5 / Java 17）
  application.yml             # jar 内原样复制的配置（密钥走环境变量）
  BACKEND-SCHEMA.md           # 18 张表 + 1 个视图的建表清单
  BACKEND-API.md              # 60 个接口的 method + 路径 + 入参/出参
  BOOT-INF-lib.txt            # jar 内 74 个依赖 jar 清单
  classes.txt                 # jar 内 94 个应用类清单
  DECOMPILE-NOTES.md          # 本文件
```

## 下一步（重建后端时）

1. 把本目录内容拷到 Git 仓库的 `backend/` 下（`src/` → `backend/src/main/java/`，
   `pom.xml` 与 `application.yml` → `backend/` 与 `backend/src/main/resources/`）。
2. `mvn -q compile` 验证（需联网拉依赖；或用 jar 内 BOOT-INF/lib 做离线 classpath 编译，
   如上验证命令）。
3. 用 H2 冒烟：`DB_URL=jdbc:h2:mem:mengweizhan_new;DB_CLOSE_DELAY=-1;MODE=MySQL DDL_AUTO=create-drop`
   启动后调 `GET /api/health` 与 `GET /api/blogs`。
4. 生产对照：用备份 SQL 在 MySQL 恢复 `mengweizhan_new`，配好 `DB_URL`/`DB_USER`/`DB_PASS`、
   `REDIS_URL`、`UPLOAD_DIR` 后再启动，与线上 jar 的行为逐项比对（重点：登录、发文章、上传、访问统计）。
