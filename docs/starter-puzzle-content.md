# Starter puzzle content

`StarterPuzzleContent` supplies the DW15 categories, puzzle catalog, vocabulary,
and puzzle-word associations to consumers such as the future Home Screen. Its
source is the [Diné Word Search starter content page](https://app.notion.com/p/4286c81ae6c281318752f5958afa790c).
The 84 written forms are stored as supplied for Navajo Verdana; the page's
English meanings and review notes are not `WordEntry` fields. Source and
approval details were not provided on the page, so spelling, meaning, and
permission to release the content remain to be confirmed.

The initial grouping, English puzzle titles, difficulty, and 15-by-15 grids are
provisional content metadata, not a guarantee of generated playable puzzles.
Nature has two puzzles to support next-unplayed selection. The Home Screen and
puzzle generator are not implemented yet.

`DailyDiscoveryRepository` selects from a `PuzzleCatalog` using the local
calendar date. Consumers should provide `SharedPreferencesDailyDiscoveryDataSource.from(context)`
so the selected puzzle ID remains fixed for that date across app restarts and
catalog updates. If that puzzle is removed, an available fallback is saved;
an empty catalog returns no selection. When a previous day's selection is
available, a new day's selection avoids repeating it if possible.

`gridForm` removes spaces for placement while retaining the original written
form and all other characters. Validation counts code points in that grid form;
it checks individual word lengths and references, not whether all words can
actually be placed together or whether the font renders every encoded character
as an intended grid cell. Verify Navajo Verdana glyph mapping and use the same
grid-form and cell rules for generation, matching, and highlighting before
gameplay is implemented.
