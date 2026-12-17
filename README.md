# BowFX

Minecraft 1.20.1 · Forge 47.4.22 · Java 17

一个**弓特效模板**：一把带完整视觉反馈的弓、一支会飞会炸的箭，外加一套可以直接拆开改的蓝图。

物品只有一件——**光谱弓**（`bowfx:spectrum_bow`）。创造模式物品栏的 **BowFX** 页签里能直接拿，或者：

```
/give @s bowfx:spectrum_bow
```

**没有合成表**，也没有材料物品。

## 里面有什么

| 模块 | 表现 | 看哪 |
|---|---|---|
| 弓的外观 | 玻璃四帧贴图（静止 + 拉弓三段）、自定义物品渲染 | `client/BowItemRenderer.java`、`client/CustomRendererModel.java`、`assets/bowfx/textures/item/bow_glass*.png` |
| 蓄力读数 | 屏幕下方实时显示射程；进入超载后变紫并显示 `10000+…` | `client/ChargeHud.java`、`util/ChargeProfile.java` |
| 箭与尾迹 | 无阻力抛物线、彩虹尾迹、光核、长寿命余辉 | `entity/BowFxArrow.java`、`client/BowFxTrailRenderer.java`、`util/RainbowGradient.java` |
| 开火演出 | 魔法阵、枪口冲击波、物理后坐、屏幕抖动、音效 | `client/RingRenderer.java`、`client/GlowRender.java`、`client/ScreenShake.java`、`item/BowFxItem.java` |
| 动态光源 | 箭身的光源簇；手持弓时脚下铺开一片光 | `entity/BowFxArrow.java`、`event/CommonEvents.java` |
| 星空 | 360° 星空着色器 | `client/StarfieldRender.java`、`assets/bowfx/shaders/core/bowfx_starfield.*` |
| 高亮与制导 | 准星指到的生物套白框；射出去后箭会拐弯咬住它 | `client/TargetHighlight.java`、`util/AimHelper.java`、`event/LockManager.java` |
| 伤害档位 | 五档：基础 / 溢出 / 复合 / 涤除 / 至高；带余波击退 | `util/DamageTiers.java`、`data/DamageTier.java` |
| 破坏方块 | 按射程换算穿透与半径，队列分批挖 | `entity/BowFxArrow.java`、`util/CarveQueue.java`、`data/BlockBreak.java` |
| 面板 | 两页：「删东西」实体列表 + 「威力」档位与破坏开关 | `client/BowFxScreen.java` |

## 操作

- **右键拉弓**。蓄力不到 8 刻不会发射。
- 屏幕上会显示当前射程；到 10000 之后继续按住进入**超载**，威力继续上涨（作用在穿透与爆破规模上，弹道速度封顶）。
- 按 **`**（数字 1 左边那个键）打开面板，需要身上带着弓。
  - ☄ 页：列出视野里的玩家 / 生物 / 实体，`End` 删掉单个，`All End` 全清。
  - ◇ 页：拖动伤害档位、开关 `Destruction`（爆炸是否破坏方块）。
- 手持弓时，准星指到生物会出现白框。直接射出去，箭会制导咬住它。
- **左键点一下**可锁定白框目标（长按左键解除）。

## 五个伤害档位

| 档位 | 效果 |
|---|---|
| `BASE` 基础 | 纯伤 16180339 |
| `OVERFLOW` 溢出 | 叠加上威力倍率的伤害（含把差额补写到血量的「完整溢出」）+ 爆炸伤；并触发余波击退 |
| `COMPOSITE` 复合 | 再加 `setHealth(0)`、`kill()`、`die()` |
| `PURGE` 涤除 | 再加底层强制移除 |
| `SUPREME` 至高 | 再用「玩家即直接来源」打一轮，最后无论如何抹掉 |

- **余波击退**从 `OVERFLOW` 起生效：以持有者为中心把周围生物掀开，范围最多 48 格；不推玩家、不推箭。
- **Destruction** 只控制「要不要挖方块」；爆炸的伤害和判定范围不变。

## 给创作者

改起来最顺手的几个入口：

- 配色：`util/RainbowGradient.java`
- 蓄力曲线 / 射程：`util/ChargeProfile.java`
- 箭的弹道与命中：`entity/BowFxArrow.java`（`tick`、`strike`、`carveAt`）
- 伤害档位：`data/DamageTier.java`（枚举）+ `util/DamageTiers.java`（结算）
- 开火演出：`item/BowFxItem.java` 的 `releaseUsing`，以及 `client/RingRenderer.java`
- 弓的贴图：`assets/bowfx/textures/item/bow_glass*.png` 四张；模型 `assets/bowfx/models/item/bow_glass*.json`
- 面板：`client/BowFxScreen.java`
- 注册表都在 `registry/`；网络包在 `network/ModNetwork.java`

包结构：

```
com.sandwalls.bowfx
├── client   渲染、HUD、面板、输入
├── data     伤害档位、破坏开关
├── entity   箭
├── event    事件（光源、删除、档位同步、锁定）
├── item     弓
├── mixin    三个小混入（擦除的底层入口、自定义渲染标记）
├── network  六个包
├── particle 尾迹粒子
├── registry 注册表
└── util     蓄力曲线、伤害结算、破坏队列、配色…
```

## 构建

需要 JDK 17。

```
./gradlew build
```

产物在 `build/libs/bowfx-0.2.55.jar`。当前配置：Minecraft 1.20.1 / Forge 47.4.22 / official mappings。

## 说明

- 这个仓库只包含**特效层**：世界观、剧情、传送、状态管理、连射、左键挖掘等都不在里面。
- 已在本机完成 Gradle 构建；游戏内表现请以实机为准。

## 许可

MIT，见 [LICENSE](LICENSE)。
