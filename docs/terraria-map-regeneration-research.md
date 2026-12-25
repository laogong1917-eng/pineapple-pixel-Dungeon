# 泰拉内容移植研究：地图重新生成

研究分支：`terraria-research`（从 `terraria-accessories` 的 `7460b3d4c` 创建）。
这一页记录代码路径、可选方案，以及已经完成的独立地图预览器。预览器不启动游戏场景，也不改动正常游戏流程。

## 结论先说

“重新生成地图”在这个项目里有三层不同的东西，不能混着做：

1. **新开一局 / 换世界种子**：现有入口已经存在，改 `Dungeon.seed` 后走 `Dungeon.init()`。
2. **保留角色重刷当前层**：需要重新创建 `Level`，现有 `InterlevelScene.Mode.RESET` 路径是半成品，而且只换层不会改变同种子的地形。
3. **恢复开放世界 / 做泰拉式世界**：工程里已经有 `WorldWindowLevel` + `WorldGenerator`，但当前快照把它们停用了；要先恢复入口，再谈世界内容。

如果是为“搬其他泰拉内容”做准备，建议顺序是：

1. **已经做了**：不依赖游戏场景的 `WorldGenerator` 地图预览器，用来确认种子、地形、结构。
2. **已完成**：新开一局界面新增“随机新种子”按钮（实现方式见下面方案 A）。
3. 再做**保留角色的当前层重生成**。
4. 最后恢复**开放世界**，并在 `WorldGenerator` 上长泰拉的地表、洞穴、村落、宝箱、Boss 区域。

## 已实现：WorldGenerator 地图预览器（不进入游戏场景）

文件：`desktop/src/main/java/com/shatteredpixel/shatteredpixeldungeon/desktop/WorldPreview.java`。

它只做这几件事：

- 直接 `new WorldGenerator(seed)`，采样 `terrainAt()`、`treeDensity()`、`structureTypeAt()`；
- 不创建 `GameScene`、`Dungeon`、`Level`、`Actor` 或任何存档；
- 用 AWT/Swing 和 `BufferedImage` 画图，所以可以在桌面独立运行。

### 图形界面

双击根目录的 `启动世界地图预览.bat`，或执行：

```powershell
java -cp desktop\build\libs\desktop-4.0.3.jar com.shatteredpixel.shatteredpixeldungeon.desktop.WorldPreview
```

界面可以输入种子（支持数字、`AAA-AAA-AAA` 种子码和任意文本），调整宽高，重新生成、随机种子、保存 PNG。
下方会列出地形统计、树木数量、所有结构（类型、region、中心、半径）。

### 无界面命令行

```powershell
java -cp desktop\build\libs\desktop-4.0.3.jar com.shatteredpixel.shatteredpixeldungeon.desktop.WorldPreview --seed 2 --width 512 --height 384 --out world-preview.png
```

其他参数：

- `--x` / `--y`：指定左上角世界坐标；默认以 `(0,0)` 为中心；
- `--headless`：只打印统计，不打开窗口；
- `--no-trees`：不叠加树木标记；
- `--help`：打印帮助。

### 图上颜色

- 深蓝 = 深水，蓝 = 水，沙色 = 沙滩，绿色 = 草地，深绿 = 高草，棕色 = 泥土，灰色 = 岩壁；
- 深绿小点 = 树木（与 `WorldTreeLayer` 使用同一套树位置哈希）；
- 圆圈 = 结构：青 = 池塘，白 = 岩丘，亮绿 = 树林，黄 = 空地。

### 验证结果

- 同一个种子连续生成两次，输出 PNG 的 SHA-256 完全一致，确认 `WorldGenerator` 是纯函数。
- 种子 `2` 在当前 512×384 预览里得到 14 个结构，包含 `CLEARING`；种子 `12345` 得到 13 个结构，结构列表和坐标都能打印。
- 示例：种子 `2`（`AAA-AAA-AAC`）

![种子 2 的 WorldGenerator 预览](world-preview-seed-2.png)

### 为了预览器补的接口

`WorldGenerator` 增加了公开方法：

- `structureCenterX(rx, ry)`
- `structureCenterY(rx, ry)`
- `structureRadius(rx, ry)`

这三个方法只是把已有的私有结构坐标/半径公式开放出来，不改变生成结果。

## 当前代码实际是什么状态

### 1. 新一局的种子

- `HeroSelectScene` 在开始新游戏时调用 `Dungeon.initSeed()`，然后设置 `InterlevelScene.mode = DESCEND`。
- `Dungeon.initSeed()`（`Dungeon.java`）按优先级产生种子：
  - 每日挑战：`SPDSettings.lastDaily()` + 固定偏移；
  - 自定义种子：`DungeonSeed.convertFromText(...)`；
  - 否则：`DungeonSeed.randomSeed()`。
- `Dungeon.init()` 会重置主角、背包、挑战、统计、笔记、快速栏、生成器、阵营等，所以它只能用于**开新局**，不能用来重刷当前层。

### 2. 标准地牢的每一层

- `Dungeon.newLevel()` 根据 `branch` 和 `depth` new 出 `SewerLevel` 到 `HallsBossLevel` 等具体关卡。
- `Level.create()` 用 `Dungeon.seedCurDepth()` / `Dungeon.seedForDepth(depth, branch)` 推入 RNG，再生成该层。
- `InterlevelScene.descend()` 在切层时：
  - 已生成层：`Dungeon.loadLevel(...)`；
  - 未生成层：`Dungeon.newLevel()`；
  - 然后 `Dungeon.switchLevel(level, pos)`。
- `Dungeon.generatedLevels` 记录哪些 `(depth, branch)` 已经生成；存档中也有对应层文件。

### 3. 已有的“重生成”半成品

- `InterlevelScene.Mode.RESET` 存在，`InterlevelScene.reset()` 会 `Dungeon.newLevel()` 后 `Dungeon.switchLevel(level, level.entrance())`。
- 但目前没有调用方会把 `mode` 设为 `RESET`。
- `Dungeon.resetLevel()` 也存在，但它只调用 `level.reset()`；`Level.reset()` 只是重置/重建怪物，**不会重新生成地形**。
- 因此不能把 `Dungeon.resetLevel()` 当成“重新生成地图”。
- `InterlevelScene.reset()` 虽然会重新 `newLevel()`，但种子仍由原 `Dungeon.seed + depth + branch` 决定，所以只是**重建同一张图**。

### 4. 开放世界代码：存在，但当前没有接上

- `WorldGenerator`：纯函数，构造参数是 `seed`；`terrainAt(wx, wy)` 由多层噪声决定地形，`generate(cx, cy)` 生成 32×32 区块。
- `WorldWindowLevel`：128×128 的可平移窗口，内部有 `WorldGenerator`；存档保存 `worldSeed/worldX/worldY` 和探索记录。
- `Challenges.OPEN_WORLD = 1024` 和对应挑战文本还在，但：
  - `OPEN_WORLD` 不在 `Challenges.NAME_IDS` / `Challenges.MASKS` 里，挑战 UI 选不到；
  - `Dungeon.init()` 明确执行 `challenges &= ~Challenges.OPEN_WORLD`；
  - `WorldMode.enabled = true` 这个开关只有定义，没有任何实际调用；
  - `Dungeon.newLevel()` 没有返回 `WorldWindowLevel` 的分支；
  - 当前代码中没有 `new WorldWindowLevel(...)` 的调用点。
- 也就是说，开放世界是 `3702edcd1` 快照之前留下的一套可用但已断开的能力；当前新游戏固定是普通地牢。

## 三种重生成方案的具体做法

### A. 新一局换种子（最简单）

**已实现**：英雄选择界面的游戏选项里新增了 `随机新种子` 按钮（在“自定义种子”下面）：

- 点击后调用 `DungeonSeed.randomSeed()` 生成新种子，转成 `AAA-AAA-AAA` 种子码；
- 写入 `SPDSettings.customSeed(code)`，并显示“下一局新游戏将使用种子：…”;
- 原有点击“开始”的流程仍然调用 `Dungeon.initSeed()`，所以下一局会使用这个新种子；
- 原有的“自定义种子”输入框保留，可以手动输入指定种子或清除。

注意：这仍然是 **自定义种子** 通道，所以下一局会按自定义种子规则运行（不计入徽章/排行等，和原来的自定义种子一致）；它不会重置当前正在进行的游戏，只影响下一局新游戏。

实际代码在 `HeroSelectScene.GameOptions` 里实现；如果要改成点一下立即开始新局，或者让随机种子保持“非自定义种子”模式，需要另外设计一个不写入 `customSeed` 的会话级种子入口。

### B. 保留角色，重刷当前层（需要新增“层盐”）

最小可行路线：

1. 给当前 `(depth, branch)` 一个独立的 `levelSalt`（类似现有的 `Dungeon.raidSalt`，但按层保存）。
2. `Level.create()` 的种子改为 `seedForDepth(depth, branch) ^ levelSalt`（或等价混合）。
3. 重新生成时：
   - 从 `Dungeon.generatedLevels` 移除当前层；
   - 删除该层旧存档文件；
   - 用新的 `levelSalt` 调 `Dungeon.newLevel()`；
   - `Dungeon.switchLevel(newLevel, newLevel.entrance())`。
4. 不要调用 `Dungeon.init()`；不要调用 `Level.reset()` 充当重建。

需要检查的地方：`Dungeon.level`、`Actor.clear()`、`Mob.clearHeldAllies()`、`Heap`/掉落物、英雄坐标、`Statistics`、`Notes`、`generatedLevels`、存档文件和快速栏。
还要决定是只重刷地形，还是连怪物、商店、任务、Boss 房间一起重刷。

### C. 恢复开放世界（泰拉式内容的入口）

这是做泰拉地表/洞穴内容最值得走的方向。恢复它需要把下面几件事补齐：

1. 把 `"open_world"` 加回 `Challenges.NAME_IDS`，把 `OPEN_WORLD` 加回 `Challenges.MASKS`；或者做成一个独立的 `WorldMode`，不要占用挑战位。
2. 移除 `Dungeon.init()` 对 `OPEN_WORLD` 的强制清除，重新决定开局的 `depth`/`branch`。
3. 在 `Dungeon.newLevel()` 增加 `OPEN_WORLD` 分支，返回 `new WorldWindowLevel(worldSeed)`，而不是普通地牢关卡。
4. 让 `InterlevelScene` / `Dungeon.switchLevel()` 能处理 `WorldWindowLevel`，并检查 `GameScene` 里已有的世界相机、窗口平移、`WorldViewTilemap`、`WorldTreeLayer` 等代码。
5. 明确世界种子：是用 `Dungeon.seed` 还是独立的 `worldSeed`；当前 `WorldWindowLevel` 自己存了一个 seed。
6. 存档与读档：`WorldWindowLevel.restoreFromBundle` 已有 seed/坐标/探索记录；要验证切层、死亡、保存、重开后的行为。

开放世界已经有的能力：

- 128×128 窗口、边缘 36 格触发、平移 40 格；
- 视口地形流式绘制、树木层；
- 按世界坐标的 A* 寻路、探索记录；
- 窗口外怪物/掉落物目前会丢，后续要按世界坐标持久化。

## 给泰拉内容留的扩展点

`WorldGenerator` 现在只负责自然地形：

- 海/沙滩/草地/高草/石壁；
- 森林密度和树/花装饰；
- 64×64 region 级别的小池塘、岩丘、树林、空地。

如果下一步要搬泰拉地形，可以把它拆成：

```
terrainAt(wx, wy)      自然地形
structureAt(wx, wy)    池塘/岩丘/...
featureAt(wx, wy)      宝箱、Boss 场、村落、洞穴入口（按区域哈希 + 固定 seed）
```

关键是保持“同 seed + 同坐标 -> 同结果”，这样即使没有加载远处区块，也能确定性地生成；泰拉的宝箱/Boss 位置也应当由 seed 决定，而不是临时随机。

## 建议的下一步

1. 先做 **无 UI 的 `WorldGenerator` 预览器**：选几个 seed，输出地图 PNG 或 ASCII，确认 Terrain 颜色和结构分布；这一步不会碰 `Dungeon`，最安全。
2. 再决定“重新生成地图”是 A（新世界）、B（局内重刷当前层）还是 C（恢复开放世界）。
3. 如果目标是搬泰拉内容，优先选 C；如果只是方便测试，先做 B。

## 相关文件

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Dungeon.java`
  - `initSeed()`、`init()`、`newLevel()`、`resetLevel()`、`seedForDepth()`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/InterlevelScene.java`
  - `descend()`、`Mode.RESET`、`reset()`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/Level.java`
  - `create()`、`reset()`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/world/WorldWindowLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/world/WorldGenerator.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/world/WorldMode.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Challenges.java`
- `docs/open-world.md`