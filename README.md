# Opening Trainer

An Android app for learning chess openings. Pick an opening, step through its main line, then
practice it against the app: you play your side, the app answers with the book replies, and every
move you make is graded against the line.

## Features

- Opening list: two panes. On the left a collapsible tree — the five first-move groups (1.e4,
  1.d4, 1.c4, 1.Nf3, other) stay closed until you tap them, each opens into its families (Sicilian
  Defence, Ruy Lopez, Queen's Gambit Declined, ...) and each family into its variations; a family
  with a single entry is listed under its first move instead of as a one-item folder. Tapping a
  group selects it and opens it, tapping its chevron only opens or closes it, and "All openings"
  at the top returns to the whole library. On the right the opening cards show the openings of the
  selected branch: the side you train as, its ECO/style, the first moves and your best result.
  The search box (name, ECO code or move — "Najdorf", "A10", "Nf3") and the two chip rows filter
  those cards, and the count line says how many of the branch are left. Windows 600dp and wider
  put the tree beside the cards; a phone in portrait stacks the selector above them.
- Study: step through the line with the first / previous / next / last buttons or tap any move in
  the move list. The last move is highlighted, and the board flips when you train as Black.
  "Practice this opening" stays pinned at the bottom.
- Lines: the Italian, the Najdorf and the London come with sidelines, so the opponent doesn't
  always play the main line (for example 3...Nf6 in the Italian, 2.c3 against the Najdorf). Your
  own moves stay the same, and only the opponent's replies branch. Study has a chip for each line, and
  Practice picks a line you haven't played yet, then cycles through them. When the opponent
  leaves the main line, the banner names the sideline.
- Practice: tap a piece to see its legal squares (a dot for a move, a ring for a capture), then
  tap where it goes. Any legal move is allowed, and a feedback banner grades it:
  - The book move turns the banner green, and the opponent replies 0.6 s later.
  - A move that leads into another opening from the catalog isn't a mistake, but the drill asks
    for the line you're practicing (amber banner).
  - Any other move counts as a mistake and turns the banner and the square red.

  Hint highlights the piece to move. When the line ends, a result card shows your mistakes and
  hints, and the list saves your best result. Progress is stored on the device and survives
  closing the app.
- Sound: six clips in `res/raw` play through a single `SoundPool`. A quiet move plays `move`,
  a capture `capture`, castling `castle`. In practice the book move also plays `right` 0.14 s
  later, a move into another opening plays `right`, any other move `wrong`, and the end of the
  line plays `done`. Study plays the move sound of the step it takes, forward or backward, so
  the board and the audio always agree.
- Light and dark themes in the board's green.

## Architecture

```
model/        Chess.kt            Piece, PieceColor, ChessPosition (wraps chesslib)
data/         Opening.kt          Opening, OpeningProgress
              OpeningCatalog.kt   opening lines in standard notation
              OpeningRepository.kt the repository interface
data/local    Room database       PracticeResultEntity, PracticeResultDao, OpeningDatabase,
                                  RoomOpeningRepository
ui/components ChessBoard, PieceImage, BoardWithPanel, MoveList, OpeningCard, Pills, AppTopBar
ui/theme      Theme.kt            light and dark color schemes
ui/list       OpeningListScreen + OpeningListViewModel
ui/study      StudyScreen + StudyViewModel
ui/practice   PracticeScreen + PracticeViewModel
ui/           AppNavHost, OpeningArguments
AppContainer  the single repository instance shared by every screen, set up by
              OpeningTrainerApp
```

- State: screens hold no game state. Each ViewModel owns a `StateFlow` of an immutable UI state,
  and the screens collect it with `collectAsStateWithLifecycle`. The search text is a
  `TextFieldState` held by `OpeningListViewModel`, which combines it with the filter and the saved
  progress.
- State hoisting: `ChessBoard` takes the board, orientation, highlights and an `onSquareClick`
  callback, and keeps nothing of its own.
- Rotation: the move position, mistakes and the opponent's pending reply live in the ViewModel,
  which survives configuration changes. The reply runs in `viewModelScope`. The selected
  square and the move-list toggle use `rememberSaveable`; `remember` caches the board highlights
  in Practice.
- Layout: `BoardWithPanel` puts the panel under the board in portrait and next to it in
  landscape, with an optional footer that stays on screen in both.
- Navigation: routes `list`, `study/{openingId}` and `practice/{openingId}`. The id reaches the
  ViewModel through `SavedStateHandle`.
- Rules: [chesslib](https://github.com/bhlangonijr/chesslib) parses the opening lines and
  generates legal moves. Only `ChessPosition` talks to it, so the UI sees a plain
  `Map<String, Piece>`.
- Persistence (Part 2): every finished practice run is stored as a row in a Room table.
  `RoomOpeningRepository` folds those rows into each opening's progress and exposes it as the same
  `StateFlow` the earlier in-memory version had, so no screen or ViewModel had to change.
- Sound: `SoundEffect` names the six clips and maps a coordinate move to `move` / `capture` /
  `castle` from the position before it. `SoundPlayer` is the interface the ViewModels call and
  `SoundPoolPlayer` the Android implementation, created once in `AppContainer`, so rotation
  keeps playing and the composables stay stateless.


## Openings data

`app/src/main/assets/openings.json` is the opening library: 1,506 entries (741 white, 764 black,
1 either), each with `name`, `eco`, `kind`, `moves`, `side`, `style`, `tags`, `popularity`,
`difficulty`, `description`, `white_ideas`, `black_ideas`, `traps`, `famous_players`, `history`
and `url`.

Every text field has an optional `_cn` twin: `name_cn`, `description_cn`, `white_ideas_cn`,
`black_ideas_cn`, `traps_cn`, `history_cn`, plus the short ones `kind_cn`, `style_cn`, `tags_cn`
and, for sidelines, `name_cn`/`description_cn`.

- `OpeningJsonCatalog.load` asks the resources for the current locale. On `zh` (or `zh-Hans`,
  `zh-CN`, `zh-TW`) it reads the `_cn` field and falls back to the English original when that
  field is missing or empty; otherwise it reads the English field and ignores `_cn` entirely.
  Missing translations therefore never break the screen — the entry just shows English.
- The same rule covers note headings: 白方计划 / 黑方计划 / 陷阱 / 名家 / 历史 in Chinese,
  White's plan / Black's plan / Traps / Famous players / History in English.
- Coverage today: all 1,506 entries carry Chinese `kind`/`style`/`tags`, and every entry with
  `white_ideas`, `black_ideas`, `traps` or `history` shows those in Chinese — the library reuses a
  small set of plan/trap/history texts (66 / 69 / 40 / 7 distinct strings), so those are complete.
  Descriptions are translated for the 329 most popular openings (every popularity 4 and 5 entry,
  plus the first 40 of popularity 3) and still fall back to English
  elsewhere. All 939 sideline names have `name_cn`, so the line picker is Chinese too; the per-line
  `description` blurb in the asset is not shown by the app yet, so it is left untranslated. Add `*_cn` keys to extend coverage —
  nothing else needs to change.

- `OpeningJsonCatalog` reads the asset, strips the move numbers (`1.c4 Nf6` -> `c4 Nf6`), maps
  `side` to white/black and builds `Opening` objects. Lines that chesslib cannot parse are skipped
  instead of crashing the app.
- The nine curated openings are hand-written in `OpeningCatalog.kt`; their Chinese text lives in the
  `CHINESE` map in the same file and is applied by `OpeningCatalog.localized(chinese)`, which
  `AppContainer` calls with `AppLanguage.isChinese(context)`.
- `RoomOpeningRepository` starts with the nine curated openings and swaps in the full library once
  the background parse finishes (`isLoadingOpenings` drives the small progress row in the list).
- The list gets an extra `SideFilter` row: **All / Play as White / Play as Black**. Everything from
  the JSON shows up under "Play as White" or "Play as Black" depending on the entry's `side`.
- The list renders that library as a tree: first move (`OpeningRoot`) -> family -> variation.
  `OpeningFamilyNames` folds the spelling variants of a family onto one name ("Sicilian" /
  "Sicilian Defence", "QGD" / "Queen's Gambit Declined", "French" / "French Defence", ...), keeps
  the Chinese names for the families that have a settled one (西西里防御, 西班牙开局, 拒后翼弃兵,
  ...) and falls back to English for the rest. `OpeningTree` builds the groups and `flattenRows`
  walks them in display order; a family with one entry is shown as a leaf under its first move,
  and a family's own line comes before its variations. Expansion state lives in the ViewModel as a
  set of group ids, so it survives rotation.
- Study and Practice work for every JSON opening unchanged: the parsed line is a normal
  `OpeningLine`, so stepping through it and drilling it use the same code and store progress in the
  same Room table.
- Only the nine curated openings take part in the "this move leads to another opening" check, so a
  wrong move in a JSON drill is still graded as a mistake.

## How to run

You need Android Studio, JDK 17 or newer, and an emulator or phone running Android 7.0 (API 24)
or higher. The app compiles against API 37.

1. Open the repository folder in Android Studio and wait for the Gradle sync.
2. Pick an emulator or a connected phone and press **Run**.

From the command line, with a device connected:

```bash
./gradlew :app:installDebug
./gradlew :app:testDebugUnitTest
```

On Windows use `gradlew.bat` instead of `./gradlew`.

## Screenshots

| Opening list | Study | Practice feedback | Result |
|---|---|---|---|
| ![Opening list with saved progress](screenshots/01-list.png) | ![Study screen stepping through the French](screenshots/02-study.png) | ![Practice grading an alternative move](screenshots/03-practice-feedback.png) | ![Result card after finishing the Italian](screenshots/04-result.png) |

| Search |
|---|
| ![Searching for Nf3 among 1.d4 openings](screenshots/05-search.png) |

| Landscape list | Landscape study | Sideline |
|---|---|---|
| ![Opening list in two columns](screenshots/06-list-landscape.png) | ![Study screen with the panel beside the board](screenshots/07-study-landscape.png) | ![Opponent plays 3...Nf6 in the Italian](screenshots/08-sideline.png) |

## Credits

- Chess pieces: the "cburnett" set by Colin M.L. Burnett, taken from
  [Lichess](https://github.com/lichess-org/lila/tree/master/public/piece/cburnett), which
  distributes it under GPLv2+. The originals on Wikimedia Commons are also offered under GFDL and
  BSD. Converted to Android vector drawables in `app/src/main/res/drawable/piece_*.xml`.
- First, last and hint icons: Google's Material icons, Apache 2.0.
