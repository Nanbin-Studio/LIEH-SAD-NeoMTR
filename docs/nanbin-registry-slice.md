# Nanbin 方块注册最小切片（java-registry）

上游来源：完整解压的 `Nanbin-Create-Mod-1.20.1-mtr3`（`LIEH-SAD/Nanbin-Create-Mod` 分支 `1.20.1+mtr3`，commit `fee20ea39e56e04f839d89c0ad2e87f92bb723ee`）。
目标工程：`D:\LMTR26.1`，Minecraft `26.3`，Fabric 活跃（`neoforge` 模块在 `settings.gradle` 中保持注释）。
本轮**未提交**任何内容。

## 1. 登记的三个方块

| 注册名（`nanbin:`） | 上游 Block 定义 | 上游 BlockItem 定义 | 上游所在 Tab | 上游属性 | 本地 Tab |
|---|---|---|---|---|---|
| `white_block` | `com.Nanbin.Blocks.Blocks#NANBIN_WHITE_BLOCK`（第 91 行） | `Items#NANBIN_WHITE_BLOCK`（`Items.java:86`，普通 `BlockItem`） | `city_building_blocks` | `AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).requiresTool()` | `nanbin:city_building_blocks` |
| `red_block` | `com.Nanbin.Blocks.Blocks#NANBIN_RED_BLOCK`（第 92 行） | `Items#NANBIN_RED_BLOCK`（普通 `BlockItem`） | `city_building_blocks` | 同上 | 同上 |
| `white_marble` | `com.Nanbin.Blocks.Blocks#WHITE_MARBLE`（第 117 行） | `Items#WHITE_MARBLE`（`Items.java:112`，普通 `BlockItem`） | `city_building_blocks` | 同上 | 同上 |

26.3 映射后的属性：`BlockBehaviour.Properties.of().setId(resourceKey).mapColor(MapColor.STONE).requiresCorrectToolForDrops()`。
- `requiresTool()`（Yarn）→ `requiresCorrectToolForDrops()`（26.3）。
- `MapColor.STONE_GRAY`（Yarn）在 26.3 对应 `MapColor.STONE`；首次编译用 `STONE_GRAY` 报「找不到符号」，已按 26.3 实际常量修正。
- 未额外添加 `strength(...)`，保持上游默认硬度/爆炸抗性不变。

三个方块均为普通 `Block` + 普通 `BlockItem`，不涉及 BlockEntity、GUI、render、mixin、网络或自定义方块类。

## 2. 新增/修改的 Java 文件

| 文件 | 作用 |
|---|---|
| `common/src/main/java/com/Nanbin/registry/NanbinRegistry.java` | `@ExpectPlatform` 平台桥：`registerBlock(path, block)`、`registerBlockItem(path, block, CreativeModeTabs.Wrapper tab)`，沿用 `mtr.Registry` / `JCMRegistry` 的命名约定。 |
| `common/src/main/java/com/Nanbin/registry/NanbinBlocks.java` | 三个 `BrandNewEpicRegistryObject<Block>`（复用 `mtr.BrandNewEpicRegistryObject`，资源键由平台实现在注册前 `setResourceKey`）。 |
| `common/src/main/java/com/Nanbin/registry/NanbinCreativeTabs.java` | 仅注册 `city_building_blocks` 一个 Tab，直接复用 `mtr.CreativeModeTabs.Wrapper`，ID 为 `nanbin:city_building_blocks`；Fabric 侧由 MTR 现有的 `FabricRegistryUtilities.createCreativeModeTab` 生成翻译键 `itemGroup.nanbin.city_building_blocks`。 |
| `common/src/main/java/com/Nanbin/registry/NanbinContent.java` | 注册编排：先注册三个方块（设置资源键），再注册三个 BlockItem 并加入 Tab；入口由 `Init.init()` 调用。 |
| `common/src/main/java/com/Nanbin/Init.java` | 新增 `Init.id(String)`；`init()` 中调用 `NanbinContent.register()`（`mtr.MTR.init` 末尾第 597 行已调用 `Init.init()`，对 Fabric/NeoForge 同一入口）。 |
| `fabric/src/main/java/com/Nanbin/registry/fabric/NanbinRegistryImpl.java` | Fabric 实现：`Registry.register(BuiltInRegistries.BLOCK/ITEM, ...)` + `FabricRegistryUtilities.registerCreativeModeTab(tab.get(), blockItem)`，风格与 `mtr.MTRFabric`、`JCMRegistryImpl` 一致。 |
| `neoforge/src/main/java/com/Nanbin/registry/neoforge/NanbinRegistryImpl.java` | NeoForge 实现（照 `JCMRegistryImpl` 写）：`DeferredRegisterHolder` + `ForgeUtilities.registerCreativeModeTab(tab.resourceLocation, blockItem)`；`registerAllDeferred(IEventBus)` 已在 `MTRForge` 构造器中接线。**模块被 `settings.gradle` 注释，未编译，属未验证代码。** |
| `neoforge/src/main/java/mtr/neoforge/MTRForge.java` | 仅加一行 `com.Nanbin.registry.neoforge.NanbinRegistryImpl.registerAllDeferred(eventBus);`。 |

## 3. 资源与数据（26.3 格式）

**三个方块的原始资源本地已存在且与上游逐字节相同（SHA-256 比对），未覆盖：**

| 资源 | white_block | red_block | white_marble |
|---|---|---|---|
| `assets/nanbin/blockstates/<id>.json`（单 `variants[""]` → `nanbin:block/<id>`） | 同上游 | 同上游 | 同上游 |
| `assets/nanbin/models/block/<id>.json`（`block/cube_all`） | 同上游 | 同上游 | 同上游 |
| `assets/nanbin/models/item/<id>.json`（`parent: nanbin:block/<id>`） | 同上游 | 同上游 | 同上游 |
| `assets/nanbin/textures/block/<id>.png` | 125 B 同上游 | 128 B 同上游 | 82,154 B 同上游 |
| 语言键 `block.nanbin.<id>` + `itemGroup.nanbin.city_building_blocks` | 9 个 lang 文件均已含且与上游一致 | 同左 | 同左 |

**本轮新增的 26.3 格式文件（全部是新文件，未改现有资源）：**

1. `assets/nanbin/items/{white_block,red_block,white_marble}.json` — 现代物品模型定义，模仿 `assets/mtr/items/marble_blue.json`：
   `{"model":{"type":"minecraft:model","model":"nanbin:item/<id>"}}`。
   旧 `models/item/<id>.json` 仍作为被引用的模型文件保留。
2. `data/nanbin/loot_table/blocks/{white_block,red_block,white_marble}.json` — **本地补充**：上游 ZIP 的 `data/nanbin` 只有 `recipes`，没有任何 loot table。按 26.3 原版 `data/minecraft/loot_table/blocks/iron_block.json` 结构写自掉落（`survives_explosion`、`random_sequence: nanbin:blocks/<id>`），目录为单数 `loot_table/blocks/`（已从 26.3 jar 确认；本地 `mtr` 的 `loot_tables/blocks` 是旧路径）。
3. `data/minecraft/tags/block/mineable/pickaxe.json` — **本地补充/新路径**：上游没有给这些方块配 `mineable` 标签；由于属性带 `requiresCorrectToolForDrops()`，需在 26.3 的 `data/minecraft/tags/block/mineable/pickaxe.json`（复数 `blocks` 旧路径在 26.3 已不被读取）中登记三者，否则生存模式没有正确工具、不会掉落。文件仅含这三个值，`"replace": false`。
4. `data/nanbin/recipe/{white_block,red_block,white_marble}.json` — 由上游 `data/nanbin/recipes/*.json` 转换为 26.3 格式：
   - `result.item` → `result.id`；`key`/`ingredients` 中的 `{"item": "..."}` → 字符串；增加 `category: building`。
   - 上游 `tag: "c:white_dyes"` / `"c:red_dyes"` → 26.3 Fabric Convention Tags v2 的 `#c:dyes/white` / `#c:dyes/red`（Fabric API 0.161.0+26.3 的 `fabric-convention-tags-v2` 中确实存在并指向 `minecraft:white_dye`/`minecraft:red_dye`）。
   - `white_marble` 为无序合成：3× `minecraft:polished_diorite` + 3× `minecraft:quartz_block` → 6 个；`white_block`/`red_block` 为有序合成：8× `minecraft:stone` + 对应染料 → 8 个。

## 4. 验证记录

| 验证 | 命令/方式 | 结果 |
|---|---|---|
| 编译 common + fabric | `.\gradlew.bat :common:compileJava :fabric:compileJava --offline --console=plain` | `BUILD SUCCESSFUL in 42s`（修复 `MapColor` 之后；仅既有 deprecated/unchecked 警告）。生成 `common/build/classes/java/main/com/Nanbin/registry/*.class` 与 `fabric/.../NanbinRegistryImpl.class`。 |
| 打包并验证 `@ExpectPlatform` 重写 | `.\gradlew.bat :fabric:jar --offline --console=plain` | `BUILD SUCCESSFUL in 1m 13s`；`:common:transformProductionFabric` 执行。用 `javap -c` 检查 `fabric/build/libs/fabric-3.3.0-beta6+26.3-dev-shadow.jar` 中 `com.Nanbin.registry.NanbinRegistry`：`registerBlock`/`registerBlockItem` 方法体已委托给 `com/Nanbin/registry/fabric/NanbinRegistryImpl`；`NanbinContent` 调用链完整。dev-shadow 中包含 `com/Nanbin/Init.class`、全部 4 个 registry 类、`assets/nanbin/items/*.json`、`data/nanbin/recipe|/loot_table/*`、`data/minecraft/tags/block/mineable/pickaxe.json`。 |
| 资源/数据静态校验 | Python 脚本逐项检查 | 三者的 blockstate/model/texture 与上游哈希一致；blockstate 单空 variant；item definition → `nanbin:item/<id>` → `nanbin:block/<id>` 链完整；模型纹理引用可解析；9 个 lang 文件均含 `block.nanbin.<id>` 与 `itemGroup.nanbin.city_building_blocks`；配方结果/原料/tag 引用全部可解析；loot table 自掉落；pickaxe 标签值正确。全部 PASS。 |

**未做/未验证：**
- 未启动游戏客户端或服务端（未做运行时注册/进服/放置/挖掘实测）；以上结论仅限编译、字节码重写与静态资源校验。
- NeoForge 模块未启用，`neoforge` 实现与 `MTRForge` 改动未编译验证。
- 未迁移其余 33 个普通 `Block`、所有自定义方块（`BlockBehavioral`、CRT 系列、门/闸机/标志牌等，需要 BlockEntity/模型/渲染）、上游另外 4 个创造模式标签页（`using_station_building_blocks`、`using_railway_build`、`crt_building_blocks`、`nrt_building_blocks`）、上游其余配方（如 `crt_gradient_*` 依赖未迁移方块，不能单独迁移）。
- Tab 图标：上游 `city_building_blocks` 图标为 `Items.LIGHT_GREEN_BLOCK`（上游资源里缺 `textures/block/light_green_block.png` 且不在本轮范围），暂用 `NanbinBlocks.WHITE_BLOCK` 作图标。
- `crt_gradient_red_wall_block`、`black_marble`、`terrazzo` 等虽也是普通 `Block`，但本地纹理与上游哈希不同（属资产迁移范围），本轮未选入以免与资产同步冲突。

## 5. 后续扩容做法

1. 在 `NanbinBlocks` 增加 `BrandNewEpicRegistryObject<Block>`（普通方块直接 `createPlainCube()`；Slab 等用对应类 + `.setId`）。
2. 在 `NanbinContent.register()` 的第一段 `registerBlock(...)`、第二段 `registerBlockItem(..., tab)` 各加一行。
3. 补齐 `assets/nanbin/items/<id>.json`（如未由资产迁移统一生成）、确认 `blockstates/models/textures` 为 26.3 可用、按需补 `data/nanbin/recipe` 与 `loot_table`、以及 `data/minecraft/tags/block/mineable/pickaxe.json` 的值。
4. `NanbinCreativeTabs` 中按上游 `ItemsGroup` 再补其余 tab（图标需选已迁移物品）。
5. 其余含 BlockEntity/GUI/render 的方块另起切片，不套用本模板。
