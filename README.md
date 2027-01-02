<p align="center">
  <img src="logo.svg" alt="" width="112">
</p>

<h1 align="center">CLK – Chinese Learning Keyboard</h1>

<p align="center">
  An Android keyboard for typing Chinese with Pinyin.<br>
  It shows how to say what you type in Japanese, to review vocabulary along the way.
</p>

<p align="center">
  <b><a href="../../releases/latest">Download the latest version</a></b> · <a href="#中文说明">中文说明</a>
</p>

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="doc/images/type_dark.png"><img src="doc/images/type.png" alt="Typing with the 9-key Pinyin layout. The translation is under the first candidate." width="24%"></picture>
  <picture><source media="(prefers-color-scheme: dark)" srcset="doc/images/card_dark.png"><img src="doc/images/card.png" alt="After entering a sentence, its translation is shown with the reading." width="24%"></picture>
  <picture><source media="(prefers-color-scheme: dark)" srcset="doc/images/panel_dark.png"><img src="doc/images/panel.png" alt="The panel with all of the candidates." width="24%"></picture>
  <picture><source media="(prefers-color-scheme: dark)" srcset="doc/images/menu_dark.png"><img src="doc/images/menu.png" alt="The menu that opens when the globe key is held." width="24%"></picture>
</p>

- **Pinyin with 9 keys** (九键拼音) or with all of the letters, for simplified Chinese.
- **It learns** the words and phrases that you type and proposes them first the next time.
- **Japanese translations** of more than 50,000 words and everyday sentences. Those that start with `≈` are made with simple rules and are sometimes wrong.
- **English words** without switching: with the 9 keys, `43556` also offers *hello*.
- **Private**: everything is done on the phone. The app is not allowed to access the Internet.

## Install

<img align="right" src="doc/images/download_qr.png" alt="QR code of the latest release" width="150">

1. On your phone, download the APK from the [latest release](../../releases/latest) and open it. If you are reading this on a computer, scan the code with your phone. Android asks whether your browser is allowed to install apps.
2. Open **CLK**, tap *Enable keyboard* and then *Select keyboard*.

It works on Android 5 and later. To update, install the new version over the old one: your settings and the words that it has learned are kept.

## First steps

| To do this | Do that |
| --- | --- |
| Switch between Chinese and English | Tap 🌐. It goes back to the keyboard that you used before. |
| Choose a keyboard, emojis, the clipboard or the settings | Hold 🌐 |
| Choose which Pinyin you mean with the 9 keys | Tap it in the list on the left. Slide the list to see more. |
| See all of the candidates | Tap `∧` at the end of the candidates or drag them up |
| Enter a word in Japanese | Hold it, then swipe down |
| Enter a word in Pinyin | Hold it, then swipe up |
| Add the Japanese of what you just entered | Tap the translation above the keys |
| Delete all of the Pinyin that you are typing | Tap `一键清除`, which takes the place of Ctrl while you type |
| Type a symbol in the corner of a key | Swipe the key towards that corner |

The rest is there when you look for it: more than 90 layouts, optional keys, themes, sizes and your own layouts are in the settings.

## Build it yourself

The APKs are built by GitHub. In your copy of this repository, open the *Actions* tab and start *Make Apk CI*. [CONTRIBUTING.md](CONTRIBUTING.md) explains how to build on a computer and how to make a release.

How the input method works and where the dictionaries come from is described in [srcs/pinyin/README.md](srcs/pinyin/README.md).

## Credits

CLK is a modified version of [Unexpected Keyboard](https://github.com/Julow/Unexpected-Keyboard) by Jules Aguillon and its contributors, who made the keyboard itself: the layouts, the swipes, the themes and much more. Please report problems with CLK here and not to them.

The dictionaries are made from [rime-ice](https://github.com/iDvel/rime-ice), [libpinyin](https://github.com/libpinyin/libpinyin), [JMdict](https://www.edrdg.org/wiki/index.php/JMdict-EDICT_Dictionary_Project), [CC-CEDICT](https://cc-cedict.org/wiki/), Wiktionary, the word list of the Android keyboard and others. All of them are listed with their licenses in [srcs/pinyin/README.md](srcs/pinyin/README.md).

The code has the [same license](LICENSE) as the original, GPL-3.0.

## 中文说明

CLK 是一款安卓拼音输入法，默认使用**九键拼音**。输入中文时，候选词下方会显示对应的**日语**，打字的同时顺便复习单词。

- 支持简体中文的九键拼音和全键盘拼音。
- 会记住你输入过的词语和句子，下次优先显示。
- 收录五万多条词语和日常句子的日语翻译。带 `≈` 的翻译由简单的规则生成，有时会出错。
- 九键也能直接输入英文单词：按 `43556` 时，候选词中会出现 hello。
- 所有功能都在手机上完成，应用没有联网权限。

<img align="right" src="doc/images/download_qr.png" alt="最新版本的二维码" width="150">

**安装**：用手机扫描二维码，或打开[最新版本](../../releases/latest)，下载 APK 并安装，然后打开 **CLK**，点按“启用键盘”，再点按“选择键盘”。需要安卓 5 或更高版本。更新时直接安装新版本即可，设置和学习过的词语都会保留。

**快速上手**

| 想要 | 操作 |
| --- | --- |
| 切换中英文 | 点按 🌐，回到上一次使用的键盘 |
| 选择键盘、表情、剪贴板、设置 | 长按 🌐 |
| 用九键时选择正确的拼音 | 点按左侧列表中的拼音，上下滑动可以查看更多 |
| 查看所有候选词 | 点按候选词右侧的 `∧`，或向上拖动候选词 |
| 输入日语 | 长按候选词，然后向下滑动 |
| 输入拼音 | 长按候选词，然后向上滑动 |
| 把刚输入内容的日语也输入进去 | 点按键盘上方显示的日语翻译 |
| 清除正在输入的全部拼音 | 点按 `一键清除`，输入拼音时它显示在 Ctrl 键的位置 |
| 输入按键角落的符号 | 在按键上向那个角落滑动 |

更多布局、可选按键、主题和大小等，都可以在设置中慢慢发现。

本项目基于 [Unexpected Keyboard](https://github.com/Julow/Unexpected-Keyboard) 修改而来，使用相同的 GPL-3.0 许可证。
