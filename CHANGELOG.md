# Changelog

## 1.0.0

### Changes since the 27 December 2026 release

These changes cover Minecraft 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3 and 26.4.

#### Gameplay and inventory

- **Auto swap elytra** no longer equips wings when you jump from the ground. If you change your chest
  equipment by hand after an automatic swap, landing or using PvP mode respects your choice. Automatic
  replacement of worn wings still lets you get your chestplate back.
- **Mark new items** clears the mark on the slot you actually click, even if the pointer has moved since
  the last frame. Marks follow moved stacks when you pick up another item in the same slot at the same time.
  On 26.3 and 26.4 a right-click now clears the mark too. Before, only a left-click did.
- **Recipes for missing items** looks for recipes that fit the open crafting grid. A mouse button bound
  to Back now works even while the recipe search field has focus. You can still edit the search with the
  keyboard and click normally while holding an item on the cursor.
- **Hotbar scroll stops** falls back to the normal hotbar limits if Convenience Tweaks cannot read
  or scroll Axiom’s builder tool slot. The next wheel step tries again.
- **Walking speed on scroll** no longer applies your speed multiplier twice after respawning.
  A new speed set by the server still takes effect.
- **Hit through plants** respects your block reach when targeting the block behind a plant.
  On 1.21.1 you can also reach the block when a mob behind the plant is too far away to hit.
- **Open behind signs** corrects clicks near the edges of standing banners so the server receives a hit
  on the face of the supporting block. In worlds opened to LAN, the mod also checks whether the
  player may interact with the block behind the sign, banner or item frame.

#### Search, labels and settings

- **Locator on XP bar** uses the camera view for compass directions, including in front-facing
  third person. **Locator markers** updates compass markers when an inventory slot changes directly.
- **Show previous searches** keeps the recipe search field ready for typing after you right-click
  to clear it on 26.4.
- **Search in statistics** keeps text entered while waiting for the server. Minecraft checks which tabs
  have entries before filtering, so a search can no longer hide a whole tab. Resizing keeps the filter.
  Item searches use the name shown for the item, including water bottles. The item list keeps
  its column headings while you filter the results.
- Translated hotbar key labels and statistics search names refresh when you change languages or reload
  a resource pack, even if the pack has the same name.
- Setting descriptions in 14 languages now use Minecraft's own words in more places, such as the names of
  the game menu and the Done button.
- If the settings file becomes unreadable, the mod keeps the last working settings and holds your edits
  in memory. Once it can read the file again, it merges only the options you changed. Save hand-edited
  files as UTF-8. An invalid encoding leaves the file untouched.
- Settings are written to a temporary file before replacing the original. Saving preserves leading spaces,
  line breaks and special characters in property values and checks for changes made by another editor.
- **Highlight items** keeps the last working rules after a failed read and retries even if the file's
  modification time has not changed.

#### Compatibility with other mods

Compatibility checks now cover 106 Fabric mod IDs in 27 groups. When another mod takes over a feature,
its own switch controls that feature even when turned off. Convenience Tweaks greys out the affected
setting, names the mod in the tooltip and hides duplicate key bindings. Removing the other mod and
restarting restores your saved choice.

- **Locator on XP bar** gives way to competing overlays, player heads and direction letters. Locator
  Heads, Face Bar and Locator Bar Skins also leave raiders as ordinary dots. **Locator markers** stays
  independent. Locator Lodestones or Raid Bar takes over the whole compass and raid marker setting.
- **Happy Ghast** flight controls and forward boost stay available with Happy Ghast Parking. Happy Ghast
  Control leaves Prevent roaming available. Better Happy Ghast Controls takes over both groups.
- **Mark new items** gives way to Item Highlighter and PickupHighlight. **Highlight items** gives way
  to item border and rule-based highlighting mods. The two Highlighter families share a Fabric ID, so
  the mod checks which one is installed.
- **Show previous searches** leaves creative search to older versions of Persistent Inventory Search
  and both searches and right-click clearing to version 3.0. Keep Recipe Search takes over recipe book
  text alone. You can still right-click to clear a search when another mod only remembers the text.
  The tooltip explains which searches the other mod remembers.
- **Longer chat history** respects the limit set in Chat Patches, even below 1,000 messages.
- With Extended Command History or CommandHistoryContext, **More saved commands** becomes **Filter login
  commands**. The other mod sets the limit. The switch keeps its previous value. When enabled, it
  keeps new login commands out of Minecraft's history and removes any loaded from Minecraft's history
  file. Other mods' private history files stay untouched.
- Toggle Nametags takes over both name tag keys. Third Person Nametags, SelfNametag and My Name Tag
  take over **Show own name tag** only, leaving **Hide name tags** available.
- More mods are recognised for double doors, automatic elytra swaps, hotbar labels, flying speed,
  brightness shortcuts, plant targeting and clicks through signs and frames. This includes earlier
  Quick Elytra releases under Quick Hotkeys. CopyPic keeps the screenshot message it needs for its Copy button.
- Checks distinguish Reworked Locator from Locator Menu GUI and identify the conflicting FullBright and
  Attack Through Grass implementations when unrelated mods use the same ID.

See the [full compatibility list](https://github.com/Hiveko75/convenience-tweaks#together-with-other-mods).

#### Maintenance

- Updated the settings labels and tooltips for shared features in all 17 languages.
- Simplified settings, key handling, Axiom scrolling, locator updates, item tracking, recipe matching,
  flight controls and elytra recovery. Narrowed code analysis exceptions to verified game callbacks
  and shared state, and synchronised translation cache updates.
- Shared code now handles hotbar labels, recipe searches and inventory highlights across versions.
- Automated tests cover all six Minecraft versions. They check saved settings, mod conflicts, key
  bindings, screen and inventory interactions, movement, equipment swaps and locator markers.
- SonarQube now measures test coverage for each Minecraft version and checks that every version's
  source files are indexed. You can also run the analysis manually on `main` without starting a mod build.
- Manual releases now queue and verify the tag's target commit. Replacing an existing release requires
  an explicit request. The Minecraft 26.4 build script restores the original Gradle wrapper settings
  and works with both GNU and BSD tools.

### Earlier 1.0.0 changes through 27 December 2026

- **Next music track** key (27 Dec, not tried in the game in this mod): stops the background music and starts a new
  track at once, picked by the game from the music that fits the moment. No key at first. It was in Modpack Patches
  until now, with the same code and the same names in all 17 languages; a key you had set there has to be set again
  under Convenience Tweaks. Left out while Simple Music Control is installed.
- **Open behind signs** (`open_behind_signs`) and **Hit through plants** (`hit_through_plants`), both In the world
  group and on at first (23 Dec, tested by Hiveko on 26.3). They do what Reach Behind and Cut Through by
  Fuzs do, in own code and without Puzzles Lib.
  - Open behind signs: a right click on a wall sign, banner or item frame opens the chest, furnace or other block it
    hangs on, with anything in the hand (Reach Behind needed an empty hand in the Vanilla Finest packs). Sneak uses
    the item frame, banner or sign itself; dye, ink and honeycomb still go on a sign. On servers too, and for guests
    in a world you open to others. A key without a default switches it on and off.
  - Hit through plants: grass, flowers and other blocks you can walk through don't stop a hit on the mob behind them,
    and mobs that have just died don't catch hits.
  - Left out while Reach Behind or Cut Through is installed.
- **See in the dark** (`see_in_the_dark`, In the world group; 23 Dec, tested by Hiveko on 26.3): a key
  (G at first) lights up everything you see, at night, in caves and in every dimension, and a second press brings
  the normal light back. Off at first: the switch makes the key work. In every game mode. It does what the Vanilla
  Finest packs use Lumina and Gamma Utils for.
  - Without a shader pack the game's own light is made as with Night Vision at full strength and the brightness
    setting at 100%. The setting itself is not changed. The sky and the fog keep their colours, which a real Night
    Vision potion brightens too.
  - With a shader pack, Iris hands the pack the same Night Vision value as with the potion; how bright it gets is up
    to the pack.
  - No effect icon, and nothing is sent to the server. The Darkness effect still darkens the view.
  - Left out while Lumina or Gamma Utils is installed.
- **Happy Ghast** (new group; `happy_ghast_controls`, `happy_ghast_speed_boost`, `happy_ghast_prevent_roaming`;
  21 Dec, tested by Hiveko on 22 Dec). Flight controls for the pilot (hold Sneak to descend,
  press it twice quickly to dismount, Jump rises at full speed, Sprint or a double tap of Walk Forward boosts,
  full speed backwards), a boost factor from 1× to 5× (3× at first), and a switch that keeps a harnessed, riderless
  Happy Ghast from floating off in worlds you host. For Minecraft 1.21.11 and 26.x; left out while Better Happy
  Ghast Controls is installed. Patch by Codex, reviewed against the game files here, with these changes:
  - With Sneak set to Toggle the double press never dismounted, because the game reports the second press as a
    release. Each press counts now.
  - Only the server takes a rider off, and it could miss a request that lasted one tick. The request is now
    repeated until the mount is gone, for at most a second.
  - Texts in all 17 languages (the patch had two); Hungarian uses the pack's name, Boldog Ghast. The boost shows
    as 3×, not 3.0×.
- **Armor bars** (`armor_bars`, Screen group; 21 Dec): a tiny
  durability bar for each worn armor piece above the middle of the hotbar, boots at the bottom and helmet at the
  top, with the length and colour of the bar on the item. Not in creative or spectator mode. The switch is
  available on all six Minecraft versions and disabled when microDurability Armor Bars or a microDurability
  mod is installed.
- **PvP mode** (`pvp_mode`, next to Auto swap elytra; 20 Dec, tested by Hiveko on 22 Dec): while
  gliding with an elytra the swap put on, a press of jump brings the best chestplate back at once, so the glide
  ends and you fall, which the mace's smash attack needs; the next jump in the air puts the elytra on and glides
  again. Nothing happens without a chestplate in the inventory or with an elytra put on by hand. Needs Auto swap
  elytra. Off at first since 22 Dec: a jump pressed by mistake drops you.
- **Walking speed on scroll** (`walk_speed_scroll`, In the world group; 20 Dec, tested by Hiveko in the
  game): on foot, hold the new "Walking speed" key (Caps Lock at first) and scroll to walk at 1.0x, 0.8x, 0.6x or
  0.4x the normal speed. The speed shows above the hotbar, also when the key is pressed, and a change eases in.
  Sprinting slows down by the same share. It replaces the Scroll Walk mod in the Vanilla Finest packs, with the
  range, step and easing the packs used and without the settings screen and the speedometer.
  - The speed is set on your own player on your side only, so nothing is saved with the world and it works the
    same on servers. A speed given by a server or a command is multiplied, not replaced.
  - In singleplayer, a slowed base walking speed that Scroll Walk left in the save is set back to normal once
    when the world opens.
  - "Flying speed" and "Walking speed" can share one key: the mod now asks its other keys on the same key too,
    which Minecraft 1.21.1 needs, as it tells only one key binding per key that the key is down.
  - Left out while Scroll Walk is installed.
- **Item highlights in the creative item list work with Smooth Scrolling again** (22 Dec): Smooth Scrolling 3.1.3
  (26.4) and 3.0.4 (26.3) draw the rows they scroll through the list's own slots, so the highlights cover them. The
  mod recognises such a version by looking into its files. With older versions, and those for 26.2 and 26.1.2, the
  list stays without highlights, as before. (First seen in a build Smooth Scrolling's author made for this on 20 Dec.)
- **Two switches moved to Presentation Tweaks** (20 Dec): `clean_name_tags` (name tags without
  their dark background) and `hide_own_effect_particles`. They only change how the game looks, which is what the
  sister mod is for. The two name tag keys (Hide name tags, Show own name tag) stay here. The old lines in
  `config/convenience-tweaks.properties` are left in place and no longer read; Presentation Tweaks takes their
  values over at its first start. Without Presentation Tweaks installed the two tweaks are gone.
- **Mod icon:** a silver gear on blue, own pixel drawing in the style of the Sky Fade icon, matching Presentation Tweaks and
  Keycaps. (24 Dec)
- **Less work per frame for item highlights:** an item's name, tags and rarity are no longer turned into text
  again for every rule in every slot on every frame; the name is worked out once per item type. Rules and results
  are the same. The settings file is read once when the switches are loaded, not once per switch.
- **New item marks no longer jump to an old stack:** when a marked stack leaves its slot, the mark only moves to a
  slot that has just gained that item (it was empty, held something else, or held fewer), first to one that gained
  exactly as many. Throwing the new stack away no longer marks an older stack of the same item. Sorting and
  moving by hand still carry the mark along.
- **Fixes after two code reviews (19 Dec):**
  - New item marks let go of a world or server as soon as it is left; before, they held on to it until the next
    pickup somewhere else, which kept that world in memory.
  - A settings file with a broken line (a malformed `\u` escape) no longer stops the settings from loading: the
    switches count as on, a warning goes to the log, and the file is left as it is until a switch is changed in
    the game. The file is read and written as UTF-8, so hand-added lines with accented letters or backslashes
    survive. Comment lines added by hand are still not kept when the mod writes the file.
  - Elytra swap only picks gliders that are worn on the chest (a modded glider for another slot was picked and
    then refused by the game).
  - Double doors: both doors also open when Axiom sends the click itself (Force Place, No Updates, a symmetry, or
    Infinite Reach on doors further away). Until 24 Dec only the clicked door moved then.
  - Double doors: the door's state from before the click belongs to that one click, so a click another mod
    starts in the middle of it can't make the second door stay shut.
- **Flying speed** works in spectator mode too: hold the Flying speed key and scroll, from 0.05x to 20x. The game's
  own spectator scroll (the wheel without the key, up to 4x) still works, and the speed it sets is kept.
- **Flying speed:** pressing the Flying speed key (Left Alt) while flying shows the current speed at once, before
  the wheel is turned.
- **Compass letters** follow the game's language (É, K, D, Ny in Hungarian; all 17 languages have their own).
- **Locator on XP bar:** with the switch on, the locator shows even without waypoints, so the compass letters are
  always there. (Fixed on 19 Dec: the first files of that day showed nothing unless a player or compass marker
  existed.)
- **No enderman grief** (`no_enderman_grief`, In the world group; the button reads "Endermen take blocks: OFF"):
  endermen don't pick up blocks. Works in singleplayer and in worlds opened to LAN, where the world's server runs in
  your game; on other servers the server decides. Replaces the No Enderman Grief data pack in the packs. On in all six
  versions. (Added on 19 Dec; the 1.0.0 files were replaced.)
- **Player heads and compass letters** (part of `locator_on_xp_bar`, Screen group): on the locator, each player's dot
  shows that player's face, and N, E, S and W mark the directions, on the locator bar and on the XP bar alike. The
  face is 8x8 at full size, sharp at any GUI scale, with a one-pixel frame in the dot's colour, and gets smaller with
  distance in the game's own steps. Based on Head Locator (MIT); left out when Locator Heads is installed. Not in
  1.21.1. (Added on 19 Dec; the 1.0.0 files were replaced.)
- **Locator markers** (`locator_markers`, Screen group; OFF, Compasses, With raids, default With raids): lodestone
  compasses and the recovery compass in your inventory, offhand or a bundle get markers on the locator, and with
  raids, so do the raiders your game knows of while the raid bar is on screen, shown as a pillager's head from the
  game's own texture. Added on your side only, so it works on servers. The compass part and its marker pictures are taken from Locator Lodestones (MIT); its licence and Head
  Locator's are in the jar's licenses folder. Not in 1.21.1. (Added on 19 Dec; the 1.0.0 files were replaced.)

- **Settings screen:** the game's own options screen (as Video Settings): four groups with headings (Hotbar and
  inventory, In the world, Screen, Chat and menus), two columns, scrolling when the window is short. Clearer names
  (Show hotbar keybinds, Mark new items, Show previous searches, Recipes for missing items, Auto swap elytra and so on);
  the hotbar keys show Left or Right; the two hotbar scroll switches are one button (OFF, Hotbar, Axiom); Name tag
  background, Own effect particles, Screenshot message and Experimental warnings show OFF while the tweak is on. Names
  in all 17 languages use the game's own words and fit the buttons. (Added on 17 Dec; the 1.0.0 files were replaced.)
- **Sorted enchantments** (`enchantment_order`, Hotbar and inventory group): the enchantments in an item's tooltip
  are listed from the highest level they can have down, then by name in the game's language. Your game sorts them,
  so it works on servers too, where the Better Enchantment Order data pack doesn't reach. (Added on 18 Dec; the 1.0.0
  files were replaced.)
- **Flying speed on scroll** (`fly_speed_scroll`, In the world group): in creative flight, hold Left Alt (a new key
  in Controls) and scroll to fly from 0.05x to 20x the normal speed (steps of 0.05 below 1x, 0.5 above); shown
  above the hotbar. Counted from the game's
  normal speed, so a fast speed that Axiom saved in the world isn't sped up twice; in singleplayer that saved speed is
  set back to normal when the world opens. Off while Fly Speed Modifier,
  Creative Fly, Axiom or another flying speed mod is installed. (Added on 18 Dec; the 1.0.0 files were replaced.)
- **Commands in hardcore** (`commands_in_hardcore`, Chat and menus group): "Allow Commands" on the World Options
  screen can be switched on in a hardcore world again, as with Open to LAN before 26.2 (26.2 to 26.4; on 26.2 also on
  the Open to LAN screen). Game rules, game modes and the difficulty stay locked. (Added on 18 Dec; the 1.0.0 files
  were replaced.)
- **Item highlights** (`item_highlights`, Hotbar and inventory group): chosen items get a soft coloured background
  in their slot, in every inventory screen (also in creative mode) and on the hotbar. The rules are in
  config/convenience-tweaks-highlights.json (fields as in the Highlights mod, so its rules can be copied; changes
  show within a second). Defaults: totems, maces and their Wind Burst and Density, golden apples, diamonds,
  emeralds, gold and netherite ingots, elytra, rockets, ender pearls, shulker boxes in their dye colour, potions in
  their own colour, epic items and enchanted items. The new item frame pulses in the highlight colour. Off while
  Highlights, Item Borders or Highlighter V2 is installed. With Smooth Scrolling installed, the creative item list
  has no highlights (26.1.2 to 26.4), as Smooth Scrolling draws some of its rows itself. (Added on 18 Dec; the 1.0.0
  files were replaced.)
- **Backup before upgrade** (`backup_before_upgrade`, Chat and menus group): a world last played in an older
  Minecraft version gets the game's backup question before it opens (Create Backup and Load / I Know What I'm
  Doing!), as the game does in snapshots. Without it, such a world opens at once and is upgraded for good. Off while
  Cherished Worlds 15.2.0 or later is installed, which does the same with its own setting. (Added on 18 Dec; the 1.0.0
  files were replaced.)
- **New item marks:** the frame is softer; it pulses between 20 and 60 percent opacity instead of 35 and 100. (Added
  on 18 Dec; the 1.0.0 files were replaced.)
- **Unused options are always kept:** the `keep_unused_options` switch is gone; options.txt always keeps the lines of
  mods that are not installed right now.

First release. The tweaks were first written for Vanilla Finest Helper and moved here before they were released
there, so they can be used without the modpack.

- **Searches keep their text** (`keep_searches`): the creative inventory and the recipe books; right click empties
  the field.
- **No own potion particles in first person** (`hide_own_effect_particles`).
- **Log stripping only with Shift** (`strip_logs_only_with_shift`).
- **Double doors** (`double_doors`): opening or closing one door of a pair by hand also clicks the other door,
  from your game, so it works on servers without the mod and never through redstone; copper doors pair whatever
  their oxidation or wax. Pairs that builders placed from the side, which look closed while the game calls them open,
  move together too.
- **Ghost ingredients show their recipe** (`ghost_ingredient_recipes`): a click with an empty cursor on a missing
  ingredient in the crafting grid places that ingredient's recipe, a key (Backspace at first) goes back. For a group
  such as "any planks" every item of the group counts: a recipe you can craft now first, then one for the item shown,
  then any in your recipe book. With an item on the cursor the click places it as usual; with no crafting recipe (a
  smelted item, say) the ghost recipe stays. Not on 1.21.1.
- **Flying goes on when you touch the ground** in creative (`keep_flying_on_ground`).
- **No hotbar wrap** (`no_hotbar_wrap`); bundles still wrap. With Axiom, the scroll goes on from slot 9 into Axiom's
  builder tool slot and stops there (`hotbar_axiom_slot`).
- **No experimental settings warnings** (`no_experimental_warnings`).
- **Elytra swap** (`elytra_swap`): a jump in the air puts on the best elytra from the inventory in place of the
  chestplate, so the same jump starts the glide; landing puts the best chestplate back (scored as in JJElytraSwap: enchantments count). A key switches it on and
  off.
  - An elytra that fails in flight is replaced with the best other one from the inventory and the glide goes on, also
    when you put it on yourself (24 Dec, not tried in the game yet). Until now it took a jump in the air.
  - A nearly worn-out elytra (fewer than five durability points) is only put on when there is no other, whatever its
    enchantments (24 Dec, not tried in the game yet). One with Mending and three points left could end the
    glide for up to a second while a good one was in the inventory. If all are that worn, four points go before three.
- **Clean name tags** (`clean_name_tags`): name tags without their dark background.
- **Hotbar keys** (`key_overlay`): each hotbar slot shows its key, small, at top left (default) or top right, or
  not at all; labels are the same in every language and only rebuilt when a key changes.
- **Locator on XP bar** (`locator_on_xp_bar`): the XP bar stays when waypoints are around, with the locator's
  dots (or Head Tracker's heads) drawn on it and on the horse jump bar, under the level number. Not in 1.21.1.
- **Silent screenshots** (`silent_screenshots`): a saved screenshot plays the menu click instead of writing a chat
  message; the message goes to the game log, and a failed save still shows in the chat.
- **Keep unused options** (`keep_unused_options`): lines of `options.txt` that no installed mod reads are
  written back after every save, so a mod's keys and settings survive while it is removed.
- **Statistics search** (`stats_search`): a search box next to Done on the statistics screen filters the General,
  Items and Mobs lists by name; the open tab and the item sorting stay. With Language Reload's Multilingual Search,
  names in the other selected languages match too. Not in 1.21.1.
- **New item marks** (`new_item_marks`): a picked up item gets a thin gold frame, pulsing between faint and about
  half strength, in its inventory slot, in inventory screens and on the hotbar, until you click the slot or select
  it. Unlike Highlighter, the frame follows the item when the inventory is sorted (ClientSort) or the item is moved.
- **Longer chat history** (`longer_chat_history`): 1,000 chat lines and sent messages instead of 100, in memory
  only, emptied when you leave a world or server as in the game.
- **More saved commands** (`longer_command_history`): up to 500 commands in `command_history.txt` instead of 50;
  server login commands with passwords (`/login`, `/register` and the like) are never saved, and old ones are
  dropped from the file.
- **Keys** in Controls, in their own "Convenience Tweaks" section: hide all name tags, show your own name tag in
  third person, elytra swap on/off (no key at first), ghost ingredients back (Backspace at first). The states are
  kept in the settings file. The name tag keys change each renderer's own name tag check, so they work next to
  Essential and its "Show own nametag" setting: with that setting off, the own name tag key still shows your name
  tag; with it on, your name tag stays shown and the hide key hides it together with the others.
- A tweak stays off only where running it next to another mod that does the same would go wrong:
  - double doors: Double Doors, Open Together, Double Doors Lite, Smooth Double Doors, Assorted Double Doors,
    Connected Doors, Connected Doors Continued and the mod versions of KS Double Doors and the Double Doors data pack;
  - elytra swap: JJElytraSwap, Auto Elytra, Quick Elytra, ElytraWEEE and Legit Elytra Swap;
  - locator on XP bar: DualBar, XDBar, Always On Locator Bar, Dont Disrupt My Locator Bar, Toggleable Locator,
    Locator Compass, RPG Locator Bar and Locator Bar (reworked);
  - hotbar keys: Key Overlay and Keyboard Layers;
  - new item marks: Highlighter; statistics search: Search Stats; silent screenshots: Essential.
  The settings screen shows the name the other mod gives itself. Tweaks that would only do the same thing twice
  (the Client Tweaks ones, flying, hotbar wrap, experimental warnings, name tags, unused options, Silent
  Screenshots) stay on. Longer chat and command history chain with More Chat History, Longer Chat History and Chat
  Patches; the higher limit wins.
- **Settings screen** from Mod Menu's Configure button: an on/off button per switch (hotbar keys cycles through
  off, top left and top right) with its explanation as a tooltip; switches that cannot work in this game are greyed
  out with the reason. On short screens the rows close up, and Done moves next to the last switch when it would not
  fit below them. English, Hungarian and 15 more
  languages (German, French, Spanish, Brazilian Portuguese, Italian, Polish, Czech, Dutch, Russian, Ukrainian,
  Turkish, Japanese, Korean, Chinese simplified and traditional); not checked by native speakers.
- For Minecraft 26.4, 26.3, 26.2, 26.1.2, 1.21.11 and 1.21.1.
