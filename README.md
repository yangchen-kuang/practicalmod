# 超级实用模组 (Practical Mod)

[简体中文](README.md) | [English](README_EN.md)

Minecraft **1.20.1 / 1.20.4 / 1.21.1** · **Fabric**（兼容 Quilt）· 客户端全能模组 · 支持 **模组菜单 (Mod Menu)** 配置

一整套客户端实用功能：生存自动化 + 战斗/移动增强 + X-Ray 透视 + 矿物雷达 + 小地图 + 路径点。全部在客户端实现，装到原版 / 服务器客户端即可使用。

## 支持的 Minecraft 版本

| Minecraft | 加载器 | 构建产物 | Java |
| --- | --- | --- | --- |
| 1.20.1 | Fabric（Quilt 兼容） | `practicalmod-1.0.1.jar` | 17+ |
| 1.20.4 | Fabric（Quilt 兼容） | `practicalmod-1.20.4-1.0.1.jar` | 17+ |
| 1.21.1 | Fabric（Quilt 兼容） | `practicalmod-1.21.1-1.0.1.jar` | 21+ |

三个版本共享同一份源码（根目录 `src/main/java`）。版本差异用 `//#if MC >= ...` 条件编译块标注，由 `gradle/preprocess.gradle` 在构建时按目标版本裁剪。Quilt Loader 可直接加载 Fabric 版模组（需安装 Quilted Fabric API）。

> 目前仅提供 Fabric 构建；Forge / NeoForge 需要重写平台层与事件系统，尚未适配。

## 功能一览

### 自动化
| 功能 | 说明 |
| --- | --- |
| **自动补种** | 破坏成熟作物后自动从背包取出种子补种 |
| **右键收获** | 对着成熟作物右键收获并自动补种；潜行或手持骨粉时不触发 |
| **连锁砍树** | 潜行时破坏原木，自动砍完整棵树（可设置是否需附近有树叶，防止误拆木屋） |
| **连锁挖矿** | 潜行时破坏矿石，自动挖掉相连的同种矿石（含深板岩变种、远古残骸） |
| **自动切换工具** | 挖掘时自动切换到快捷栏里最合适的工具 |
| **自动进食** | 饥饿值低于阈值时自动吃快捷栏里最好的食物，吃完自动切回 |
| **物品吸取** | 自动把附近掉落物吸到身边，可设范围 |
| **自动钓鱼** | 浮标被咬钩时自动收杆并重新抛竿 |
| **自动重生** | 死亡后自动重生，无需点击按钮 |
| **背包 / 容器整理** | 按 `R` 一键整理主背包；箱子/木桶/潜影盒/发射器界面里按 `R` 整理容器 |

### 战斗与移动
| 功能 | 说明 |
| --- | --- |
| **杀戮光环** | 自动攻击范围内实体，可设范围、目标（玩家/生物）、攻击间隔 |
| **防摔落伤害** | 免疫摔落伤害 |
| **自动跳跃** | 移动遇到障碍自动跳跃（自动跑酷） |
| **自动疾跑** | 移动时自动疾跑 |
| **加速** | 提高移动速度，倍率可调 |
| **延长交互距离** | 延长方块与实体的交互距离，可调 |
| **X-Ray 透视** | 隐藏普通方块，只显示矿石/容器/流体；可见方块紧邻被隐藏方块的面仍会绘制，修复地下矿石不显示的问题；切换后自动重建区块生效 |

### 视觉与 HUD
| 功能 | 说明 |
| --- | --- |
| **夜视 Fullbright** | 按 `G` 切换，拉满伽马值；退出游戏自动还原 |
| **缩放** | 按住 `C` 缩放视野，倍率可调 |
| **信息 HUD** | 左上角坐标、朝向、光照、游戏时间、现实时间、FPS、上次死亡点 |
| **矿物雷达** | HUD 显示附近矿石种类与数量，范围可调 |
| **小地图** | 右上角小地图，尺寸与缩放（每像素 1–4 格）可调；默认跟随地表高度图并按高度明暗着色，关闭「跟随地表」后按指定 Y 坐标层（-64~256）扫描并用不同颜色高亮矿石；另支持路径点标记与朝向箭头、北向标记 |
| **路径点** | 按 `J` 记录坐标，HUD 显示方向与距离 |
| **耐久提醒** | 手持工具耐久过低时动作栏提示 + 提示音 |
| **聊天时间戳** | 每条聊天消息前加现实时间 |
| **自定义游戏时间** | 单人游戏里锁定客户端时间（日出/正午/日落） |

## 默认按键

| 按键 | 功能 |
| --- | --- |
| `R` | 整理背包 / 打开的容器 |
| `G` | 切换夜视 |
| `C` | 按住缩放 |
| `K` | 打开设置界面 |
| `X` | 切换 X-Ray 透视 |
| `V` | 切换杀戮光环 |
| `M` | 切换物品吸取 |
| `F` | 切换自动钓鱼 |
| `J` | 记录路径点 |

所有按键都可在 选项 → 控制 → 超级实用模组 分类里修改。

## 依赖

- Minecraft **1.20.1 / 1.20.4 / 1.21.1**（Fabric）
- Fabric Loader **≥ 0.15.0**
- Fabric API：1.20.1 用 `0.92.13+1.20.1`；1.20.4 用 `0.97.3+1.20.4`；1.21.1 用 `0.116.19+1.21.1`
- Java：1.20.x 需 **17+**；1.21.1 需 **21+**
- Mod Menu（可选；安装后模组列表出现「配置」按钮）：1.20.1 用 `7.2.2`；1.20.4 用 `9.2.0`；1.21.1 用 `11.0.5`

## 下载

在 [Releases](https://github.com/yangchen-kuang/practicalmod/releases) 页面下载对应版本的 jar。

## 安装

1. 安装对应版本的 Fabric Loader 和 Fabric API。
2. 把对应版本的 jar 放进 `.minecraft/mods/`：
   - 1.20.1 → `practicalmod-1.0.1.jar`
   - 1.20.4 → `practicalmod-1.20.4-1.0.1.jar`
   - 1.21.1 → `practicalmod-1.21.1-1.0.1.jar`
3. 推荐同时安装 Mod Menu；启动后即可在模组列表里配置。

构建产物：`build/libs/`（1.20.1）、`versions/1.20.4/build/libs/`、`versions/1.21.1/build/libs/`。

## 配置

- 图形界面：Mod Menu → 超级实用模组 → 配置；或游戏内按 `K`。
- 配置文件：`config/practicalmod.json`（首次启动自动生成，修改后立即保存）。
- 死亡点记录：`config/practicalmod_death.json`。

设置界面分四个标签页：
- **自动化**：补种、收获、砍树、挖矿、换工具、进食、物品吸取、自动钓鱼、自动重生及相关滑块
- **战斗与移动**：杀戮光环、防摔、跳跃、疾跑、加速、交互距离、X-Ray 及透视目标
- **视觉与雷达**：夜视、缩放、HUD 各子项、矿物雷达、小地图（开关、尺寸、缩放、跟随地表、Y 坐标、路径点标记、朝向指针）、聊天时间戳、自定义时间
- **按键与说明**：按键说明与功能说明，清除路径点/死亡点按钮

## 从源码构建

根目录是 1.20.1 工程；`versions/1.20.4` 与 `versions/1.21.1` 是另外两个版本的子工程。

```bash
# 1.20.1（JDK 17）
gradlew.bat build

# 1.20.4（JDK 17）
gradlew.bat -p versions/1.20.4 build

# 1.21.1（JDK 21）
gradlew.bat -p versions/1.21.1 build
```

Linux / macOS 下把 `gradlew.bat` 换成 `./gradlew` 即可。

产物：
- `build/libs/practicalmod-1.0.1.jar`
- `versions/1.20.4/build/libs/practicalmod-1.20.4-1.0.1.jar`
- `versions/1.21.1/build/libs/practicalmod-1.21.1-1.0.1.jar`

开发运行客户端：`gradlew.bat runClient`（1.21.1 需用 JDK 21 运行）。
首次构建需联网下载 Minecraft、Yarn 映射、Fabric API 与 Mod Menu 依赖。

### 版本条件编译

源码中可写：

```java
//#if MC >= 1.20.5
// 1.20.5+ 的代码
//#else
// 旧版本代码
//#endif
```

`gradle/preprocess.gradle` 在构建时按 `minecraft_version` 裁剪；JSON 资源（如 `practicalmod.mixins.json`）同样支持。支持 `>=`、`<=`、`>`、`<`、`==`。

已使用的版本差异点：
- `Screen.renderBackground`：1.20.2+ 为 4 参数版本
- `FoodComponent`：1.20.5+ 移到 `net.minecraft.component.type`，用 `DataComponentTypes.FOOD` 读取
- `ItemStack` NBT：1.20.5+ 用 `getComponents()` 替代 `getNbt()`
- `FishingBobberEntity.getPlayerOwner()`：1.21+ 替代 `getOwner()`
- `HudRenderCallback.onHudRender`：1.21+ 第二个参数为 `RenderTickCounter`
- 交互距离：1.20.5+ 改用 `PlayerEntity.getBlockInteractionRange()` / `getEntityInteractionRange()`（`ReachMixin` 仅用于 1.20.1/1.20.4）

## 实现说明（方便二开）

- 入口：`PracticalModClient`（`client` 入口）；`ModMenuIntegration`（`modmenu` 入口，仅装 Mod Menu 时加载）。
- Mixin（`practicalmod.mixins.json`）：
  - `ClientPlayerInteractionManagerMixin`：捕获方块破坏、右键收获、抑制自动连锁时的取消破坏
  - `ReachMixin`：延长交互距离
  - `AbstractBlockStateMixin`：X-Ray 隐藏非目标方块
  - `BlockMixin`：X-Ray 开启时强制绘制可见方块朝向被隐藏方块的面（修复地下矿石面被剔除的问题）
  - `LivingEntityMixin`：防摔落伤害
  - `PlayerEntityMixin`：加速
  - `ClientPlayerEntityMixin`：自动跳跃/疾跑
  - `ChatHudMixin`：聊天时间戳
  - `HandledScreenMixin`：容器整理按键
  - `GameRendererMixin`：缩放 FOV
  - `SimpleOptionAccessor`：突破伽马 0–1 限制
- X-Ray 通过 `getRenderType()` 返回 `INVISIBLE` 实现，并配合 `Block.shouldDrawSide` 钩子让可见方块在被隐藏方块旁仍保留面；切换时调用 `WorldRenderer.reload()` 重建区块。
- 小地图（`MapFeatures`）：默认按地表高度图取方块（`getTopY(...) - 1`，因为 `getTopY` 返回的是地表上方的空气格）并随高度明暗着色；关闭「跟随地表」后按固定 Y 坐标层取样，矿石用不同亮色标出。结果有缓存，每 10 tick 或玩家移动 2 格以上才重新扫描；玩家标记带朝向，同维度路径点会显示为小地图标记。
- 整理算法：把当前物品重排视为置换，每个环用 `SWAP` 点击配合一个快捷栏槽位轮换，不合并堆叠，槽位自动还原。
- 连锁破坏：通过 `updateBlockBreakingProgress` 每 tick 模拟按住左键，适配生存/创造模式与服务器校验。
- 自动补种：种子在主背包时通过 `SWAP` 临时换入当前槽位，种下后换回。

## 注意事项

- 这是客户端功能模组。部分服务器可能禁止 X-Ray、光环、加速等功能；请遵守所在服务器规则。
- 连锁砍树/挖矿默认需要**潜行**触发；不想潜行可在设置里关闭「需潜行」。
- X-Ray 切换后可能需要 1–2 秒重建区块才完全生效。
- 矿物雷达/小地图在大型世界里会周期性扫描方块，可能略微影响帧率，可关闭、调小范围或调大小地图缩放。
- X-Ray 的默认快捷键 `X` 与原版创造模式的「加载快捷栏保存栏」冲突；如果在创造模式下按 `X` 弹出的是快捷栏保存提示而不是切换透视，请在 选项 → 控制 → 按键绑定 中重新绑定其中一个。
- 模组图标（`assets/practicalmod/icon.png`，128×128 像素画）已打包进每个 jar。
- 自定义游戏时间、自动重生在单人游戏里表现最佳；多人游戏以服务器为准。

## License

MIT
