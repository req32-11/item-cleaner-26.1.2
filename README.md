# 掉落物清理 ItemCleaner（Minecraft 26.1.2）

Minecraft 26.1.2 / NeoForge 26.1.2.x 模组，版本号 `26.1.2-1.0.0`。

1.21.1 版本在另一个仓库：[req32-11/item-cleaner](https://github.com/req32-11/item-cleaner)。

## 支持的版本（仅此一个）

| 项 | 范围 | 说明 |
|---|---|---|
| Minecraft | **仅 26.1.2** | `[26.1.2,26.2.0)` |
| NeoForge | 26.1.2 及以上 | `[26.1.2,)`，构建验证版本 26.1.2.95 |
| Java | 25 | 编译目标 `release = 25` |

版本范围写死在 `META-INF/neoforge.mods.toml` 的依赖声明里，装到别的版本上 NeoForge 启动时就会报缺依赖，不会进游戏再崩。

**这个 jar 只能在 Minecraft 26.1.2 上使用，其他版本装不进去。**

## 功能

- 以玩家为中心，扫描一个边长为 `rangeBlocks` 的正方形区域（默认 128 格，即 128×128，竖直方向 ±64 格）。
- 区域内一旦出现掉落物，立刻开始倒计时（默认 10 秒），快捷栏上方显示 `掉落物清理：N 秒后清理（M 个）`，剩 3 秒时变红并闪烁。
- 倒计时期间掉落物被捡光，倒计时自动取消。
- 到点后服务端删除区域内所有掉落物，并在聊天栏提示 `已清理 N 个掉落物`。
- 按 `J` 打开设置界面：开关清理功能、调扫描范围（16–512 格，步长 16）、调倒计时（3–60 秒），改完立即生效并写入 `config/itemcleaner.json`。

## 实现要点

- 计数逻辑在 `ItemCleanupTracker`，服务端和客户端各持一个实例，共用同一套判定规则。服务端负责真删，客户端只算剩余秒数给 HUD 用。
- 不依赖自定义网络包，单人/联机都能用；联机时客户端显示的秒数以自己看到的掉落物为准。
- 配置用自写 Gson JSON 而不是 `ModConfig`，因为设置界面要即时改、即时生效。
- HUD 用 `RegisterGuiLayersEvent.registerAbove(VanillaGuiLayers.HOTBAR, ...)` 挂在快捷栏之上。

## 26.1.2 相对 1.21.1 的 API 变化

迁移时踩到的改名，留个记录：

| 1.21.1 | 26.1.2 |
|---|---|
| `GuiGraphics` | `GuiGraphicsExtractor` |
| `ResourceLocation` | `Identifier`（`Identifier.fromNamespaceAndPath`） |
| `drawString` / `drawCenteredString` | `g.text(...)` / `g.centeredText(...)` |
| `Screen.render(...)` | `Screen.extractRenderState(GuiGraphicsExtractor, int, int, float)` |
| `FMLEnvironment.dist` | `FMLEnvironment.getDist()` |
| `ServerPlayer.displayClientMessage` | `ServerPlayer.sendSystemMessage` |
| `KeyMapping(..., "key.categories.xxx")` | `KeyMapping(..., KeyMapping.Category.MISC)` |

## 构建

```
set JAVA_HOME=<JDK 25 目录>
set GRADLE_USER_HOME=D:\gradle-home
gradlew.bat build
```

产物在 `build\libs\itemcleaner-26.1.2-1.0.0.jar`。

用工程自带的 wrapper（Gradle 9.6.1），第一次构建会自动把 Gradle 和插件下载到 `GRADLE_USER_HOME`，不需要预先安装 Gradle。

### 网络说明（重要）

官方 maven `maven.neoforged.net` 在这台机器上整条线路不通（TCP 443 超时），所以本工程做了两处绕行，换电脑或换网络后请复核：

1. `build.gradle` 里把 ModDevGradle 自己加的 `maven.neoforged.net` 仓库地址统一改写成 `https://neoforged.forgecdn.net/releases`，不改变仓库顺序，免得把插件自带的 Mojang 仓库一起打掉。
2. forgecdn 缺 `net.neoforged:minecraft-dependencies:26.1.2` 这个 POM，于是用 Mojang 官方 26.1.2 版本清单现场生成了一份放在 `local-maven/`，并在 `repositories` 里注册成本地仓库。生成规则：跳过带分类器的原生库、跳过 `natives` 条目、按 OS 规则过滤掉非 Windows 的库，共保留 50 条依赖。

注意：`local-maven` 里那份 POM 是推导出来的，不是官方原件。哪天能直连官方 maven，删掉 `local-maven` 和 `build.gradle` 里那段 URL 改写即可。

## 许可

MIT