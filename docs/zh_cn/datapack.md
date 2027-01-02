## 数据包特性

### 修改

要自定义该数据包，
请下载该模组的 `.jar` 文件，并使用你偏好的任意压缩工具（如 [7-Zip](https://7-zip.org/)、WinRAR、File Roller、Ark，或使用 unzip、tar 等命令行工具）将其打开，然后按需进行修改。

在 `/resourcepacks` 或 `/data` 中查找。

#### 结构

已配置的特性可以被覆盖，用于替换默认的世界出生平台和空岛平台。

世界出生平台使用的是在
`data/carpetskyadditions/worldgen/configured_feature/spawn_platform.json`
中定义的一个已配置特性。默认情况下，它会在 y=63 的高度，以 (-4, -1) 的偏移量加载
`data/carpetskyadditions/structures/spawn_platform.nbt`
中定义的结构。

---

### 内置的“SkyBlock”数据包功能

请注意，在创建新世界时需要显示启用此数据包。

#### 村民赠予熔岩桶

提供 _熔岩_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/gameplay/hero_of_the_village` 可移除该特性

熔岩桶将可以作为村庄英雄的礼物从盔甲匠、武器匠和工具匠那里获得。

---

#### 可从末影螨获得鞘翅

提供 _鞘翅_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/entities/endermite.json` 可移除该特性

玩家击杀同时受到缓降和漂浮效果影响的末影螨时，有概率掉落鞘翅，且该概率会受到抢夺附魔加成。

---

#### 猪灵蛮兵掉落远古残骸

提供 _远古残骸_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/entities/piglin_brute.json` 可移除该特性

一个 Carpet 设置可使猪灵蛮兵在堡垒遗迹中生成。这些猪灵蛮兵有概率掉落远古残骸。

---

#### 方解石和凝灰岩可获取

提供 _方解石_ 和 _凝灰岩_

通过在数据包中删除 `skyblock/data/skyblock/recipe/[tuff_from_blasting_andesite.json + calcite_from_blasting_diorite.json]` 可移除该特性

将闪长岩放入高炉中烧炼以获得方解石。

将安山岩放入高炉中烧炼以获得凝灰岩。

---

#### 可合成发光浆果

提供 _发光浆果_

通过在数据包中删除 `skyblock/data/skyblock/recipe/glow_berries.json` 可移除该特性

使用荧光墨囊和甜浆果合成发光浆果。

---

#### 蜘蛛骑士掉落蜘蛛网

提供 _蜘蛛网_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/entities/[skeleton.json + spider.json]` 可移除该特性

当玩家杀死一个蜘蛛骑士时，先被击杀的部分将会掉落蜘蛛网。

---

#### 可在丛林中通过钓鱼获得可可豆

提供 _可可豆_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/gameplay/fishing/junk.json` 可移除该特性

与基岩版匹配，可可豆可以作为丛林特色物品在丛林中钓鱼被钓出。

---

#### 矿石可合成

提供 _矿石_

通过在数据包中删除 `skyblock/data/skyblock/recipe/*_ore.json` 可移除该特性

所有矿石都可以使用基础石材方块与该矿石对应的四个材料进行合成。

该配方需要使用金属锭、下界石英、煤炭、钻石或绿宝石。

_其中铜、红石和青金石需要使用对应的方块。_

例如，下界金矿石可以通过在合成栏中央放置下界岩，并在四个侧位放置金锭来合成。

![在下界岩周围放置 4 个金锭即可合成下界金矿石](../screenshots/ore_recipe.png?raw=true "矿石配方")

---

#### 马铠可合成

提供 _铜马铠_，_铁马铠_，_金马铠_ 和 _钻石马铠_

通过在数据包中删除 `skyblock/data/skyblock/recipe/*_horse_armor.json` 可移除该特性

使用对应材料在工作台上摆放为 **H** 型以合成对应马铠。

---

#### 鹦鹉螺铠可合成

提供 _铜鹦鹉螺铠_，_铁鹦鹉螺铠_，_金鹦鹉螺铠_ 和 _钻石鹦鹉螺铠_

通过在数据包中删除 `skyblock/data/skyblock/recipe/*_nautilus_armor.json` 可移除该特性

在鹦鹉螺壳周围环绕摆放其所需材料来合成各种鹦鹉螺铠。

---

#### 猫会赠送附魔金苹果

提供 _附魔金苹果_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/gameplay/cat_morning_gift.json` 可移除该特性

猫有极低的概率将附魔金苹果作为早晨礼物提供给玩家。

---

#### 猪灵交易提供镶金黑石

提供 _镶金黑石_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/gameplay/piglin_bartering.json` 可移除该特性

猪灵在进行以物易物时，有极低概率会给予镶金黑石。

---

#### 苦力怕在特定结构中掉落对应唱片或唱片残片

Provides the music discs _Pigstep_, _otherside_, _5_, _Precipice_, _Creator_, _Bounce_, and _Flurry_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/entities/creeper.json` 可移除该特性

When Creepers are killed by Skeletons in the Bastions, they can drop the Music Disc Pigstep.

When Creepers are killed by Skeletons in the Strongholds, they can drop the Music Disc otherside.

当苦力怕在远古城市中被骷髅击杀时，有概率掉落唱片碎片 5。

When Creepers are killed by Skeletons in the Trial Chambers, they can drop the Music Disc Precipice or Music Disc Creator.

When Creepers are killed by Skeletons in a Mineshaft inside Sulfur Caves, they can drop Music Disc Bounce.

When Creepers are killed by Skeletons in an Igloo, they can drop Music Disc Flurry.

---

#### 僵尸疣猪兽掉落猪鼻旗帜图案

提供 _猪鼻旗帜图案_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/entities/zoglin.json` 可移除该特性

当玩家击杀僵尸疣猪兽时，它们将必定掉落一个猪鼻旗帜图案。

---

#### 盛开的杜鹃花丛掉落孢子花

提供 _孢子花_

通过在数据包中删除 `skyblock/data/minecraft/loot_table/blocks/flowering_azaliea_leaves.json` 可移除该特性

盛开的杜鹃树叶有概率掉落孢子花，且该概率会受到时运附魔的加成。

---

#### 末影人可以拾取高草丛和大型蕨

提供 _高草丛_ 和 _大型蕨_

通过在数据包中删除 `skyblock/data/minecraft/tags/block/enderman_holdable.json` 可移除该特性

拾取了高草丛或大型蕨类的末影人在被击杀后可以将这些方块以物品形式掉落，
以此模拟 1.19.3 之前的行为。

模组修复了末影人对两格高方块的处理，使其能正确的放置而不会被破坏。

---

#### 下界合金升级锻造模板可合成

提供 _下界合金升级锻造模板_

通过在数据包中删除 `skyblock/data/skyblock/recipe/netherite_upgrade_smithing_template_from_netherite.json` 可移除该特性

下界合金升级锻造模板可通过其复制配方进行合成，只需将配方中的锻造模板替换为一个下界合金锭即可。

![下界合金升级锻造模板合成配方](../screenshots/netherite_upgrade_smithing_template_recipe.png?raw=true "锻造模板配方")

---

#### 试炼宝库的战利品表已更新

提供 _试炼密室陶片_ 以及 _音乐唱片 Creator（八音盒）_

由于试炼宝库非常容易找到，并且提供了一种获取某些资源的便捷途径，这可能会使本模组的部分内容失去意义，因此对试炼宝库的战利品表进行了调整。

已添加到普通宝库：

- 涡流纹样陶片
- 旋风纹样陶片
- 刮削纹样陶片

已从普通宝库移除：

- 钻石
- 钻石斧
- 钻石胸甲
- 金苹果
- 镶铆盔甲纹饰锻造模板
- 音乐唱片 Precipice
- 三叉戟

已添加到不祥宝库：

- 音乐唱片 Creator（八音盒）

已从不祥宝库移除：

- 钻石
- 金苹果
- 钻石斧
- 钻石胸甲
- 钻石块
- 附魔金苹果
- 涡流盔甲纹饰锻造模板
- 音乐唱片 Creator

---

### 进度

该数据包添加了大量进度，用于引导玩家的游戏流程。

它还加入了多个挑战进度，在完成后会奖励盔甲纹饰锻造模板。

这些挑战进度在下文中有详细说明。

#### 处处皆是图案

完成奖励 _哨兵盔甲纹饰锻造模板_

在获得所有旗帜图案后授予该进度。

---

#### 要有光

完成奖励 _眼眸盔甲纹饰锻造模板_

在获得以下列表中的所有光源后授予该进度：

- 火把和灵魂火把
- 灯笼和灵魂灯笼
- 篝火和灵魂篝火
- 蜡烛及所有颜色的蜡烛
- 萤石
- 南瓜灯
- 菌光体
- 海晶灯
- 所有蛙明灯
- 熔岩桶
- 红石灯
- 发光浆果
- 发光地衣
- 海泡菜
- 末地烛
- 熔炉、高炉和烟熏炉
- 酿造台
- 哭泣的黑曜石
- 重生锚
- 红石矿石和深层红石矿石
- 附魔台
- 末影箱
- 红石火把
- 幽匿感测体和校频幽匿感测体
- 幽匿催发体
- 紫水晶簇以及所有尺寸的紫晶芽
- 岩浆块
- 棕色蘑菇
- 信标
- 潮涌核心
- 龙蛋
- 所有变种的铜灯
- Firefly Bush
- Ice Crystal

---

#### 人造末地城

完成奖励 _尖塔盔甲纹饰锻造模板_

在漂浮状态下，通过合成或切石获得所有紫珀方块、紫珀柱、紫珀楼梯和紫珀台阶授予该进度。

---

#### 通往虚无的藏宝图

完成奖励 _恼鬼盔甲纹饰锻造模板_

在进入林地府邸的边界范围后授予该进度。

该挑战的本意是跟随村民提供的藏宝图前往目标地点，
但直接查看坐标同样也可以完成。

---

#### 凋灵在何方

完成奖励 _肋骨盔甲纹饰锻造模板_

在下界要塞的（较小）边界范围内击杀一只凋灵后授予该进度。

---

#### 碟碟不休

完成奖励 _幽静盔甲纹饰锻造模板_

在唱片机中播放所有音乐唱片后授予该进度。

Music discs must be clicked onto a Jukebox, not by hopper.

---

#### 古人之道

完成奖励 _沙丘盔甲纹饰锻造模板_

必须按照[此处](http://zh.minecraft.wiki/w/%E6%B2%99%E6%BC%A0%E7%A5%9E%E6%AE%BF/%E7%BB%93%E6%9E%84)所述的结构，建造一个完全一致的沙漠神殿复制品。该结构可以面向任意方向。只需满足从蓝色陶瓦层到顶部之间的结构要求即可。

当一只尸壳在沙漠神殿中央的蓝色陶瓦上被击杀时，将授予该进度。

---

#### 天空海盗

完成奖励 _海岸盔甲纹饰锻造模板_

在船上行驶 30 公里后授予该进度。

---

#### 战猪

完成奖励 _猪鼻盔甲纹饰锻造模板_

在骑着猪并佩戴猪灵头颅的情况下击杀一只猪灵蛮兵后授予该进度。

原版的战猪进度无法完成；此进度作为其替代。

---

#### 抵抗并非徒劳

完成奖励 _监守盔甲纹饰锻造模板_

在穿戴全套防护 IV 的下界合金盔甲，并受到抗性 IV 效果影响的情况下，被监守者击中后授予该进度。

---

#### 远望空岛

完成奖励 _荒野盔甲纹饰锻造模板_

在使用望远镜观察下列清单中的所有动物后授予该进度：

- 美西螈
- 犰狳
- 蝙蝠
- 蜜蜂
- 骆驼
- 猫
- 蜘蛛和洞穴蜘蛛
- 鸡
- 鳕鱼、鲑鱼、河豚以及热带鱼
- 牛
- 海豚
- 马、驴和骡
- 末影螨
- 狐狸
- 青蛙和蝌蚪
- 鱿鱼和发光鱿鱼
- 山羊
- 疣猪兽
- 羊驼
- 哞菇
- 豹猫
- 熊猫
- 鹦鹉
- 猪
- 北极熊
- 兔子
- 羊
- 蠹虫
- 嗅探兽
- 炽足兽
- 海龟
- 狼

---

#### 闪电征服者

完成奖励 _镶铆盔甲纹饰锻造模板_

在雷暴天气中，使用附有引雷的三叉戟击杀苦力怕、守卫者、哞菇、僵尸猪灵和女巫后授予该进度。

---

#### 驾驭流动

完成奖励 _涡流盔甲纹饰锻造模板_

在下雨时，在潮涌能量的影响下使用附有激流的三叉戟后授予该进度。
