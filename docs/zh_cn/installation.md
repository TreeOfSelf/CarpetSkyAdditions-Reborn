# 安装

下载可在以下位置获取：[Release（稳定版）](https://github.com/TreeOfSelf/CarpetSkyAdditions-Reborn/releases) 和 [Actions（开发版）](https://github.com/TreeOfSelf/CarpetSkyAdditions-Reborn/actions/workflows/gradle.yml)。

## 附加数据包

如果你想要更难的挑战，请启用数据包 `"carpetskyadditions/skyblock_acacia"`，这样开局生成的将是金合欢树而不是橡树。

如果你想要最难的挑战，请启用数据包 `"carpetskyadditions/skyblock_no_tree"`，这样开局将只有一个平台，没有任何树。

`skyblock_acacia` 和 `skyblock_no_tree` 必须放在数据包列表中的 `skyblock` 上面，不能同时使用。

数据包 `carpetskyadditions/skyblock_mmh` 添加了 Vanilla Tweaks 的 More Mob Heads（更多生物头颅）功能，可与其他任意数据包同时启用，且不受加载顺序限制。

## 单人游戏

- 安装 [Fabric](https://fabricmc.net/use/installer/)
- 下载 [fabric-api](https://www.curseforge.com/minecraft/mc-mods/fabric-api/files)，[fabric-carpet](https://www.curseforge.com/minecraft/mc-mods/carpet/files)，[cloth-config](https://www.curseforge.com/minecraft/mc-mods/cloth-config/files)，和 Carpet Sky Additions
- 将下载的模组放入 `<minecraft-directory>/mods/`
- 启动 Minecraft 并选择 `创建新的世界`
- 将允许命令设置为 `开`，以便你能够启用/禁用模组功能
- 启用数据包 `carpetskyadditions/skyblock`
- 可选启用数据包 `carpetskyadditions/skyblock_acacia` 以金合欢树开局，或 `carpetskyadditions/skyblock_no_tree` 以无树开局（二选一），并将其置于 `carpetskyadditions/skyblock` 上方（也可查看其他数据包）
- 选择 `世界类型：空岛`
- 创建世界

## 多人游戏

该模组仅需在服务器端进行配置。

- 创建一个 [Fabric 服务端](https://fabricmc.net/use/server/)
- 下载 [fabric-api](https://www.curseforge.com/minecraft/mc-mods/fabric-api/files)，[fabric-carpet](https://www.curseforge.com/minecraft/mc-mods/carpet/files)，[cloth-config](https://www.curseforge.com/minecraft/mc-mods/cloth-config/files)，和 Carpet Sky Additions
- 将下载的模组放入 `<server-directory>/mods/`
- 启动服务端以生成配置模板 `server.properties` 和 `eula.txt` 文件
- 同意 EULA（最终用户许可协议）
- 打开配置文件 `server.properties`
- 将 `level-type=minecraft\:normal`（世界生成类型：默认）修改为 `level-type=carpetskyadditions\:skyblock`（世界生成类型：空岛）
- 将 `carpetskyadditions:skyblock` 从 `initial-disabled-packs` 移动到 `initial-enabled-packs`
- 可选将 `carpetskyadditions\:skyblock_acacia`（金合欢树开局）、`carpetskyadditions\:skyblock_no_tree`（无树开局）或其他附加数据包从 `initial-disabled-packs` 移至 `initial-enabled-packs`。在 `initial-enabled-packs` 中，确保 `carpetskyadditions\:skyblock` 位于变体数据包之前
- 启动服务器

## 配置

该模组有一个配置文件：`carpetskyadditions.toml`

### `defaultToSkyBlockWorld`

_默认值为 false_

当设为 `true` 时，在创建新世界时将默认选择 `空岛` 世界类型。

---

### `enableDatapackByDefault`

_默认值为 false_

当设为 `true` 时，在创建新世界时将默认启用 `skyblock` 数据包。

---

### `enableMoreMobHeadsByDefault`

_默认值为 false_

当设为 `true` 时，在创建新世界时将默认启用 `skyblock_mmh` 数据包。不论是否使用 `skyblock` 数据包。

---

### `initialTreeType`

_默认值为 OAK_

当设置为 `ACACIA` 时，在创建新世界时也会默认启用 `skyblock_acacia` 数据包。当设置为 `NO_TREE` 时，`skyblock_no_tree` 数据包以同样方式启用。

仅在 `enableDatapackByDefault` 为 `true` 时生效

---

### `autoEnableDefaultSettings`

_默认值为 true_

当设为 `true` 时，在首次使用 `空岛` 生成方式创建世界时，将启用默认的空岛设置。
