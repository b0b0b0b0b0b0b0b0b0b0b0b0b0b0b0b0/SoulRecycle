# SoulRecycle

GUI-переработка предметов обратно в ресурсы для Paper **1.21+**: двухфазное меню с превью, auto-recipe по ванильным рецептам крафта, 13 ручных исключений (netherite + chainmail), policy для зачарований и прочности, комиссия через Vault, чёрный список материалов и защита от дюпа — всё из коробки после первого запуска.

---

## Описание

**SoulRecycle** — это не «выкинул мусор в void». Игрок открывает меню, кладёт предмет **в воронку по центру** — и сразу видит, **что вернётся**: слоты превью показывают ресурсы, стоимость и шанс успеха. Предмет смещается влево, вокруг — до четырёх иконок результата; **лаймовый краситель** подтверждает разбор. Закрыл через ESC — предмет **вернётся в инвентарь**.

Правило ищется так: сначала **ручные** (`recipes/overrides.yml` + 13 встроенных исключений), затем при включённом **auto-recipe-fallback** — **обратный разбор ванильного рецепта** верстака. Нет правила — четыре барьера и отказ. Чёрный список (`blacklist/materials.yml`) блокирует переработку независимо от рецепта — звезда незера, яйцо дракона, элитры и т.д. уже там по умолчанию.

**Policy** в `config.yml` решает, что делать с «особенными» предметами. Зачарованные и переименованные — deny по умолчанию (можно allow или strip с предупреждением в lore). Повреждённые — три режима: **deny** (любой урон = отказ), **scale-output** (каждый ресурс × % оставшейся прочности, округление вниз) или **allow** (полный выход). На отдельное правило можно навесить `min-durability-percent`.

Комиссия за переработку — через **Vault** (softdepend). Нет Vault или `vault-enabled: false` — бесплатно. Право `soulrecycle.bypass` и OP снимают оплату. Скидки — ноды `soulrecycle.discount.<N>` по списку процентов в конфиге.

Админ: `/recycle reload`, постраничный `/recycle list`, `/recycle test <MATERIAL>` — что вернётся и с каким шансом. Reload подхватывает config, GUI, blacklist, overrides и messages.

---

## Особенности

Кратко, зачем ставить на сервер:

- **Из коробки** — GUI, 13 ручных правил (netherite + chainmail), blacklist, policy, messages и auto-recipe с первого запуска
- **Двухфазное GUI** — воронка → превью → подтверждение; справка всегда на месте; тексты в `messages.yml`, слоты и материалы кнопок в `gui/general.yml`
- **Auto-recipe fallback** — нет ручного правила → разбор по ванильному shaped/shapeless крафту; комиссия из `default-recycle-cost`
- **13 встроенных исключений** — netherite (кузня) и chainmail (нет рецепта верстака); остальное не дублируется в Java
- **Ручные overrides** — `recipes/overrides.yml` добавляет или перекрывает правила по id
- **Policy прочности** — deny / scale-output / allow; в превью предупреждение «Прочность N% — ресурсы уменьшены»
- **Policy зачарований** — deny / allow / strip (strip — разбор разрешён, в lore предупреждение о потере чар)
- **Чёрный список** — отдельный файл, EnumSet O(1); примеры rare/donate предметов уже в дефолте
- **Vault-комиссия** — списание до выдачи лута; при нехватке денег предмет не тратится; bypass для доната/админов
- **Скидки LuckPerms** — `soulrecycle.discount.100` … `soulrecycle.discount.5` по tier-списку в config
- **Лимиты** — cooldown между переработками и cap переработок в минуту на игрока
- **Миры** — blacklist миров в config; в них меню открывается, но разбор блокируется
- **Шанс успеха** — per-rule `success-chance`; при провале и `return-on-fail: true` предмет возвращается
- **Anti-dupe** — atomic claim входного предмета, lock на время обработки, блок shift/hotbar/drag в GUI
- **InventoryHolder** — GUI через holder, не по title; безопасное закрытие и возврат предмета
- **Scavenge** — шанс поломки, извлечение ингредиентов по %, снятие чар в книги с понижением уровня; всё в `config.yml` → `scavenge`

---

## GUI переработки

**Фаза 1.** В центре — воронка-подсказка. Игрок кладёт предмет кликом или Shift из инвентаря.

**Фаза 2.** Предмет переезжает в слот слева. В четырёх слотах превью — ресурсы (или барьеры при отказе). В lore — стоимость, шанс, предупреждения (зачарования, прочность). Лаймовый краситель — подтвердить. Книга знаний — краткая инструкция. ESC — закрыть, предмет обратно.

Слоты и иконки кнопок настраиваются в `gui/general.yml`. Все тексты — `messages.yml` (hex-цвета, без пересборки JAR).

---

## Команды

Основная: `/soulrecycle`. Алиасы: `/recycle`, `/recycler`.

/recycle — открыть GUI переработки (игрок)
/recycler — то же (алиас)
/soulrecycle — то же (алиас)
/recycle gui — открыть GUI
/recycler gui — открыть GUI (алиас)
/soulrecycle gui — открыть GUI (алиас)
/recycle reload — перезагрузить config, GUI, blacklist, recipes, messages (OP)
/recycle list — список правил, 10 на страницу (OP)
/recycle list <страница> — конкретная страница списка (OP)
/recycle test <MATERIAL> — превью разбора для материала (OP)

Алиасы наследуют подкоманды: `/recycler reload` = `/soulrecycle reload`.

---

## Права

soulrecycle.use — открыть GUI и переработать предмет (default: op)
soulrecycle.bypass — не платить комиссию Vault (default: false)

Скидки на комиссию (не в plugin.yml, проверяются по списку в config):

soulrecycle.discount.100 — скидка 100%
soulrecycle.discount.75 — скидка 75%
soulrecycle.discount.50 — скидка 50%
soulrecycle.discount.25 — скидка 25%
soulrecycle.discount.20 — скидка 20%
soulrecycle.discount.15 — скидка 15%
soulrecycle.discount.10 — скидка 10%
soulrecycle.discount.5 — скидка 5%

При нескольких discount-нодах берётся **первая подходящая сверху списка** tier в config.

Админ-команды (`reload`, `list`, `test`) — только **OP**, отдельной permission-ноды нет.

---

## Конфигурация

config.yml — locale, auto-recipe-fallback, default-recycle-cost, cooldown, лимит в минуту, Vault, discount-tiers, policy (enchanted / named / damaged), blacklist миров, logging

gui/general.yml — размер меню, слоты (input-drop, input-hold, preview, confirm, help), материалы кнопок

blacklist/materials.yml — Material id, которые нельзя переработать ни при каких правилах

recipes/overrides.yml — переопределения встроенных правил и свои рецепты (match, outputs, cost, success-chance, policy)

messages.yml — prefix, сообщения игроку, тексты GUI (title, lore слотов)

Дефолты заданы в Java — после первого запуска переработка работает без ручной настройки.

Policy прочности (`config.yml` → `policy.damaged`):

- **deny** — отказ, если предмет хоть чуть-чуть повреждён (damage > 0)
- **scale-output** — каждый ресурс × % оставшейся прочности, округление вниз (дефолт)
- **allow** — прочность игнорируется, полный выход

Policy зачарований (`policy.enchanted`): **deny** | **allow** | **strip**

Policy имён (`policy.named`): **deny** | **allow**

Scavenge (`scavenge`):

- **break** — базовый шанс % поломки (8), +2% за чар, до 50% cap; износ добавляет до +50%
- **materials** — при износе часть ингредиентов не участвует; каждый eligible — шанс 25% вернуть
- **enchants** — при `policy.enchanted: strip` чары снимаются в книги; провал → попытка уровень−1
- **scavenge.enabled: false** — старая детерминированная переработка (scale-output)

---

## Зависимости

Paper 1.21+ и Java 21 — обязательно.

Vault + плагин экономики — опционально; без Vault комиссия не списывается (`vault-enabled: true` по умолчанию, но hook мягкий).

---

## Ограничения auto-recipe

Обратный разбор смотрит только **рецепты верстака** (shaped / shapeless). Печь, кузня, камнерез — не участвуют. Берётся первый подходящий рецепт; теги вроде `#planks` могут разрешиться не в тот вид досок. Для точного поведения — правило в `recipes/overrides.yml`.
