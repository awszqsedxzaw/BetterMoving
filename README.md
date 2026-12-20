# BetterMoving

BetterMoving 是 Minecraft **1.20.1 Fabric 客户端模组**，使用
[MaLiLib](https://github.com/maruohon/malilib) 提供配置界面、功能开关与自定义热键。
它提供免疫摔落伤害、流体移动规则、虚拟平台、船只控制、空中跳跃、移动类药水模拟、
随处激流和鞘翅烟花控制等功能。

当前项目版本为 **1.15.1**。本源码包含新增的 NoFall 功能，已有发布包是否包含该功能，
请以对应发布说明为准。本仓库不会因为本地构建或提交自动发布新版本。

## 导航

- [安装与首次使用](#安装与首次使用)
- [配置与热键](#配置与热键)
- [功能说明](#功能说明)
- [兼容范围与使用限制](#兼容范围与使用限制)
- [从源码构建](#从源码构建)
- [开发接手指南](#开发接手指南)
- [测试与验证](#测试与验证)
- [常见问题](#常见问题)
- [发布与许可证](#发布与许可证)

## 安装与首次使用

### 运行环境

| 组件 | 要求 |
| --- | --- |
| Minecraft | Java 版 1.20.1 |
| 模组加载器 | Fabric Loader 0.15.11 或更新的兼容版本 |
| Fabric API | 用于 1.20.1 的 0.92.2 或更新的兼容版本 |
| MaLiLib | 用于 1.20.1 的 0.16.x，低于 0.17.0 |
| Java | 至少 17，开发环境建议使用 JDK 17 或 21 |
| Mod Menu | 可选，开发依赖版本为 7.2.1 |

依赖可从 [Fabric](https://fabricmc.net/use/installer/)、
[Fabric API](https://modrinth.com/mod/fabric-api)、
[MaLiLib](https://modrinth.com/mod/malilib) 和
[Mod Menu](https://modrinth.com/mod/modmenu) 获取。务必选择适用于 Minecraft 1.20.1
及 Fabric 的文件。

### 安装步骤

1. 为游戏实例安装 Minecraft 1.20.1 和 Fabric Loader。
2. 打开该实例的游戏目录，将 Fabric API、MaLiLib 与 BetterMoving 的可安装 JAR
   放入 `mods/`。使用启动器的独立版本目录时，请放入该实例的目录。
3. 可以额外安装 Mod Menu，方便从模组列表进入配置。
4. 启动游戏，进入单人测试世界。
5. 同时按下 `L + C` 打开 BetterMoving 配置，开启需要的功能。

已有发行文件见 [GitHub Releases](https://github.com/GloryRedstoneUnion/BetterMoving/releases)。
要使用本次新增的 NoFall，请构建当前源码，安装 `build/libs/bettermoving-1.15.1.jar`。
`-sources.jar` 供开发阅读源码使用，不应放入 `mods/`。

### 第一次使用 NoFall

1. 在安全的单人测试世界中按 `L + C`。
2. 找到中文的 **免疫摔落伤害**，英文显示为 **NoFall**。
3. 在开始下落前开启，然后进行普通跳落测试。
4. 需要快捷切换时，在该行热键控件中绑定按键。关闭后恢复原版摔落行为。

NoFall 不提供虚空、火焰、窒息或鞘翅撞墙伤害免疫。已经累积摔落距离时才开启，
第一个报告着地的移动包仍可能触发此前的伤害结算。

## 配置与热键

- 默认 `L + C` 打开配置，也可通过 Mod Menu 的 BetterMoving 配置按钮打开。
- 所有功能开关默认关闭，功能热键默认未绑定。可直接点击开关，也可为每项绑定热键。
- `打开配置界面` 可以重新绑定。`清除动量` 是一次性动作，没有常驻开关。
- 配置界面支持 MaLiLib 的重置、热键高级设置和悬停说明。
- 配置保存在游戏目录的 `config/bettermoving.json`，退出配置界面后由 MaLiLib 保存。
- 如果新文件不存在但 `config/fluidair.json` 存在，会读取旧配置并保存为新文件。
  缺失的新选项保留默认值。
- 建议退出游戏后再手动编辑配置。备份或迁移时复制 `bettermoving.json` 即可。

热键能否在移动键同时按住、界面打开时或按键持续按下时触发，由 MaLiLib 的高级设置决定。
例如 `清除动量` 默认只在游戏内的按下事件触发，按住不会重复清零。
需要在按住移动键时使用它，可以开启该热键的 `Allow extra keys`。

## 功能说明

下表中的标识是配置文件及源码使用的稳定名称。中文显示名称可在配置界面直接查找。

### 基础移动与平台

| 功能与配置标识 | 行为和注意事项 |
| --- | --- |
| 免疫摔落伤害 `noFall` | 未乘坐载具的本地玩家通过移动包持续报告着地，在原版服务端避免普通摔落距离累积。本地着地状态、重力、速度、跳跃和碰撞保持原样。请在下落前开启。 |
| 清除动量 `resetMomentum` | 按一次将本地玩家 XYZ 速度归零，并停止当前鞘翅滑翔。不会改变位置或清空摔落距离，之后重力继续生效。 |
| 忽略流体物理 `ignoreFluidPhysics` | 开启后按 `model` 选择的空气规则或水规则计算本地流体移动。 |
| 移动模型 `model` | 默认空气规则，将水、岩浆和气泡柱当作空气进行移动。水规则将它们按普通水计算，支持游泳，不保留气泡柱上下推动。 |
| 虚拟平台 `virtualPlatform` | 开启时记录脚底高度，在该高度生成仅参与本地移动碰撞的不可见地板。可以行走、潜行、跳起和落回平台。 |
| 虚空保护平台 `voidProtectionPlatform` | 在当前世界 `world.getBottomY() - 64` 处增加仅供本地玩家移动碰撞的地板。该高度是原版虚空伤害边界。 |
| 忽略疾跑饥饿限制 `ignoreSprintHunger` | 饱食度不高于 6 时仍允许客户端疾跑，不改变实际饥饿值、饱和度和其他疾跑条件。 |
| 忽略方块滑溜度 `ignoreSlipperyBlocks` | 本地玩家在冰等高滑溜度方块上按普通地面摩擦计算。 |
| 连续空中跳跃 `continuousAirJumping` | 取消本地跳跃冷却，允许未落地时再次跳跃。按住跳跃键会每 tick 起跳，松开恢复自然下落。 |

流体规则只作用于移动，流体外观、呼吸、着火、伤害和水下视觉仍依据真实世界。
空气规则允许在流体内进行空中跳跃，水规则保留游泳行为。
空中跳跃不把玩家设为着地，保留空中挖掘惩罚、正常碰撞和真实或模拟跳跃提升。
骑乘、创造飞行、鞘翅滑翔和激流期间使用各自原有移动规则。

虚拟平台也支持本地玩家驾驶的普通船、运输船和竹筏。驾驶时开启会记录船底高度，
上下船不会改变已记录的平台。关闭再开启可重新取高，重生、重连或切换维度会重新记录。
虚空保护平台只作用于玩家，两种平台可以独立组合。
平台不创建方块，不渲染，不改变射线检测、交互目标或无关实体。
仅站在虚拟平台时挖掘仍有原版空中惩罚，真实地面仍提供正常挖掘速度。

### 船只

| 功能与配置标识 | 行为和依赖 |
| --- | --- |
| 船只穿墙 `boatNoclip` | 忽略本地驾驶船只与真实方块的移动碰撞，包括墙、地面和天花板。重力保留，单独开启会穿过地面下落。 |
| 船只视角转向 `boatCameraSteering` | 船的水平朝向跟随驾驶者视角，转动镜头即可转向。 |
| 船只平移与跳跃 `boatPlayerControls` | 需要同时开启视角转向。A/D 相对镜头左右平移，按住跳跃可从地面、虚拟平台或水面连续起跳。 |
| 模拟船只目标速度 `simulateBoatSpeed` | 调整划桨加速度，让水平速度逐渐趋向设定值，保留惯性、重力、浮力与碰撞。 |
| 模拟船只目标速度 `simulatedBoatTargetSpeed` | 默认 8 米/秒，范围为 0 至 `Double.MAX_VALUE`。只有目标速度开关开启时生效。 |

穿墙与虚拟平台可组合，船仍会落在虚拟平台上。关闭开关或不再驾驶立即恢复普通方块碰撞。
实体碰撞和世界边界保留。空船、远端驾驶者和本地第二乘客不受影响。

平移使用与前进相同的推进和地面阻力，支持目标速度。前进对角线归一化，相反输入抵消，
倒退保留原版比例。真实和模拟速度药水不提高船速。跳跃使用玩家的跳跃初速度、
重力和竖直阻尼，支持真实或模拟跳跃提升，不能无限空中起跳。

目标速度会根据水、普通地面、冰和平台的阻力调整推进。持续倒退的平衡速度为前进目标的
八分之一。设置为 0 时划桨不添加水平推进，已有惯性仍会自然衰减。
速度统一按每秒 20 tick 换算，极大数值可能受到原版数值与服务器移动检查限制。

### 药水移动

| 功能与配置标识 | 默认值及行为 |
| --- | --- |
| 模拟药水效果 `simulatePotionEffects` | 开启后将下方等级用于本地移动，不添加真实状态效果、粒子或 HUD 图标。 |
| 覆盖原有药水效果 `overridePotionEffects` | 仅在模拟药水开启时生效。关闭时保留更强的真实效果，开启时使用配置等级，包括 0。 |
| 模拟速度药水等级 `simulatedSpeedPotionLevel` | 默认 0，速度倍率为 `1 + 0.2 * level`。 |
| 模拟跳跃提升等级 `simulatedJumpBoostLevel` | 默认 0，为跳跃初速度增加 `0.1 * level`。 |
| 模拟海豚的恩惠等级 `simulatedDolphinsGraceLevel` | 默认 0，任意正整数启用原版海豚的恩惠水中移动，等级不会继续放大效果。 |
| 忽略漂浮和缓慢 `ignoreLevitationAndSlowness` | 取消漂浮的竖直推进和对鞘翅激活的限制，取消缓慢对本地移动速度的影响。 |

三个等级均接受 0 至 `Integer.MAX_VALUE`。0 表示不模拟，1 表示等级 I。
真实药水的粒子、图标与非移动用途不受影响，其他属性修饰符保留。

忽略漂浮时可在服务端清除滑翔标记后保留本地滑翔。落地、骑乘、创造飞行、攀爬、死亡、
水规则流体移动、鞘翅损坏或缺失、主动停止、断线、关闭选项或漂浮消失都会结束该状态。

### 激流

| 功能与配置标识 | 默认值及行为 |
| --- | --- |
| 随处模拟激流 `simulateRiptideAnywhere` | 在任何环境对本地玩家模拟附魔三叉戟激流，支持双手。默认蓄力至少 10 tick 后释放发动。 |
| 自定义激流蓄力时长 `customRiptideChargeTime` | 需要同时开启随处模拟激流。 |
| 激流蓄力时长 `riptideChargeTimeTicks` | 默认 10，范围为 0 至 `Integer.MAX_VALUE` tick，界面下方调整。0 表示开始使用后立即释放也可发动。 |

使用时长达到阈值后仍需松手，不会自动发射。蓄力计时在整数最大值饱和，避免溢出。
推进强度随激流附魔等级变化，离地抬升、声音与 20 tick 旋转沿用原版计算。
未达到阈值不推进，普通三叉戟保持原版投掷。

模拟激流不发送物品使用和释放包，不消耗三叉戟耐久，但保留冷却和可用耐久检查。
普通方块的无效使用回退会跳过，已接受的容器与实体交互保持正常。
关闭功能或更换手持物会取消正在进行的本地蓄力。

### 鞘翅与烟花

| 功能与配置标识 | 行为和依赖 |
| --- | --- |
| 无限烟花 `infiniteElytraFireworks` | 滑翔时生成本地模拟烟花推进，不发送物品使用包，不消耗服务端烟花，保留火箭寿命。 |
| 鞘翅平飞 `hoverWhenElytraUnpowered` | 滑翔且没有火箭或激流推进时立即清空 XYZ 速度并悬停，保持滑翔状态。重新获得推进后恢复移动。 |
| 鞘翅按视角即时转向 `elytraViewAlignedForce` | 将每 tick 计算后的完整速度对齐镜头方向，保留当 tick 速度大小。连续转向不会额外累积速度。 |
| 结束滑翔时取消鞘翅烟花 `cancelElytraFireworkOnStop` | 配合无限烟花使用，结束滑翔时立即移除本地模拟火箭，避免旧火箭继续推进下一次滑翔。 |
| 鞘翅烟花方块使用 `elytraFireworkBlockUse` | 滑翔时对方块使用烟花会转为滑翔推进。无限烟花开启时模拟推进，否则保留原版包和消耗。 |
| 阻止非鞘翅烟花使用 `blockNonElytraFireworkUse` | 阻止对方块放飞烟花，滑翔且开启上一项时允许转为推进。 |
| 模拟鞘翅烟花目标速度 `simulateElytraFireworkSpeed` | 调整本地鞘翅火箭推进，使速度趋向指定平衡值。 |
| 模拟鞘翅烟花目标速度 `simulatedElytraFireworkTargetSpeed` | 默认 64 米/秒，即每 tick 3.2 格，范围为 0 至 `Double.MAX_VALUE`。 |
| 自定义鞘翅烟花飞行时长 `customElytraFireworkLifetime` | 对飞行时间为 1、2、3 的鞘翅火箭使用下方时长，支持普通和模拟火箭。 |
| 三项烟花时长 `elytraFireworkLifetimeFlight1`、`elytraFireworkLifetimeFlight2`、`elytraFireworkLifetimeFlight3` | 默认均为 0，范围为 0 至 `Integer.MAX_VALUE` tick。 |

鞘翅平飞支持普通与模拟火箭、重叠火箭、自定义寿命和激流。仅蓄力或蓄力不足不会解除悬停。
相机转动和移动键不会让悬停漂移，关闭后恢复正常滑翔。

阻止烟花只拦截实际发射路径，工作台、箱子等已接受的方块交互与实体交互保留。
被拦截的发射不会发包、消耗烟花、生成火箭或挥手。对空气使用不受此方块拦截选项影响。
自定义寿命不改变非鞘翅烟花及 Flight 0 或 4 以上火箭的寿命。
`清除动量` 停止滑翔时也遵循模拟火箭取消设置。

## 兼容范围与使用限制

BetterMoving 仅安装在客户端，不能作为专用服务器模组使用。
大部分功能修改本地移动计算，服务端保有位置校验、伤害、物品和世界状态的最终决定权。

NoFall 调整 `ClientPlayerEntity.sendMovementPackets()` 内的着地判定结果，
使原版 `ServerPlayNetworkHandler` 在处理移动包时不持续累积摔落距离。
它同时维护该发送方法内的 `lastOnGround` 缓存，因此静止时切换也能同步，
不会为了保持启用而每 tick 多发一个包。本地 `isOnGround()` 和 `fallDistance` 没有被修改。
骑乘路径和其他实体不在其作用范围内。

服务端插件、反作弊和其他移动模组可能重新计算落地与伤害、回弹玩家或拒绝移动。
NoFall 在此类环境不保证生效，使用前请遵守服务器规则。
虚拟平台和本地滑翔也不会授予服务器飞行许可。

项目提供 ViaFabricPlus 2.8.7 水判断重定向冲突的测试夹具，用于回归对应 Mixin 冲突。
夹具不能代替真实 ViaFabricPlus 的完整兼容测试。Lithium 和 Mod Menu 可作为可选测试依赖，
不属于必装依赖。新增或升级其他移动模组后，建议先在一次性世界中验证组合行为。

## 从源码构建

### 准备环境

安装 Git 和 **JDK 17 或 JDK 21**，将 `JAVA_HOME` 指向 JDK 根目录，确认
`java -version` 与 `javac -version` 可用。不需要自行安装 Gradle，仓库包含 Gradle 8.7 Wrapper。
不要使用 JRE 编译，也不要直接使用未经当前 Gradle/Loom 验证的最新 JDK。

仓库不固定本机 JDK 安装路径。如需仅对此机器指定 JVM，可在用户的
`~/.gradle/gradle.properties` 中设置 `org.gradle.java.home`。
运行 Gradle 的 JVM 与源码编译目标不同，项目通过 `options.release = 17` 保持 Java 17 字节码目标。

### 克隆和构建

在 PowerShell 中执行以下命令。

```powershell
git clone https://github.com/GloryRedstoneUnion/BetterMoving.git
Set-Location BetterMoving
.\gradlew.bat build compatTestClasses --console=plain
```

在 Linux 或 macOS 中执行以下命令。

```sh
git clone https://github.com/GloryRedstoneUnion/BetterMoving.git
cd BetterMoving
./gradlew build compatTestClasses --console=plain
```

首次构建需要网络下载 Gradle、Minecraft、映射和 Maven 依赖。
依赖版本集中在 `gradle.properties`，仓库地址与测试启动属性定义在 `build.gradle`。

| 产物或报告 | 路径 |
| --- | --- |
| 可安装模组 | `build/libs/bettermoving-1.15.1.jar` |
| 源码包 | `build/libs/bettermoving-1.15.1-sources.jar` |
| JUnit HTML 报告 | `build/reports/tests/test/index.html` |
| JUnit XML 报告 | `build/test-results/test/` |
| 开发客户端日志 | `run/logs/latest.log` |

开发时可执行 `.\gradlew.bat runClient`，启动带有本项目和必需依赖的客户端，
工作目录为 `run/`。加上 `-PbettermovingModMenuTest` 可以带上 Mod Menu。
在 IntelliJ IDEA 中以 Gradle 项目导入，选择 JDK 17 或 21，等待索引和依赖下载完成。
需要反编译源码时执行 `.\gradlew.bat genSources`。

## 开发接手指南

### 技术栈

| 组件 | 当前配置 |
| --- | --- |
| Java 编译目标 | 17 |
| Fabric Loom | 1.6-SNAPSHOT |
| Yarn | 1.20.1+build.10 |
| Fabric Loader | 0.15.11 |
| Fabric API | 0.92.2+1.20.1 |
| MaLiLib | 0.16.0 |
| 测试框架 | JUnit Jupiter 5.10.2 及真实客户端兼容探针 |

本项目使用 Yarn 命名。通过 Loom 下载并生成对应 Minecraft/Yarn 源码即可对照原版逻辑，
不需要另外克隆或修改 Minecraft 源码工程。

### 目录和职责

```text
src/main/java/dev/bettermoving/
  BetterMovingClient.java       客户端入口、tick 事件注册
  config/                      配置定义、加载保存、热键、初始化
  gui/                         MaLiLib 配置界面
  mixin/                       Minecraft 行为注入与访问器
  physics/                     移动上下文、计算策略、平台与飞行状态
  entity/                      客户端烟花实体及生命周期
  modmenu/                     可选 Mod Menu 配置入口
src/main/resources/
  fabric.mod.json              模组入口、运行环境、依赖声明
  bettermoving.mixins.json      正式 Mixin 注册表
  assets/bettermoving/lang/     en_us 与 zh_cn 文本
src/test/                      不依赖运行中游戏的 JUnit 测试
src/compatTest/                开发客户端中的真实行为测试与冲突夹具
build.gradle                   构建、source set、测试开关、依赖
gradle.properties              版本与通用构建配置
```

### 建议阅读顺序

1. 从 `BetterMovingClient` 看客户端生命周期，随后阅读 `BetterMovingInitializationHandler`。
2. 阅读 `BetterMovingConfigs`，理解配置类型、默认值、JSON 保存和三个注册列表。
3. 阅读 `BetterMovingKeybindProvider` 和 `BetterMovingConfigScreen`，理解按键及 UI 如何复用配置。
4. 选择一个功能，从对应 Mixin 跟到 `physics/`，同时对照 Yarn 原版调用链。
5. 阅读对应 JUnit 测试和 `compatTest` 探针，再进行行为修改。

`OPTIONS` 决定持久化，`ALL_HOTKEYS` 决定按键注册，`GUI_OPTIONS` 决定界面显示和顺序。
独立动作热键另由 `STANDALONE_HOTKEYS` 保存。仅定义一个配置常量不会自动加入上述列表。

### NoFall 调用链

```text
MaLiLib 开关或热键
  -> BetterMovingConfigs.NO_FALL
  -> ClientPlayerNoFallMixin
  -> ClientPlayerEntity.sendMovementPackets()
  -> PlayerMoveC2SPacket 的 onGround 字段
  -> 原版服务端 onPlayerMove()
  -> ServerPlayerEntity.handleFall()
```

注入使用 MixinExtras `@ModifyExpressionValue`，只改发送方法内 `isOnGround()` 的返回值，
包含移动包构造、状态变化判断和发送缓存更新。这里不能只把本地 `fallDistance` 清零，
因为实际伤害在服务端结算。也应避免全局覆盖 `isOnGround()`，它被跳跃、摩擦和挖掘等流程复用。

### 添加一个功能

1. 对照 Minecraft 源码找到最窄的行为入口，明确本地玩家、其他实体与服务端边界。
2. 在 `BetterMovingConfigs` 添加配置。可切换布尔值沿用 `ConfigBooleanHotkeyed`，
   默认关闭、热键为空。数值沿用现有整数、双精度或枚举选项。
3. 将配置加入适用的保存、热键和 GUI 列表，在两个语言文件中添加名称和悬停说明。
4. 在 `physics/` 放置可独立测试的计算或状态逻辑，在 `mixin/` 保持注入代码简洁。
   新 Mixin 必须加入 `bettermoving.mixins.json`。
5. 需要 tick 生命周期或设置回调时，沿用入口类与配置注册处的已有模式。
6. 为纯计算添加 JUnit 测试，为运行中行为添加兼容探针，覆盖关闭、开启、实时切换及实体隔离。
7. 更新本文功能、默认值、限制和测试说明，运行构建后检查最终 JAR。

### 修改行为时的约束

- 所有正式 Mixin 都放在 `client` 列表中。即便目标是通用实体类，也要保护本地实体作用域，
  避免同一客户端进程中的集成服务器对象被意外修改。
- 优先沿用 MixinExtras 表达式或返回值修改，谨慎使用 `@Redirect` 和覆盖整个原版方法。
- 流体模拟使用 `FluidMovementContext` 限定移动阶段，不应将真实流体状态全局替换。
- 平台和本地飞行等有状态逻辑需要处理重生、断线、维度切换和开关关闭。
- 不将仅用于测试的访问器、包观察或冲突夹具打入正式模组。
- 不直接修改反编译的 Minecraft 源码作为功能实现。

## 测试与验证

### 快速检查

```powershell
.\gradlew.bat build compatTestClasses --console=plain
```

`build` 编译正式代码、执行 JUnit 测试并生成重映射 JAR。
`compatTestClasses` 只编译客户端兼容套件，**不会运行游戏内探针**。
JUnit 覆盖流体模型、移动策略、药水公式、船速和控制、摩擦、鞘翅火箭和速度保留等纯计算。

### NoFall 专项验证

```powershell
.\gradlew.bat runClient -PbettermovingCompatTest -PbettermovingNoFallCompatTest --console=plain
```

该命令启动实际图形客户端，自动创建一次性创造测试世界并运行探针，完成后退出。
需要可用的桌面、OpenGL 和足够的资源。它会在 `run/saves/` 写入测试世界，
不应对重要存档运行。开发测试模组名称包含 `ViaFabricPlus Conflict Fixture`，属于测试夹具。

NoFall 探针检查默认值、UI 注册、热键切换和配置往返，
覆盖四类移动包、静止时开关切换、无冗余发包、未激活玩家和骑乘隔离。
通过真实下落 tick 比较开启与关闭时的位置和速度，
再把生成的移动包交给独立生存服务器玩家的原版网络处理器，
验证开启免伤以及前后两次关闭对照均会受到普通摔落伤害。
日志中应出现 `NoFall checks passed`。

### 全量客户端回归

以下为 PowerShell 命令，反引号用于续行。

```powershell
.\gradlew.bat runClient `
  -PbettermovingCompatTest `
  -PbettermovingNoFallCompatTest `
  -PbettermovingMovementCompatTest `
  -PbettermovingPlatformCompatTest `
  -PbettermovingBoatSpeedCompatTest `
  -PbettermovingBoatCollisionCompatTest `
  -PbettermovingBoatPlayerControlsCompatTest `
  -PbettermovingSprintCompatTest `
  -PbettermovingSlipperinessCompatTest `
  -PbettermovingPotionEffectsCompatTest `
  -PbettermovingAirJumpCompatTest `
  -PbettermovingElytraFireworksCompatTest `
  -PbettermovingRiptideCompatTest `
  -PbettermovingMomentumCompatTest `
  -PbettermovingElytraHoverCompatTest `
  -PbettermovingElytraViewForceCompatTest `
  --console=plain
```

在 Linux/macOS 中使用 `./gradlew`，并将反引号改为反斜杠，或把命令写成一行。
所有 `-Pbettermoving...CompatTest` 功能选项都需要和 `-PbettermovingCompatTest` 一起使用。

| 测试属性后缀 | 重点 |
| --- | --- |
| `NoFallCompatTest` | 免摔落、移动包、本地物理及配置 |
| `MovementCompatTest` | 水和岩浆移动一致性、空气规则状态隔离 |
| `PlatformCompatTest` | 两类平台、船型、上下船高度和挖掘速度隔离 |
| `BoatSpeedCompatTest` | 多表面实际位移、目标平衡速度、倒退和切换 |
| `BoatCollisionCompatTest` | 穿墙、地面和天花板、实体及边界碰撞 |
| `BoatPlayerControlsCompatTest` | 视角转向、侧移、对角线归一化和跳跃 |
| `SprintCompatTest` / `SlipperinessCompatTest` | 饥饿边界与摩擦 |
| `PotionEffectsCompatTest` | 药水公式、覆盖和漂浮鞘翅限制 |
| `AirJumpCompatTest` | 连续真实 tick 跳跃、药水、流体和实体隔离 |
| `ElytraFireworksCompatTest` | 双手与游戏模式、交互包、火箭消耗和预测清理 |
| `RiptideCompatTest` | 双手、充能边界、计时溢出、旋转与交互 |
| `MomentumCompatTest` | MaLiLib 按键事件、三轴清零与结束滑翔 |
| `ElytraHoverCompatTest` | 无推进悬停、火箭和激流推进恢复与到期 |
| `ElytraViewForceCompatTest` | 持续转向保速与悬停、火箭、激流组合 |

表中后缀前需加 `bettermoving`，例如 `-PbettermovingPlatformCompatTest`。
增加 `-PbettermovingModMenuTest` 测试配置入口，增加 `-PbettermovingLithiumTest`
加载 Lithium 0.11.3。已有本地 Lithium 文件时可额外传入
`"-PbettermovingLithiumJar=C:/path/to/lithium.jar"`。
修改碰撞或平台时，应在带 Lithium 与不带 Lithium 两种环境运行相关回归。

### 手动验收

1. 普通客户端启动，确认默认功能关闭，中文或英文界面正确显示，`L + C` 和 Mod Menu 可打开配置。
2. 生存模式在安全高度进行关闭、开启、再次关闭的普通跳落对照，确认 NoFall 只免普通摔落。
3. 开启 NoFall 后确认跳跃、自然下落、落地与空中挖掘判定保持正常，骑乘不影响船只。
4. 绑定热键，测试实时切换，退出游戏后重进确认开关与绑定保存。
5. 验证与实际模组包和服务器规则的兼容性，检查日志是否有 Mixin 失败或位置回弹。

## 常见问题

| 现象 | 排查方式 |
| --- | --- |
| 启动提示缺少依赖 | 检查 Fabric API 和 MaLiLib 是否装在当前实例，是否为 1.20.1 Fabric 版本。 |
| `L + C` 没反应 | 同时按住两键，检查其他模组是否占用。可从 Mod Menu 进入后重绑。 |
| 看不到 NoFall | 确认安装的是当前源码生成的普通 JAR，删除 `mods/` 中旧版重复文件，重启游戏。 |
| NoFall 开启仍掉血 | 确认下落前已开启，伤害是否来自虚空或撞墙，服务端是否有独立伤害或反作弊规则。 |
| 平台上仍受到服务端伤害或回弹 | 平台只改变本地移动碰撞，服务端可能不认可该位置。 |
| 模拟药水数值没有效果 | 先开启模拟药水，再检查覆盖选项、真实药水等级和当前移动状态。 |
| 船不能左右平移或跳跃 | 同时开启船只视角转向与船只平移与跳跃，并确认自己是驾驶者。 |
| `JAVA_HOME` 或 JVM 错误 | 指向实际安装的 JDK 17 或 21，检查用户 Gradle 配置和 IDE Gradle JVM。 |
| Gradle 下载失败或 ZIP 无效 | 检查网络和代理是否返回拦截页面，Wrapper 使用 Gradle 官方分发地址。 |
| 测试只编译没有启动 | 使用 `runClient` 和两个必要的兼容测试属性，`compatTestClasses` 只负责编译。 |
| 客户端探针失败 | 查看 `run/logs/latest.log`、`run/crash-reports/` 和首个断言，先用单项探针缩小范围。 |

报告问题时请附游戏与模组版本、Java 版本、相关选项、复现步骤、服务端类型及日志。
提交日志前自行移除账户、地址和其他不希望公开的信息。

## 发布与许可证

发布前更新 `gradle.properties` 中的 `mod_version`，同步文档中的版本和产物路径，
运行单元测试及涉及功能的客户端回归，并检查正式 JAR 中没有 `dev/bettermoving/test`
或 `dev/bettermoving/compat` 测试类。源码提交、创建 Git 标签、推送和 GitHub 发布是独立操作。

BetterMoving 使用 [MIT License](LICENSE)。Minecraft、Fabric、MaLiLib 及其他依赖
分别遵循各自许可证，本仓库不分发用户提供的反编译 Minecraft 源码。
