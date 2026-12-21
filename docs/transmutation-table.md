# 转换桌（Transmutation Table）

新增一个类似 Minecraft 等价交换（ProjectE）**转换桌**的物品。当前分支：`transmutation-table`。

## 获取

- 新游戏开始时自动向背包发放一个已鉴定的**转换桌**。
- 旧存档进入下一层/重新读档时会自动补发（若背包中不存在转换桌）。
- 转换桌是唯一物品，不会因为一次丢失而丢失内部数据（`keptThoughLostInvent`）。

## 使用方式

1. 在背包中点击转换桌，选择“打开”。
2. 窗口显示：
   - 当前储存的 **EMC** 与上限（1,000,000）；
   - “转化物品”按钮；
   - 已学会物品列表。
3. 点击“转化物品”，从背包选择任意有金币价值的物品：
   - 整组物品被消耗；
   - 按物品的 `value()` 增加 EMC；
   - 学会该物品（保留升级等级、附魔/前缀等物品状态的一份模板，数量固定为 1）。
4. 点击“已学会的物品”中的任意条目：
   - 消耗该物品单件的 EMC 价值；
   - 生成一份相同的物品，并自动放入背包；背包满时会掉落在脚下。

## 与 ProjectE 的对应关系

- 物品 → EMC：对应投入物品烧毁获得 EMC。
- EMC → 物品：对应从已学习列表取出物品。
- 学习机制：投入过的物品种类会被永久记录在转换桌中。
- 简化点：以物品的 `value()` 作为单件 EMC；学习按“物品类 + 等级”去重，同一件物品的附魔/前缀以第一次学习到的模板为准；不包含 ProjectE 的炼金袋、暗物质/红物质等额外内容。

## 主要文件

- `items/TransmutationTable.java`：物品数据、EMC、学习列表、转化/取出、存档。
- `windows/WndTransmutationTable.java`：转换桌界面。
- `sprites/ItemSpriteSheet.java` / `assets/sprites/items.png`：转换桌图标。
- `messages/items/items.properties` / `items_zh.properties`：中英文文本。
- `Dungeon.java`：新游戏开始时发放转换桌。
- `Level.java`：旧存档或新进入关卡时检查并补发转换桌。

## 测试

- 投入 3 个炸弹（总价值 45）：EMC 从 0 变为 45，学会炸弹。
- 取出 1 个炸弹（单件价值 15）：EMC 从 45 变为 30。
- 存档/读档后 EMC=30、已学习 1 种物品。