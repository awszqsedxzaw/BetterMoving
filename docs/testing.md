# 测试与验证

## 构建和单元测试

```powershell
.\gradlew.bat build compatTestClasses --console=plain
```

该命令编译正式代码、执行 JUnit 测试并生成重映射 JAR。
`compatTestClasses` 只编译客户端兼容套件，不会启动游戏。

## 客户端兼容测试

兼容测试需要图形客户端、OpenGL 和开发资源。以下命令会启动游戏并自动退出。

```powershell
.\gradlew.bat runClient `
  -PbettermovingCompatTest `
  -PbettermovingNoFallCompatTest `
  -PbettermovingMovementCompatTest `
  -PbettermovingSprintCompatTest `
  --console=plain
```

完整回归可以继续加入船只、平台、药水、鞘翅、激流和动量相关的测试属性。
测试世界位于 `run/saves/`，不要对重要存档运行。

## 手动验收

1. 确认默认功能关闭，`L + C` 和 Mod Menu 可以打开配置。
2. 在远程 vanilla 服务器上打开“减少饥饿”，比较持续疾跑和跳跃前后的饱食度。
3. 确认单人世界不会使用该功能的额外远程上报逻辑。
4. 确认水中移动、攻击、挖掘、受伤和自然回血仍遵循服务器规则。
5. 确认 NoFall 需要在下落前开启，且不会保护虚空或其他伤害。
6. 关闭并重新开启选项，确认状态和热键保存正常。

修改 Mixin 或移动逻辑后，应检查日志中的 Mixin 错误、服务器回弹和移动拒绝。
