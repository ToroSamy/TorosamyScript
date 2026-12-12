# TorosamyScript

把一组脚本打包成“指令组”，可以通过指令手动触发、在玩家进服 / 退服时执行，或绑定到指定方块上由左键、右键、脚踩触发。

## 功能特性

- **指令组**：`scripts/*.yml` 中每个键都是一个指令组，可用 `/script run` 手动运行，也可被其它插件的脚本调用。
- **进服 / 退服脚本**：`config.yml` 的 `join-event`、`quit-event` 可分别开关并配置脚本列表。
- **脚本方块**：`trigger/left-click.yml`、`trigger/right-click.yml`、`trigger/walk.yml` 按世界坐标绑定指令组。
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
| `/script run <指令组> <玩家> [messaged] [seconds]` | 为在线玩家运行指令组；`seconds` 大于 0 时在该时长内持续执行 | `torosamyScript.run` |
| `/script reload` | 重载配置、指令组与全部脚本方块 | `torosamyScript.reload` |
| `/script show-click` | 开关“点击方块时输出坐标”，仅 OP 生效 | `torosamyScript.show-click` |

说明：

- `messaged` 默认 `true`，执行后会向执行者发送提示；设为 `false` 可静默执行。
- `seconds` 为正数时，指令组会在该秒数内持续执行（每游戏刻执行一次），适合“持续给效果”这类脚本；填 `0` 或省略则立即执行一次。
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
```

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
- `walk.yml` 只比较水平坐标（容差 0.15 格，不检查高度），适合做传送点、触发区域。

脚本行的书写方式（`[message]`、`[console]`、`[player]`、`[op]`、条件脚本等）详见 TorosamyCore README 的“脚本系统”一节。

## 常见问题

**Q：指令组写好了但 `/script run` 找不到？**
确认文件放在 `plugins/TorosamyScript/scripts/` 下、顶层键名即指令组名，并执行 `/script reload`。

**Q：右键方块没有触发？**
检查 `trigger/right-click.yml` 中的世界名与坐标是否正确（可用 `/script show-click` 输出坐标），并且必须用主手右键。

**Q：脚踩触发一直在重复执行？**
`walk.yml` 的判定只看水平位置，玩家在触发点附近移动会反复触发，建议把脚本内容做成幂等逻辑，或在脚本里用条件脚本限制。

**Q：进服脚本没执行？**
确认 `config.yml` 中 `join-event.enabled: true`，并执行过 `/script reload`。

## 开源协议

[GPL-3.0 license](./LICENSE)