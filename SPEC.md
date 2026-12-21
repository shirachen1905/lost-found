# Lost & Found, A2 (list)

Goal: a lost-and-found board where students report items and mark them returned.
Users: Colman students who lose or find things on campus.

## Must have
1. Items list: every reported item. Each row shows the item's picture, title, id and a "returned" checkbox.
2. Tapping the checkbox changes the item's returned status, and the list keeps it.
3. Tapping a row opens that item's details.
4. New item: report an item with title, id, contact phone, location and returned status. It appears in the list.
5. Every item uses the same static picture from the project.
6. Item details: shows all the fields of the selected item, and opens Edit.
7. Edit item: every field can be changed, including the id. Saving updates the item everywhere it is shown.
8. Edit item: delete removes the item and returns to the list.
9. An id is unique: a new or edited item cannot take an id another item already has.
10. Title, id, phone and location cannot be empty.
11. Each screen is its own Activity, opened with an Intent.
12. The app is in English and Hebrew, and readable in light and dark.

## Out of scope
Camera and gallery, a real database or saving between launches, network, login,
search and filters, Navigation Compose, ViewModels (A3), Firebase (A4).

## Done when
It builds with `./gradlew assembleDebug`, every requirement above works on the emulator
(including after rotation), and both of us can explain every line without the agent.
