# 开发说明

## 技术栈

| 组件 | 当前配置 |
| --- | --- |
| Java 编译目标 | 17 |
| Fabric Loom | 1.6-SNAPSHOT |
| Yarn | 1.20.1+build.10 |
| Fabric Loader | 0.15.11 |
| Fabric API | 0.92.2+1.20.1 |
| MaLiLib | 0.16.0 |
| 测试框架 | JUnit Jupiter 5.10.2 |

项目使用 Yarn 命名。Minecraft 反编译源码位于独立的对照工程中，功能实现只修改 BetterMoving。

## 目录职责

```text
src/main/java/dev/bettermoving/
  BetterMovingClient.java       客户端入口和 tick 事件
  config/                       配置定义、加载保存和热键
  gui/                          MaLiLib 配置界面
  mixin/                        Minecraft 行为注入
  physics/                      移动计算、平台和飞行状态
  entity/                       客户端烟花实体
  modmenu/                      Mod Menu 配置入口
src/main/resources/
  fabric.mod.json               模组入口和依赖
  bettermoving.mixins.json      Mixin 注册表
  assets/bettermoving/lang/     中英文文本
src/test/                       不依赖运行中游戏的 JUnit 测试
src/compatTest/                 开发客户端兼容探针
```

## 阅读顺序

1. 阅读 `BetterMovingClient` 和初始化处理器。
2. 阅读 `BetterMovingConfigs`，了解配置列表和保存方式。
3. 从对应 Mixin 跟进 `physics/` 中的计算逻辑。
4. 对照 Yarn 源码中的调用链。
5. 阅读对应的 JUnit 测试和兼容探针。

## NoFall 调用链

```text
MaLiLib 开关或热键
  -> BetterMovingConfigs.NO_FALL
  -> ClientPlayerNoFallMixin
  -> ClientPlayerEntity.sendMovementPackets()
  -> PlayerMoveC2SPacket 的 onGround 字段
  -> ServerPlayNetworkHandler.onPlayerMove()
  -> ServerPlayerEntity.handleFall()
```

NoFall 只修改移动包中的着地字段，不全局覆盖 `isOnGround()`，这样不会改变跳跃、摩擦、挖掘等本地逻辑。

## 取消重力调用链

```text
MaLiLib 开关或热键
  -> BetterMovingConfigs.NO_GRAVITY
  -> ClientPlayerMovementMixin.tickMovement
  -> NoGravityFlightPolicy
  -> ClientPlayerEntity.setNoGravity(true)
  -> 空格或 Shift 的垂直输入
```

该功能只接管生存模式本地玩家在空气中的离地移动。落地、关闭选项、进入流体、骑乘、鞘翅滑翔或切换游戏模式后恢复之前的 `noGravity` 状态。

## Fluid Mode 调用链

`BetterMovingConfigs` 保存 `airFluidMode`、`waterFluidMode` 和 `lavaFluidMode`。
`FluidMovementConfigMigration` 将旧 `model` 迁移到水和岩浆设置，保留已有的新字段。
`EntityFluidStateAccessor` 读取原始接触状态，`FluidMovementContext` 根据真实环境选择一次模式，
在本地移动调用期间映射水、岩浆、浸没状态和流体高度，避免映射后的状态再次参与模式选择。
`BetterMovingMovementPolicy` 提供无需启动游戏即可测试的模式选择、推力、下落和激流规则。
`EntityFluidPhysicsMixin` 调整流体推力和下落处理，真实的呼吸、伤害与世界流体保持原样。

## 减少饥饿调用链

```text
MaLiLib 开关或热键
  -> BetterMovingConfigs.REDUCE_HUNGER
  -> ClientPlayerHungerMixin
  -> 疾跑状态和移动包的客户端上报
  -> ServerPlayNetworkHandler.onClientCommand() / onPlayerMove()
  -> PlayerEntity.increaseTravelMotionStats()
```

该功能只修改远程连接的客户端上报。它不修改 `HungerManager`，也不向集成服务器注入代码。

## 虚拟平台高度

`BetterMovingConfigs.VIRTUAL_PLATFORM_HEIGHT` 是平台碰撞和界面共同使用的高度值。
`VirtualPlatform.tick()` 在启用或绑定新玩家、世界时，取脚底高度写入配置；本地驾驶船只时取船底。
`VirtualPlatform.shiftHeight()` 在平台已启用且玩家、世界存在时调整高度，不改变实体位置。
上下移动热键由 `BetterMovingKeybindProvider` 注册，绑定保存在 `hotkeys` 中。

`WidgetBetterMovingConfigOption` 为上下移动行增加箭头，并同步高度数值框。
渲染及应用待修改内容前都检查外部高度变化，避免旧文本在滚动或关闭界面时覆盖新高度。
普通文本编辑沿用 MaLiLib 的 Enter、失焦和关闭时应用规则，非有限高度会被拒绝。

## 添加功能

1. 在 `BetterMovingConfigs` 添加配置。
2. 将配置加入保存、热键和 GUI 列表。
3. 在 `physics/` 放置可独立测试的计算逻辑。
4. 在 `mixin/` 保持注入代码简洁，并注册新的 Mixin。
5. 在中英文语言文件中添加名称和说明。
6. 为纯计算添加 JUnit 测试，为运行中行为添加兼容探针。
7. 更新 `docs/` 中的功能、限制和测试说明。

正式 Mixin 放在 `client` 列表中。状态逻辑需要处理重生、断线、维度切换和选项关闭。
不应直接修改反编译的 Minecraft 源码，也不应将测试类打入正式模组。
