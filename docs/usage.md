# 安装与配置

## 运行环境

| 组件 | 要求 |
| --- | --- |
| Minecraft | Java 版 1.20.1 |
| 模组加载器 | Fabric Loader 0.15.11 或更新的兼容版本 |
| Fabric API | 1.20.1 版本，0.92.2 或更新的兼容版本 |
| MaLiLib | 1.20.1 版本，0.16.x |
| Java | 至少 17，建议 JDK 17 或 21 |
| Mod Menu | 可选，开发依赖版本为 7.2.1 |

## 安装步骤

1. 为游戏实例安装 Minecraft 1.20.1 和 Fabric Loader。
2. 将 Fabric API、MaLiLib 和 BetterMoving 的 JAR 放入实例的 `mods/`。
3. 启动游戏，进入单人测试世界。
4. 按 `L + C` 打开 BetterMoving 配置并启用功能。

已有发行文件见 [GitHub Releases](https://github.com/GloryRedstoneUnion/BetterMoving/releases)。
要使用当前源码中的 NoFall，请构建 `build/libs/bettermoving-1.15.1.jar`。
`-sources.jar` 仅供开发阅读，不能作为模组安装。

## 配置与热键

- 默认按 `L + C` 打开配置，也可以通过 Mod Menu 进入。
- 功能开关默认关闭，功能热键默认未绑定。
- `清除动量` 是一次性动作，没有常驻开关。
- 配置保存在游戏目录的 `config/bettermoving.json`。
- 如果新配置不存在但 `config/fluidair.json` 存在，启动时会读取旧配置并保存为新文件。
- MaLiLib 的高级热键设置决定组合键、界面内触发和按住触发行为。

## 从源码构建

项目包含 Gradle Wrapper，不需要单独安装 Gradle。

```powershell
Set-Location C:\everything\workspace\Projects\BetterMoving
.\gradlew.bat build compatTestClasses --console=plain
```

构建产物位于 `build/libs/`。测试报告位于 `build/reports/tests/test/index.html`。

## NoFall

开启 NoFall 后，BetterMoving 会向原版服务器报告着地状态，避免普通摔落伤害。
请在下落前开启。它不处理虚空、火焰、窒息或鞘翅撞墙伤害。
