# 开放世界（无限世界）

## 目标

新游戏不再生成一层层地牢，而是直接进入一张没有尽头、没有楼梯的荒野：

- 世界由 `WorldGenerator`（seed + 世界坐标的纯函数噪声）生成：海、沙滩、草地、石壁、树与花。
- 英雄始终在一张 128×128 的窗口里活动；走近窗口边缘时，整张窗口平移 40 格。
- 平移是**纯坐标重标号**：地形、怪物、物品、迷雾布尔数组、英雄本地坐标一起偏移，
  渲染线程再把地图、所有精灵和相机平移同样的像素，所以画面上没有换页、没有传送。
- 视野是固定在屏幕中央的圆形（`WorldFog`），配合 22 格视距；圆外压黑。
- 原版 Shattered Pixel Dungeon 的 HUD、职业、汉字物品/合成、战斗、存档全部保留。

## 已实现

- `WorldWindowLevel`：
  - 128×128 窗口，`MARGIN=28`，`SHIFT=40`。
  - `findSpawn()` 优先选离水边不远的草地，出生点 5×5 内清掉石壁。
  - `createMobs()` / `createItems()`：窗口里撒 10 只老鼠和 10 堆金币/治疗药水。
  - `afterHeroAction()` 在英雄每次行动后检查边缘；`rebase()` 平移世界原点。
  - 视野/已探索数组**原地平移**（`shiftInto`），避免 `FogOfWar` 还拿着旧数组导致黑屏。
  - 存档保存 `worldX/worldY`，读档后 `rebuildDecor()` 重建装饰。
- `WorldTerrainTilemap`：用 6 格轻量图集（草/水/沙/石/树/花）绘制，按世界坐标查表。
- `WorldGenerator`：分层噪声（扭曲、海拔、湿度、温度、细节）生成大尺度地貌。
- `GameScene`：
  - 世界关卡使用自定义地形 tilemap，隐藏抬墙/遮挡/地牢水层等不适用的层。
  - 关闭地牢式 `FogOfWar`，只留固定圆形视野。
  - `worldRebase()` 把相机、英雄/怪物精灵、掉落物和临时特效一起平移；
    在渲染线程调用时直接应用，在 Actor 线程调用时投递并等待一帧。
  - 相机拉近到 `defaultZoom*1.6`；开局提示改为荒野文案。
- `Camera.shiftInstant()`、`CharSprite.shiftWorld()`、`Char.shiftWorldCell()`、`Group.members()`：
  为窗口平移添加的底层能力。

## 已知限制 / 后续

- 区块（窗口）之外的怪物和掉落物会被丢弃，不做持久化；后续可以按世界坐标 park/restore。
- 地形图集只有 6 格，水面/岸边没有自动拼接；可以换成 Warped Pixel Dungeon 的 overworld 图集与 `DungeonTileSheet` 的 overworld 海岸表。
- 世界没有村落/地标/任务，只有自然地形与随机怪物；后续可以按 `WorldGenerator.hasStructure()` 放大结构。
- 窗口平移时会清空火/烟/陷阱/临时目标。
- README 的 `docs/camp-mode.md` 营地出击模式仍保留代码，但当前 `WorldMode.enabled = true` 会优先进入开放世界。
