# TorosamyHeads

按概率让玩家与生物死亡后掉落对应头颅的 Paper 插件，支持权限控制、抢夺加成、世界黑名单与闪电苦力怕规则。

## 功能特性

- 玩家头颅：玩家死亡时按 `drop-rate` 掉落本人头颅，可通过 `pk-only` 限制为仅玩家击杀时掉落
- 生物头颅：`mobs.yml` 内置 90+ 种实体的掉率与材质，统一生成带皮肤材质的玩家头颅物品
- 自动更新头颅：头颅物品写入 `TorosamyHead`（mobs.yml 配置项名）与 `TorosamyHeadHashCode`（配置哈希），切换手持时若配置发生变化会自动替换为最新头颅
- 权限控制：`canbehead` / `canbeheadmob` 决定是否有掉落资格，`alwaysbehead` / `alwaysbeheadmob` 拥有时必定掉落
- 抢夺加成：击杀生物时按乘法提高掉率，`最终概率 = 基础掉率 × (1 + 抢夺等级 × looting-rate)`（默认 `looting-rate: 0.2`，抢夺 V 为基础掉率的 2 倍）
- 自定义掉率公式：`config.yml` 的 `drop-formula` 或 `mobs.yml` 单生物 `drop-formula` 可使用内置变量与 PlaceholderAPI 占位符，支持 `+ - * / ( )` 运算；留空时保持默认掉率逻辑
- 排除名单：`ignore-player-head` 中的玩家不会掉落玩家头颅，`black-worlds` 中的世界不触发任何掉落
- 闪电苦力怕：`charged-creeper-heads`、`charged-creeper-heads-mob`、`drop-vanilla-heads` 控制闪电苦力怕击杀时的头颅规则
- 管理指令：重载配置、直接给自己或他人发放玩家/生物头颅

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（使用 `paper-api`，`plugin.yml` 中 `api-version` 为 1.13） |
| 前置插件 | TorosamyCore（必需）、PlaceholderAPI（必需） |
| Java | 25（父 POM `maven.compiler.release` 设置） |

## 安装

1. 将 `TorosamyCore` 与本插件 `TorosamyHeads.jar` 放入服务端 `plugins/` 目录。
2. 启动服务器，插件会在 `plugins/TorosamyHeads/` 下生成 `config.yml`、`lang.yml`、`mobs.yml`。
3. 按需修改掉率、权限节点与头颅材质，执行 `/heads reload` 重载。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/heads reload` | 重载配置与 `mobs.yml` 头颅数据 | `torosamyheads.reload` |
| `/heads spawn-player <目标玩家> <接收玩家>` | 生成目标玩家的头颅并放入接收玩家背包 | `torosamyheads.spawn.player` |
| `/heads spawn-mob <实体类型> <接收玩家>` | 按 `mobs.yml` 生成指定生物头颅并放入背包 | `torosamyheads.spawn.mob` |
| `/heads catalog <页码> <玩家>` | 为指定玩家打开第 N 页头颅图鉴 | `torosamyheads.catalog.admin` |

## 权限

插件未在 `plugin.yml` 中声明权限节点，下表默认值均为「未声明」，请通过服务端权限插件或 OP 分配。

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamyheads.reload` | 重载插件 | 未声明 |
| `torosamyheads.spawn.player` | 发放玩家头颅 | 未声明 |
| `torosamyheads.spawn.mob` | 发放生物头颅 | 未声明 |
| `torosamyheads.catalog.admin` | 为指定玩家打开头颅图鉴 | 未声明 |
| `torosamyheads.canbehead` | 击杀玩家时才有概率掉落其头颅 | 未声明 |
| `torosamyheads.canbeheadmob` | 击杀生物时才有概率掉落头颅 | 未声明 |
| `torosamyheads.alwaysbehead` | 击杀玩家时必定掉落头颅 | 未声明 |
| `torosamyheads.alwaysbeheadmob` | 击杀生物时必定掉落头颅 | 未声明 |

后四项权限节点名称由 `config.yml` 的 `permission-*` 配置决定，可按需修改。

## 配置文件

插件运行后会在 `plugins/TorosamyHeads/` 生成以下文件：

- `config.yml`：掉率、权限节点、排除名单与世界黑名单
- `lang.yml`：重载提示与头颅名称模板
- `mobs.yml`：每种生物的头颅材质与独立掉率

`config.yml` 主要配置项：

```yaml
drop-rate: 0.05            # 玩家头颅掉率
default-drop-rate: 0.05    # mobs.yml 中未写 drop-rate 时使用的默认掉率
drop-formula: ""           # 自定义生物头颅掉率公式（留空 = 默认掉率 × 抢夺加成；详见下方说明）
pk-only: true              # 仅玩家击杀时才掉落玩家头颅
looting-rate: 0.2          # 每级抢夺增加的掉率倍率（最终概率 = 基础掉率 × (1 + 抢夺等级 × looting-rate)）
mob-pk-only: true          # 生物头颅仅玩家击杀时掉落
drop-vanilla-heads: true   # 闪电苦力怕击杀有原版头颅的生物时保留原版掉落
charged-creeper-heads: false      # true = 玩家被闪电苦力怕炸死时必定掉头（保留原版爆头）
charged-creeper-heads-mob: true   # true = 生物被闪电苦力怕炸死时按本插件规则掉头

ignore-player-head:
  - yweiyang               # 不掉落玩家头颅的玩家名

black-worlds:
  - lobby                  # 不触发头颅掉落的世界名

permission-can-behead: "torosamyheads.canbehead"
permission-can-behead-mob: "torosamyheads.canbeheadmob"
permission-always-behead: "torosamyheads.alwaysbehead"
permission-always-behead-mob: "torosamyheads.alwaysbeheadmob"

previous-page:            # 图鉴上一页按钮（display / material / item-flag-list）
  display: "&b上一页"
  material: ARROW
next-page:                # 图鉴下一页按钮（同上）
  display: "&b下一页"
  material: ARROW
```

`mobs.yml` 以名称为键，通过 `entity-type` 指定实体，并配置掉率与材质哈希，例如：

```yaml
悦灵:
  drop-rate: 0.03
  texture: "40e1c7064af7dee68677efaa95f6e6e01430b006dd91638ea2a61849254488ec"
  entity-type: ALLAY
  # 可选：覆盖 config.yml 的全局 drop-formula
  # drop-formula: "{base} * (1 + {looting} * {looting_rate}) * %some_placeholder%"
```

### 自定义掉率公式

生物头颅（`onMobDeath`）支持自定义掉率公式：

- 全局公式：`config.yml` 的 `drop-formula`；单个生物可在 `mobs.yml` 的对应条目下写 `drop-formula` 覆盖全局（留空则使用全局）。
- 内置变量：
  - `{base}`：该生物的基础掉率（`mobs.yml` 的 `drop-rate`）
  - `{looting}`：击杀者主手武器的抢夺等级
  - `{looting_rate}`：`config.yml` 的 `looting-rate`
- PlaceholderAPI：公式中的 `%...%` 会按击杀者解析（PlaceholderAPI 为必需前置；占位符无法解析时回退默认掉率）。
- 运算：支持 `+ - * / ( )` 与小数，结果限制在 `0~1`（`>= 1` 视为必掉，`<= 0` 视为不掉）。
- 公式解析失败时会在后台提示一次并回退默认掉率（`基础掉率 × (1 + 抢夺等级 × looting-rate)`）。
- 示例：`{base} * (1 + {looting} * {looting_rate}) * %my_weapon_head_multiplier%`
- 注意：只有击杀者存在时才按击杀者解析 PAPI 占位符；`alwaysbeheadmob` 权限与闪电苦力怕规则优先于公式。

`lang.yml` 中的 `player-head-name`、`mob-head-name` 支持 `%entity%` 占位符，用于拼接头颅显示名称。

## 常见问题

**Q：如何新增或修改某种生物的头颅？**
在 `mobs.yml` 中新增一项，填写 `entity-type`（Bukkit `EntityType` 名称）、`texture`（材质哈希）与 `drop-rate`，然后执行 `/heads reload`。

**Q：为什么击杀玩家没有掉头颅？**
依次检查：击杀者是否有 `canbehead`（或 `alwaysbehead`）权限、`drop-rate` 是否大于 0、受害者是否在 `ignore-player-head` 中、所在世界是否在 `black-worlds` 中；`pk-only: true` 时非玩家击杀也不会掉落。

**Q：如何让某个玩家击杀时必定掉头？**
给该玩家 `alwaysbehead`（玩家头颅）或 `alwaysbeheadmob`（生物头颅）权限。

**Q：头颅名称怎么修改？**
修改 `lang.yml` 中的 `player-head-name` 与 `mob-head-name`，`%entity%` 会被替换为玩家名或实体类型名。

**Q：修改配置后需要重启吗？**
执行 `/heads reload` 会重新加载 `config.yml`、`lang.yml` 与 `mobs.yml`，无需重启服务器。
