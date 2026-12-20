<div align="center">

# 🪄 Spell Tracker

**Android app for tracking D&D 5e spell slots per PHB rules**

[![Release](https://img.shields.io/github/v/release/SiberianFoboZ/spell-tracker-dnd?style=flat-square&logo=github&color=7c3aed)](https://github.com/SiberianFoboZ/spell-tracker-dnd/releases/latest)
[![License](https://img.shields.io/badge/license-MIT-22c55e?style=flat-square)](LICENSE)
[![Android](https://img.shields.io/badge/Android-7.0--16-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.10-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)

</div>

---

## What is this

**Spell Tracker** is a minimalist helper for D&D 5e casters: it shows the current
state of spell slots, pact magic, arcanums, hit points, and Hit Dice on a single
screen. No accounts, no analytics, no internet — only local data that survives
app restarts.

Current development version **v2.12.0** brings quick level selection,
a live result count and removable spellbook filters.
Russian + English UI with an in-app language switcher.

### ✨ Features at a glance

- **Spell slots**: PHB tables for monoclass + multiclass, with the Pact Magic
  split into its own row, arcanums (VI–IX) restoring only on long rest.
- **Custom slots** (added in v2.4.0): generic tracker for Breath, Rage, Lay on
  Hands, Channel Divinity, etc. — pick die type, total, rest cycle.
- **Hit points & Hit Dice** (v2.8.0): open the Health tab. Tracks current/max HP, temporary HP, and a manual
  Hit Dice pool (d6/d8/d10/d12) — independent of class, works for any
  martial character too. PHB-faithful heal formula:
  `heal = sum(rolls) + CON × count` (each die rolled separately).
  Long rest restores `current = max`, temp = 0, and **all** Hit Dice
  (`spent = 0`, by design — the user can still switch to PHB-strict
  `ceil(total/2)` in a future build).
  PRNG: Xoroshiro128+ (period 2^128−1) for unbiased dice rolls.
- **Navigation** (v2.9.0) lets you tap or swipe between Resources,
  Health and Spellbook. Tap the character name to switch characters
  or the gear to open settings on any tab.
- **Multi-character** support with per-character state (v2.2.0).
- **Filterable spellbook** of 487 PHB/UA/spell-book entries with multi-axis
  filter (class, level, school, source, ritual, concentration, components,
  saving throw).
- **In-app language switcher**: Russian + English, persisted via per-app
  locale config (Android 13+) or `LocaleStorage` SharedPreferences fallback.

---

## 🆕 What's new in v2.12.0

- В книге выберите «Все» или «Подготовленные» и уровень от 0 до 9. Повторное нажатие на уровень снимает ограничение. Счётчики обеих вкладок учитывают поиск и фильтры.
- Откройте фильтры кнопкой справа от поиска. Выберите классы вручную или нажмите «Классы персонажа». Доступные подклассы сгруппированы по выбранным классам, внутри списка есть поиск.
- Кнопка «Готово» возвращает к черновику. «Показать» применяет его. Закрытие панели отменяет правки. Сброс в категории очищает только её, общий сброс сохраняет поисковый запрос и режим показа.
- Снимайте условия крестиком на метке. Для компонентов требуются все отмеченные свойства, для спасбросков достаточно одного из выбранных.
- Выбор подкласса учитывает и его заклинания вне базового списка класса. При снятии класса несовместимые подклассы удаляются из фильтра.

## 🆕 What's new in v2.11.0

- Цвет шкалы показывает тип ресурса. Золотой обозначает обычные ячейки, сиреневый — магию договора, голубой — арканумы, мятный — другие ресурсы.
- Шкалы плавно реагируют на изменения. При 25% хитов и ниже появляется предупреждение. Кнопки урона и лечения остаются на месте, когда временные хиты заканчиваются.
- В книге выделены подготовленные заклинания. Крестик очищает строку поиска, сохраняя остальные фильтры.
- Лёгкий тактильный отклик при изменении ресурсов, хитов и подготовки заклинаний зависит от устройства и системных настроек.

## 🆕 What's new in v2.10.0

- Счётчики показывают остаток. Нажатие на шкалу тратит единицу, стрелка возвращает одну.
- Нажмите на верхнюю карточку ресурсов, чтобы настроить классы. Уровни сохраняются после нажатия «Применить».
- На вкладке здоровья можно сразу отметить урон или лечение на 1 или 5 хитов. Урон сначала расходует временные хиты. Ручное редактирование задаёт точные значения.

## 🆕 What's new in v2.9.0

- Вкладки «Ресурсы», «Здоровье» и «Книга» переключаются нажатием или свайпом без зацикливания.
- «Назад» из карточки возвращает к списку заклинаний. Из «Книги» и «Здоровья» можно сразу вернуться к ресурсам.
- Нажмите имя в верхней панели, чтобы сменить персонажа. Карандаш открывает редактирование персонажа или ресурса.
- «Отдых» доступен на вкладках ресурсов и здоровья. Короткий отдых можно провести с расходом костей хитов или без него. Длинный отдых требует подтверждения.

## 🆕 What's new in v2.8.0

### ❤️ Отдельный экран HP / Hit Dice
- **Текущие / максимальные / временные хиты** — отдельная секция,
  не привязанная к caster-классам (полезно для воинов, варваров,
  плутов, плутов-аркановых и т.п.).
- **Hit Dice** — ручной пул `d6/d8/d10/d12` × `total`, `spent`,
  `CON modifier`. Свой кубик для каждого персонажа, не вычисляется
  из классов (намеренно: игрок сам контролирует starting HP).
- **Формула хилинга PHB**: `heal = sum(rolls) + CON × count`,
  минимум `count` HP. Heal клампится в `0..maxHp - currentHp`.
- **Каждый кубик бросается отдельно** (по PHB) — кнопка «Бросить»
  в диалоге выдаёт список бросков, например «3, 5, 7 → 15 + CON × 3 = +21».
- **PRNG**: `util/Xoroshiro128Plus.kt` (public domain, период 2^128−1,
  unbiased rejection sampling). Заменил `java.util.Random`, который
  давал субъективно «статичные» средние при коротких сериях.

### 🎨 Дизайн
- Экран Хитов в **едином стиле с HomeScreen**: радиальный градиент,
  скругления 12.dp (как строки ячеек заклинаний), системный Snackbar
  без ручного override, topbar на `BgDark` без контрастного прямоугольника.
- Кнопка «Потратить» удалена из карточки Hit Dice — единственная
  точка входа для траты кубиков это «Короткий отдых» в нижнем баре
  (точный клон `RestButtonsBar` из Home).

### 🧭 Навигация
- Карусельный свайп: `Home ↔ HP ↔ Characters ↔ Home` (зациклено).
  Settings вынесен из карусели — открывается только шестерёнкой.
- `Modifier.swipeableNavigation(...)` в `ui/common/HorizontalSwipeHandler.kt` —
  общий хендлер для всех экранов, совместим с вертикальной прокруткой
  (Compose автоматически отменяет горизонтальный жест при вертикальном драге).

---

## 🆕 What's new in v2.7.0

### 🎯 Корректный расчёт ячеек для монокласса
- **Критический баг исправлен**: раньше приложение использовало единую мультиклассовую таблицу для всех случаев. Из-за этого **Паладин 5** показывал `3 L1 / 0 L2` вместо правильных `4 L1 / 2 L2` по PHB. Та же ошибка затрагивала Следопыта, Изобретателя, Eldritch Knight и Arcane Trickster.
- Новая логика `SlotTables.detectMode()` различает три режима:
  - **Монокласс** (1 активный кастер) → индивидуальная PHB-таблица класса
  - **Мультикласс** (2+ кастеров) → общая мультиклассовая таблица по `computeCasterLevel()`
  - **None** (только Варлок или ничего) → обычные ячейки пустые
- **Колдун (Warlock)** всегда считается отдельно — пакт-магия через `WARLOCK_SLOTS` не входит в multiclass-формулу (как в PHB).
- Примеры (PHB-таблицы, взяты из `spells_data/`):
  - Паладин 5 (монокласс) → **4 L1, 2 L2**
  - Паладин 3 / Жрец 2 (мультикласс, CL=3) → **4 L1, 2 L2**
  - Паладин 5 / EK 5 (мультикласс, CL=3) → **4 L1, 2 L2**
  - Wizard 5 (монокласс) → **4 L1, 3 L2, 2 L3**
  - EK 3 (монокласс) → **2 L1**
  - Artificer 5 (монокласс, Tasha) → **4 L1, 2 L2**

### 📐 Смена формулы для 1/3 кастеров
- **1/3 кастеры** (`fighter_mystic` = Eldritch Knight, `rogue_mystic` = Arcane Trickster) теперь используют **PHB-стандарт ⌊lvl/3⌋** (round down) вместо проектного house rule `(lvl+2)/3` (ceil). Это влияет на итоговый CL в мультиклассе: например, `Paladin 5 + EK 5` даёт CL=3 (а не 4). Все таблицы в `SlotTables` уже используют PHB-floor, так что поведение стало консистентным.

### 🏷️ Индикатор режима в HomeScreen
- Под большой золотой цифрой «УРОВЕНЬ ЗАКЛИНАТЕЛЯ» теперь показывается подпись:
  - `Монокласс · Паладин` (или другой класс) — для 1 кастера
  - `Мультикласс` — для 2+ кастеров
  - `Нет заклинателя` — для пустого набора или только Варлока
- **Семантика большой цифры** теперь зависит от режима:
  - Монокласс: показывает **фактический уровень класса** (Паладин 5 → 5, не 2)
  - Мультикласс: показывает **CL по формуле** (как раньше)
  - None: показывает 0
- Локализация: подпись «Монокласс · {класс}» переведена на английский как `Single class · {class}`.

### 🧪 36 unit-тестов для таблиц ячеек
- Новый `app/src/test/.../SlotTablesTest.kt` — JUnit-тесты без Robolectric (чистая логика в `SlotTables` не зависит от Android).
- Покрыты:
  - Все 5 тест-кейсов из задачи (Паладин 5, П3/Ж2, П5/EK5, Варлок 5, Ж3/В5)
  - `detectMode` для всех комбинаций (None / Monoclass / Multiclass)
  - `computeCasterLevel` для full / half / third casters + граничные случаи (clamps 0..20)
  - `getSlotTotal` для всех ключевых уровней 1, 5, 11, 17, 20
  - Регрессия 1/3 формулы (floor vs старый ceil)
  - Граничные случаи: spellLevel 0, spellLevel out of range, unknown classId

### 🔧 Технические детали
- **`SlotTables.kt`** — новый `internal object` с 5 таблицами (`MULTICLASS_SLOTS`, `FULL_CASTER_SLOTS`, `ARTIFICER_SLOTS`, `HALF_CASTER_SLOTS`, `THIRD_CASTER_SLOTS`) + реестр `MONOCLASS_TABLES` + чистые функции `detectMode` / `computeCasterLevel` / `getSlotTotal`. Замена простыней `intArrayOf(...)` в `SpellStorage.Companion` — таблицы теперь живут рядом с логикой, которая их использует.
- **`SpellStorage.kt`** — `computeCasterLevel()` и `getSlotTotal()` теперь делегируют в `SlotTables`. Старый `SLOT_TABLE` (который был мультиклассовой таблицей, притворявшейся универсальной) удалён. Нетто: −26 строк, логика стала явной.
- **Миграция существующих персонажей** бесплатна: `applySlotTable()` уже клампит `used` к новому `total` (для Паладина 5: `used=3, total=3` → стало `total=4`, лишних `used` нет).

---

## 🆕 What's new in v2.6.1

### 🌐 Полный перевод интерфейса на русский и английский
- `res/values/strings.xml` (русский) и `res/values-en/strings.xml` (английский) — полностью синхронизированы (~200 ключей: home, spells, detail, characters, custom_slot, rest, arcanum, classes, schools, sources, saving throws, components, tri-state, language switcher, settings).
- **Локализованные классы** D&D 5e (`class_bard`/`class_wizard`/...), **школы магии** (`school_ABJURATION`/...), **книги-источники** (`source_PHB_tooltip`/...), **спасброски** (`saving_throw_STR`/...) — все через `@StringRes` ресурсы.
- **In-app переключатель языка** в `SettingsScreen` (шестерёнка в Home TopAppBar): два radio-пункта «Русский» / «English». Выбор записывается в `LocaleStorage` (SharedPreferences) и применяется через `Activity.recreate()`.
- **API 33+ per-app locale**: `res/xml/locale_config.xml` объявляет ru + en, `AndroidManifest` ссылается через `android:localeConfig`. На Android 13+ язык также виден в системных Settings → Apps → Spell Tracker → Language.
- Миграция v22 создаёт персонажа с пустым именем — UI подставляет локализованный `R.string.characters_default_name` («Без имени» / «Unnamed»).

### 🔧 Технические детали
- `LocaleStorage.kt` — собственный SharedPreferences-источник истины для per-app locale, потому что `AppCompatDelegate.sContext == null` на `ComponentActivity` (Compose-only проект), и AppCompatDelegate-методы тихо деградируют.
- `ClassNames.kt` — централизованная карта `class_id → @StringRes Int` для имён классов. Хранится отдельно от data-слоя, чтобы `Classes.kt` оставался без зависимости от Android-ресурсов.
- `attachBaseContext` в `MainActivity` применяет локаль через `createConfigurationContext` **до** загрузки ресурсов — никакого flash при первом запуске, никакого recreate-цикла.

## 🆕 What's new in v2.5.0

### 👥 Multi-character support
- **Tap the character name** on any tab to open the character list. Switching preserves the **full state** of every character: classes, slots (regular / pact / arcanum), custom slots, prepared spells.
- **Long-press** a character row → an edit dialog: name (text persists across reopens) + delete. Auto-focus and keyboard appear the moment the dialog opens.
- Each character's data is stored as a separate blob in `SharedPreferences`. On first launch, the existing state migrates into "Character 1".

### 🔮 Dynamic slots (Stage 21)
- `total 1..5` → **1 row** of regular slots (48dp)
- `total 6..10` → **2 rows** of reduced slots (38dp, ≈80%)
- `total 11..20` → **numeric range** `remaining / total` (counter subtracts, doesn't add up)
- `CustomSlot.total` raised from 10 to **20**
- New die type `★` for **ultimate abilities** without a numeric volume

### 🔐 Release APK signing
- Personal `keystore` (RSA 2048, 10000-day validity) replaces the debug key — no more "signed with debug key" warning on install.
- **GitHub Actions** on `push` of a `v*` tag decodes the keystore from Secrets, signs the APK, verifies the signature with `apksigner`, and attaches the artefact to the GitHub Release.

### 🎬 Smooth transitions
- All screens now switch with a **slide + fade** animation (300ms) — no more abrupt jumps.

---

## ✨ Features

### 📚 Classes
- **9 D&D 5e classes** (PHB + XGE): Bard, Cleric, Druid, Paladin, Ranger, Sorcerer, Warlock, Wizard, Artificer
- **Multiclass**: add any number of classes, each with their own level
- The slot count is computed **automatically** from class and level (no manual entry like "I have 3 first-level")

### 🔮 Spell slots
- **9 spell levels** for each caster
- Tap a bar to spend one slot. Tap its arrow to restore one. Counts show remaining slots.
- Use **Rest** to choose a short or long rest.

### 🟣 Pact magic (separate block)
- For **Warlock** only
- Restored on **short rest** (per PHB)
- Tracked separately from regular slots

### 🟡 Arcanums (separate block)
- **Level VI–IX** spells for Warlock
- Unlocks at **Warlock level 11/13/15/17** → 1/2/3/4 arcanums
- Restored **only on long rest** (per PHB)
- The whole block is hidden when Warlock is not selected

### 📖 Spell catalog
- Built-in **spell database** in Room (local, offline)
- **Spells** screen with filters by level, school, class
- **SpellDetail** screen with full description, components, duration

### 💾 Persistence
- Classes, levels, and used slots **persist** across sessions
- Data — local only (SharedPreferences for state, Room for the spell database)
- No tracking, no analytics, no ads

---

ASCII schematic of the home screen for a Wizard 9 + Warlock 5 multiclass:

```
┌─────────────────────────────────────────┐
│ Aria ▾                         Settings │
├─────────────────────────────────────────┤
│ Wizard 9 · Warlock 5                    │
├─────────────────────────────────────────┤
│ PACT MAGIC                       Warlock │  ← (if warlockLevel > 0)
│   V  ▮▮▮▮▮  (2/2)                       │
├─────────────────────────────────────────┤
│ SPELL SLOTS                             │
│   I    ▮▮▮▮ (4/4)   IV  ▮▮▮  (3/3)      │
│   II   ▮▮▮  (3/3)   V   ▮▮   (2/2)      │
│   III  ▮▮   (2/2)                      │
├─────────────────────────────────────────┤
│ ARCANUMS                                │  ← (if warlockLevel ≥ 11)
│   VI  ▮ (1/1)    VII ▮ (1/1)            │
│   VIII▮ (1/1)    IX  ▮ (1/1)            │
├─────────────────────────────────────────┤
│                 [ Rest ]                │
│ Resources       Health        Spellbook │
└─────────────────────────────────────────┘
```

---

## 🏗 Stack

| Layer | Technology |
|-------|-----------|
| Language | **Kotlin 2.0.21** |
| UI | **Jetpack Compose** (BOM 2024.10.01) + **Material 3** |
| State | **Lifecycle 2.8.7** + `StateFlow` / `SharedFlow` |
| Navigation | **Navigation Compose 2.8.4** |
| Local DB | **Room 2.6.1** (spell catalog) + **SharedPreferences** (state) |
| Build | **AGP 9.1.1** + Gradle + KSP |
| Min SDK | **24** (Android 7.0) |
| Target SDK | **36** (Android 16) |
| Java | **17** |

**No third-party dependencies beyond AndroidX / Compose / Room.** Single-Activity + Compose Navigation + MVVM.

---

## 🏛 Project structure

```
app/src/main/java/com/example/spelltracker/
├── MainActivity.kt              # Single-Activity host (Compose)
├── data/
│   ├── Classes.kt               # Definitions of 9 classes
│   ├── ClassFilter.kt           # Class-filtering logic
│   ├── Spell.kt                 # Spell model
│   ├── SpellDao.kt              # Room DAO
│   ├── SpellDatabase.kt         # Room @Database
│   ├── SpellParser.kt           # Raw-data parser
│   ├── SpellRepository.kt       # Spell repository
│   └── SpellStorage.kt          # SharedPreferences + StateFlow
├── ui/
│   ├── detail/                  # Spell details screen
│   ├── home/                    # Home screen (slots, pact, arcanums)
│   │   ├── HomeScreen.kt        # 3 sections: Pact → Slots → Arcanums
│   │   └── HomeViewModel.kt     # HomeState + HomeEvent (Flow + Combine)
│   ├── nav/AppNavigation.kt     # Compose Navigation graph
│   ├── spells/                  # Spell list screen
│   └── theme/                   # Color, Theme, Type (Material 3)
└── res/values/strings.xml       # All UI strings (i18n-ready)
```

**Key patterns:**

- **MVVM** — `HomeViewModel` combines `StateFlow` via `combine(...)` → `HomeState` → `HomeScreen`
- **Conditional rendering** — sections like `if (warlockLevel == 0) return` render only when there's data
- **Single source of truth** — `SpellStorage` holds state in SharedPreferences and replicates it in `StateFlow` for reactive UI
- **Reactive UX** — `animateColorAsState`, `animateDpAsState`, haptic feedback on tap

---

## 🔨 Build

### Requirements
- **JDK 17**
- **Android SDK** with platform `android-36` and build-tools compatible with AGP 9.1.1
- Internet access for the first dependency download (Gradle)

### Commands

```bash
# Clone
git clone https://github.com/SiberianFoboZ/spell-tracker-dnd.git
cd spell-tracker-dnd

# Build release APK
./gradlew assembleRelease
# → app/build/outputs/apk/release/spell-tracker-v2.12.0.apk
```

Windows (PowerShell):

```powershell
.\gradlew.bat assembleRelease
```

### Install on a device

```bash
adb install -r app/build/outputs/apk/release/spell-tracker-v2.12.0.apk
```

### Release APK signing (Stage 23)

The release APK is signed with a **personal keystore** (`keystore/spell-tracker-release.jks`)
rather than the debug key, so users no longer see the "signed with debug key" /
"installed from unknown source" warning.

If `keystore.properties` is missing, the build falls back to the debug keystore
(for backward compatibility).

`keystore/spell-tracker-release.jks` and `keystore.properties` are listed in `.gitignore`
— real passwords must **never** reach the repository. For collaboration, transmit
`keystore.properties` (and the keystore itself when needed) **separately from the code**
over a secure channel, or use `keystore.properties.example` as the template for your
own generation.

**Manual generation** (when you need your own alias / password / DN):

```powershell
keytool -genkeypair -v `
    -keystore keystore\spell-tracker-release.jks `
    -alias spell-tracker `
    -keyalg RSA -keysize 2048 -validity 10000 `
    -storepass YOUR_STORE_PASSWORD `
    -keypass YOUR_KEY_PASSWORD `
    -dname "CN=Spell Tracker, OU=Personal, O=vk241, C=RU"
```

For CI to sign a Release APK, the keystore and `keystore.properties` are encoded as
base64 and stored as GitHub Actions repository secrets
(`KEYSTORE_BASE64`, `KEYSTORE_PROPERTIES_BASE64`). The CI workflow
`.github/workflows/release.yml` decodes them on tag push and signs the APK
automatically.

> ⚠️  If a device already has an APK signed with a different key (e.g. an old
> debug APK), updating on top of it **won't work** due to mismatched signatures.
> Uninstall the old version first (`adb uninstall com.example.spelltracker` or
> manually in Settings).

---

## 📜 Release history

| Version | What's new | Date |
|---------|-----------|------|
| **v2.12.0** | Быстрые фильтры книги, счётчик совпадений, выбор классов персонажа, поиск подклассов и редактируемый черновик | 2026-12-19 |
| **v2.11.0** | Цветовые шкалы и анимации, предупреждение о низком здоровье, выделение подготовленных заклинаний и тактильный отклик | 2026-12-19 |
| **v2.10.0** | Компактные шкалы ресурсов, возврат ячеек, настройка классов и быстрые кнопки урона и лечения | 2026-12-19 |
| **v2.9.0** | Три вкладки, выбор персонажа и единое меню отдыха | 2026-12-19 |
| **v2.8.0** | Отдельный экран HP / Hit Dice (current/max/temp + Hit Dice пул), PHB-формула хилинга `sum(rolls) + CON × count`, Xoroshiro128+ PRNG, карусельный свайп Home ↔ HP ↔ Characters ↔ Home | 2026-09-07 |
| **v2.7.0** | Корректный расчёт ячеек для монокласса (10 PHB-таблиц), смена 1/3 формулы с ceil на PHB-floor, индикатор режима в HomeScreen, 36 unit-тестов | 2026-07-13 |
| **v2.6.1** | Полный перевод UI на русский + английский + in-app переключатель языка | 2026-07-12 |
| **v2.6.0** | Official sources only (487 файлов), build-time whitelist для классов/подклассов, фильтр подклассов по выбранному классу, multi-select компонентов | 2026-07-04 |
| **v2.5.4** | Fix: slots stretch only in width (removed `aspectRatio`; height fixed at 48/38dp) | 2026-07-03 |
| **v2.5.3** | Custom = ClassCard (shared `GridCard`); slots now distribute across the row width | 2026-07-02 |
| **v2.5.2** | `longRest` now resets ALL custom slots; custom-slot row styled like pact magic (56dp badge, 16sp title) | 2026-07-02 |
| **v2.5.1** | Fix: custom slots reset on rest + Auto-Backup | 2026-07-02 |
| **v2.5.0** | Multi-character support + dynamic slots + release APK signing | 2026-07-02 |
| v2.4.2 | Hide the "ARCANUMS" block when `warlockLevel == 0` | 2026-06-13 |
| v2.4.1 | Pact Magic block moved out separately (revert of unification) | 2026-06-13 |
| v2.4.0 | Warlock arcanums (VI–IX), separate block | 2026-06-13 |
| v2.3.0 | UX redesign: larger slots, haptic feedback, animations | 2026-06 |
| v2.2.0 | Full multiclass, 9 classes | 2026-05 |
| v2.1.1 | Fixes in slot calculation | 2026-05 |
| v2.1.0 | Warlock pact magic, 8 classes | 2026-05 |
| v2.0.0 | Full rewrite: Kotlin + Jetpack Compose | 2026-04 |
| v1.1.0 | Support for 5 classes | 2026-03 |
| v1.0.0 | First release (Java + XML) | 2026-02 |

All releases: [github.com/SiberianFoboZ/spell-tracker-dnd/releases](https://github.com/SiberianFoboZ/spell-tracker-dnd/releases).

---

## 🤝 Contributing

PRs and bug reports are welcome — open an issue before larger changes.

### Adding a new class

1. Open `data/Classes.kt` and add a new `ClassDef` with all fields
2. Add the PHB / XGE progression table to the slot calculator
3. Add class rendering in `HomeScreen` (if it needs special rest logic)
4. Run `./gradlew test` — PHB-table tests should pass

### Architectural rules

- **State** lives only in `SpellStorage` (single source of truth)
- **Composables** should be side-effect-free; side effects belong in `LaunchedEffect` / `ViewModel`
- **Strings** — all in `res/values/strings.xml`, no hard-coded UI strings

---

## 📋 Roadmap

- [ ] Session snapshot (export / import)
- [ ] Dynamic Color (Material You) on Android 12+
- [ ] Localization: Russian, Ukrainian
- [ ] Publication on Google Play (with a personal keystore)

---

## ⚖️ Legal

**Spell Tracker** is an unofficial fan project. **Dungeons & Dragons** and related
terms (PHB, XGE, arcanums, pact magic, etc.) are trademarks of **Wizards of the Coast LLC**.
This project uses material from the **System Reference Document 5.1** under the
**Creative Commons Attribution 4.0 International License (CC BY 4.0)**.

The source code is distributed under the [MIT License](LICENSE).

---

## 🙏 Acknowledgments

- **Wizards of the Coast** — for D&D 5e SRD, without which this project would not exist
- **Google / JetBrains** — for Kotlin, Jetpack Compose, and the Android ecosystem
- Everyone who playtested and gave feedback

---

<div align="center">

🪄 **Magic is just a schedule of slots. Keep track of them — and let the heroes watch your back.**

*Made with ☕ and a d20.*

</div>
