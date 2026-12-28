# Meteor Text Fix

> ✨ **项目简介**
> 「Meteor Text Fix」是一个**独立发布的修复补丁插件**，用于修复 Meteor 汉化插件普遍存在的中文与数字显示异常。
> 它**不是**任何汉化插件的另一个版本，也**不包含任何具体功能**——没有新增模块、没有翻译内容，只做显示修复。

## 📢 重要声明

- 本仓库 **不是** [@dingzhen-vape](https://github.com/dingzhen-vape) 的 [Meteor-I18n-Support-plugin](https://github.com/dingzhen-vape/Meteor-I18n-Support-plugin) / [MeteorCN](https://github.com/dingzhen-vape/MeteorCN) 的 fork 或新版本，请勿混淆；
- 本插件**只做修复**，不提供汉化、不提供新模块、不提供任何功能，需要配合原版汉化插件一起使用；
- 翻译内容的版权与维护归原作者所有。

## 🐞 修复了什么

部分 Meteor 汉化插件在打包中文字体图集时，一次性塞入了两万多个连续汉字码点。在大字号（如名牌使用的 81 号字）下 STB 打包会失败，一旦失败所有字形矩形被清零，表现为：

- 玩家/模块**名称只显示前三两个字**，或只剩一个英文句号「.」；
- **距离、模式、血量等数字全部不显示**；
- 大段中文文字直接消失。

本补丁在字体构造完成后用精选码点表（中文标点、GB2312 常用汉字、语言文件全部字符，共 7000+ 码点）重建字体图集，并按图集大小与字号自动降档，保证任何情况下都能正常显示。

## 🚀 安装使用

与原汉化插件一起使用，像其他插件一样放入 `mods` 文件夹即可。

- 发行版本号跟随 Minecraft 大版本：
  - [`v26.x`](https://github.com/bht1346/Meteor-Text-Fix/releases/tag/v26.x)：26.2 / 26.3 / 26.4（已逐版本核验字体结构一致，单 jar 互通）
  - [`v1.21`](https://github.com/bht1346/Meteor-Text-Fix/releases/tag/v1.21)：1.21.5 ~ 1.21.11（已逐版本核验字体结构一致，单 jar 互通）
  - 1.21.4 及更早使用 `ByteTexture` 旧结构，不在上述覆盖范围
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

- [@dingzhen-vape](https://github.com/dingzhen-vape)：[Meteor-I18n-Support-plugin](https://github.com/dingzhen-vape/Meteor-I18n-Support-plugin) 等汉化插件的原作者，本补丁修复的正是这些插件的显示问题；
- Meteor 开发者。

## 📜 开源协议

本项目采用 [GPL-3.0 License](https://www.gnu.org/licenses/gpl-3.0.html) 授权。
