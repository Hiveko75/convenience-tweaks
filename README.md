# Convenience Tweaks

Small gameplay tweaks for Minecraft (Fabric, client side), each with its own switch. Made for the Vanilla Finest
modpacks and released on its own as well. Versions: 26.4, 26.3, 26.2, 26.1.2, 1.21.11 and 1.21.1, one jar each.
No other mod is needed besides Fabric Loader.

## The tweaks

All eight are on. Each can be switched on or off on the settings screen, which Mod Menu's Configure button opens
(Mod Menu is optional; without it there is no button). A change there counts at once. The switches are also in
`config/convenience-tweaks.properties`, written with every switch the first time the game starts; a change made in
the file by hand counts after a restart.

On the settings screen a switch is greyed out, with the reason in its tooltip, when its tweak cannot work in this
game: another mod that does the same is installed, the Minecraft version lacks what it needs (ghost ingredients on
1.21.1), or it needs Axiom or another switch (the Axiom slot needs Axiom and `no_hotbar_wrap`). The screen uses only
the game's own buttons, so it looks the same as Minecraft's options. Texts in English and Hungarian.

| Switch | What it does |
|---|---|
| `keep_searches` | The creative inventory's search and each recipe book's search (crafting, furnace, blast furnace, smoker) keep their text until the game closes. A right click on the search field empties it. |
| `hide_own_effect_particles` | Your own potion effect particles are not drawn while you look through your own eyes (first person). Others, and you in third person, still show them. |
| `strip_logs_only_with_shift` | An axe strips a log, wood, stem, hyphae or bamboo block only while Shift is held. Scraping and unwaxing copper are not affected. Works on servers too. |
| `ghost_ingredient_recipes` | When a recipe is missing ingredients, clicking a missing ("ghost") ingredient in the crafting grid places that ingredient's recipe, like clicking it in the recipe book (Shift: as many as possible). Backspace goes back. Only recipes of the open recipe book are used, and one you can craft now is preferred. Not on 1.21.1 (its recipe book has no ghost slots). |
| `keep_flying_on_ground` | In creative mode, touching the ground does not end flying, as in Bedrock Edition; you fly along the floor at flying speed until you double jump. Only your own player on your side is changed, so it works on servers too. |
| `no_hotbar_wrap` | Scrolling the mouse wheel past the first or last hotbar slot stops there instead of jumping to the other end. Choosing an item in a bundle with the wheel still wraps. |
| `hotbar_axiom_slot` | With Axiom installed and `no_hotbar_wrap` on: scrolling right from slot 9 goes into Axiom's builder tool slot (right of the hotbar) and stops there; scrolling left goes back to slot 9. From slot 1 to the left the scroll stops at slot 1 instead of jumping to Axiom's slot. A tool that uses the wheel, and Axiom's flight speed on the wheel, still get it. Off: the hotbar stops at slot 9 and Axiom's slot is only reached by its own key. |
| `no_experimental_warnings` | No warning screens about experimental settings: choosing experimental data packs when creating a world, creating such a world and opening one. The backup question for worlds of the old "Customized" type stays. |

## Together with other mods

A tweak stays off when a mod that does the same is installed, so the two never hook the same place:

- Client Tweaks: the first four (searches, own particles, log stripping, ghost ingredients);
- A Minor Convenience ("Seamless creative flight"): flying on the ground;
- Disable Hotbar Wrap: the hotbar scroll (and with it the Axiom slot switch);
- Yeetus Experimentus: the experimental settings warnings.

The ideas for the first four come from Client Tweaks by BlayTheNinth; the code is written here on its own.

## Cost in the game

The switches are read once and kept in memory. The checks run only when their action happens: a search, a click in
the recipe book, a right click with an axe on a block, a mouse wheel turn over the hotbar, creating or opening a
world. Two run more often and are a few field reads each: hiding your own effect particles (when the game spawns
one of those particles) and flying on the ground (when the game asks whether your own player stands on the ground,
and only while you fly in creative).

## Axiom's builder tool slot

Axiom reaches its slot through the hotbar's wrap: from slot 9 to the right, or from slot 1 to the left. Axiom hooks
the same hotbar step as this mod (on 1.21.1 the inventory's `swapPaint`, from 1.21.11 the mouse handler's call to the
scroll helper). This mod's hook has a higher priority, so it runs around Axiom's: it asks Axiom whether its slot is
open before the step, lets Axiom take the step when Axiom should (into its slot from slot 9, back out to the left,
flight speed), and keeps the scroll in Axiom's slot when it would go further right. Axiom's methods are reached
through reflection (`BuilderToolManager`, `BuilderTool.scroll`, `FlightSpeedAdjustment`, checked in Axiom 6.2.0 and
6.2.1); if they are missing, the hotbar just stops at slot 9 and the log says so.

## Differences between Minecraft versions

Minecraft numbers the mouse buttons differently from 26.3 on (right is 1 before, 3 after; Backspace is 259 before,
42 after), so the game's own constants are used. Up to 26.2 an axe is an `AxeItem` with a list of strippable
blocks, from 26.3 the item's block transformer component. 26.4's recipe book updates its search through the field
itself and finds the slot under the mouse through a slot widget, so 26.4 has its own two mixins. On 1.21.1 the
hotbar scroll goes through the inventory (`swapPaint`), from 1.21.11 through a shared scroll helper, so 1.21.1 has
its own hotbar mixin, and its own search mixins for the older mouse events.

## Building

GitHub Actions: *Build* builds every jar; *Release* builds them and publishes a release with the version's
`CHANGELOG.md` section as notes. Locally (Java 25 and 21):

```
./gradlew build -Pmc=26.3        # or 26.2, 26.1.2 -> build/libs
bash .github/mc-gradle.sh 26.4 build -Pmc=26.4   # 26.4 needs a newer Loom and Gradle
./gradlew -p mc1.21.11 build     # -> mc1.21.11/build/libs
./gradlew -p mc1.21.1 build      # -> mc1.21.1/build/libs
```

Sources: `src/main/java` (every version), `platform/mc26/java` (26.x and 1.21.11), `platform/mc<version>/`
(that version only, with its mixin list).

## Licence

All rights reserved, see [LICENSE](LICENSE). Bug reports and questions are welcome as issues.
