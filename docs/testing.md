# 测试与验证

## 构建和单元测试

```powershell
.\gradlew.bat build compatTestClasses --console=plain
```

该命令编译正式代码、执行 JUnit 测试并生成重映射 JAR。
`compatTestClasses` 只编译客户端兼容套件，不会启动游戏。

Fluid Mode 的 JUnit 测试覆盖三个环境的全部 27 种配置组合、同时接触水和岩浆时的优先级、
关闭总开关、其他实体不受影响、流体高度映射、空气中的模拟浸没、推力、下落规则、
激流环境判定，以及旧 `model` 配置迁移和枚举序列化。
这些测试验证独立计算逻辑，不代表已经验证运行中的 Mixin 注入和实际游戏表现。

移动无惯性策略测试覆盖开关、本地玩家判定、水平输入判定和飞行状态排除。
即时移动加速策略测试覆盖稳定速度补偿、关闭时保持原版加速度、本地玩家范围和飞行排除。
取消重力策略测试覆盖生存模式、空中状态、流体、骑乘、创造飞行和鞘翅状态排除，以及空格和 Shift 的垂直输入速度。
蓝冰客户端兼容探针可用 `-PbettermovingNoMovementInertiaCompatTest` 验证无输入时水平速度清零、
按住输入时仍保留原版蓝冰行为、跳跃时的前进输入，以及创造飞行速度不受影响。

## 客户端兼容测试

兼容测试需要图形客户端、OpenGL 和开发资源。以下命令会启动游戏并自动退出。

```powershell
.\gradlew.bat runClient `
  -PbettermovingCompatTest `
  -PbettermovingNoGravityCompatTest `
  -PbettermovingNoFallCompatTest `
  -PbettermovingMovementCompatTest `
  -PbettermovingSprintCompatTest `
  --console=plain
```

完整回归可以继续加入船只、平台、药水、鞘翅、激流和动量相关的测试属性。
测试世界位于 `run/saves/`，不要对重要存档运行。

虚拟平台回归可单独运行。

```powershell
.\gradlew.bat runClient -PbettermovingCompatTest -PbettermovingPlatformCompatTest --console=plain
```

平台探针覆盖小数和负数高度、输入框应用高度后实际碰撞的位置、上下移动热键回调、
界面箭头点击与数值同步、非法数值拒绝、关闭界面时保留最新高度、
重新开启和新会话重新取高，以及驾驶船只时按船底高度同步。
同时继续检查平台移动碰撞、真实障碍、无关实体隔离和虚空保护平台。

## 手动验收

1. 确认默认功能关闭，`L + C` 和 Mod Menu 可以打开配置。
2. 在远程 vanilla 服务器上打开“减少饥饿”，比较持续疾跑和跳跃前后的饱食度。
3. 确认单人世界不会使用该功能的额外远程上报逻辑。
4. 确认水中移动、攻击、挖掘、受伤和自然回血仍遵循服务器规则。
5. 确认 NoFall 需要在下落前开启，且不会保护虚空或其他伤害。
6. 关闭并重新开启选项，确认状态和热键保存正常。
7. 在生存模式跳起后开启“取消重力”，确认玩家停止自然下落，按住空格上升、按住 Shift 下降。
8. 进入水或岩浆、骑乘、切换到创造模式并开始鞘翅滑翔，确认取消重力不接管这些状态。
9. 开启虚拟平台，编辑高度并点击上下箭头，确认数值同步且每次变化 1 格。
10. 绑定上下移动热键后在游戏中测试，确认关闭平台时无效，重新开启后高度回到当前脚底。

修改 Mixin 或移动逻辑后，应检查日志中的 Mixin 错误、服务器回弹和移动拒绝。
