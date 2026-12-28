# Meteor Text Fix

> ✨ **项目简介**
> 「Meteor Text Fix」是一个**独立发布的补丁插件**，面向 Meteor 26.x+ 汉化插件。
> 它**不是**任何汉化插件的另一个版本，也**不包含任何具体功能**——没有新增模块、没有翻译内容。

## 📢 重要声明

- 本仓库 **不是** [@dingzhen-vape](https://github.com/dingzhen-vape) 的 [Meteor-I18n-Support-plugin](https://github.com/dingzhen-vape/Meteor-I18n-Support-plugin) / [MeteorCN](https://github.com/dingzhen-vape/MeteorCN) 的 fork 或新版本，请勿混淆；
- 本插件**只做修复**，不提供汉化、不提供新模块、不提供任何功能，需要配合原版汉化插件一起使用；
- 翻译内容的版权与维护归原作者所有。
- （本插件包含AI生成内容）

## 🚀 安装使用

与 26.2+ 版汉化插件一起使用，像其他插件一样放入 `mods` 文件夹即可。

- 下载 [`v26.x`](https://github.com/bht1346/Meteor-Text-Fix/releases/tag/v26.x)，覆盖 26.2 / 26.3 / 26.4（已逐版本核验字体结构一致，单 jar 互通）；
- **1.20.5 ~ 26.1 时代的汉化插件（含 1.21.x 全系）无需本补丁**：那一代插件是把 Meteor 文本渲染整体切换到 Minecraft 原版字体渲染器，自带中文字形，不存在图集打包问题（装上本补丁也无害，但无事可做）；
- 与各版本汉化插件**共存**，翻译仍由原插件提供；
- 全版本通用：不绑定 Minecraft / Meteor 版本号，注入点缺失时静默跳过、不会崩溃；
- 字节码为 Java 17，Java 17 / 21 / 25 运行时均可加载。

## ⚙️ 原理

- 不修改字体构造流程中的常量、`cdata` 与 `packRange.flip()`，与原作者各版本插件的 Font Mixin **零冲突**；
- 仅在 `Font` 构造函数返回后接管：重新打包精选码点表并重建字形映射，上传新图集纹理；
- 打包失败时自动减少码点数量重试（7167 → 6000 → 4500 → …），最差情况保留原状。

## ⚠️ 注意事项

- 本插件未进行全面测试，与其他插件同时使用若出现崩溃，可先尝试移除本插件；
- 针对 Meteor 系汉化插件，Wurst 系客户端渲染管线不同，不受本补丁影响。

## 🙏 鸣谢

- [@dingzhen-vape](https://github.com/dingzhen-vape)：[Meteor-I18n-Support-plugin](https://github.com/dingzhen-vape/Meteor-I18n-Support-plugin) 等汉化插件的原作者；
- Meteor 开发者。

## 📜 开源协议

本项目采用 [GPL-3.0 License](https://www.gnu.org/licenses/gpl-3.0.html) 授权。
