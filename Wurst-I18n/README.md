# Wurst I18n Patch

Wurst Client 1.21.1 的独立中文文本补丁，与 Wurst 本体一起安装，不替换本体、不包含任何功能。

## 安装与使用

1. 安装 Minecraft 1.21.1 + Fabric Loader + Fabric API，放入 Wurst Client 7.51.2 MC1.21.1；
2. 将本补丁的 jar 一起放入 `mods` 文件夹；
3. 进入游戏后打开 `Wurst Options` -> `Translations`，关闭 `Force English`，界面文本即切换为中文。

本补丁只覆盖语言文件与设置项文本，不触碰渲染、网络或实体逻辑，可与 Sodium、Iris 及各类附属优化 mod 共存。

## 内容范围

- 补全 `assets/wurst/translations/zh_cn.json` 至与官方英文版 321 条逐条对齐，官方已有的 197 条译文原样保留；
- 覆盖展开设置项与实体过滤器（如 Killaura 展开后的「选择攻击哪些生物」）中的硬编码英文名称与描述。

## 鸣谢

[Wurst-Imperium](https://github.com/Wurst-Imperium/Wurst7)：Wurst Client 原作者。

## 协议

GPL-3.0-or-later，与 Wurst Client 一致。
