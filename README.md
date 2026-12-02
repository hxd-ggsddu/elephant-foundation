# Elephant Frame Public

SSO 服务端和 SSO 客户端共用 Maven 模块的唯一源码维护位置。

## 模块

- `yudao-dependencies`：公共 BOM，统一第三方依赖和内部制品版本。
- `yudao-framework`：`yudao-common` 与各个 `yudao-spring-boot-starter-*`。
- `yudao-module-infra`：服务端和客户端共用的基础设施模块。
- `yudao-module-system`：两端共用的系统基础能力。

OIDC 提供方和客户端登录等产品专属实现分别留在 SSO 服务端、客户端项目中，不在这里维护。

## 维护规则

公共源码只在本项目修改。服务端或客户端发现公共代码问题时，在本项目修复、集成构建并发布一个新版本，再由对应应用升级到该版本；不要在应用项目中长期维护同名公共模块副本。

SSO 服务端和客户端使用相同版本的 `yudao-dependencies`，按需显式依赖公共模块。公共 BOM 也管理服务端和客户端扩展的版本，以便协调兼容发布；扩展源码仍由各自产品项目维护。

## 本地验证

在本目录执行以下命令，可将公共制品安装到本机 Maven 仓库，供两个应用项目验证：

```powershell
mvn -Dmaven.test.skip=true clean install
```

`install` 只写入本机 Maven 仓库，不会发布到 Nexus。验证通过后再按团队的版本和发布流程上传源码、发布制品。

当前基线版本为 `20261112-SNAPSHOT`。
