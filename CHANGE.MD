# CHANGE.MD — 南滨（Nanbin）内容迁移变更报告

> 报告生成：2026-12-20（Asia/Shanghai）
> 报告状态：**差异审计；本轮无 Java、无资源、无构建脚本改动；资源同步未执行；摘要指标为前轮扫描结果、未独立复核**
> 本地基线：`a00e26f5d37b148a20449f517a01ac501161a519`（`chore: establish local baseline before Nanbin migration`，2026-12-20 00:06:16 +0800）
> 上游来源：`https://github.com/LIEH-SAD/Nanbin-Create-Mod.git`，分支 `1.20.1+mtr3`，commit `fee20ea39e56e04f839d89c0ad2e87f92bb723ee`（2026-12-19T15:23:08Z，tree `9733447d3a54bd240a54ef3656f9ab5f8b1f8636`，提交说明“最后更新”）
> 目标工程：`D:\LMTR26.1`，Minecraft 默认 26.3、支持 26.1.2/26.3，Java 25，`mod_version = 3.3.0-beta6`；`settings.gradle` 仅启用 `common`、`fabric`、`rhino`，`neoforge` 被注释（Fabric 活跃，NeoForge 未启用）
> 提交状态：未提交；写入本报告后工作树中唯一的新增是未跟踪的 `CHANGE.MD`

---

## 1. 结论摘要

1. **本轮实际改动为零代码/零资源。** 对基线 `a00e26f`，`git diff` 为空、无未跟踪文件（写入本报告之前）；未修改任何 Java、资源、Gradle 脚本或元数据，未提交任何内容。
2. **资源同步未执行。** 上游扫描留下的快照/下载目录不完整（详见 §3.4）：没有可用于合并或覆盖的完整 `assets/nanbin`、`data/nanbin/recipes` 及其他上游资源文件集，因此本轮**没有替换、新增或删除任何本地资源**。
3. **Java 渐进迁移本轮未实施。** 上游 Java 深度绑定 MC 1.20.1/Yarn、Architectury 与旧 YMTR；本地 `com/Nanbin` 的 7 个类已是 26.x 适配版，其中 4 个与上游同路径同名但哈希全部不同，不能覆盖。java-core 本轮净改动为 0，后续需按 26.x 注册、网络、渲染生命周期整体适配并逐项验证。
4. 本报告如实记录上游差异盘点与下一步前置条件。报告中的“候选/计划/上限”等数量均来自**前轮只读扫描报告**（含扫描缓存 `tree.json` 的 1378 条 path/sha/size 元数据），**不是本轮独立复核的结果，也不是已完成移植的数量**；受限于资源 payload 不可用，仍需完整检出后复核。

---

## 2. 变更总览（对基线 `a00e26f` 实测）

| 类别 | 新增 | 修改 | 删除 | 说明 |
|---|---:|---:|---:|---|
| Java（`common` / `fabric` / `neoforge` / `rhino`） | 0 | 0 | 0 | 无任何 `.java` 变化 |
| 资源（`assets` / `data` / `mixin` 配置等） | 0 | 0 | 0 | 资源同步未执行 |
| 构建 / 配置 / 元数据 | 0 | 0 | 0 | 无 Gradle、`fabric.mod.json`、access widener 等净变化 |
| 文档 | 1（本文件） | 0 | 0 | `CHANGE.MD`，未跟踪、未提交 |
| **合计** | **1** | **0** | **0** | 仅本报告 |

> 过程说明：java-core 在尝试 `:common:compileJava` 时，`build.gradle:113-135` 按目标 MC 26.3 自动重写了 `common/src/main/resources/mtrsteamloco.accesswidener` 与 `fabric/src/main/resources/mtrsteamloco.accesswidener`（`pipeline` 字段包名 `blaze3d` → `renderpearl`，并按条件去掉 `outputTarget`）。该改动已立即恢复，**不构成净变更**，详见 §7。

---

## 3. 上游来源、本地基线与快照完整性

### 3.1 上游定位（扫描结论）

| 项目 | 内容 |
|---|---|
| 仓库 / 分支 / 提交 | `LIEH-SAD/Nanbin-Create-Mod`，`1.20.1+mtr3`，`fee20ea39e56e04f839d89c0ad2e87f92bb723ee` |
| 上游运行环境 | MC 1.20.1 + Yarn 1.20.1+build.10 + Java 17 + Architectury；Fabric/Forge（Forge 47.4.22）；`mod_version = 3.1.361205-hotfix` |
| 上游关键依赖 | MTR 3.6.7.1-patched 本地包、Filters 1.0.0+1.20.1、Architectury API 9.2.14、Nashorn 15.4、Fabric API 0.92.11+1.20.1、Loader 0.19.3、ModMenu 7.2.2 |
| 上游快照规模（前轮扫描报告，未独立复核） | 1266 个文件 / 112 个目录；Java 215 个；`common/src/main/resources` 998 个文件（43 个目录，含根）；Fabric resources 2 个、Forge resources 3 个；扫描缓存 `tree.json` 含 1378 条 entries（仅元数据，无资源内容） |
| 上游 Java 拆分（前轮扫描报告，未独立复核） | common 主源码 206、common test 2、Fabric 4、Forge 2、`tools/MtrJarPatcher.java` 1 |
| 上游自身文档 | 上游根目录另有一份 `CHANGE.MD`（254 B），说明自 `3.1.261219` 起用变更文件标注改动；其中提到修改语言键翻译、加入 `CRT-TICKET-DISPLAY-POLE` 方块、完善项目结构。它不能替代本报告 |

### 3.2 迁移前本地基线已有成果（必须保留，不能当空白覆盖）

**Java（`common/src/main/java/com/Nanbin`，7 个文件，已适配 26.x）**

- `Init.java`：仅 `MOD_ID = "nanbin"`、logger `"Neo Nanbin"` 与 `init()` 日志 `"Hello, NeoNanbin!"`；无独立 Nanbin mod 元数据/入口。实际由 `mtr.MTRFabric.onInitialize → MTR.init → MTR.java:596-597 Init.init()` 以及 NeoForge `MTRForge` 静态块调用。
- `client/Screen/TicketMachineScreen.java`：通过 `PacketTrainDataGuiClient`（约 :417-426）打开。
- `client/Screen/RailwaySignClearConfirmScreen.java`：由 `CompoundCreatorScreen`（约 :84）使用。
- `mapping/TicketMachineHelper.java`、`mapping/ClothConfigExtra.java`、`mapping/builders/ButtonEntryBuilder.java`、`mapping/entries/ButtonListEntry.java`（含内部枚举 `ButtonListEntry$Alignment`）；`ClothConfigExtra` 被 `mtr/screen/ConfigScreen`（约 :44-54）与 NTE `ConfigScreen`（约 :54-58）使用。
- 这些类已使用当前 26.x API（`Identifier`、`GuiGraphicsExtractor`、`extractRenderState`、`MouseButtonEvent`、`Matrix3x2fStack`、`RenderPipelines` 等），**不能把旧 1.20.1 Java 原样覆盖回来**。

**资源（`common/src/main/resources/assets/nanbin`，703 个文件 / 34,321,310 字节 ≈ 32.73 MiB）**

- 文件类型：`.json` 475、`.png` 219、`.js` 4、`.otf` 2、`.ogg` 1、`.ttf` 1、`.txt` 1。
- 目录构成：blockstates 143；models/block 184；models/item 136；textures/block 155（sign/ 41）；textures/item 57；textures/gui 3；font 4；lang 9；pids/image 3 + pids/script 3；`sounds.json` + `sounds/crt_ticket.ogg`；`js/crt_station_entrance.js` + `js_signs_config.json`；`signs.json`；`logo.png` 等。
- 已有真实消费链：`assets/jsblock/joban_custom_resources.json`（本地 7758 B）注册 3 个内建 PIDS（`nanbin:pids/image/crt_pids_N.png`、`pids/script/crt_pids_N.js`、`font/alibabapuhuiti_regular.ttf`，文件均在）；`JCMResourceManager` 读取该配置，历史日志显示三脚本 `Loaded`。`TicketMachineScreen` 使用 `textures/gui/ticket_resident_bar.png`，`RailwaySignClearConfirmScreen` 使用 `textures/gui/background.png`（7.8 MB / 3840×2160）。
- 本地独有、上游没有的 5 个资源：`js_signs_config.json`（249 B）、`font/alibabapuhuiti_regular.ttf`（2,136,292 B）、`font/sourcesans3_regular.otf`（561,280 B）、`textures/block/crt_apg_door_light_green_old.png`（1,859 B）、`textures/block/crt_apg_door_light_off_old.png`（1,859 B）。
- **基线的静态缺口（非本轮引入）**：源码中没有 Nanbin 方块/物品/BlockEntity/创造标签页/网络的注册（现有 MTR 注册均走 `MTR.id` 的 `mtr` 命名空间）；没有 `assets/nanbin/items/`，136 个 `models/item` 仍是旧父模型形态；143 个 blockstates 仍是传统 variants + 字符串 model；无字体 provider JSON；无 `data/nanbin/`。因此这些资产已在 JAR 内，但大量未被注册/消费，不能宣称功能完整。
- 已知静态风险：`pids/script/crt_pids_1.js:132` 引用 `nanbin:harmonyos_sanssc_medium`，而现有字体只有 `alibabapuhuiti_regular.ttf`、`sourcehansanssc_bold.otf`、`sourcesans3_regular.otf`（另有 `LICENSE.txt`），源资源中无同名文件/字体定义；历史日志中的 `nanbin:font/LICENSE.txt Invalid path ERROR`、外置资源包请求 `sourcesans3_regular.ttf`（本地为 `.otf`）、`blue_fence` mipmap WARN 均属历史/静态风险，本轮未复测。

### 3.3 目标工程环境（实测）

- `build_dep_ver.gradle`：`default_minecraft_version = "26.3"`，支持键 `26.1.2`、`26.3`；`mod_version = "3.3.0-beta6"`。
- `build.gradle:259-260`：Java toolchain 版本 25；工程使用 Architectury Loom（`loom-no-remap`）、Manifold 预处理器与随工程打包的 Rhino。
- `settings.gradle`：`include("common")`、`include("fabric")`、`include("rhino")`；`// include("neoforge") // temporarily disabled for local Fabric run`。
- 构建产物现状：`build/libs` 等目录里同时存在 `3.3.0-beta6` 与 `3.6.2-beta5` 编号、26.1.2 与 26.3 目标的历史 JAR；仅凭文件名/时间不能判断当前构建，需以实际重新编译为准（本轮未重新构建）。

### 3.4 上游快照完整性（资源同步未能执行的原因）

以下为写报告时对扫描代理留下的临时目录 `%TEMP%\upstream-scan-nanbin-fee20` 的实际复核（该目录在仓库外，可能被清理；它不能作为可复现的完整上游源）：

| 目录/文件 | 实际内容 | 是否足以同步资源 |
|---|---|---|
| `raw/` | 仅 215 个 Java 源文件（`common`、`fabric`、`forge`、`tools`）；**没有 `src/main/resources`**；`raw/common/src/main/resources/assets/nanbin` 不存在 | 否 |
| `upstream/` | 仅 36 个稀疏文件；其中 `upstream/common/src/main/resources/assets/nanbin` **只有 2 个 item 模型**（`models/item/behavioral_block.json` 47 B、`models/item/psd_top.json` 2505 B）；无完整 textures、blockstates、models、pids、lang | 否 |
| `delta/` | 仅 assets 代理临时下载的零散文件，位于仓库外、**不属仓库交付**；复核中途 120 个，停止时 181/215（未校验完成），仍**不是可用的上游完整树**。缺失项包括 `textures/gui/background.png`、`pids/script/crt_pids_*.js`、`signs.json`、`sounds.json`、`lang/fr_fr.json`、`lang/pt_br.json`、部分 item 模型等；还混有不在差异 CSV 内的文件（如 `contributors/*.png`、`font/sourcesans3_*.ttf`、`js/example_clock.js`、`crt_signs.json`、`crt_js_signs_config.json`） | 否 |
| `snapshot.zip` | 3,651,808 B，按 ZIP 打开失败（`End of Central Directory record` 找不到） | 否 |
| `diff-assets.csv` / `tree.json` | 只有元数据，无文件内容：`tree.json` 有 1378 条 entries（path/mode/type/sha/size/url，`count = 1378`、`truncated = false`，sha 与上游 commit 一致）；`diff-assets.csv` 为本地 703 个资源的路径/状态/哈希/大小 | 否（仅可作差异审计线索） |

**结论：缺少完整的上游 `assets/nanbin`（扫描称 830 个文件）、`data/nanbin/recipes`（157 个）、core shader（3 个）、`nanbin.mixins.json`、`nanbin_version.properties` 等文件内容，任何“合并/覆盖”都无法可靠执行，因此本轮不落盘资源。assets 代理按 lead 最新指令已停止：最终 **0 个文件落盘**、未跑 Gradle、未提交，仅完成对比与临时目录下载（181/215，未校验完成）。下一步必须获得完整检出或同 commit 的完整 ZIP（见 §9）。**

---

## 4. 上游差异盘点（前轮只读扫描结论，均未落盘；**未独立复核**，待完整检出后复核）

> 口径声明：本节及下表中的数量、哈希/大小拆分来自前轮上游扫描（`upstream-scan`）、本地扫描（`local-scan`）、assets 代理停止时的最终哈希比对，以及扫描缓存 `tree.json`（1378 条 entries）和 `diff-assets.csv`；由于资源 payload 不完整，本报告无法逐文件独立复核这些指标，只能将其标作前轮扫描结果。

### 4.1 Java 差异

| 项目 | 数量 | 说明 |
|---|---:|---|
| 上游 Java 总数 | 215 | common 主 206、common test 2、Fabric 4、Forge 2、tools 1 |
| 本地 `com/Nanbin` | 7 | 见 §3.2；已适配 26.x |
| 同相对路径 / 同 FQN 重叠 | 4 | 内容全部不同，哈希均不一致，不能覆盖（详见下表） |
| 上游独有 Java | 211 | common 主 202、common test 2、Fabric 4、Forge 2、tools 1 |
| 本地独有 Java | 3 | `mapping/ClothConfigExtra.java`、`mapping/builders/ButtonEntryBuilder.java`、`mapping/entries/ButtonListEntry.java`；上游没有，不能记为“上游删除” |
| **本轮实际移植/改写** | **0** | 渐进迁移暂缓，见 §8、§9 |

**4 个同名类的上游 / 本地对比（扫描数据）**

| 相对路径（`com/Nanbin/…`） | 上游大小 | 本地大小 | 处理 |
|---|---:|---:|---|
| `Init.java` | 4541 B | 324 B | 不覆盖；本地为 26.x 入口挂钩版 |
| `client/Screen/TicketMachineScreen.java` | 6805 B | 9887 B | 保留本地自绘固定金额界面（见 §6） |
| `client/Screen/RailwaySignClearConfirmScreen.java` | 3155 B | 2690 B | 保留本地适配版 |
| `mapping/TicketMachineHelper.java` | 3070 B | 1075 B | 保留本地适配版 |

> 更正记录：java-core 曾据错误仓库（`D:\Git\LIEH-SAD-NeoMTR`）给出“6 个同包类与本地 26.x 类基本一致”的结论，该结论已作废；正确上游为 `fee20ea…`（common 206 Java），同名 4 个类哈希全部不同。

**“若做 Fabric/common 功能对齐”的候选上限（不是批准清单，也不是已完成数量）**

- 运行 Java 候选上限 = 上游 common 主 206 + Fabric 4 = **210**；其中 4 个同名类需合并改造，202 个 common 主类属上游新增。
- 若暂缓依赖 `ziyue.filters` 的 `FiltersGroup` / `FiltersMenu`（当前工程不存在该依赖），再减 2 → 208。
- 旧 Forge 入口 2 个 Java、`tools/MtrJarPatcher.java` 1 个、common test 2 个**不计入**本轮运行移植。
- 上游 2 个旧 Mixin（`RenderRailwaySignMixin`、`RailwaySignScreenMixin`）建议重写或先禁用，不能算“可直接拷贝”。
- JS（11 个）、旧 `mapping` 门面等属“需重写适配”，既不是直接可移植，也不是直接排除。

**不能原样移植的证据（扫描结论）**

1. **旧 Forge 入口/元数据不适用**：目标是 common + Fabric（NeoForge 未启用）；上游 Forge 2 个 Java、`META-INF/mods.toml`、`pack.mcmeta`/icon 不适用。
2. **构建/映射不同**：当前为 loom-no-remap、Java 25、Manifold、MC 26.3（可切 26.1.2）；上游为标准 Loom + Yarn + Java 17。上游大量 `net.minecraft` Yarn 导入（`Identifier` 39 个文件、`MinecraftClient` 28 个、`DrawContext` 21 个）不能直用。
3. **渲染/屏幕生命周期不同**：上游 13 个 `client/Render` 类仍使用旧 `render(entity, tickDelta, MatrixStack, VertexConsumerProvider, …)`；当前是 `BlockEntityRendererMapper<T,S>` + `createRenderState`/`extractRenderState`，`IDrawing` 已改为 `PoseStack`/`RenderType`；当前 GUI 用 `GuiGraphicsExtractor.extractRenderState`/`MouseButtonEvent`/`RenderPipelines`，上游仍为 `DrawContext`/`RenderSystem.setShader*`。不是机械替换。
4. **旧 Mixin 极可能启动失败**：`RenderRailwaySignMixin` 注入 `RenderRailwaySign.render`，当前源码中该签名出现 0 次；`RailwaySignScreenMixin` Shadow 的字段是 `ButtonWidget[]`，当前 `RailwaySignScreen` 字段为 `Button[]`。
5. **依赖缺失**：当前 Fabric 3.3.0-beta6+26.3 已构建的 dev-shadow JAR 中无 `DeferredRegister`、`ziyue.filters`、Nashorn，仅有重定位的 Rhino；上游注册表广泛使用 Architectury `DeferredRegister`/`RegistrySupplier`，`FiltersGroup` 依赖 `ziyue.filters`，`JSSignEngine` 反射 `NashornScriptEngineFactory`。需改接注册/过滤机制、将 JS 改 Rhino 并验证语义或另打包 Nashorn；不能当作已有依赖。
6. **BlockEntity / 网络 API 不同**：上游旧 `BlockEntityMapper` 的 `readNbt`/`writeNbt` + `NbtCompound`（扫描约 40 处），当前是 `readCompoundTag(ValueInput)`/`writeCompoundTag(ValueOutput)`；上游 `mapping/Registry` 调用 `NetworkUtilities.sendToPlayer`/`sendToServer`/`registerReceiver*`，当前 `NetworkUtilities` 只有 `PacketCallback`；当前源码已无 `mtr.mappings.ScreenMapper`、`Utilities`、`UtilitiesClient`。
7. **资源格式不同**：上游 `data/nanbin/recipes` 仍是旧 `key`/`pattern`/`result.item` 格式；当前为 `data/mtr/recipe` 单数目录 + 现代结构；上游 145 个 `assets/nanbin/models/item` 是旧父模型，当前 MTR 使用 `assets/mtr/items/*.json` 的现代 model 定义。必须转换，不能直接新增。
8. **独立安装不可行**：上游元数据要求 `mtr >= 1.20.1-3.6.6.1, < 4.0.0` 与 `minecraft <= 1.20.1`，会被当前 3.3.0-beta6+26.x 拒绝；且当前 JAR 已含 `com/Nanbin` 类，独立包装入会造成重复类/同名资源冲突，必须并入或先移除旧骨架。

### 4.2 资源差异（扫描结论）

以 `common/src/main/resources` 同路径比较：

| 项目 | 最终比对口径（哈希，未独立复核） | 备注 |
|---|---:|---|
| 本地 `assets/nanbin` 总数 | 703 | 见 §3.2（34,321,310 B） |
| 上游 `assets/nanbin` blob 总数 | 830 | 来自上游 tree 元数据 |
| 同路径且字节哈希相同 | 615 | 另含 `assets/filters/lang/zh_cn.json` 与 `assets/mtr/textures/texture` 的 3 个同名文件同哈希，无需改动 |
| 同路径但哈希不同 | 83 | 全部保留本地版本，未覆盖；分类见下 |
| 上游独有（相对本地） | 132 | `assets/nanbin` 新增；未同步 |
| 本地独有 | 5 | 见 §3.2；保留 |
| 校验 | 615 + 83 + 5 = 703；615 + 83 + 132 = 830 | 两组计数自洽 |

另：`assets/jsblock/joban_custom_resources.json`（本地 7758 B）与上游同名（1069 B）内容不同、必须保留本地；上游独有资源合计 295（拆分见下）。

- **上游独有 295 的拆分**：`assets/nanbin` 新增 132；`data/nanbin/recipes` 157（旧配方格式，必须转换）；其他 6 = 3 个 `assets/minecraft/shaders/core/*` shader、`data/minecraft/tags/blocks/fences.json`、`nanbin.mixins.json`、`nanbin_version.properties`（后两者需按当前构建重建）。
- **83 个哈希不同的构成**：按 `diff-assets.csv` 的分类为 textures 41（block 40 + gui 1）、blockstates 21、lang 9、models 6、pids/script 3、根 `signs.json`/`sounds.json` 2、js 1；assets 代理停止时的描述为约 10 个 lang、2 个 js、3 个 pids 脚本、约 30 个 PNG，以及若干 blockstate/model/signs/sounds JSON。两处的分类明细有出入，但**总数 83 一致**；逐文件复核留待完整检出。
- **同哈希的 615 个 `assets/nanbin` 资源**：如将来同步，无需改写，可直接视为已一致。
- **不要覆盖的本地资产**：`assets/jsblock/joban_custom_resources.json`（本地 7758 B vs 上游同名 1069 B，覆盖会丢当前 JCM/PIDS 条目）；`assets/filters/lang/zh_cn.json` 及 `assets/mtr/textures/texture` 的 3 个同名文件已同哈希，无需动；Fabric 的 2 个资源、Forge 的 3 个资源为上游独有，但两套入口元数据都不能原样用于当前工程。
- **Fabric / Forge 元数据**：上游 `fabric.mod.json`（901 B）、Forge `META-INF/mods.toml`（949 B）等入口元数据属于旧模组入口，不照搬。
- **口径更正记录**：`upstream-scan` 早期摘要曾给出 `assets/nanbin`“627 同哈希 / 71 不同（+ 132 新增 / 5 本地独有）”；assets 代理停止时的最终哈希比对为 **615 同哈希 / 83 不同 / 132 上游独有 / 5 本地独有**，`diff-assets.csv`（703 行）同为 615 same / 83 diff / 5 local-only。早期 71 口径作废（差 12 个）。上述指标仍来自前轮扫描的哈希/元数据，本报告未逐文件独立复核；完整检出后应以内容级 diff 复核为准。
- 上游文档自承有若干断链（资源引用缺失），新增的 132 个资源也需按引用校验后再决定取舍。

---

## 5. 本轮各项内容的处理状态

| 项目 | 本轮实际处理 | 原因 / 依据 |
|---|---|---|
| `assets/nanbin` 新增 132（上游独有） | **未同步** | 无完整上游文件（§3.4）；且需先做引用校验/取舍 |
| `assets/nanbin` 同路径哈希不同 83 个 | **未覆盖**（全部保留本地版本） | 无完整上游内容；涉及与本地适配/PIDS/字体的冲突取舍 |
| `data/nanbin/recipes` 157 | **未迁移** | 旧格式必须转换为当前 recipe 格式；且无完整源文件 |
| core shader 3 个 | **未迁移** | 需按当前渲染管线重写 |
| `nanbin.mixins.json`、`nanbin_version.properties` | **未迁移** | 需按当前构建/目标版本重建 |
| 上游 Fabric/Forge 入口与元数据 | **不移植** | 目标是并入当前 `mtr` 入口；独立包会重复类/资源 |
| 上游 Java 211 个独有 + 4 个同名 | **未移植** | 见 §4.1；面向 26.x 的本地工程与上游 1.20.1 API/依赖不兼容，需整体渐进适配 |
| 旧 Forge 入口 2 Java、`tools/MtrJarPatcher.java`、common test 2 | **不计入本轮运行移植** | 非当前运行目标/非运行时 |
| 旧 Mixin 2 个 | **未移植** | 目标签名不匹配，需重写或禁用 |
| 本地已有 7 个 Java、5 个本地独有资源、7758 B `jsblock/joban_custom_resources.json`、3 组内建 PIDS 及其脚本安全修复（`getArrival()` 判空）、GUI 贴图、字体/语言/署名、`data`（含 `nanbin` recipes）、shaders、`items` 定义、build 产物 | **全部保留，未改** | 迁移前已有成果，不能当空白覆盖 |
| 与上游同哈希的资源（615 个 `assets/nanbin`） | **无需改动** | 已一致 |

---

## 6. 保留的本地成果与冲突取舍

- **保留本地 `TicketMachineScreen`**：本地为已适配 26.x 的自绘固定金额界面，配套本地 `TicketMachineHelper`；**不要**覆盖为上游旧 ClothConfig 任意金额界面。
- **保留本地 `Init`、`RailwaySignClearConfirmScreen` 及 3 个本地独有 mapping 类**（`ClothConfigExtra`、`ButtonEntryBuilder`、`ButtonListEntry`）：它们已与当前 MTR/NTE/JCM 接线。
- **保留本地 `assets/jsblock/joban_custom_resources.json`（7758 B）**：内含 3 组内建 PIDS 条目与本地字体路径；上游同名只有 1069 B，覆盖会丢失现有 PIDS/JCM 配置。本地的图像、PIDS 脚本安全修复（`getArrival()` 判空，避免 `arrivalTime null`）、GUI 贴图（`ticket_resident_bar.png`、`background.png`）、字体、语言与署名资源一并保留。
- **本地 `data`（含 `nanbin` recipes）、shaders、`items` 定义、build 产物一并保留未动**（assets 代理确认的有意跳过项）。上游 `assets/nanbin` 没有 `items/` 目录，本地 `assets/nanbin` 也没有现代 items 定义（`assets/nanbin/items/` 不存在，136 个旧式 `models/item` 仍是旧形态）；`assets/mtr/items/*.json` 属 MTR 自身定义，未改动。
- **保留 5 个本地独有 `assets/nanbin` 文件**：见 §3.2；不能当成“上游已删除”而清理。
- **未裁决的取舍**（待完整上游内容后决定）：`nanbin:pids` 三脚本与上游同名文件的差异、`signs.json`/`sounds.json`/`crt_station_entrance.js` 的内容更新、`textures/block` 40 个同名贴图以哪边为准、`pids/script/crt_pids_1.js:132` 缺失的 `harmonyos_sanssc_medium` 字体引用如何处理、资源目录内 `LICENSE.txt` 的 `Invalid path` 告警是否迁出。

---

## 7. 验证记录

| 验证项 | 方式 / 命令 | 结果 | 说明与证据 |
|---|---|---|---|
| 基线工作树状态 | `git status --short` / `git diff --stat`（写报告前，多次复核） | 空：0 tracked modified，0 untracked | 唯一新增将是本报告 `CHANGE.MD` |
| `CHANGE.MD` 迁移前是否存在 | `Test-Path D:\LMTR26.1\CHANGE.MD` 与递归 `CHANGE*.md` 搜索 | 不存在 | 本报告为新建；上游另有一份 254 B 的 `CHANGE.MD`，与本地无关 |
| 上游快照完整性 | 清点 `raw/`、`upstream/`、`delta/`；尝试打开 `snapshot.zip` | 不完整（§3.4） | 资源同步无法执行，未落盘任何资源 |
| assets 代理最终状态 | 其自查与 lead 转述 | 0 个文件落盘，未跑 Gradle，未提交 | 仅完成对比与临时目录下载（181/215，未校验完成），`delta/` 在仓库外、不属交付；本地资源全部保留 |
| **历史编译（不是移植后验证）** | java-core 在 2026-12-20 约 00:12 执行 `.\gradlew.bat :common:compileJava --console=plain --no-daemon` | `BUILD SUCCESSFUL in 2m24s`，仅 deprecated/unchecked 警告 | 该次编译针对**改动前的基线** `common`，且期间 `build.gradle:113-135` 自动重写了两个被跟踪的 `mtrsteamloco.accesswidener`（`pipeline` 包名 `blaze3d`→`renderpearl`、删除 `< 26.2` 才有的 `outputTarget`）；java-core 仅恢复了这两个 AW 文件，工作树恢复干净。**因此它不是任何移植后的验证，本报告也未重放该构建来证明当前结论；它不能证明资源/功能可用，也不能证明运行时兼容。** |
| 移植后编译 | 无 | 不适用 | 本轮无移植改动 |
| 客户端/服务端实际运行、资源加载 | 无 | 未验证 | 本轮未启动游戏；历史日志（`runclient_*.log` 等，2026-11-29）不算本轮验证 |
| 提交 | 未提交 | — | 工作区仅本报告未跟踪 |

> 历史日志补充（不作为本轮证据）：`runclient_pids.log` 曾出现 `crt_pids_2` 的 `arrivalTime null` 报错，但当前基线 3 个脚本已加 `getArrival()` 判空（`crt_pids_2.js:3-7,25-29` 等），不应再写成现存 bug；`runclient_railfix.log:158-197` 的 `nanbin:font/LICENSE.txt Invalid path ERROR` 与外置“完全资源包1.1.zip”请求 `sourcesans3_regular.ttf` 找不到（本地是 `.otf`）、最新日志的 `blue_fence` 31×31 mipmap WARN 均属历史/静态风险，需最终复测复核。

---

## 8. 尚未迁移内容、已知风险与未验证项

**尚未迁移（本轮之后仍为缺口）**

- 全部资源差异：`assets/nanbin` 新增 132、同路径哈希不同 83、`data/nanbin/recipes` 157、3 个 core shader、`nanbin.mixins.json`、`nanbin_version.properties`、上游 Fabric/Forge 资源等——**均未同步/未转换**。
- 全部 Java 内容：上游 211 个独有 Java + 4 个同名类的功能**均未移植**；本地仍只有 7 个 `com/Nanbin` 类（其中 `Init` 仅打印日志）。
- 因此本地仍**没有** Nanbin 方块/物品/BlockEntity/创造标签页/网络注册；`assets/nanbin` 的 136 个旧式 `models/item`、143 个旧式 blockstates、缺 `items/` 与字体 provider 等基线格式缺口仍在。

**风险与未验证项**

- 上游旧 Mixin 若直接使用极可能导致启动失败（签名不匹配）。
- 上游依赖（Architectury `DeferredRegister`、`ziyue.filters`、Nashorn）不在当前构建中；JS 脚本语义未验证（当前只有 Rhino）。
- `crt_pids_1.js:132` 的缺失字体引用、`LICENSE.txt` 资源路径告警、外置资源包字体扩展名不一致等基线静态问题未修复、未复测。
- 上游文档自承存在断链资源；`data/nanbin/recipes` 旧格式与当前 recipe 格式不兼容；145 个上游旧 item 模型与当前现代 model 定义不兼容。
- 任何人再次运行 Gradle 并指向 26.3 时，`build.gradle:113-135` 都会再次自动重写两个被跟踪的 `mtrsteamloco.accesswidener`；需明确策略（接受重生成或恢复），本轮未修改该行为。
- 本报告中的上游差异数字来自前轮只读扫描与 tree 哈希元数据（快照不完整；assets 最终比对为 615 同哈希 / 83 不同 / 132 上游独有 / 5 本地独有，已更正早期 627/71 摘要口径），**未经完整上游检出复验**。

---

## 9. 下一步（需要完整上游检出 / ZIP）

1. **取得完整上游源**：`git clone --branch 1.20.1+mtr3 https://github.com/LIEH-SAD/Nanbin-Create-Mod.git`，或下载同一 commit `fee20ea39e56e04f839d89c0ad2e87f92bb723ee` 的完整 ZIP；确认 `git rev-parse HEAD` 一致并清点规模（扫描口径：Java 215、common resources 998、`assets/nanbin` 830、`data/nanbin/recipes` 157）。把完整上游放在仓库外（如临时目录），不要写入工作树。
2. **复核差异清单**：对 `common/src/main/resources` 做内容级 diff，复核 assets 最终哈希对比（615 同哈希 / 83 不同 / 132 上游独有 / 5 本地独有）与逐文件分类，确认每个冲突文件的取舍。
3. **增量资源同步**（另开任务、落盘前保留本地成果）：只同步经确认的 `assets/nanbin` 新增/差异文件；保持本地 `assets/jsblock/joban_custom_resources.json`、本地独有 5 个资源、本地字体/语言/署名与适配类不动；`data/nanbin/recipes` 157 个先转换为当前 recipe 格式；core shader 重写为当前渲染管线；`nanbin.mixins.json`/`nanbin_version.properties` 按当前构建重建；逐项记录“源 → 目标”与跳过理由，不要用未验证的 `delta/` 直接覆盖。
4. **Java 渐进迁移**（另开任务）：按 26.x 注册/网络（`ValueInput`/`ValueOutput`、`PacketCallback`）/渲染生命周期（`BlockEntityRendererMapper`、`createRenderState`/`extractRenderState`）/GUI（`GuiGraphicsExtractor`）分模块适配；旧 Mixin 重写或禁用；对 `ziyue.filters`、Nashorn/Rhino 等依赖做取舍并验证语义；不覆盖本地 4 个同名适配类与 3 个本地独有类。
5. **重新验证**：完整检出并落盘后执行 `.\gradlew.bat :common:compileJava --console=plain --no-daemon`（预期 AW 会被自动重写，需处理并复核）及实际客户端/服务端加载验证；记录日志证据；随后更新本 `CHANGE.MD` 的“实际改动”与验证章节。
6. **提交**：本轮未提交；是否提交及提交信息由 lead/用户决定。

---

## 10. 复现与回滚

- 回滚：删除本 `CHANGE.MD` 即回到基线 `a00e26f`；本轮没有其他改动。
- 基线：`a00e26f5d37b148a20449f517a01ac501161a519`（`chore: establish local baseline before Nanbin migration`）。
- 上游：`fee20ea39e56e04f839d89c0ad2e87f92bb723ee`（`LIEH-SAD/Nanbin-Create-Mod` 分支 `1.20.1+mtr3`）。
- 扫描临时产物在 `%TEMP%\upstream-scan-nanbin-fee20`（不在仓库内，易失；不完整，不可当作源）。

---

## 附录 A：关键文件索引（用于后续核对）

| 用途 | 路径 |
|---|---|
| 本地基线已有 Java（7） | `common/src/main/java/com/Nanbin/Init.java`、`client/Screen/TicketMachineScreen.java`、`client/Screen/RailwaySignClearConfirmScreen.java`、`mapping/TicketMachineHelper.java`、`mapping/ClothConfigExtra.java`、`mapping/builders/ButtonEntryBuilder.java`、`mapping/entries/ButtonListEntry.java` |
| 本地已有 Nanbin 资源 | `common/src/main/resources/assets/nanbin/`（703 文件 / 34,321,310 B） |
| 本地 PIDS/JCM 配置（不可覆盖） | `common/src/main/resources/assets/jsblock/joban_custom_resources.json`（7758 B） |
| 上游 Java 快照（不完整） | `%TEMP%\upstream-scan-nanbin-fee20\raw\`（仅 215 个 Java） |
| 上游稀疏快照（不完整） | `%TEMP%\upstream-scan-nanbin-fee20\upstream\`（36 文件，`assets/nanbin` 仅 2 个 item 模型） |
| 上游差异元数据 | `%TEMP%\upstream-scan-nanbin-fee20\diff-assets.csv`、`tree.json` |
| 目标构建定义 | `build_dep_ver.gradle`、`build.gradle:113-135,259-260`、`settings.gradle`、`common/build.gradle` |
