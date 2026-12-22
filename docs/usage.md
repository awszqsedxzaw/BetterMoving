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
- `移动无惯性` 作用于本地玩家的地面、水中和岩浆水平移动，不修改垂直速度，也不影响鞘翅滑翔。
- `即时移动加速` 让普通地面和空中移动从首个 tick 达到稳定速度，仍受移动速度和方块滑溜度影响。
- `取消重力` 在生存模式离地后暂停本地重力，空格和 Shift 可按创造飞行的方式上升或下降。
- `清除动量` 是一次性动作，没有常驻开关。
- 配置保存在游戏目录的 `config/bettermoving.json`。
- 如果新配置不存在但 `config/fluidair.json` 存在，启动时会读取旧配置并保存为新文件。
- MaLiLib 的高级热键设置决定组合键、界面内触发和按住触发行为。

## Fluid Mode

开启 `Ignore fluid physics`（忽略流体物理），分别设置 `Air Fluid Mode`、`Water Fluid Mode` 和
`Lava Fluid Mode`。每项均可选择 `Air`、`Water` 或 `Lava`，决定对应真实环境下的本地移动规则。
新配置默认分别为 `air`、`water`、`lava`。

例如，将 `Water Fluid Mode` 设为 `Air`、`Lava Fluid Mode` 设为 `Water`，
即可在水中按空气规则移动、在岩浆中按水规则移动，空气环境仍由 `Air Fluid Mode` 单独决定。
设置只修改本地移动，不会消除真实水中的窒息或岩浆伤害，服务器也可能校正玩家位置。

旧的 `model` 会自动迁移到 `waterFluidMode` 和 `lavaFluidMode`，
`airFluidMode` 保持 `air`。已有的新字段优先保留，迁移后保存时移除旧字段，保留原总开关和热键。

## 从源码构建

项目包含 Gradle Wrapper，不需要单独安装 Gradle。

```powershell
Set-Location C:\everything\workspace\Projects\BetterMoving
.\gradlew.bat build compatTestClasses --console=plain
```

构建产物位于 `build/libs/`。测试报告位于 `build/reports/tests/test/index.html`。

## 虚拟平台高度

开启 `virtualPlatform` 后，高度仍从玩家当前脚底位置取得，驾驶船只时取船底位置。
在 `虚拟平台高度` 数值框输入平台表面的 Y 坐标，支持小数和负数，
按 Enter、点击其他位置或关闭配置页即可应用。
数值框会跟随实际平台高度同步更新，包括上下移动和重新开启后的高度。

`上移一层` 和 `下移一层` 每次调整 1 格，保留小数部分。
可点击对应行的箭头，也可绑定热键，默认未绑定。
两个动作只在虚拟平台已开启且玩家进入世界时生效，不会传送玩家。
再次开启虚拟平台会以当时玩家脚底或船底高度重新定位。

## NoFall

开启 NoFall 后，BetterMoving 会向原版服务器报告着地状态，避免普通摔落伤害。
请在下落前开启。它不处理虚空、火焰、窒息或鞘翅撞墙伤害。

## 取消重力

开启 `noGravity` 后，生存模式的本地玩家离地时不会继续受到重力加速度。
按住空格上升，按住 Shift 下降，松开这两个按键后保持当前高度。
功能只处理空气中的普通移动，水、岩浆、骑乘、鞘翅滑翔和创造飞行仍使用原版逻辑。
