# Changelog

## Unreleased

- **Fix: crash after resetting the keys** (26.x builds). A key without a default (name tags, own name tag, elytra
  swap) was set to key code -1, which on 26.x is not the game's "no key" (that is 0 there). After "Reset" in the
  controls, the game crashed the next time it went back from a menu into the game. The keys now use the game's own
  "no key".
- **Ghost ingredient recipes work for groups of items.** A ghost ingredient such as "any planks" shows one item after
  the other, and only the item shown at the moment of the click was looked up, so a click on a kind of planks you
  had never made did nothing. Every item of the group is checked now: a recipe you can craft right now comes first,
  then one for the item shown, then any recipe in your recipe book.
- **Holding an item, a click on a ghost ingredient puts it there as usual** instead of placing the ingredient's
  recipe.
- **No crafting recipe for a ghost ingredient** (an iron ingot from the furnace, say): the click no longer clears the
  ghost recipe from the grid.

## 1.0.2 (16 Dec)

- **Fix: the game crashed at start next to Essential** (26.2, 26.3 and 26.4 builds). The name tag keys changed the
  name tag check inside the method that draws name tags. Essential changes that method too, and then this change
  found nothing to attach to, which stopped the game. The keys now change the answer of each renderer's own
  name tag check instead, so they no longer touch that method. They work the same as before.
- **Name tag keys next to Essential's "Show own nametag" setting:** both now work together. With Essential's
  setting off, the own name tag key still shows your name tag in third person; with it on, your name tag stays
  shown as Essential wants, and the hide key hides it together with all others. (Before, Essential's setting
  answered first for your own player, so a name tag toggle could not change it.)

## 1.0.1 (16 Dec)

- **Fewer, wider checks for other mods.** A tweak now stays off only where running it next to another mod would go
  wrong, and the check covers more mods that do the same:
  - double doors: also Double Doors Lite, Smooth Double Doors, Assorted Double Doors, Connected Doors, Connected
    Doors Continued and the mod versions of KS Double Doors and the Double Doors data pack;
  - elytra swap: also Auto Elytra, Quick Elytra, ElytraWEEE and Legit Elytra Swap;
  - locator on XP bar: also XDBar, Always On Locator Bar, Dont Disrupt My Locator Bar, Toggleable Locator, Locator
    Compass, RPG Locator Bar and Locator Bar (reworked);
  - hotbar keys: also Keyboard Layers.
  The settings screen shows the name the other mod gives itself.
- The tweaks that only do the same thing twice no longer switch themselves off: the four Client Tweaks ones, flying
  on the ground, no hotbar wrap, no experimental warnings, clean name tags and the name tag keys, keep unused
  options, and silent screenshots next to Silent Screenshots (it still stays off with Essential).
- **Longer chat and command history** use a hook that chains with More Chat History, Longer Chat History and Chat
  Patches instead of clashing with them; the higher limit wins, so they no longer switch off with More Chat History.

## 1.0.0

First release. The tweaks were first written for Vanilla Finest Helper and moved here before they were released
there, so they can be used without the modpack.

- **Searches keep their text** (`keep_searches`): the creative inventory and the recipe books; right click empties
  the field.
- **No own potion particles in first person** (`hide_own_effect_particles`).
- **Log stripping only with Shift** (`strip_logs_only_with_shift`).
- **Double doors** (`double_doors`): opening or closing one door of a pair by hand also clicks the other door,
  from your game, so it works on servers without the mod and never through redstone; copper doors pair whatever
  their oxidation or wax.
- **Ghost ingredients show their recipe** (`ghost_ingredient_recipes`), a key (Backspace at first) goes back; not
  on 1.21.1.
- **Flying goes on when you touch the ground** in creative (`keep_flying_on_ground`).
- **No hotbar wrap** (`no_hotbar_wrap`); bundles still wrap. With Axiom, the scroll goes on from slot 9 into Axiom's
  builder tool slot and stops there (`hotbar_axiom_slot`).
- **No experimental settings warnings** (`no_experimental_warnings`).
- **Elytra swap** (`elytra_swap`): a jump in the air puts on the best elytra from the inventory in place of the
  chestplate, so the same jump starts the glide; landing puts the best chestplate back (scored as in JJElytraSwap: enchantments count). A worn-out elytra
  is replaced at the next jump in the air. A key switches it on and
  off.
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
- **New item marks** (`new_item_marks`): a picked up item gets a small star in its inventory slot, in inventory
  screens and on the hotbar, until you click the slot or select it. Unlike Highlighter, the star follows the item
  when the inventory is sorted (ClientSort) or the item is moved.
- **Longer chat history** (`longer_chat_history`): 1,000 chat lines and sent messages instead of 100, in memory
  only, emptied when you leave a world or server as in the game.
- **More saved commands** (`longer_command_history`): up to 500 commands in `command_history.txt` instead of 50;
  server login commands with passwords (`/login`, `/register` and the like) are never saved, and old ones are
  dropped from the file.
- **Keys** in Controls, in their own "Convenience Tweaks" section: hide all name tags, show your own name tag in
  third person, elytra swap on/off (no key at first), ghost ingredients back (Backspace at first). The states are
  kept in the settings file.
- Each tweak stays off when a mod that does the same is installed: Client Tweaks, A Minor Convenience, Disable
  Hotbar Wrap, Yeetus Experimentus, JJElytraSwap, Toggle Nametags, More Chat History (chat history only), Silent
  Screenshots and Essential (silent screenshots), DualBar, Remember My Txt, Key Overlay, Search Stats, Highlighter,
  Double Doors and Open Together (double doors).
- **Settings screen** from Mod Menu's Configure button: an on/off button per switch (hotbar keys cycles through
  off, top left and top right) with its explanation as a tooltip; switches that cannot work in this game are greyed
  out with the reason. On short screens the rows close up, and Done moves next to the last switch when it would not
  fit below them. English, Hungarian and 15 more
  languages (German, French, Spanish, Brazilian Portuguese, Italian, Polish, Czech, Dutch, Russian, Ukrainian,
  Turkish, Japanese, Korean, Chinese simplified and traditional); not checked by native speakers.
- For Minecraft 26.4, 26.3, 26.2, 26.1.2, 1.21.11 and 1.21.1.
