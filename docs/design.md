# System design: Lost & Found, A2

Our working document. The requirements are in `SPEC.md`; the rules for the agent are in `CLAUDE.md`.
Package: `com.colman.lostandfound`.

## 1. Data model

```kotlin
data class Item(
    val key: Long,          // internal, stable, never shown or edited
    val id: String,         // the id the user sees and can edit
    val title: String,
    val phone: String,
    val location: String,
    val returned: Boolean,
)
```

**Why both `key` and `id`?** The brief lets the user change the id. If navigation and LazyColumn keys used
the id, editing it would break the list keys and the Details screen's Intent, which still holds the old id.
`key` is a number the repository assigns once and never changes. All navigation, list keys and Intent extras
use `key`. `id` is a display and edit field only, and it must be unique.

## 2. In-memory repository: `data/ItemRepository`

```kotlin
class ItemRepository(initial: List<ItemDraft> = emptyList()) {
    private val _items = mutableStateListOf<Item>()   // Compose observes changes
    val items: List<Item> get() = _items              // read-only to callers
    private val nextKey = AtomicLong(1)

    fun find(key: Long): Item?
    fun add(draft: ItemDraft): SaveResult
    fun update(key: Long, draft: ItemDraft): UpdateResult
    fun setReturned(key: Long, returned: Boolean)     // no-op if the key is gone
    fun delete(key: Long)                             // no-op if the key is gone

    companion object { val shared = ItemRepository(SampleItems.drafts) }
}

sealed interface UpdateResult
sealed interface SaveResult : UpdateResult
data class Saved(val key: Long) : SaveResult
data class Invalid(val errors: Set<FormError>) : SaveResult
data object NotFound : UpdateResult               // only update() can return it
enum class FormError { TitleEmpty, IdEmpty, IdTaken, PhoneEmpty, LocationEmpty }
```

- The app uses `ItemRepository.shared`. Each test creates its own empty `ItemRepository()`, so tests share
  no state.
- Text fields are trimmed before they are checked and stored. Ids are compared ignoring case (`a1` is
  taken if `A1` exists) and stored as typed.
- The list is a `mutableStateListOf`, so when the user returns to the list Activity after add, edit or delete,
  it updates by itself with no reload. The returned flag also lives here, not in a row's `remember`.
- Updates replace the item (`_items[i] = item.copy(...)`); nothing is mutated in place.
- Empty-field and duplicate-id checks are a pure function, `validate(draft, items, exceptKey)`, with unit tests.
- `SampleItems`: 3-4 sample items loaded at start, so the list is not empty in the demo.
- Data is lost when the process ends, as the brief allows.

## 3. Screens and Activities

| Activity | Screen (stateless) | Receives | Actions |
| --- | --- | --- | --- |
| `ItemsListActivity` (launcher) | `ItemsListScreen(items, onItemClick, onReturnedChange, onAddClick)` | - | row → Details, checkbox → `setReturned`, + → New item |
| `NewItemActivity` | `ItemFormScreen(form, errors, onFormChange, onSave)` | - | Save → `add`; on success `finish()` |
| `ItemDetailsActivity` | `ItemDetailsScreen(item, onEdit)` | `EXTRA_ITEM_KEY` | Edit → Edit screen. If the item no longer exists: `finish()` |
| `EditItemActivity` | `ItemFormScreen(...)` + Delete button and confirm dialog | `EXTRA_ITEM_KEY` | Save → `update`, then `finish()` (back to Details, which reads by key and shows the new values). Delete → `delete`, then open the list with `FLAG_ACTIVITY_CLEAR_TOP or FLAG_ACTIVITY_SINGLE_TOP`, so the deleted item's Details screen is closed |

- Activities only wire things: they read the repository, hold form state and pass lambdas. Screens take
  values and lambdas only, so they are easy to preview.
- **Reuse:** the same `ItemFormScreen` serves New and Edit; Edit adds the Delete button.
- **Intents** carry only the `key` (Long) as an extra. One constant for the extra name, and a builder per
  Activity, e.g. `ItemDetailsActivity.intent(context, key)`.
- Every Activity is declared in the Manifest. The system Back closes the top Activity.

## 4. State: how long each value lives

| Value | Owner | API | Survives rotation? |
| --- | --- | --- | --- |
| Item list | repository | `mutableStateListOf` | yes, while the process lives |
| An item's returned flag | repository | part of `Item` | yes |
| Form fields (text + checkbox) | New/Edit Activity | `rememberSaveable` per field, or a Saver for `ItemDraft` | yes |
| Form errors | New/Edit Activity | `rememberSaveable` (enum set), or recomputed on save | yes |
| Delete dialog open | `EditItemActivity` | `rememberSaveable` Boolean | yes |
| Item shown in Details | derived: `ItemRepository.find(key)` | - | derived, nothing to save |
| List scroll position | `LazyColumn` | `rememberLazyListState` | yes |

In Edit, the form is initialised from the item once (`rememberSaveable(key) { ... }`), so rotation does not
overwrite what the user already typed.

## 5. UI

- **List row (`ItemRow`):** `Card(onClick)` for the whole row; inside: the picture (`painterResource`, with a
  contentDescription or null), title (`titleMedium`, max 2 lines then …), id (`bodySmall`), and at the end a
  `Checkbox` with a 48 dp target and an accessibility label.
- **List:** `LazyColumn` with `items(items, key = { it.key })`. With no items: an Empty message and an Add button.
- **Scaffold:** every screen has a `TopAppBar` with a title; secondary screens add an `AutoMirrored` Back arrow.
  The list has a `FloatingActionButton` to add.
- **Form:** an `OutlinedTextField` per field with the error in `supportingText`; `KeyboardType.Phone` for the
  phone; a row with a Checkbox for "returned".
- **Strings:** `values/strings.xml` and `values-iw/strings.xml`. What the user types (title, location) is
  shown as typed.
- **Theme:** `ui/theme` from the template, brand colours, no dynamic colour. Spacing from tokens.
- **Previews:** every component in light, dark, Hebrew (`locale = "iw"`) and 200% font.

## 6. Package layout

```
app/src/main/java/com/colman/lostandfound/
  data/          Item.kt, ItemDraft.kt, ItemRepository.kt, Validation.kt, SampleItems.kt
  ui/theme/      Color.kt, Theme.kt, Type.kt, Spacing.kt
  ui/components/ ItemRow.kt, ItemPicture.kt, ItemForm.kt, BackTopBar.kt, FormSavers.kt, Previews.kt
  list/          ItemsListActivity.kt, ItemsListScreen.kt
  newitem/       NewItemActivity.kt
  details/       ItemDetailsActivity.kt, ItemDetailsScreen.kt
  edit/          EditItemActivity.kt
app/src/test/java/com/colman/lostandfound/
  ItemRepositoryTest.kt, ValidationTest.kt, FormSaversTest.kt
```

## 7. Tests

- **Unit:** add; id taken on add and on edit; edit keeping the same id (allowed); edit changing the id;
  delete; setReturned; empty fields.
- **Manual:** the full flow; rotation in the middle of typing; delete from Edit, then Back; the display matrix
  (light/dark, Hebrew, 200%).
