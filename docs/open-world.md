# 开放世界（无限世界）

## 目标

新游戏不再生成一层层地牢，而是直接进入一张没有尽头、没有楼梯的荒野：

- 世界由 `WorldGenerator`（seed + 世界坐标的纯函数噪声）生成：海、沙滩、草地、石壁、树与花。
- 英雄始终在一张 128×128 的窗口里活动；走近窗口边缘 36 格时，整张窗口平移 40 格。
- 平移是**纯坐标重标号**：地形、怪物、物品、迷雾布尔数组、英雄本地坐标一起偏移，
  渲染线程再把地图、所有精灵和相机平移同样的像素，所以画面上没有换页、没有传送。
- 镜头拉近到 `defaultZoom*2.4`，屏幕里永远看不到窗口边界；最外圈即使被看到也画成水面，不露出灰色石墙。
- 原版 Shattered Pixel Dungeon 的 HUD、职业、汉字物品/合成、战斗、存档全部保留。

## 已实现

- `WorldWindowLevel`：
  - 128×128 窗口，`MARGIN=36`，`SHIFT=40`。
  - `findSpawn()` 优先选离水边不远的草地，出生点 5×5 内清掉石壁。
  - `createMobs()` / `createItems()`：窗口里撒 10 只老鼠和 10 堆金币/治疗药水。
  - `afterHeroAction()` 在英雄每次行动后检查边缘；`rebase()` 平移世界原点。
  - **平移不再阻塞 Actor 线程**：只把画面同步投递到渲染线程，避免低帧率设备上“回合卡死”。
  - 英雄坐标、入口和视野数组都做兜底/原地平移；平移异常会被捕获，不会杀死 Actor 线程。
  - 存档保存 `worldX/worldY` 与世界种子，读档后 `rebuildDecor()` 重建装饰。
- `WorldTerrainTilemap`：用 6 格轻量图集（草/水/沙/石/树/花）绘制，按世界坐标查表。
- `WorldGenerator`：分层噪声（扭曲、海拔、湿度、温度、细节）生成大尺度地貌。
- `WorldViewTilemap`：视口流式地形。视野 80×56，比屏幕大一圈；只有相机离开上次取景中心
  8 格以上、或世界窗口平移时才重填，普通移动/拖镜头只移动相机，不重算区块。
  地形按 32×32 区块缓存生成，同一块只算一次。
- 世界窗口的 `visualWorldX/Y`：逻辑原点先移动，等渲染线程把相机和精灵一起平移后才同步；
  视口和树层只读视觉原点，避免平移那一帧的错位/瞬移。
  地形图集 `environment/camp/world_tiles.png` 为 16 格：草地、花、沙、两种土、水、深水、石、
  两棵树、灌木、石头、高草；草地做成无缝平铺，树/灌木/石头/花按世界坐标随机分布。
- `WorldTerrainTilemap`：保留为 `CellSelector` 的坐标映射层（隐藏），不再负责画面。
- `GameScene`：
  - 世界关卡使用自定义地形 tilemap，隐藏抬墙/遮挡/地牢水层等不适用的层。
  - 不使用地牢式 `FogOfWar`，也不叠屏幕雾罩；镜头拉近后边界永远在屏幕外。
  - 开放世界里所有怪物精灵一律可见（不再按 `heroFOV` 隐藏），刷新/靠近的怪不会隐身攻击。
  - `worldRebase()` 把相机、英雄/怪物精灵、掉落物和临时特效一起平移；
    在渲染线程调用时直接应用，在 Actor 线程调用时只投递、不等待。
  - 相机拉近到 `defaultZoom*1.6`；开局提示改为荒野文案。
- `Camera.shiftInstant()`、`CharSprite.shiftWorld()`、`Char.shiftWorldCell()`、`Group.members()`：
  为窗口平移添加的底层能力。

## 美术素材

- 新增地表图集 `environment/camp/world_tiles.png`：草地与沙地取自
  [Warped Pixel Dungeon](https://github.com/GabriWar/Warped-Pixel-Dungeon)（GPLv3）的 overworld 图集；
  树、灌木、石头、花和柔和水面由本项目在 `E:\mine git\_smoke\_mkworldtiles.py` 里合成，可继续替换。
- 大树层 `WorldTreeLayer`：橡树取 WA `overworld_dress.png` 的 57（树冠）+ 58（树干），松树取 54，
  独立精灵按 2 倍大小锚在格子底部，不再是小方块树。橡树树干固定、树冠按正弦左右摆，
  松树整棵轻摆，每棵树的相位由世界坐标决定；摆动速度/幅度在 `WorldTreeLayer.animate()` 里调。
- 更完整的海岸/水面可以直接用 WA 的 `WATER_SHORE`（`tiles_overworld` 第 19 行起）做自动拼接。

## 已知限制 / 后续

- 区块（窗口）之外的怪物和掉落物会被丢弃，不做持久化；后续可以按世界坐标 park/restore。
- 地形图集只有 6 格，水面/岸边没有自动拼接；可以换成 Warped Pixel Dungeon 的 overworld 图集与 `DungeonTileSheet` 的 overworld 海岸表。
- 世界没有村落/地标/任务，只有自然地形与随机怪物；后续可以按 `WorldGenerator.hasStructure()` 放大结构。
- 窗口平移时会清空火/烟/陷阱/临时目标。
- README 的 `docs/camp-mode.md` 营地出击模式仍保留代码，但当前 `WorldMode.enabled = true` 会优先进入开放世界。

## 世界生成

- `WorldGenerator` 是纯函数：同一 seed + 世界坐标永远得到同一结果，未加载区域也能直接算出来。
- 地形由多层连续噪声叠加：海拔、湿度、温度、森林密度、崎岖度；不再用逐格哈希决定草地/土/高草，
  所以地貌是连片而不是碎斑。
- 结构单独一层：以 64×64 的 region 为单位，按 seed 哈希放置池塘（中心水、外圈沙）、岩丘（石墙）、
  树林（提高树密度）、空地（压低树密度）。结构不依赖已加载的区块，跨区块边界也是连续的。
