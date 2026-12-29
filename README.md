# TorosamyScript

把一组脚本打包成“指令组”，可以通过指令手动触发、在玩家进服 / 退服时执行、按在线时间定时奖励，或绑定到指定方块上由左键、右键、脚踩触发。

## 功能特性

- **指令组**：`scripts/*.yml` 中每个键都是一个指令组，可用 `/script run` 手动运行，也可被其它插件的脚本调用。
- **定时奖励**：指令组可配置 `interval`（秒），玩家在线每经过 `interval` 秒执行一次，适合在线奖励、定时签到。
- **进服 / 退服脚本**：`config.yml` 的 `join-event`、`quit-event` 可分别开关并配置脚本列表。
- **脚本方块**：`trigger/left-click.yml`、`trigger/right-click.yml`、`trigger/walk.yml` 按世界坐标绑定指令组。
- **整点触发**：指令组可配置 `aligned`，在整点 / 每天 00:00 / 每周一 00:00 / 每月 1 日 00:00 自动执行。
- **坐标辅助**：`/script show-click` 开启后，OP 点击方块时会在后台输出该方块的整数坐标，方便填写触发器配置。
- **补全支持**：`/script run` 的指令组参数支持 Tab 补全，候选为已加载的指令组名。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（使用 paper-api 编译） |
| 前置插件 | TorosamyCore（必需，脚本标签由 Core 提供） |

## 安装

1. 将 TorosamyCore 放入 `plugins/` 并启动一次服务端。
2. 将 `TorosamyScript.jar` 放入 `plugins/`。
3. 启动服务端，插件会生成 `plugins/TorosamyScript/config.yml`、`lang.yml`、`scripts/` 与 `trigger/` 目录。
4. 在 `scripts/` 中编写指令组，在 `trigger/` 中绑定脚本方块。
5. 执行 `/script reload` 重新加载全部指令组与触发器。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/script run <指令组>` | 以无玩家上下文立即执行一次指令组 | `torosamyScript.run` |
| `/script run <指令组> <玩家> [messaged] [seconds] [delay]` | 在 `delay` 秒后为玩家运行持续 `seconds` 秒的指令组（每秒执行一次） | `torosamyScript.run` |
| `/script reload` | 重载配置、指令组与全部脚本方块 | `torosamyScript.reload` |
| `/script show-click` | 开关“点击方块时输出坐标”，仅 OP 生效 | `torosamyScript.show-click` |

说明：

- `messaged` 默认 `true`，执行后会向执行者发送提示；设为 `false` 可静默执行。
- `seconds` 为持续秒数，每秒执行一次，共执行 `seconds` 次；默认 `-1`，不大于 0 时不会触发。
- `delay` 为延迟秒数；小于 1 秒时立即开始执行。
- 其他玩法脚本可以通过 `[console] script run <指令组> <玩家>` 触发指定指令组。
- `/script show-click` 的开关状态在重载后保留，直到服务器关闭。

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamyScript.run` | 使用 `/script run` | OP |
| `torosamyScript.reload` | 使用 `/script reload` | OP |
| `torosamyScript.show-click` | 使用 `/script show-click` | OP |

插件未在 `plugin.yml` 中声明权限，默认只有 OP 拥有。

## 配置文件

| 文件 | 说明 |
| --- | --- |
| `config.yml` | 进服 / 退服脚本开关与脚本列表 |
| `lang.yml` | 重载、运行成功、加载数量等提示 |
| `scripts/*.yml` | 指令组定义 |
| `trigger/left-click.yml` | 左键方块触发 |
| `trigger/right-click.yml` | 右键方块触发 |
| `trigger/walk.yml` | 走到方块附近触发 |

### config.yml

```yaml
join-event:
  enabled: true
  actions:
    - "[message] &a欢迎回来"
quit-event:
  enabled: true
  actions:
    - "[console] say %player_name% 下线了"
walk-script-tolerance: 0.35
```

- `walk-script-tolerance`：脚踩触发区域相对 `walkLocation` 的水平半边长（单位：格），默认 `0.35`。

### 指令组 `scripts/*.yml`

文件中的每个顶层键就是一个指令组名：

```yaml
welcome:
  commands:
    - "[message] &a欢迎 &e%player_name%"
    - "[sound] block.note_block.pling"
  denyCommands:
    vip:
      - "[message] &c该奖励仅限 VIP"
  holders:
    index: 1
```

| 字段 | 说明 |
| --- | --- |
| `commands` | 顺序执行的脚本列表 |
| `denyCommands` | 条件脚本失败时跳转执行的 deny 脚本集合 |
| `holders` | 脚本中可引用的占位符映射 |
| `interval` | 定时奖励：玩家在线每经过 `interval` 秒执行一次，不配置或小于等于 0 则不生效 |
| `aligned` | 自动触发周期：`HOURS` / `DAYS` / `WEEKS` / `MONTHS`，不配置则不会自动触发 |

### 定时奖励

```yaml
online-reward:
  interval: 600
  commands:
    - "[console] eco give %player_name% 50 true false"
    - "[message] &a在线满 10 分钟，获得积分奖励"
```

- 玩家进服后开始计时，到 `interval` 秒执行一次指令组（一次性执行，不是每游戏刻重复执行）。
- 执行完重新计时：冷却 `interval` 秒后再次执行，循环直到玩家退出登录。
- 玩家退出登录会取消该玩家的全部定时任务；`/script reload` 会按新配置为在线玩家重新开始计时。
- 其他玩法脚本可以直接用 `/script run <指令组> <玩家>` 提前触发某个指令组（如 `[console] script run online-reward %player_name%`）。
- 执行时带玩家上下文，可使用 `%player_name%` 等玩家相关标签。

### 整点触发

`aligned` 可选值与触发时机：

| 值 | 触发时机 |
| --- | --- |
| `HOURS` | 每小时整点（HH:00:00） |
| `DAYS` | 每天 00:00 |
| `WEEKS` | 每周一 00:00 |
| `MONTHS` | 每月 1 日 00:00 |

- 自动触发时没有玩家上下文，脚本行请使用 `[console]`、`[allMessage]` 等不依赖玩家的标签。
- 判定基于服务器运行期间的时钟，最多比周期起点晚约 1 秒执行。
- 服务器关闭期间错过的周期不会补触发；插件启动或 `/script reload` 时，当前已开始的周期视为已过，会在下一个周期起点触发。

### 脚本方块 `trigger/*.yml`

键名自定，`world` / `x` / `y` / `z` 指定方块坐标，其余字段与指令组一致：

```yaml
example:
  world: world
  x: 10
  y: 10
  z: 10
  commands:
    - "[message] &a你点击了这个方块"
    - "[op] fly"
```

- 左键 / 右键触发要求主手操作，且方块坐标需完全一致。
- `walk.yml` 只比较水平坐标（触发范围由 `config.yml` 的 `walk-script-tolerance` 控制，默认 0.35 格，不检查高度），适合做传送点、触发区域。
- 脚踩脚本在玩家进入触发区域时触发一次；在区域内移动或停留不会重复触发，离开区域后再次进入才会再次触发。高速移动直接跨过区域也会触发一次。

脚本行的书写方式（`[message]`、`[console]`、`[player]`、`[op]`、条件脚本等）详见 TorosamyCore README 的“脚本系统”一节。

## 常见问题

**Q：指令组写好了但 `/script run` 找不到？**
确认文件放在 `plugins/TorosamyScript/scripts/` 下、顶层键名即指令组名，并执行 `/script reload`。

**Q：右键方块没有触发？**
检查 `trigger/right-click.yml` 中的世界名与坐标是否正确（可用 `/script show-click` 输出坐标），并且必须用主手右键。

**Q：脚踩触发没有反应或重复触发？**
`walk.yml` 的判定只看水平位置。玩家进入以 `walkLocation` 为中心、半边长等于 `walk-script-tolerance` 的区域时触发一次，停留或区域内移动不会重复触发，离开后再次进入才会再次触发。若感觉范围太小，可适当调大 `config.yml` 中的 `walk-script-tolerance`。

**Q：进服脚本没执行？**
确认 `config.yml` 中 `join-event.enabled: true`，并执行过 `/script reload`。

**Q：整点脚本没执行？**
确认指令组配置了 `aligned` 且值为 `HOURS` / `DAYS` / `WEEKS` / `MONTHS`（必须大写）；启动或重载所在的当前周期不会补触发，需要等到下一个周期起点。

**Q：定时奖励（`interval`）没执行？**
确认 `interval` 大于 0；玩家需要在线累计满 `interval` 秒才会首次执行，重新执行也要再等一个 `interval` 秒；`/script reload` 后会重新计时。

## 开源协议

[GPL-3.0 license](./LICENSE)