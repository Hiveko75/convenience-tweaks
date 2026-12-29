# Convenience Tweaks

Small gameplay tweaks for Minecraft (Fabric, client side), each with its own switch. Made for the Vanilla Finest
modpacks and released on its own as well. Versions: 26.4, 26.3, 26.2, 26.1.2, 1.21.11 and 1.21.1, one jar each.
No other mod is needed besides Fabric Loader.

## The tweaks

All are on (hotbar keys at the left) except `pvp_mode` and `see_in_the_dark`, which are off until you switch them on. Each can be switched on or off on the settings screen, which Mod Menu's Configure button opens
(Mod Menu is optional; without it there is no button). The screen is the game's own options screen, the one Video
Settings uses: four groups (Hotbar and inventory, In the world, Screen, Chat and menus) with a heading each, two columns,
and a list that scrolls when the window is short. Each button's tooltip says what it does. The two hotbar scroll switches
are one button there, "Hotbar scroll stops": OFF, Hotbar or Axiom (Axiom only when Axiom is installed). Three buttons
name what the tweak takes away and show OFF while the tweak is on: Screenshot message (`silent_screenshots`),
Experimental warnings (`no_experimental_warnings`) and Endermen take blocks (`no_enderman_grief`). A change there
counts at once. The switches are also in
`config/convenience-tweaks.properties`, written with every switch the first time the game starts; a change made in
the file by hand counts after a restart.

On the settings screen a switch is greyed out, with the reason in its tooltip, when its tweak cannot work in this
game: a mod that clashes with it is installed (see "Together with other mods"), the Minecraft version lacks what it needs (ghost ingredients on
1.21.1). The screen uses only the game's own widgets, so it looks the same as Minecraft's options. Texts in English, Hungarian, German, French,
Spanish, Brazilian Portuguese, Italian, Polish, Czech, Dutch, Russian, Ukrainian, Turkish, Japanese, Korean and
Chinese (simplified and traditional), with the game's own words for its things in each language.

| Switch | What it does |
|---|---|
| `keep_searches` | The creative inventory's search and each recipe book's search (crafting, furnace, blast furnace, smoker) keep their text until the game closes. A right click on the search field empties it. |
| `strip_logs_only_with_shift` | An axe strips a log, wood, stem, hyphae or bamboo block only while Shift is held. Scraping and unwaxing copper are not affected. Works on servers too. |
| `double_doors` | Opening or closing one door of a pair by hand also opens or closes the other one. The partner is the door beside it whose panel stands in one line with this one and swings to the other side: the same door block (copper doors pair whatever their oxidation or wax), the same half, and looking as open as the clicked door did. Doors placed from the side, which look closed while the game calls them open, pair too, unless there is a full block right behind them. Your game sends an ordinary second click for it, the same as clicking it yourself, so it works in singleplayer and on servers without this mod, and redstone never triggers it. It follows the game's own rules: iron doors don't open by hand, and sneaking with an item in hand uses the item. The second click is only sent when the server will accept it from where you stand. With Axiom's Infinite Reach it is also sent for a pair further away. Servers with anti-cheat plugins may notice a click on a block you are not looking at, and some servers forbid mods that send extra actions; switch it off there. |
| `open_behind_signs` | A right click on a wall sign, a banner or an item frame opens the chest, furnace or other block with a screen that it hangs on, whatever you hold, so you can go straight to the barrel behind a frame with the items you want to put in. While you sneak, or with nothing to open behind it, the click stays on the frame, banner or sign. Dye, ink, glow ink and honeycomb go on a sign without sneaking, because the game doesn't use items on a sign while you sneak. A chest that can't open (a block on top) and an ender chest are not opened. The game sends an ordinary click on the block behind, so it works on servers too. In a world you open to others, it also works for guests who don't have this mod. |
| `hit_through_plants` | Tall grass, flowers and other blocks you can walk through don't stop a hit on the mob behind them, and the plant stays whole. When there is no mob within reach behind it, the plant is the target as usual. A mob that has just died and only plays its death animation is no target either, so it doesn't catch hits meant for the next one. Only your own choice of target changes, so it works on servers too. |
| `ghost_ingredient_recipes` | When a recipe is missing ingredients, clicking a missing ("ghost") ingredient in the crafting grid with an empty cursor places that ingredient's recipe, like clicking it in the recipe book (Shift: as many as possible). For a group such as "any planks" every item of the group counts. With no crafting recipe for it (a smelted item, say) the click does nothing. The "Recipes for missing items: back" key (Backspace at first) goes back. Only recipes of the open recipe book are used, and one you can craft now is preferred. Not on 1.21.1 (its recipe book has no ghost slots). |
| `keep_flying_on_ground` | In creative mode, touching the ground does not end flying, as in Bedrock Edition; you fly along the floor at flying speed until you double jump. Only your own player on your side is changed, so it works on servers too. |
| `no_hotbar_wrap` | Scrolling the mouse wheel past the first or last hotbar slot stops there instead of jumping to the other end. Choosing an item in a bundle with the wheel still wraps. |
| `hotbar_axiom_slot` | (One button with `no_hotbar_wrap` on the settings screen.) With Axiom installed and `no_hotbar_wrap` on: scrolling right from slot 9 goes into Axiom's builder tool slot (right of the hotbar) and stops there; scrolling left goes back to slot 9. From slot 1 to the left the scroll stops at slot 1 instead of jumping to Axiom's slot. A tool that uses the wheel, and Axiom's flight speed on the wheel, still get it. Off: the hotbar stops at slot 9 and Axiom's slot is only reached by its own key. |
| `no_experimental_warnings` | No warning screens about experimental settings: choosing experimental data packs when creating a world, creating such a world and opening one. The backup question for worlds of the old "Customized" type stays. |
| `elytra_swap` | Jump in the air while wearing a chestplate (or nothing) on the chest, and the best elytra from your hotbar or inventory goes on in its place, just before the game checks whether you can glide, so the same jump starts the glide. When you land on the ground or in water, the best chestplate goes back on. An elytra you put on yourself is never taken off for a chestplate. If the elytra you wear fails in flight, the best other one from your inventory takes its place and you keep gliding, also when you put the first one on yourself. The game ends a glide at the last durability point, so the change is made one use earlier, at two points left, and the glide doesn't stop. If it comes too late (a very slow connection, another container open), the elytra is replaced as soon as possible while you are still in the air, and the glide starts again by itself. An elytra with Curse of Binding stays on. The best item is picked by the same scores as JJElytraSwap: an elytra by 3 × Mending + 1 + Unbreaking (an elytra that would break on the next use is skipped, one with fewer than five durability points left is only taken when there is no other, and on a tie the one with more durability left wins), a chestplate by armour + toughness + 2 × Protection + 0.5 × Mending + 0.08 × Unbreaking + 0.25 for a custom name. Nothing happens while another container is open or you hold an item on the cursor, or while you fly in creative, swim, ride or have Levitation. The swap uses normal inventory clicks, so it works on servers too. |
| `pvp_mode` | Off at first. "PvP mode", an extra of `elytra_swap` for fights in the air: while you glide with an elytra that the swap put on, a press of the jump key brings your best chestplate back at once, as the landing would. With no elytra worn the glide ends and you fall, wearing the chestplate. That is what the mace needs: the game allows its smash attack only after a fall of more than 1.5 blocks and only while you are not gliding. Height lost in a steep dive still counts once the glide has ended (faster than 10 blocks a second downward; in a gentle glide the game keeps the counted fall at 1 block), so jump can be pressed at the last moment. The next jump in the air is an ordinary jump in the air again: the elytra goes back on and you glide. So one key takes you out of the glide and back into it. In Bedrock Edition the jump key ends a glide too (there without any swap). Nothing happens without a chestplate in your inventory (the glide goes on and the landing rule stays), with an elytra you put on yourself, while a container is open, or with `elytra_swap` off. Mind the height: a press by mistake drops you until you press again. Works on servers, with the same inventory clicks as the swap. Off together with `elytra_swap` while a mod that clashes with it is installed. |
| `key_overlay` | Each hotbar slot shows the key that selects it, small (scale 0.7, light grey, no shadow or background), in its top left or top right corner: `off`, `top_left` or `top_right`, and the settings button cycles through them. The bottom corners are left out on purpose: the stack count and the durability bar are there. Labels are made from the key itself, so they read the same in every language: SPC, LSH/RSH, LCT/RCT, LAL/RAL, ENT, ESC, TAB, CAP, BSP, F1 and up, number pad keys as their number, mouse buttons as LMB, RMB, MMB, M4 and up; any other key shows the game's name for it, cut to three characters. A label is only made again when that slot's key changes. |
| `locator_on_xp_bar` | When players or other waypoints are around, the game swaps the XP bar for the locator bar a few seconds after your XP last changed. With this switch the XP bar stays, and the locator's dots are drawn on it and on the horse jump bar, right after the bar itself and under the level number. On the locator, wherever it shows, each player's dot shows that player's face, with the hat layer if the player shows it, and the letters N, E, S and W mark the directions at the dots' height. The face gets smaller with distance in the same steps as the game's dots: 8x8 GUI pixels (every skin pixel a whole block of screen pixels) where the game shows its biggest dot, then 6x6, and 4x4 where it shows its smallest; around it a frame one screen pixel wide in the dot's own colour. Everything is placed on whole screen pixels at any GUI scale. Other markers keep their pictures, and the arrows above and below a dot stay. Other locator mods can take over this whole setting, including faces and letters. With the switch on, the locator shows even when there are no waypoints, so the letters are always there. In creative, which has no XP, the locator bar shows as usual. Not in 1.21.1, which has no locator bar. |
| `locator_markers` | More markers on the locator bar, added on your side only, so they work on any server: `off`, `compasses` or `compasses_and_raids` (the default), and the settings button cycles through them (OFF, Compasses, With raids). Compasses: each lodestone compass in your inventory, offhand or a bundle (also a bundle in a bundle) points to its lodestone, and a recovery compass to the place of your last death, when that place is in your current dimension. A colour in the compass's name, such as `#FF0000` or `&c`, colours its marker; otherwise a lodestone marker gets a colour of its own, like a player's dot. With raids: also every raider your game knows of, while the game's raid bar is on screen (not its victory or defeat text). A raider marker shows a pillager's head, taken from the game's own pillager texture while playing (so it follows resource packs): the face without its two top rows and the nose, which hangs one pixel below, 8x9 at 1:1 where the game shows its biggest dot, smaller in the same steps as the faces, without a frame. With Locator Heads, Face Bar or Locator Bar Skins, our raider markers keep the plain dot. The game doesn't tell the client which mobs belong to the raid, so a patrol or a witch nearby gets a marker too, and the client only knows mobs within the server's tracking range. With Locator Lodestones or Raid Bar installed locally, this setting stays off to avoid duplicate waypoints. Not in 1.21.1. |
| `armor_bars` | A tiny durability bar for each armor piece you wear, above the middle of the hotbar, in the gap between the hearts and the hunger bar: boots at the bottom, then leggings, chestplate and helmet. Each bar is 13 GUI pixels wide on a dark strip and has the length and colour of the bar the game draws on the item itself; armor that has not been damaged yet shows a full bar, and armor that can't wear out shows none. The bars sit 6 pixels higher while the level number is shown. Not in creative or spectator mode, and hidden with the HUD (F1). Left out while microDurability Armor Bars or a microDurability mod is installed. |
| `silent_screenshots` | Saving a screenshot (F2) no longer writes "Saved screenshot as ..." in the chat. The menu click sound confirms it instead, and the message with the file name goes to the game log (`logs/latest.log`, as `[Screenshot] ...`). Every other message, including a failed save, still shows in the chat. |
| `stats_search` | A search box next to Done on the statistics screen (Done narrows from 200 to 150 to make room). Typing shows only the general statistics, items and mobs whose shown name contains the text, ignoring case. With Language Reload and its Multilingual Search option on (the option that makes the creative inventory and the recipe book search in every selected language), a row also matches by its name in each of the other selected languages. Each list keeps all of its rows from when the game built it and shows the matching ones, so the open tab stays, the item list's column header stays, and an active sort is applied again to what is shown. The text starts empty each time the screen opens and survives the game rebuilding the lists (when the statistics arrive, or on a resize). Not in 1.21.1, whose statistics screen is the older kind without tabs. |
| `longer_chat_history` | The chat keeps the last 1,000 lines instead of 100 (the game counts the wrapped lines, so a few long server messages can push older chat out quickly), and the up arrow reaches back to your last 1,000 sent messages instead of 100. The chat stays in memory only and is emptied when you leave a world or server, as in the game. |
| `longer_command_history` | The game saves your last 50 commands (lines starting with `/`) to `command_history.txt` in the game folder, so the up arrow finds them after a restart. With this switch it keeps up to 500. Login commands of offline-mode servers, which carry a password in plain text, are never saved: `/login`, `/l`, `/log`, `/register`, `/reg`, `/changepassword`, `/changepass`, `/unregister`, `/unreg`, also with a namespace (`/authme:login`) and in any letter case. Ones already in the file are left out when the game loads it, and the next saved command writes the file without them. Off: 50 commands, login commands saved as in the game. |
| `new_item_marks` | When you pick up an item, a thin gold frame around the item marks the inventory slot it went into, in inventory screens (chests and the like included) and on the hotbar. The frame pulses between faint and about half strength every two seconds. Clicking the slot (left or right button) or selecting it on the hotbar clears it. The mark belongs to the item as well as to the slot: when the item is moved or sorted (by hand or by ClientSort), the frame follows it to the slot it is now in, and while the item is on the cursor the frame waits for it. Item Highlighter, which marks only a slot number, marks whatever item lands in that slot after sorting. Which slot gets the frame: when the server says you picked something up, the count of that item in each slot is noted, and the slots where it grows in the next ticks get the frame, so it works on servers too. Not shown in creative mode. The marks last until you leave the world or server. |
| `item_highlights` | Chosen items get a coloured background in their slot, in every inventory screen (chests, the creative inventory and the like) and on the hotbar and offhand slot. The background is drawn before the item, so the item stays on top; by default a soft background alone (a rim inside the slot can be added with the `style` setting). The new item frame, just outside the slot, pulses in the same colour. The rules are in `config/convenience-tweaks-highlights.json`, written with the default rules the first time; the game checks the file once a second and uses a saved change at once. Default rules, checked from the top: Totem of Undying (red), Wind Burst and Density (purple, before the mace rule so an enchanted mace shows them), Mace (cyan), Enchanted Golden Apple (pink), Golden Apple (orange), Diamond (cyan), Emerald (green), Gold Ingot (yellow), Netherite Ingot and Netherite Scrap (dark), Elytra (light grey), Firework Rocket (orange), Ender Pearl (teal), shulker boxes in their dye colour, potions in their own colour, items of epic rarity (pink), and any other enchanted item or enchanted book (faint purple). The creative screen's scrolling tabs are highlighted too with Smooth Scrolling 3.1.3 (26.4) and 3.0.4 (26.3) or newer. Older versions of it, and those for 26.2 and 26.1.2, draw some of the list's rows without the game's slot drawing, so only some rows would have highlights; with them that list has none, and the hotbar row below it keeps its own. See [Highlight rules](#highlight-rules). |
| `enchantment_order` | The enchantments of an item or enchanted book are listed in its tooltip from the highest level they can have down (5, 4, 3 and so on), and by name within the same level, alphabetically in the game's language. Icons and colours that resource packs such as Blob's Ench Icons put in front of the names don't count in the alphabetical order. In English this is the order of the Better Enchantment Order data pack. The game normally takes the order from the `minecraft:tooltip_order` tag of the world's or server's data; this tweak gives it its own sorted list of every enchantment the world knows instead, so it works on servers too, also for a server's own enchantments. The game's code still writes the lines. Off: the order of the world or server (the game's own, or a data pack's). |
| `fly_speed_scroll` | In creative or spectator mode, while flying, hold the "Flying speed" key (Left Alt at first) and scroll the mouse wheel to fly faster or slower, from 0.05x to 20x the game's normal flying speed, in steps of 0.05 below 1x and 0.5 from 1x up. Pressing the key shows the current speed at once. The speed shows above the hotbar, always with four digits (0.95x, 2.50x, 10.0x) so the text keeps its width while you scroll, and the scroll doesn't change the hotbar slot. The speed always counts from the game's normal speed, never from the speed you have now: Axiom saves its flying speed in the world (the server keeps it with the player), so such a world starts fast without Axiom too, and a mod that multiplies the current speed speeds it up twice. Here the first scroll starts from the real speed (shown as, say, 3x) and each step sets the speed itself. In a singleplayer world, a different speed saved with your player (left over from Axiom, say) is set back to normal once when the world opens, on the game's built-in server, so it is saved that way; vanilla itself never sets a player's flying speed on the server side. The speed you choose is set on your side only and never saved in the world; it is set again every tick while you play (the server resets it when the game mode changes) and forgotten when you leave the world. Switching the tweak off puts back the speed from before the first scroll. In spectator mode the game's own scroll (the wheel without the key, up to 4x) still works, and the speed it sets becomes the chosen one. A plain server pulls you back when you move more than about 10 blocks in one tick, roughly 9 times sprint-flying speed (an estimate from the server code, not tested). |
| `walk_speed_scroll` | On foot, hold the "Walking speed" key (Caps Lock at first) and scroll the mouse wheel to walk slower or normal again: 1.0x, 0.8x, 0.6x and 0.4x the normal speed. 1.0x is the game's own speed, so the tweak then does nothing. Pressing the key shows the chosen speed at once; it shows above the hotbar with one decimal, and the scroll doesn't change the hotbar slot. A change eases in: each tick closes a tenth of what is left, so most of it is there within a second. Sprinting slows down by the same share, because the game's sprint bonus is 30% on top of the walking speed. Not while flying in creative or spectator mode. The speed is set on your own player on your side only, at the start of each of its ticks, by multiplying the base walking speed the game or the server gave; a value the server sends later is multiplied in turn, so a speed set by a server or a command is kept. Nothing is saved with the world, it works on servers, and the speed is back to normal when you leave the world; dying and changing dimension keep it. As with any slower walking speed, the field of view narrows a little unless "FOV Effects" (Accessibility Settings) is turned down. In singleplayer, a base walking speed below normal that is saved with the player is set back to normal once when the world opens: the Scroll Walk mod leaves its slowed speed in the save, and nothing would raise it again without that mod. A speed lowered on purpose with `/attribute` in a singleplayer world is reset too. Left out while Scroll Walk is installed. |
| `commands_in_hardcore` | In a hardcore world, "Allow Commands" on the World Options screen (pause menu) can be switched on. Minecraft 26.2 to 26.4 grey it out there unless you already have commands; 26.1.2 and older let the Open to LAN screen switch commands on in any world, so the switch is greyed out there ("This Minecraft version doesn't lock it"). On 26.2 the Open to LAN screen has the same lock, which is lifted too; its game mode button for other players stays locked. Only the button's hardcore check is changed: game rules, game modes and the difficulty stay locked, and the world stays hardcore (one life). The server has no hardcore check for commands of its own (read in the 26.3, 26.4 and 26.4.1 code). |
| `see_in_the_dark` | Off at first. Makes the "See in the dark" key work (G at first; the Controls menu, Convenience Tweaks): one press lights up everything you see, at night, in caves and in every dimension, the next press brings the normal light back, and the new state shows above the hotbar. In every game mode; the state is kept in the settings file (`seeing_in_the_dark`). Without a shader pack the game's light is made as with Night Vision at full strength and the brightness setting at 100%, without touching the setting; sky and fog keep their colours. With a shader pack, Iris hands it the same `nightVision` value as with the potion, so the brightness depends on the pack. You don't get the effect itself: no icon, nothing is sent to the server, mobs spawn as usual, and the Darkness effect still darkens the view. From 1.21.11 on the game's own "Quick Actions" key is G at first too; change one of them if you use both. Some servers don't allow this kind of help. |
| `no_enderman_grief` | Endermen don't pick up blocks any more, so they can't carry off pieces of your builds or the land; one already carrying a block still puts it down. The pick-up is decided by the world's server, so this works where that server runs inside your game: singleplayer and worlds you open with "Open to LAN". On other servers the server decides (a server can use a data pack such as No Enderman Grief). It stops the pick-up itself, so blocks that other data packs add to the endermen's list are not taken either. The settings button reads "Endermen take blocks" and shows OFF while this is on. |
| `backup_before_upgrade` | Before a world last played in an older Minecraft version opens, the game asks first and offers a backup, with its own screen and texts ("Do you really want to load this world?", both version numbers, Create Backup and Load or I Know What I'm Doing!). The game itself asks only for worlds from a newer version, in snapshots, and when the save files must be reorganised; a world from an older release is otherwise opened at once and upgraded for good. Also for worlds opened through One World Folder, which uses the game's own way of opening worlds. Worlds with no version saved (very old ones) keep the game's own conversion screen. Off while Cherished Worlds 15.2.0 or later is installed, which asks the same question with its own setting. |

Two switches moved to the sister mod [Presentation Tweaks](https://github.com/Hiveko75/presentation-tweaks) on
20 Dec 2026, which holds the tweaks that only change how the game looks: `clean_name_tags` (name tags without their
dark background) and `hide_own_effect_particles`. Their lines may still stand in
`config/convenience-tweaks.properties`; this mod no longer reads them, and Presentation Tweaks takes their values
over the first time it starts. The name tag keys below stay here.

### Happy Ghast

In the builds for Minecraft 1.21.11 and 26.x (1.21.1 has no Happy Ghast). Better Happy Ghast Controls
(`ghastcontrols`) handles all three settings. Happy Ghast Control (`happyghastcontrols`) takes over flight and boost
because it also multiplies riding input. Happy Ghast Parking takes over Prevent roaming so an unparked ghast can roam.

| Setting | At first | What it does |
|---|---|---|
| `happy_ghast_controls` | `true` | For the pilot of a harnessed Happy Ghast: hold Sneak to descend, press it twice within five ticks (a quarter of a second) to dismount, hold Jump to rise at full speed. Sprint, or a double tap of Walk Forward within the game's sprint window, boosts until Walk Forward is let go. Flying backwards is as fast as forwards. Passengers keep the game's controls. |
| `happy_ghast_speed_boost` | `3.0` | How many times faster the boost flies forward. The button goes from 1× to 5×; the file also takes decimals. 1× means no boost. |
| `happy_ghast_prevent_roaming` | `true` | In singleplayer and in a world you open to LAN, a harnessed Happy Ghast with no rider and no lead picks no new random place to float to. A flight it has started is finished; food, leads and its escapes from water, lava and walls work as before. Independent of the flight controls. |

With the game's Sneak option set to Toggle, the game reports the key as down after one press and up after the next.
Each press counts there: one press starts the descent, the next stops it, two quick presses dismount.

The mod changes only the input the game asks the pilot for; turning, drag, collisions and the packets are the
game's. It scales input, so it promises no fixed speed, and a server can correct the movement (use 1× there if it
does). Nothing is saved on the Happy Ghast, and nothing is changed on a remote server.

## Keys

In Controls, in their own "Convenience Tweaks" section, all changeable there. The first four start without a key so
they never clash with another mod's key (the Vanilla Finest packs set Left Alt + F9 and Left Alt + F10 for the name
tag keys through Multi Key Bindings). A press of one of them switches a state and shows it above the hotbar; the
states are kept in `config/convenience-tweaks.properties` (`name_tags_hidden`, `own_name_tag_shown`, both off at
first).

| Key | Default | What it does |
|---|---|---|
| Hide name tags | none | No name tags at all, for players, named mobs and armour stands, and your own too, even with "Show own name tag" on. Fewer name tags also means less to draw. |
| Show own name tag | none | Your own name tag above your head in third person (the game never shows it). Not in first person and not with the HUD hidden (F1). |
| Auto swap elytra on/off | none | Switches `elytra_swap`, as the settings screen does. |
| Open behind signs on/off | none | Switches `open_behind_signs`, as the settings screen does. |
| Flying speed (hold and scroll) | Left Alt | Held while scrolling in creative flight: changes the flying speed (`fly_speed_scroll`). Not there while another flying speed mod is installed. |
| Walking speed (hold and scroll) | Caps Lock | Held while scrolling on foot: changes the walking speed (`walk_speed_scroll`). Caps Lock as the Vanilla Finest packs had it for Scroll Walk. It can be set to the same key as "Flying speed": only one of the two applies at a time. Not there while Scroll Walk is installed. |
| See in the dark on/off | G | Lights up everything you see, or brings the normal light back (`see_in_the_dark`; works only while that switch is on). G as the Vanilla Finest packs had it for Lumina and Gamma Utils. |
| Recipes for missing items: back | Backspace | In a crafting screen after a ghost ingredient click: back to the recipe before. Not while the recipe book's search field is being typed in. Not on 1.21.1. |
| Next music track | none | Stops the background music and starts a new track at once. The game picks it from the music that fits the moment (biome, dimension, creative mode), as it picks the next track by itself, so resource packs that change the music lists apply. Not there while Simple Music Control is installed, which has its own key for this. It came from Modpack Patches on 27 December 2026. |

Always on, without a switch: `options.txt` only keeps what the installed mods read, so the keys and settings of a mod you
remove for a while, or one that isn't in this edition, would be gone after the next save. Convenience Tweaks writes them
back after every save. The options as the game loaded them (after its own upgrade of the file to the current version, so
a renamed option isn't kept twice) are compared with the file it just wrote, and every line it left out is appended
unchanged. A mod you remove for good leaves its lines behind; they do nothing. An old `keep_unused_options` line in the
settings file is no longer read.

## Together with other mods

When two mods handle the same action or draw over each other, Convenience Tweaks leaves the affected setting
and its keys to the other mod. The grey button keeps your saved choice. Its tooltip names the mod.
Detection happens at startup, even if the other mod has its own off switch. Removing it restores your choice
on the next launch. Server-only installations and standalone data packs are invisible to the client.

| Setting | Other mods and reason |
| --- | --- |
| Show previous searches | Persistent Inventory Search 3.0 controls both searches and right-click clearing. Restoring our copy would ignore its choices. Earlier creative-only versions keep control of creative text alone. Keep Recipe Search uses one query across books, so we stop saving and restoring our per-book queries with it. Right-click clearing stays available when only text restoration is taken over. |
| Longer chat history | Chat Patches supplies its configured length for all three lists, including limits below 1,000. Its setting takes precedence. |
| More saved commands | Extended Command History and CommandHistoryContext replace the method that evicts old commands. The switch becomes **Filter login commands** and keeps its saved value. When enabled it still filters commands on entry and removes login commands loaded from the vanilla file. It does not clean other mods’ private history files. |
| Hide name tags | Toggle Nametags can cancel name tag drawing even after our key turns names back on. It takes over both name tag keys. |
| Show own name tag | Toggle Nametags, Third Person Nametags, SelfNametag and My Name Tag can each force the local name to appear even when our key turns it off. Mods that only show your own name leave Hide name tags available. |
| Double doors together | Double Doors, Open Together, Double Doors Lite, Smooth Double Doors, Assorted Double Doors, Connected Doors and Continued, KS Double Doors, Geo's Double Doors, Twin Doors, Better Doors, Doorchestra and DoorsReloaded. Our second click can undo the other mod's action. The checks include mod versions of door data packs. Turn this off manually on a server that already opens pairs. |
| Auto swap elytra and PvP mode | JJElytraSwap, Auto Elytra, Quick Elytra (including its earlier Quick Hotkeys ID), ElytraWEEE, Legit Elytra Swap, Elytra Assistant, NC Elytra Utils, NCControlUtils, Utils Swap, ElytraFlow, Elytra Regear and Elytra Replacer can act on the same chest slot during takeoff, landing or replacement. This covers the whole setting even if the other mod handles just one of these actions. |
| Locator on XP bar | DualBar, XDBar, Always On Locator Bar, Dont Disrupt My Locator Bar, Toggleable Locator, Locator Compass, RPG Locator Bar, Locator Bar (reworked), Reworked Locator, Locator Tweaks, Locator Border, CardinalHUD, Player Locator Plus and CrowBar can draw a second overlay or override which bar is shown. Head Locator, Locator Heads, Player Locator Bar Heads, Locator Colors, LocatorBar Extended, Face Bar and Locator Bar Skins can draw letters twice or replace the same player icons. Locator Menu GUI shares an ID with Reworked Locator and stays compatible. |
| Locator markers | Locator Lodestones and Raid Bar register their own waypoints for the same targets. Other locator checks leave this setting available. With a mod that redirects the sprite call, our raiders use ordinary dots. |
| Show hotbar keybinds | Key Overlay, Keyboard Layers, Hotbar Keybinds, VisualKeybinds, Show Keybinds, HotbarSlots, Hud Keys and Keybind Viewer put labels on the same slots. Scrolling stays available. |
| Mark new items | Item Highlighter and PickupHighlight already mark pickups. |
| Highlight items | Highlights, Item Borders, Highlighter and Highlighter V2 already decorate matching slots. Item Highlighter and the rule-based Highlighter mods share the ID `highlighter`. Their class files identify which setting they replace. |
| Search in statistics | Search Stats adds its own search box. |
| Backup before upgrade | Cherished Worlds 15.2.0 and later in the checked packs offers backups for all worlds, favourites or none. Our prompt would override that choice. Version 10.1.1 on 1.21.1 has no such prompt. |
| Screenshot message | Essential supplies its own sound, preview and message settings. CopyPic needs the saved-screenshot message for its Copy button. |
| Flying speed on scroll | Fly Speed Modifier, both Creative Fly mods, Axiom, Fly Speed Change, FlightSpeed, Fly Boost, Accelerate and Bedrock Flight override or multiply flying speed. |
| Walking speed on scroll | Scroll Walk writes walking speed every tick. |
| See in the dark | Lumina, Gamma Utils, both Full Brightness Toggle mods, [FullBright](https://modrinth.com/mod/fullbright-by-ext) and Full Bright + can toggle the same light with the same key. Other mods using the ID `fullbright` keep their own shortcuts. |
| Open behind signs | Reach Behind, the ClickThrough variants with ID `clickthrough`, Click Ignoring and Unobstructed redirect frame or sign interactions. A second redirect can bypass their rules for sneaking and held items. |
| Hit through plants | Cut Through, Attack Through Grass, CleanCut and SwingThrough select targets through blocks. Our choice of target can bypass their selection rules. |
| Armor bars | microDurability Armor Bars and the microDurability mods draw bars in the same position. |

Happy Ghast controls and the Next music track key have their own checks described above.
The [conflict list](src/main/java/io/github/hiveko/conveniencetweaks/Overlaps.java) uses Fabric IDs and, for shared IDs, class files.

Client Tweaks can run alongside the search, potion particle, log stripping and ghost ingredient tweaks.
If both mods handle a ghost ingredient click or the back key, they place the same recipe twice with the same result.

Other compatible mods include A Minor Convenience, Disable Hotbar Wrap, Yeetus Experimentus, Silent
Screenshots, Remember My Txt, Better Enchantment Order (the tweak's list replaces its tag where tooltips are written). More Chat History and Longer Chat History can still raise the chat limit above 1,000.

## Highlight rules

`config/convenience-tweaks-highlights.json` has `"style"` (`FILL`, the default; `FILL_AND_BORDER` or `BORDER`), `"enabled"` and a
list of `"rules"`. The fields are those of the Highlights mod, so its rules can be copied over:

| Field | Meaning |
| --- | --- |
| `name` | Any text; named in the log when the rule can't be read. |
| `type` | `ITEM_ID`, `HAS_TAG` (an item tag), `HAS_SPECIFIC_ENCHANTMENT`, `HAS_ENCHANTMENT` (any enchantment, also on enchanted books), `RARITY` or `ALWAYS`. |
| `value` | One or more item ids, tags, enchantments or rarities (`common`, `uncommon`, `rare`, `epic`), separated by commas or as a JSON list. Without a namespace, `minecraft:` is meant. |
| `color` | `"#RRGGBB"`, a number as Highlights writes it, or `"item"`: a potion's own colour, a shulker box's dye colour. |
| `opacity` | 0 to 100 (default 30). With `FILL_AND_BORDER` the rim is twice as strong; with `BORDER` the rim has this opacity. |
| `min_level` | For `HAS_SPECIFIC_ENCHANTMENT`: the lowest level that counts (default 1). |
| `priority` | Higher first; equal priorities keep their order in the file. The first rule that matches decides. |
| `renderInHotbar` | `false` leaves the rule out on the hotbar. |
| `enabled` | `false` skips the rule. |

A rule that can't be read is skipped and named in the game log; the others still work. Delete the file to get the
default rules back.

## Cost in the game

The switches are read once and kept in memory. The checks run only when their action happens: a search, a click in
the recipe book, a right click with an axe on a block, a mouse wheel turn over the hotbar, creating or opening a
world. Some run more often and are a few field reads each: flying on the ground (when the game asks whether your own player stands on the ground,
and only while you fly in creative), the name tag checks (once per entity that has a name tag, per frame) and the
keys (once per tick). Hotbar keys draws nine short labels per frame and nothing else (Key Overlay builds each label from the key's
translated name every frame, with a dozen lower-case copies and two regular expressions per slot). New item marks costs nothing while no slot is marked; with marks,
36 slot checks per tick and one small frame per marked slot on screen. Item highlights costs nothing while it is
off; otherwise, for each drawn slot with an item, the rules are checked from the top until one matches (an id or
enchantment compare each; a tag rule walks the item's tags), and a matching slot gets one or five filled rectangles.
Once a second the rule file's modification time is read. Backup before upgrade compares two numbers when a world is
opened. Locator on XP bar
draws the locator bar once more per frame, only while it is wanted on the XP or jump bar, with one
locator bar kept for the whole session; the heads look each player dot up in the player list (one map lookup per
dot per frame), and the letters are four angle sums per frame. The locator markers do nothing per tick for the
compasses until the inventory changes; then the inventory and offhand (41 slots) and the bundles in them are read
once, at the next tick. For the raiders, the boss bars on screen (usually none or one) are checked once per tick;
the raiders come from a list the game fills as it starts and stops tracking mobs, so nothing searches the world, and
during a raid a raider's marker is only replaced when that raider moves to another block. Keep unused options reads `options.txt` back once after each save of the
game's options. Double doors looks at the block once before and once after each right click on a block, and only does more
when that block is a door. The chat limits are checked when a chat line or sent message is added, the command history
when you send a command. A full chat history of 1,000 lines takes more memory than 100 (not measured), but the game draws
only the visible lines, so it costs no drawing time. The elytra swap searches the inventory (36 slots) at the jump, at the landing
and, at most four times a second, while the elytra you glide with is about to fail; otherwise it checks a few things per
tick, and only while you glide or while a swap is waiting for the landing.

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

The elytra swap: from 1.21.11 a jump in the air calls `tryToStartFallFlying`, on 1.21.1 the game reads the chest
slot for an elytra instead, so 1.21.1 hooks that read; an elytra is any item with the glider component from 1.21.11,
the elytra item on 1.21.1. Inventory clicks are `handleInventoryMouseClick` up to 1.21.11 and `handleContainerInput`
on 26.x. The name tags: 1.21.1 decides and draws them in `EntityRenderer.render`; 1.21.11 and 26.1.2 decide in
`extractRenderState`, 26.2 and newer in `extractNameTags`. The keys' own Controls section is registered as a category from 1.21.11 on; 1.21.1 sorts sections by a
fixed table, so the section is added to that table. What differs sits in
`GameCompat` and the mixins of each `platform/mc<version>/` folder.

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

## Credits and Licences

Hiveko reserves all rights to the [original work](LICENSE). The following components retain their MIT
licences. The JAR includes the full notices in `licenses/`.

- [Head Locator (HeadTracker)](src/main/resources/licenses/head-locator.txt) by Kartonekk provided the
  player heads and compass letters on the locator bar.
- [Locator Lodestones](src/main/resources/licenses/locator-lodestones.txt) by Pneumono_ provided the
  compass markers and their artwork.
- The armour bars are based on [microDurability](src/main/resources/licenses/microdurability.txt) by pajic.

Bug reports and questions are welcome as issues.
