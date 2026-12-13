# TorosamyReward

奖励管理插件：首次进服奖励、欢迎新玩家奖励、在线定时奖励、自选箱、礼包，以及击杀 / 挖矿 / 收获奖励，全部通过 TorosamyCore 脚本执行。

## 功能特性

- **首次进服奖励**：新玩家第一次进服时执行一组脚本（`first-join.actions`）。
- **欢迎新玩家奖励**：新玩家进服后的设定时间内，其他玩家在聊天中说出包含关键词的话即可获得奖励。
- **在线定时奖励**：`time-command/*.yml` 中每个键是一个定时指令组，按 `seconds` 周期循环执行。
- **自选箱**：`reward-box/*.yml` 定义奖池与可选件数，玩家打开界面后从奖池中选择固定件数，确认时扣除 1 次次数并执行所选奖励。
- **礼包**：`reward-kit/*.yml` 定义礼包内容、领取脚本与失败脚本，`/kit <礼包>` 消耗 1 次次数领取。
- **行为奖励**：`action-reward.yml` 支持按击杀实体、挖掘矿石、收获成熟作物发放奖励，可限定生效世界，也可用拒绝脚本做条件判断。
- **次数管理**：`/box give`、`/kit give` 增加次数，数据在关服或执行 `/reward save` 时写回配置文件。
- **PlaceholderAPI 变量**：`%reward_box_<箱名>%`、`%reward_kit_<礼包名>%` 返回玩家剩余次数，不存在时返回 `0`。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（使用 paper-api 编译） |
| 前置插件 | TorosamyCore、PlaceholderAPI（均为 `depend`） |

## 安装

1. 将 TorosamyCore、PlaceholderAPI 与本插件放入 `plugins/` 并启动服务端。
2. 插件会生成 `plugins/TorosamyReward/` 下的 `config.yml`、`lang.yml`、`action-reward.yml`，以及 `reward-box/`、`reward-kit/`、`time-command/` 三个目录及示例文件。
3. 按需修改配置文件，执行 `/reward reload` 生效。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/box view <自选箱>` | 打开自己的自选箱选择界面 | `torosamyreward.view.box` |
| `/box view <自选箱> <玩家>` | 为指定玩家打开自选箱界面 | `torosamyreward.admin` |
| `/box give <玩家> <自选箱> <次数> [force]` | 给予玩家自选箱次数；`force` 为 `true` 时跳过权限校验 | `torosamyreward.admin` |
| `/kit view <礼包>` | 预览礼包内容 | `torosamyreward.view.kit` |
| `/kit view <礼包> <玩家>` | 为指定玩家预览礼包 | `torosamyreward.admin` |
| `/kit give <玩家> <礼包> <次数> [force]` | 给予玩家礼包次数；`force` 为 `true` 时跳过权限校验 | `torosamyreward.admin` |
| `/kit <礼包>` | 领取礼包，消耗 1 次次数 | `torosamyreward.claim` |
| `/kit <礼包> <玩家>` | 替指定玩家领取礼包 | `torosamyreward.admin` |
| `/reward reload` | 重载配置、定时指令、自选箱、礼包与行为奖励 | `torosamyreward.reload` |
| `/reward save` | 立即把次数写回配置文件 | `torosamyreward.save` |

> 自选箱与礼包参数支持 Tab 补全，候选为已加载的名称。

## 权限

| 权限节点 | 说明 | 默认 |
| --- | --- | --- |
| `torosamyreward.claim` | 使用 `/kit <礼包>` 领取礼包 | OP |
| `torosamyreward.view.box` | 使用 `/box view <自选箱>` | OP |
| `torosamyreward.view.kit` | 使用 `/kit view <礼包>` | OP |
| `torosamyreward.reload` | 重载插件 | OP |
| `torosamyreward.save` | 手动保存次数数据 | OP |
| `torosamyreward.admin` | 代玩家预览 / 领取、发放次数 | OP |
| `torosamyreward.time.<名称>` | 供定时指令组在脚本中做条件判断（示例配置中会用到） | OP |

自选箱与礼包自身还可通过 `permission` 字段限制 `/box give`、`/kit give` 的发放对象：该字段非空且玩家没有对应权限时，除非命令带 `force`，否则发放会被拒绝。

## 配置文件

| 文件 | 说明 |
| --- | --- |
| `config.yml` | 首次进服、欢迎奖励、定时奖励开关、界面按钮与装饰槽位 |
| `lang.yml` | 全部提示文本 |
| `action-reward.yml` | 击杀 / 挖矿 / 收获奖励 |
| `reward-box/*.yml` | 自选箱定义 |
| `reward-kit/*.yml` | 礼包定义 |
| `time-command/*.yml` | 在线定时指令组 |

### config.yml

```yaml
first-join:
  enabled: true
  actions:
    - '[console] give %player_name% stone 16'
  welcome-reward:
    enabled: false
    # 新玩家进服后，其他玩家在多少秒内欢迎才算有效
    time: 30
    actions:
      - '[console] eco give %player_name% 3000'
    # 欢迎关键词，聊天内容包含任意一个即可
    keys:
      - 欢迎

time-command:
  enabled: true

reward-box-select-items:
  display: "&a点击结束选择"
  material: NETHER_STAR
  hide-enchantment-glint-override: true

reward-kit-claim-items:
  display: "&a点击领取"
  material: NETHER_STAR
  hide-enchantment-glint-override: true

fill-item-slots:
  - 0
  - 9
```

- `first-join.actions` 与 `welcome-reward.actions` 均使用 TorosamyCore 脚本标签（`[console]`、`[message]`、`[player]` 等）。
- 欢迎奖励生效期间，同一个玩家只会获得一次奖励。
- `reward-box-select-items` 是自选箱界面的“结束选择”按钮，`reward-kit-claim-items` 是礼包界面的“领取”按钮（固定在第 54 格）。
- `fill-item-slots` 为界面装饰填充的槽位列表，需与箱体大小匹配。

### 自选箱 `reward-box/<箱名>.yml`

```yaml
name: little-pass
counts: 2
items:
  item1:
    display: "&6自选奖励 1"
    material: BOOK
    slot: 10
    lore:
      - "&e示例奖励"
    commands:
      - "[console] give %player_name% dirt 10"
      - "[message] &a抽中 1"
    enchantment:
      - DURABILITY:1
    item-flag-list:
      - "HIDE_ENCHANTS"
players: []
```

| 字段 | 说明 |
| --- | --- |
| `name` | 箱名，指令与占位符中使用，必须与文件名一致 |
| `counts` | 每次开启可选择几件奖励，需在 1～54 之间，否则该文件不会被加载 |
| `permission` | 可选，`/box give` 发放时的校验权限 |
| `items.<id>` | 奖池物品，`slot` 为展示槽位，`commands` 为选中后执行的脚本 |
| `items.<id>.ignore` | 为 `true` 时仅作界面装饰，不参与选择 |
| `players` | 次数记录，格式 `玩家名:次数`，由插件在关闭或保存时写入 |

玩家点击物品可加入 / 取消选择（选中时带附魔光效），选够 `counts` 件后点击“结束选择”按钮才会扣次数并发放；次数不足会直接提示并关闭界面。

### 礼包 `reward-kit/<礼包名>.yml`

```yaml
name: normal_daily
display-name: '&8每日礼包'
permission: ''
items:
  IRON_INGOT:
    material: IRON_INGOT
    slot: 10
    commands:
      - '[console] give %player_name% IRON_INGOT 1 false'
players:
  - yweiyang:29
commands:
  - '[message] &a成功领取礼包'
fail-commands:
  - '[message] &c没有足够的次数领取礼包'
deny-commands: []
```

| 字段 | 说明 |
| --- | --- |
| `name` | 礼包名，指令与占位符中使用 |
| `display-name` | 界面标题 |
| `permission` | 可选，`/kit give` 发放时的校验权限 |
| `items` | 展示物品，`commands` 在领取成功后执行 |
| `players` | 次数记录，格式 `玩家名:次数` |
| `commands` | 领取成功时执行的脚本 |
| `fail-commands` | 次数不足或领取条件不满足时执行的脚本 |
| `deny-commands` | 条件脚本失败时跳转执行的 deny 脚本集合 |

玩家也可以直接点击礼包界面第 54 格的“领取”按钮完成领取。

### 行为奖励 `action-reward.yml`

```yaml
crops:
  WHEAT:
    enable-world:
      - world
    commands:
      - "[console] eco give %player_name% 1 true false"
ore:
  DIAMOND_ORE:
    enable-world: []
    commands:
      - "[console] eco give %player_name% 50 true false"
entity:
  PIG:
    enable-world:
      - world
    commands:
      - "[console] eco give %player_name% 50 true false"
```

- `crops` 只对成熟作物生效；`ore` 对手持精准采集时跳过；`entity` 在实体被玩家击杀时触发。
- `enable-world` 为空列表时不会触发，必须显式写出允许的世界名。

### 在线定时奖励 `time-command/*.yml`

文件中的每个顶层键是一个定时指令组：

```yaml
daily-online-reward:
  seconds: 600
  commands:
    - "[console] eco give %player_name% 100 true false"
  denyCommands:
    permission:
      - "[message] &c你没有在线奖励权限"
  holders:
    index: 1
```

| 字段 | 说明 |
| --- | --- |
| `seconds` | 每隔多少秒执行一次，小于 1 时不会执行 |
| `commands` | 周期执行的脚本 |
| `denyCommands` | 条件脚本失败时的 deny 脚本集合 |
| `holders` | 脚本占位符映射 |

## 常见问题

**Q：自选箱文件改了却没有加载？**
检查 `counts` 是否在 1～54 之间、`name` 是否写了，然后 `/reward reload`；加载数量会在后台输出。

**Q：玩家次数重启后消失了？**
次数只在关服或 `/reward save` 时写回文件；异常关闭服务器会丢失本次运行期间的变动。

**Q：为什么 `/box give` 提示拒绝发放？**
箱体配置了 `permission` 且目标玩家没有该权限；确认无误时可加 `force` 参数强制发放。

**Q：欢迎奖励没有触发？**
确认 `first-join.enabled` 与 `welcome-reward.enabled` 都为 `true`，且其他玩家的聊天内容包含 `keys` 中任意关键词；只有新玩家进服后的 `time` 秒内有效。

**Q：定时奖励没有执行？**
确认 `time-command.enabled: true`，且对应文件的 `seconds` 大于 0，玩家在线且拥有脚本条件要求的权限。

## 开源协议

[GPL-3.0 license](./LICENSE)