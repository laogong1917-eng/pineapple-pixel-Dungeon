# 泰拉式“角色档 / 世界档分离”研究

研究分支：`terraria-research`。

## 结论

你记的是对的：泰拉瑞亚把**角色**和**世界**分成两份独立记录。

- 一个角色可以进入多个世界，背包、装备、钱币、角色属性都会跟着走；
- 世界保存自己的地形、箱子、NPC、Boss/事件进度；
- 角色离开世界后，世界仍然存在，只是当前没有玩家；
- 角色和世界之间是“引用/当前所在”关系，不是把角色复制进世界存档。

当前这个 SPD 分支不是这样：**每个存档槽位是一局完整游戏**。`GamesInProgress` 的 `game%d/game.dat` 同时保存 `Dungeon.hero` 和世界种子、层数、掉落物、任务等。所以现在选“继续游戏”实际上是在选“某个角色 + 某个世界”的组合，不能把角色单独带到另一张地图。

## 现在这一局的数据分布

以 `Dungeon.saveGame()` 为准，大致可以这样分：

### 应该属于角色的

- `Hero` 的数值：职业、子职业、等级/经验、力量、生命上限/当前生命、护盾、天赋、护甲技能；
- `belongings`：武器、护甲、法杖、戒指、神器、饰品、背包、卷轴、药水、种子等；
- 角色的外观/能力状态（某些持续 buff 是否带入要单独定义）；
- 角色的快捷栏分配（当前 `Dungeon.quickslot` 是全局的，需要一起迁移或重新绑定）。

### 应该属于世界的

- `seed`、`customSeedText`、`daily`；
- `depth`、`branch`、`generatedLevels` 和各层 `depth*.dat`；
- `droppedItems`、各层怪物/陷阱/商店/任务进度；
- `challenges`；
- `LimitedDrops`、`chapters`、各类 Quest、`Statistics`、`Badges` 的局内部分；
- 世界里的箱子、Boss 状态、建筑、地形、营地/天气（如果后续接泰拉世界内容）。

### 最容易出问题的混合字段

- `Hero` 继承的 `Char.storeInBundle()` 会把 `pos`、`previousPos`、`buffs` 一起序列化；`pos` 是**世界坐标**，不能原样带到另一世界。
- `Hero` 里的 `Lloyd's Beacon`、传送/返回类法术、某些神器会记住层数/位置；换世界后需要重置或失效。
- `Dungeon.gold`、`Dungeon.energy` 目前属于局内状态；如果想“钱也跟着角色走”，就要把金币/能量改成角色资产，而不是世界字段。
- 自定义种子/挑战属于世界规则，不应跟着角色走；否则角色把高阶装备带到限制世界会破坏平衡。
- `GamesInProgress.Info` 目前同时存世界和角色摘要，存档列表 UI 也要拆。

## 推荐的数据结构

不要让世界存档内嵌完整角色，而是拆成两个文件和一层引用：

```
characters/
  character-1.dat     英雄 bundle：职业、属性、背包、装备、天赋、快捷栏……
  character-2.dat

worlds/
  world-1/
    world.dat          seed、depth、challenges、generatedLevels、任务、掉落物……
    depth1.dat ...
  world-2/

current-link         当前世界 ID + 当前角色 ID（或一个轻量 session 状态）
```

处理原则：

1. **角色只保存一份**：同一时刻一个角色只在一个世界里；离开世界时把角色保存到角色档，世界不再保留可复制的 hero 副本。
2. **世界记录不拥有角色**：`world.dat` 最多保存“上次使用角色 ID”，不保存角色背包。
3. **选世界 → 选角色**：先选 `worlds/` 中的世界（或新建世界），再选 `characters/` 中的角色（或新建角色）；加载时把角色 bundle 读进 `Dungeon.hero`，把世界 bundle 读进 `Dungeon` 的世界字段。
4. **换世界 = 保存角色 + 保存离场世界 + 读入目标世界 + 放置角色到出生点**。
5. **防止复制**：不要把角色完整序列化进世界存档；如果必须兼容旧存档，用一次性迁移把旧 `game.dat` 拆成角色档和世界档。

## 最小原型路线

不建议一上来重写整个存档。可以分四步：

### 第 1 步：角色 bundle 的存取

做一个 `CharacterStorage`，只负责：

- 把一个 `Hero` 序列化到独立文件；
- 再读回来，并做一次同世界内的存/读测试。

这一阶段先处理 `pos`/`previousPos`/`buffs` 的清理；装备和背包必须完整保留。

### 第 2 步：单向“带角色开新世界”

在现有新游戏流程后面加一个实验入口：

- 把当前角色保存到角色档；
- 清除旧世界里的 hero，而不是删除旧世界；
- 用新的世界 seed 生成世界；
- 把角色档读入新世界，`pos = level.entrance()`。

先验证“只移动、不复制”。

### 第 3 步：选世界 → 选角色

再加两个 UI 层：

- 世界列表/世界选择；
- 角色列表/角色创建。

这一步要修改 `StartScene`、`GamesInProgress`、`HeroSelectScene` 的入口；当前 `HeroSelectScene` 同时承担“选职业 + 开局”，需要拆出“选已有角色”。

### 第 4 步：世界规则与异常处理

- 挑战/每日种子/自定义种子由世界决定；
- 角色从世界离开时保存，进入时恢复；
- 角色在世界中死亡：按世界规则处理，但角色档不能被写坏；
- 世界里的传送道具、Beacon 等清理/重绑定；
- 多角色/多世界清理、删除、备份；
- 旧存档 `game%d` 的迁移。

## 需要先定的规则

1. **金币/能量**是角色资产还是世界资源？
2. **挑战规则**跟世界还是跟角色？
3. **死亡**：角色死亡后角色档是否删除？还是像泰拉一样只掉钱、角色保留？
4. **Boss/任务进度**是世界的（泰拉式）还是角色的（SPD 现在接近角色+世界的混合）？
5. **自定义种子**：选世界时输入，但角色本身不携带种子。
6. **徽章/排行榜**：按角色、按世界还是按账号结算？

## 已实现的最小原型

已按上面的第 1/2 步做了一个实验版本，入口在游戏内菜单：

> **携带角色前往新世界（实验）** → 确认“带过去”

实际行为：

1. 当前 `Hero` 存到 `characters/character-<id>.dat`；
2. 当前世界先保存为完整的 `game.dat`，再删除其中的 `hero` 字段，加上 `character_absent/character_id` 标记；
3. 把这个无角色的旧世界移动到 `worlds/world-<slot>-<时间戳>/`，并从正常存档列表移除；
4. 生成一个新的随机世界种子，清空自定义种子状态，重建 `Dungeon` 世界；
5. 从角色文件读回 `Hero`，清理 `pos / prev_pos / buffs`，调用 `live()`，放到新世界入口；
6. 用新世界生成第一层并切到 `GameScene`。

角色保留：

- 背包、装备、饰品、神器、戒指、法杖；
- 职业、子职业、等级/经验、力量、生命、天赋、护甲能力；
- 角色当前 HP 等 `Hero` 序列化字段。

当前明确不保留/会重置：

- 世界坐标、上一位置、所有 buff；
- `Dungeon.gold` / `Dungeon.energy`（仍是世界字段）；
- 快捷栏分配（`Dungeon.quickslot` 属于当前局）；
- 旧世界的挑战、种子、层数、任务进度、掉落物（属于旧世界）；
- 角色当前没有继承新世界的开局宝箱/初始装备。

注意这个原型仍然不是完整的“角色档 + 世界档”系统：

- 旧世界已经无角色地保存到 `worlds/`，但界面还不能重新进入；
- 新世界目前仍使用 SPD 原来的 `game.dat`（里面仍会保存当前 hero），角色文件是独立副本；
- 由于旧世界已经没有 hero，当前可玩的存档列表里不会出现同一个角色的两份；
- 一些带世界坐标/层数的道具（如 Lloyd's Beacon）还没有做迁移清理；
- 如果以后要把 `worlds/` 重新开放，需要继续做世界选择、角色选择和世界-角色引用。

验证（`TestCharacterTransfer`）：角色对象替换、STR、等级、背包物品、新种子、新层、入口位置、槽位、旧世界归档、旧世界无 hero、新世界有 hero、角色文件存在、角色文件可加载，全部通过。

代码：

- `CharacterStorage.java`
- `WorldTransfer.java`
- `WndGame.java`（入口按钮与确认框）
## 当前最小建议

如果只是先验证“角色能带着装备去另一张图”，不要先改 UI；先做 `CharacterStorage` + 单向迁移，确认：

- 装备/背包/等级/天赋完整；
- 没有重复物品；
- 世界原有箱子/怪物不受影响；
- 旧世界能在没有当前角色时正常保存。

确认这条链路后，再做“选世界 → 选角色”的正式入口。

相关代码：

- `GamesInProgress.java`：`game%d/game.dat`、存档摘要、`MAX_SLOTS`；
- `Dungeon.java`：`saveGame()`、`loadGame()`、`saveLevel()`、`loadLevel()`、世界字段；
- `Hero.java`：`storeInBundle()` / `restoreFromBundle()`；
- `Char.java`：`pos`、`previousPos`、`buffs` 的序列化；
- `Belongings.java`：装备/背包 bundling；
- `HeroSelectScene.java`：当前新游戏和选职业入口；
- `WndGameInProgress.java` / `StartScene.java`：存档列表与继续游戏入口。