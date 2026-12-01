# 素材来源与使用说明

## Warped Pixel Dungeon（WA）

- 地址：https://github.com/GabriWar/Warped-Pixel-Dungeon
- 许可证：GPLv3（与 Shattered Pixel Dungeon 系一致）
- 已使用：营地里的树木、谷仓、木箱、木桶、长凳、告示牌等城镇素材
- 本地参考工程：`E:\work-2\Warped-GAI`
- 用途：地形/建筑/道具类静态像素图

## pixelfx

- 地址：https://github.com/patch-gg/pixelfx
- 许可证：MIT（代码和效果均可商用）
- 内容：244 个代码化的像素特效（火焰、爆炸、天气、魔法、拾取、UI、生物等），
  每个效果都是 JS 文件，可以导出成透明 PNG sprite sheet + Aseprite 风格 JSON。
- 本地副本：`E:\mine git\camp-assets\pixelfx`
- 已使用：营地的篝火动画 `fire/campfire`（30 帧、12fps、64×64）。
- 已试渲染：`fire/campfire`，90 帧，128×128，约 33ms/帧。
  - 导出命令（在 pixelfx 目录下）：
    ```bash
    node tools/render.mjs fire/campfire --sheet
    ```
  - 输出：`records/fire/campfire/campfire.png` + `campfire.json`
  - 预览拼图：`E:\mine git\camp-assets\pixelfx-samples\campfire-contact.png`

### 适合营地/出击地图的特效

| 用途 | 建议效果 ID |
|---|---|
| 营地篝火 | `fire/campfire`、`fire/brazier`、`fire/torch` |
| 森林氛围 | `weather/fireflies`、`weather/falling-leaves`、`critters/bird`、`critters/butterfly` |
| 天气 | `weather/clouds`、`weather/rain`、`weather/snow`、`weather/fog`、`weather/storm`、`weather/god-rays` |
| 出击地图氛围 | `weather/shooting-stars`、`weather/aurora`、`critters/bat`、`critters/wisp` |

### 接入到游戏里的方式

这些是**代码特效**，不是瓦片素材；推荐两种用法：

1. **导出 sprite sheet**：按上面的命令生成 PNG + JSON，用 libGDX 的 `Animation`/`MovieClip`
   在 `CampLevel.addVisuals()` 里循环播放。当前营地静态篝火就可以替换成 90 帧动画。
2. **移植粒子逻辑**：参考 `src/fx/...` 的参数和配色，用现有的 `FlameParticle`/`SmokeParticle`
   重写，不需要额外贴图。

> 使用 MIT 素材时保留 `LICENSE` / `NOTICE.md` 中的版权说明即可。
