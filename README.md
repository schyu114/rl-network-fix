# RL Network Fix

面向以下服务端组合的纯服务端兼容补丁：

- Minecraft 1.20.1
- Forge 47.4.22
- Nuclear Science 1.20.1-0.8.10
- Voltaic 1.20.1-1.0.11-1

## 修复内容

Nuclear Science 的 `ReactorLogisticsNetwork.tick()` 会在增强 `for` 循环中直接修改正在遍历的 `HashSet`，导致 `ConcurrentModificationException`。失效连接清理中断后，控制器、接口和模块的角色缓存也可能继续引用已拆除方块，使后放置的设备无法加入网络。

本补丁通过 Mixin 在服务端替换该清理步骤：

1. 使用当前迭代器安全删除失效接收器；
2. 同步清理方向映射；
3. 仅在确实删除失效连接时，重建控制器、接口和模块角色统计。

补丁不注册方块、物品或网络通道，`displayTest` 为 `IGNORE_SERVER_VERSION`，玩家客户端无需安装。

## 构建产物

`build/libs/rlnetworkfix-1.0.3.jar`

部署时不要修改 Nuclear Science 或 Voltaic 原 JAR。升级上述两个模组后，应先移除此补丁并重新审计上游实现。
