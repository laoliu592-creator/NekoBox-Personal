# NekoBox for Android

[![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=21)
[![Releases](https://img.shields.io/github/v/release/MatsuriDayo/NekoBoxForAndroid)](https://github.com/MatsuriDayo/NekoBoxForAndroid/releases)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-orange.svg)](https://www.gnu.org/licenses/gpl-3.0)

sing-box / universal proxy toolchain for Android.

一款使用 sing-box 的 Android 通用代理软件.

## 下载 / Downloads

[![GitHub All Releases](https://img.shields.io/github/downloads/Matsuridayo/NekoBoxForAndroid/total?label=downloads-total&logo=github&style=flat-square)](https://github.com/Matsuridayo/NekoBoxForAndroid/releases)

[GitHub Releases 下载](https://github.com/Matsuridayo/NekoBoxForAndroid/releases)

**Google Play 版本自 2024 年 5 月起已被第三方控制，为非开源版本，请不要下载。**

**The Google Play version has been controlled by a third party since May 2024 and is a non-open
source version. Please do not download it.**

## 更新日志 & Telegram 发布频道 / Changelog & Telegram Channel

https://t.me/Matsuridayo

## 项目主页 & 文档 / Homepage & Documents

https://matsuridayo.github.io

## 支持的代理协议 / Supported Proxy Protocols

* SOCKS (4/4a/5)
* HTTP(S)
* SSH
* Shadowsocks
* VMess
* Trojan
* VLESS
* AnyTLS
* ShadowTLS
* TUIC
* Hysteria 1/2
* WireGuard
* Trojan-Go (trojan-go-plugin)
* NaïveProxy (naive-plugin)
* Mieru (mieru-plugin)

请到[这里](https://matsuridayo.github.io/nb4a-plugin/)下载插件以获得完整的代理支持.

Please visit [here](https://matsuridayo.github.io/nb4a-plugin/) to download plugins for full proxy
supports.

## 支持的订阅格式 / Supported Subscription Format

* 一些广泛使用的格式 (如 Shadowsocks, ClashMeta 和 v2rayN)
* sing-box 出站

仅支持解析出站，即节点。分流规则等信息会被忽略。

* Some widely used formats (like Shadowsocks, ClashMeta and v2rayN)
* sing-box outbound

Only resolving outbound, i.e. nodes, is supported. Information such as diversion rules are ignored.

## 捐助 / Donate

<details>

如果这个项目对您有帮助, 可以通过捐赠的方式帮助我们维持这个项目.

捐赠满等额 50 USD 可以在「[捐赠榜](https://mtrdnt.pages.dev/donation_list)」显示头像, 如果您未被添加到这里,
欢迎联系我们补充.

Donations of 50 USD or more can display your avatar on
the [Donation List](https://mtrdnt.pages.dev/donation_list). If you are not added here, please
contact us to add it.

USDT TRC20

`TRhnA7SXE5Sap5gSG3ijxRmdYFiD4KRhPs`

XMR

`49bwESYQjoRL3xmvTcjZKHEKaiGywjLYVQJMUv79bXonGiyDCs8AzE3KiGW2ytTybBCpWJUvov8SjZZEGg66a4e59GXa6k5`

</details>

## Credits

Core:

- [SagerNet/sing-box](https://github.com/SagerNet/sing-box)

Android GUI:

- [shadowsocks/shadowsocks-android](https://github.com/shadowsocks/shadowsocks-android)
- [SagerNet/SagerNet](https://github.com/SagerNet/SagerNet)

Web Dashboard:

- [Yacd-meta](https://github.com/MetaCubeX/Yacd-meta)

## 二次开发状态 / Personal Development Status

- 私人二次开发仓库：`laoliu592-creator/NekoBox-Personal`。
- 当前开发分支：`ui/professional-refresh`；稳定分支 `main` 保持独立，未合并本开发分支。
- 方案三界面改造持续进行中；底部导航固定为首页、节点、路由、设置四项；分组管理与订阅管理从节点页进入，不单独占用底部导航。
- 首页连接卡片与节点页操作菜单已调整；节点卡片已统一浅色 surface、细边框和圆角，并优化名称、地址、协议与状态的单行显示及溢出处理。
- 分组页、路由页沿用统一页面背景；本轮整理了两页布局 XML 的缩进与结构，没有改动其数据或路由业务逻辑。
- 核心代理、VPN、配置与连接逻辑以保留为原则；界面调整不代表底层 VPN 能力已移除。
- 启动器已接入用户提供的原始 JPG（`app/src/main/res/drawable/ic_launcher_original.jpg`）；自适应图标与旧版图标资源均引用同一原图，未重绘、改色或重新压缩源文件。Android 启动器实际显示效果及安全区仍待 CI APK 和 Android 10 真机验收。
- 最近一次已验证构建：提交 `ca08a316`（2026-12-10），Preview Build #255 的 Native Build（LibCore）与 APK Build 均成功；Gradle 构建 `BUILD SUCCESSFUL in 2m 55s`，APK artifact 上传成功。
- 最新 Actions artifact：`APKs`，共 4 个文件，大小 13,188,769 bytes（约 13.19 MB），SHA-256：`51250c6cc60cbe678f9fc044d7d90a0fc95f6c29f18cd35ab6ab21771aef43a5`，Artifact ID：`16405349105`，暂定保留至 2027-03-10。下载入口：[Preview Build #255 APKs](https://github.com/laoliu592-creator/NekoBox-Personal/actions/runs/48545877336/artifacts/16405349105)。CI 成功不等于 Android 10 / Xiaomi MIX 2S 真机验收。
- 本次构建仍有 Kotlin/Java 弃用 API、协程 opt-in、unchecked 操作等编译警告；后续按具体调用逐项评估，不使用全局屏蔽。
- 后续待办：检查新图标构建与系统遮罩效果；继续完成分组、路由、设置页细节；清理 Lint/编译警告并评估构建耗时；最终安装到 Android 10 真机验证。
