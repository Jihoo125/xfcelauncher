# XFCE Launcher for Android

A functional Android HOME launcher inspired by the classic **Linux XFCE 4** desktop environment, built with **Kotlin**, **Jetpack Compose**, **Room**, **DataStore**, and Android's native system APIs.

## Screenshots

| Desktop & Panel | Whisker Menu | Thunar File Manager |
| :---: | :---: | :---: |
| ![Desktop](screenshots/01-desktop.png) | ![Whisker Menu](screenshots/02-whisker-menu.png) | ![Thunar File Manager](screenshots/03-file-manager.png) |

| XFCE Settings Manager | Clock & Calendar Popup | Window & Task Switcher |
| :---: | :---: | :---: |
| ![XFCE Settings](screenshots/04-settings.png) | ![Calendar Popup](screenshots/05-calendar-popup.png) | ![Task Switcher](screenshots/06-task-switcher.png) |

## Features

- **Authentic XFCE 4 Desktop Environment**
  - Desktop icons (`Home`, `Applications`, `File Manager`, `Downloads`, `Settings`, plus custom app, web URL, and folder shortcuts)
  - Drag-and-drop positioning with persistent grid snapping (stored in Room)
  - Icon selection and long-press context menus (right-click equivalent) for icons and desktop background
  - Built-in XFCE procedural wallpapers, solid colors, custom device images, and Android system/live wallpaper passthrough
- **Customizable Multi-Panel System**
  - Top, Bottom, Left, and Right panel placement (horizontal & vertical orientations)
  - Multiple simultaneous panels, adjustable size, auto-hide mode, transparency, custom background colors, and reorderable/toggleable widgets
  - Applications Menu button, Quick Launchers, Window Buttons / Taskbar, Notifications, Wi-Fi, Battery, Volume Mixer popup, and Clock with interactive Month Calendar popup
- **Whisker Menu Application Launcher**
  - Real-time search, Favorites, Recently Used, All Applications, and classic Linux categories (`Accessories`, `Development`, `Education`, `Games`, `Graphics`, `Internet`, `Multimedia`, `Office`, `Settings`, `System`)
  - Alphabetical sorting, efficient `LruCache` icon caching, and long-press app actions (Favorite, Add to Desktop, Pin to Panel, Split-Screen Launch, App Info, Uninstall)
- **Desktop Task Switcher**
  - Manages open XFCE desktop windows (focus/minimize/close) and recently used Android applications (via local launch history + optional Android `UsageStatsManager` permission)
  - Supports adjacent split-screen launches on multi-window Android devices
- **Thunar-Inspired File Manager**
  - Places sidebar, breadcrumb navigation, List and Grid view modes
  - Storage Access Framework (SAF) folder mounting with persisted permissions, file open via system Intent, create folder, copy/paste, rename, delete, and file properties
- **XFCE Settings Manager**
  - **Appearance**: GTK-inspired themes (`Greybird Light/Dark`, `Adwaita Light/Dark`, `XFCE Classic`, `XFCE Dusk`), accent colors, icon themes, wallpapers, transparency
  - **Desktop**: icon size, grid spacing, labels, grid snapping, default shortcuts
  - **Panel**: multi-panel management, orientation, auto-hide, colors, widget ordering
  - **Behavior**: Android `RoleManager` (`ROLE_HOME`) default launcher setup, default apps, desktop gestures, Whisker Menu behavior, status bar visibility

## Requirements & Tech Stack

- **Android 10+ (API 29–35)**
- **Kotlin 2.0**, **Jetpack Compose**, **Room (KSP)**, **DataStore Preferences**, **DocumentFile (SAF)**

## Building

```bash
./gradlew assembleRelease
```

APK output is generated in `app/build/outputs/apk/release/`.
