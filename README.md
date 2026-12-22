<div align="center">

# ⚒️ TrimForge `v3.0.0`
### **The Ultimate Interactive Armor Trim Workshop for Minecraft**
### **کارگاه پیشرفته و تعاملی آرمور تریم برای سرورهای ماینکرفت**

[![Version](https://img.shields.io/badge/Version-3.0.0-ffaa00?style=for-the-badge)](https://github.com/alilegend608/trimforge)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21+-brightgreen?style=for-the-badge&logo=minecraft)](https://www.spigotmc.org/)
[![Java](https://img.shields.io/badge/Java-21+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Platform](https://img.shields.io/badge/Platform-Spigot%20%7C%20Paper%20%7C%20Purpur-00ADD8?style=for-the-badge)](https://papermc.io/)
[![Powered By](https://img.shields.io/badge/Powered%20By-zArthxz-gold?style=for-the-badge)](#credits)

<br>

### 🌐 Select Language / انتخاب زبان
### [**🇬🇧 English Documentation**](#english) &nbsp;•&nbsp; [**🇮🇷 راهنمای فارسی**](#persian)

</div>

---

<a id="english"></a>

## 🇬🇧 English Documentation

**TrimForge** replaces the tedious vanilla smithing table workflow with a sleek, customizable, and dupe-safe **54-slot GUI Workshop** where players can preview and forge trimmed armor effortlessly.

### ✨ Features

- 🎨 **Live Trim Preview** — Instantly preview the exact trimmed armor result before crafting.
- 🛡️ **Anti-Dupe & Item Safety** — Strict slot validation blocks invalid items, hotbar swaps, and shift-click exploits. Unclaimed inputs are automatically returned on GUI close (or safely dropped at the player's feet if their inventory is full).
- ♻️ **Flexible Item Consumption** — Choose whether Smithing Templates and Trim Materials are consumed on craft or kept reusable!
- ⚡ **NPC & Console Ready** — Open the workshop directly for any player using `/trim open <player>` (perfect for Citizens NPCs, DeluxeMenus, or lobby setups).
- 🔊 **Custom Sound Effects** — Fully configurable sounds, volume, and pitch for opening, crafting, clearing, and errors.
- ⏱️ **Built-in Cooldowns** — Optional per-player crafting cooldown to prevent spam.
- 🔧 **100% Configurable** — Customize GUI title, filler glass panes, slot positions, messages, and footer branding with live `/trim reload`.

---

### 🖥️ Workshop GUI Layout

TrimForge features a clean, symmetrical `9x6` chest interface out of the box:

```text
┌────┬────┬────┬────┬────┬────┬────┬────┬────┐
│ ░░ │ ░░ │ ░░ │ ░░ │ ░░ │ ░░ │ ░░ │ ░░ │ ░░ │  Row 1
├────┼────┼────┼────┼────┼────┼────┼────┼────┤
│ ░░ │ ░░ │ ①  │ ░░ │ ②  │ ░░ │ ③  │ ░░ │ ░░ │  Row 2  (Guide Icons)
├────┼────┼────┼────┼────┼────┼────┼────┼────┤
│ ░░ │ ░░ │ 🛡️ │ ░░ │ 📜 │ ░░ │ 💎 │ ░░ │ ░░ │  Row 3  (Input Slots: 20, 22, 24)
├────┼────┼────┼────┼────┼────┼────┼────┼────┤
│ ░░ │ ░░ │ ░░ │ ░░ │ ⚒️ │ ░░ │ ░░ │ ░░ │ ░░ │  Row 4  (Forge Info: 31)
├────┼────┼────┼────┼────┼────┼────┼────┼────┤
│ ░░ │ ░░ │ ░░ │ ░░ │ ✨ │ ░░ │ ░░ │ ░░ │ ░░ │  Row 5  (Live Result Preview: 40)
├────┼────┼────┼────┼────┼────┼────┼────┼────┤
│ ░░ │ ░░ │ ░░ │ ░░ │ 🪣 │ ░░ │ 📄 │ ░░ │ 🚪 │  Row 6  (Clear: 49 | Credit: 51 | Close: 53)
└────┴────┴────┴────┴────┴────┴────┴────┴────┘
```

| Symbol | Slot | Function |
| :---: | :---: | :--- |
| 🛡️ | `20` | **Armor Slot** — Accepts any Helmet, Chestplate, Leggings, or Boots |
| 📜 | `22` | **Template Slot** — Accepts any vanilla Armor Trim Smithing Template |
| 💎 | `24` | **Material Slot** — Accepts Quartz, Iron, Netherite, Redstone, Copper, Gold, Emerald, Diamond, Lapis, or Amethyst |
| ✨ | `40` | **Result Slot** — Displays live preview; click to forge |
| 🪣 | `49` | **Clear Inputs** — Safely returns all input items to your inventory |
| 📄 | `51` | **Footer Badge** — Workshop info (`Powered By zArthxz`) |
| 🚪 | `53` | **Close Button** — Closes the workshop and returns remaining items |

---

### 📜 Commands & Permissions

**Main Command:** `/trim` *(Alias: `/trimforge`)*

| Command | Description | Permission | Default |
| :--- | :--- | :--- | :---: |
| `/trim` | Opens the TrimForge armor workshop | `trimforge.use` | `true` |
| `/trim help` | Displays the help menu and available subcommands | — | `true` |
| `/trim version` | Shows plugin version and author credits | — | `true` |
| `/trim reload` | Reloads `config/config.yml` without restarting | `trimforge.reload` / `trimforge.admin` | `op` |
| `/trim open <player>` | Opens the workshop GUI for another online player | `trimforge.open.other` / `trimforge.admin` | `op` |

---

### ⚙️ Configuration

Configuration is located at `plugins/TrimForge/config/config.yml` and can be reloaded anytime via `/trim reload`.

<details>
<summary><b>📂 Click to view default <code>config.yml</code></b></summary>

```yaml
gui:
  title: "&8✦ &6&lTRIMFORGE &8✦"
  fill-material: "GRAY_STAINED_GLASS_PANE"
  armor-slot: 20
  template-slot: 22
  material-slot: 24
  result-slot: 40
  clear-slot: 49
  close-slot: 53
  footer-slot: 51
  footer-item: "PAPER"
  footer-name: "&8Powered By &6zArthxz"
  footer-lore:
    - "&7Premium Armor Trim Workshop"
    - "&8Version 3.0.0"

settings:
  consume-items: true
  consume-template: true
  consume-material: true
  play-sounds: true
  require-permission: true
  allow-stack-craft: true
  max-stack-craft: 16
  cooldown-seconds: 0
  return-items-on-close: true
  debug: false

sounds:
  open: "BLOCK_ENDER_CHEST_OPEN"
  craft: "BLOCK_SMITHING_TABLE_USE"
  error: "ENTITY_VILLAGER_NO"
  clear: "BLOCK_CHEST_CLOSE"
  volume: 0.7
  pitch: 1.15

messages:
  prefix: "&8[&6TrimForge&8] &r"
  no-permission: "&cYou don't have permission to do that."
  players-only: "&cThis command can only be used in-game."
  inventory-full: "&cYour inventory is full. Make some space first."
  invalid-inputs: "&cAdd armor, a trim template and a trim material."
  crafted: "&aTrim applied successfully!"
  crafted-multiple: "&aTrim applied successfully! Crafted &e{amount} &aarmors!"
  items-returned: "&aYour input items have been returned."
  config-reloaded: "&aConfiguration reloaded successfully."
  help: "&7Use &e/trim &7to open the workshop or &e/trim reload &7to reload settings."
  version: "&8TrimForge &e{version} &8| Powered By &6&lzArthxz"
  cooldown: "&cPlease wait &e{seconds}s &cbefore crafting again."
  player-not-found: "&cPlayer &e{player} &cnot found."
  usage: "&cUsage: &e/trim open <player>"
  opened-for-player: "&aWorkshop opened for &e{player}&a."
```

</details>

---

### 🚀 Installation & Building

1. Make sure your server runs **Spigot, Paper, or Purpur 1.21+** on **Java 21+**.
2. Drop **`TrimForge-3.0.0.jar`** into your `plugins/` folder.
3. *(If upgrading from v2.x)* Delete your old `plugins/TrimForge/` folder so the new `v3.0.0` config generates cleanly.
4. Restart your server and run `/trim`!

**Build from source:**
```bash
git clone https://github.com/alilegend608/trimforge.git
cd trimforge
mvn clean package
```

---
---

<a id="persian"></a>

<div dir="rtl">

## 🇮🇷 راهنمای فارسی

پلاگین **TrimForge** یک کارگاه گرافیکی (GUI) ۵۴ اسلاته، مدرن، زیبا و کاملاً ایمن را جایگزین میز اسمیتینگ معمولی ماینکرفت می‌کند تا پلیرها بتوانند به راحتی **Armor Trim** مورد نظرشان را به صورت زنده پیش‌نمایش ببینند و روی زره خود اعمال کنند.

### ✨ ویژگی‌های کلیدی

- 🎨 **پیش‌نمایش زنده (Live Preview):** به محض قرار دادن آیتم‌ها، خروجی نهایی زره تریم‌شده قبل از ساخت نمایش داده می‌شود.
- 🛡️ **ضد باگ و ضد دوپ (Anti-Dupe):** بررسی دقیق اسلات‌ها از گذاشتن آیتم‌های اشتباه، جابه‌جایی با کلیدهای Hotbar و باگ‌های Shift-Click جلوگیری می‌کند. هنگام بستن منو هم تمام آیتم‌های باقی‌مانده به اینونتوری پلیر برگردانده می‌شوند (و در صورت پر بودن اینونتوری، امن زیر پای پلیر دراپ می‌شوند).
- ♻️ **مدیریت دلخواه مصرف آیتم‌ها:** از داخل کانفیگ می‌توانید مشخص کنید که Template یا Material موقع ساخت مصرف شوند یا دائمی و قابل استفاده مجدد باقی بمانند!
- ⚡ **سازگار با NPC و منوها:** با دستور `/trim open <player>` می‌توانید منوی کارگاه را از طریق کنسول، پلاگین Citizens یا DeluxeMenus برای هر پلیری باز کنید.
- 🔊 **افکت‌های صوتی قابل تنظیم:** صدای باز شدن منو، ساخت تریم، خطا و پاک‌سازی اسلات‌ها به همراه Pitch و Volume کاملاً قابل شخصی‌سازی هستند.
- ⏱️ **سیستم Cooldown داخلی:** امکان تعیین وقفه زمانی بین هر ساخت برای جلوگیری از اسپم.
- 🔧 **شخصی‌سازی ۱۰۰٪ با Reload آنی:** عنوان منو، شیشه‌های پس‌زمینه، جایگاه اسلات‌ها و تمامی پیام‌ها از طریق `config.yml` قابل تغییر بوده و با `/trim reload` بدون نیاز به ری‌استارت اعمال می‌شوند.

---

### 🖥️ بخش‌های منوی کارگاه

| نماد | شماره اسلات | کاربرد |
| :---: | :---: | :--- |
| 🛡️ | `20` | **اسلات زره (Armor):** قرار دادن کلاه، زره سینه، شلوار یا کفش |
| 📜 | `22` | **اسلات الگو (Template):** قرار دادن انواع Smithing Template های تریم وانیلا |
| 💎 | `24` | **اسلات متریال (Material):** قرار دادن کوارتز، آهن، ندرایت، رداستون، مس، طلا، امرالد، دایمند، لاپیس یا آمتیست |
| ✨ | `40` | **اسلات نتیجه (Result):** نمایش پیش‌نمایش زنده زره؛ با کلیک روی آن تریم ساخته می‌شود |
| 🪣 | `49` | **پاک‌سازی ورودی‌ها:** بازگرداندن ایمن تمام آیتم‌های داخل اسلات‌ها به اینونتوری |
| 📄 | `51` | **نشان کارگاه:** نمایش اطلاعات پلاگین (`Powered By zArthxz`) |
| 🚪 | `53` | **دکمه خروج:** بستن منوی کارگاه و بازگرداندن خودکار آیتم‌ها |

---

### 📜 دستورات و دسترسی‌ها (Commands & Permissions)

**دستور اصلی:** `/trim` *(نام مستعار: `/trimforge`)*

| دستور | توضیحات | پرمیشن (Permission) | پیش‌فرض |
| :--- | :--- | :--- | :---: |
| `/trim` | باز کردن منوی کارگاه TrimForge | `trimforge.use` | همه پلیرها |
| `/trim help` | نمایش راهنمای دستورات پلاگین | — | همه پلیرها |
| `/trim version` | نمایش نسخه پلاگین و سازنده | — | همه پلیرها |
| `/trim reload` | بارگذاری مجدد فایل `config.yml` بدون ری‌استارت | `trimforge.reload` یا `trimforge.admin` | `OP` |
| `/trim open <player>` | باز کردن منوی کارگاه برای یک پلیر دیگر | `trimforge.open.other` یا `trimforge.admin` | `OP` |

---

### 🚀 آموزش نصب و راه‌اندازی

۱. مطمئن شوید سرور شما روی **Spigot، Paper یا Purpur نسخه 1.21+** و **Java 21+** اجرا می‌شود.  
۲. فایل **`TrimForge-3.0.0.jar`** را داخل پوشه `plugins` سرور قرار دهید.  
۳. *(در صورت آپدیت از نسخه ۲)* پوشه قدیمی `plugins/TrimForge` را حذف کنید تا کانفیگ جدید نسخه `3.0.0` به درستی ساخته شود.  
۴. سرور را ری‌استارت کنید و در بازی دستور `/trim` را بزنید!

---

### 🛠️ کامپایل از سورس (Build)

پیش‌نیازها: نصب بودن **JDK 21+** و **Apache Maven**.

</div>

<div dir="ltr">

```bash
git clone https://github.com/alilegend608/trimforge.git
cd trimforge
mvn clean package
```

</div>

<div dir="rtl">

فایل نهایی پلاگین در مسیر `target/TrimForge-3.0.0.jar` ساخته خواهد شد.

</div>

---

<a id="credits"></a>

<div align="center">

## 🏆 Credits / سازنده

Developed & Maintained with ❤️  
### **⚡ Powered By `zArthxz`**

</div>
