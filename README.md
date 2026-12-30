# Profit Navigator 0.3.0

Compare 64 noncombat methods across 14 skills using your levels, supplies and RuneLite's Grand Exchange prices.

## Using the sidebar

1. Enable **Profit Navigator** in RuneLite. Click the mint arrow in the right sidebar and open your bank once to count stored supplies. The version appears under the title.
2. Select a skill or look through **All skills**. Click any method to see its inputs and costs. Choose **Set pace** to enter a count and elapsed minutes.
3. For Farming, Thieving and Agility, select **Runs & Sessions** and choose a method. You can enter totals directly or click **Start counting**, play normally, then use **Stop and review**. Check the counts and expenses before saving.

## Runs and sessions

Profit Navigator now covers 14 skills. The 41 previous methods retain the hourly estimator. The 23 additions use a separate session log. Choose a skill under Runs & Sessions or use the skill dropdown. Click a method to expand it.

- **Farming** covers 15 herbs from guam to torstol, including huasca. Compare per-patch costs and the number of herbs needed to break even. The calculator uses one seed and the selected compost for each patch you planted. Include any dead patches, even if the harvest was zero. Count only grimy herbs of the selected crop. Enter travel and additional costs in GP. Select None and include your own compost cost in extras for a nonstandard setup. Empty buckets are not credited. One log represents one crop. Split shared travel costs when entering several crops. The result stays in GP per run, so the time spent growing crops never becomes assumed continuous hourly income.
- **Thieving** covers warriors, guards, Ardougne knights and paladins. Use the success count and the subset that paid double. A doubled pick counts as one success. Paladins pay 80 GP plus two chaos runes per base pick. Only the runes incur GE tax. Fill in food, dodgy necklaces, runes and travel used. Full rogue equipment preselects doubles. Check the count, especially with partial gear.
- **Agility** covers rooftop marks, Brimhaven vouchers, Colossal Wyrm termites and Agility Pyramid tops. One pack yields 100 amylase crystals and costs 10 marks, 60 vouchers or 100 termites. Each record uses only its own tokens. Leftovers stay visible without sale value and do not automatically carry into another record. The arena cost defaults to 200 GP for one entry. Adjust for waivers or extra visits. Tops are valued at 10,000 GP each for the NPC exchange. The Wyrm course also needs Children of the Sun and a conversation with Worm Tongue.

The offline preview takes manual inputs. In RuneLite **Start counting** watches increases in the selected inventory item, including the matching coin pouch for Thieving. **Stop and review** freezes the count and elapsed time. The timer runs through breaks and stuns. You can change all counts before saving. The plugin never clicks or plays for you. It does not check whether you actually sold an item. The last reviewed result per method keeps the quote from the time you saved it. Editing a result recalculates with current quotes. The GP/hr pace for Thieving and Agility requires at least five minutes. Longer samples reduce the effect of lucky drops and partial packs.

**Counter limits.** Avoid unrelated pickups, trades and bank withdrawals. The counter skips visible bank activity and checks combined bank and inventory changes when available. Transactions in the same tick, such as opening pouches while gaining one, can be missed. Some bonuses may be miscounted. Review doubled picks and correct totals before saving. Finish and save before a world hop, logout or restart clears the temporary log. No activity log is written to disk or sent externally.

All skills shows recorded results separately from the estimated methods. The new tests replay inventory changes and exercise the sidebar without a live game session. Testing on an actual account is still needed.

### Activity references

[Herb seeds](https://oldschool.runescape.wiki/w/Herb_patch/Seeds) · [Pickpocketing](https://oldschool.runescape.wiki/w/Thieving) · [Paladins](https://oldschool.runescape.wiki/w/Paladin) · [Rogue gear](https://oldschool.runescape.wiki/w/Rogue_equipment) · [Amylase packs](https://oldschool.runescape.wiki/w/Amylase_pack) · [Agility Pyramid](https://oldschool.runescape.wiki/w/Agility_Pyramid) · [Brimhaven](https://oldschool.runescape.wiki/w/Brimhaven_Agility_Arena) · [Colossal Wyrm](https://oldschool.runescape.wiki/w/Colossal_Wyrm_Agility_Course)

## Additional hourly methods

| Skill | New methods | What the model counts |
| --- | --- | --- |
| Smithing | Bronze, steel, mithril, adamantite and runite bars, steel cannonballs | Regular furnaces. Coal quantities are 2, 4, 6 and 8 for steel through runite. Cannonballs use one steel bar per four sold, with tax rounded per ball. |
| Magic | Rings of recoil and dueling, games necklaces, High Alchemy on air battlestaves and magic longbows | The equipped elemental staff can replace matching runes. Alchemy uses the item's High Alchemy coin value with zero sale tax. |
| Hunter | Grey and red chinchompas | Count catches, including time spent waiting and replacing traps. Use box traps outside the Wilderness. |
| Runecraft | Air and cosmic runes from pure essence | Count essence processed. Air output increases every 11 levels up to 10 per essence. Cosmic output doubles at 59. No outfit bonus or paid shortcuts. |
| Cooking | Bass, monkfish, shark and manta ray | Count raw fish and actual successes. Burned fish cost the full input price with zero sale credit. |

The client checks membership, base skill levels and completion of Dwarf Cannon, Lost City and Eagles' Peak for the relevant methods. **Include locked methods** reveals methods outside those checks. Partial quest progress or access to special areas may differ. **Skip missing inputs** requires one full set of consumables. Tools, spellbook selection, tiaras and access to locations remain your responsibility. Runes inside pouches, combo rune substitutions, charged tomes, temporary boosts and unusual staff variants are not modeled. Open the bank again after hopping. Level, worn gear or login changes can clear cooking samples.

### Try it

- Select a skill and click a method. **Set pace** takes a count and elapsed minutes, including fractional minutes. Use 60 minutes to enter a known hourly rate. Rates are rounded to whole actions per hour. This tool never performs game actions.
- At 85 Cooking choose sharks. Enter 28 raw fish and 25 cooked. At the captured prices this earns 5,176 GP for the batch. At 18 cooked it loses 452 GP. The break-even display rounds up to 19 successful cooks. An empty duration keeps the current pace.
- The regular range model assumes no burns for bass at 80, monkfish at 90, and sharks at 94 with Cooking gauntlets equipped. At 99, an equipped Cooking cape, trimmed Cooking cape or standard Max cape enables the no-burn estimate. Other setups require a sample if burning is possible. Check your rate again when you switch cooking locations.
- At 55 Magic, equipping a staff of fire removes the cost of five fire runes per High Alchemy cast. Compare **Alch air battlestaff** before and after equipping one.
- For Hunter, count successful catches over several minutes. Traps are reusable. Any lost traps, gear, food, travel, potions and downtime outside the timed sample reduce returns.

## What the numbers mean

The sidebar ranks estimated GP per hour for standard GE-trading accounts. Missing prices and missing cooking samples cannot take first place over a priced, unlocked method. A guide price is no guarantee of an order filling. Always check a small trade before buying large stacks.

The in-game build uses RuneLite's configured ItemManager prices on both sides of each recipe and the client’s High Alchemy values. Its bank snapshot and calculations stay local. All consumed supplies count at market value even when banked. The extra GP line counts only missing consumables at the selected pace. It doesn't account for coins already held or reinvestment.

The separate offline preview uses the OSRS Wiki hourly sample beginning **2026-12-30 09:00 UTC**. Its levels and supplies are illustrative. It values inputs at the average instant-buy price and outputs at the average instant-sell price. A missing quote stays unavailable. The GE tax estimate rounds 2% down per item, capped at 5 million coins per item. A volume warning means the sampled trades on one side were below the selected pace. In-game guide prices do not include those volumes.

These are historical estimates. The tests validate arithmetic, display and filters. No in-game session, timing or GE trade was performed. The development client may share normal RuneLite settings.

### Data and references

- [OSRS Wiki real-time prices](https://oldschool.runescape.wiki/w/RuneScape:Real-time_Prices) in partnership with RuneLite. The preview includes a subset of historical item quotes and volumes in src/test/resources/hourly.tsv. [Items](https://prices.runescape.wiki/api/v1/osrs/mapping) • [Hourly](https://prices.runescape.wiki/api/v1/osrs/1h) • [Daily](https://prices.runescape.wiki/api/v1/osrs/24h). These endpoints rotate.
- OSRS Wiki [cannonballs](https://oldschool.runescape.wiki/w/Money_making_guide/Smithing_steel_cannonballs), [smelting](https://oldschool.runescape.wiki/w/Smithing), [enchantments](https://oldschool.runescape.wiki/w/Enchantment_spells), [High Alchemy](https://oldschool.runescape.wiki/w/High_Level_Alchemy), [chinchompas](https://oldschool.runescape.wiki/w/Money_making_guide/Hunting_chinchompas), [Runecraft](https://oldschool.runescape.wiki/w/Runecraft), [burn levels](https://oldschool.runescape.wiki/w/Cooking/Burn_level) and [GE tax](https://oldschool.runescape.wiki/w/Grand_Exchange).
- [RuneLite Jagex account instructions](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts)

### Rebuild

Run the included Gradle wrapper with the tasks clean test jar previewJar. The test suite uses the captured prices for reproducibility. The regular project JAR is build output for inspection. Use the run task to launch the test plugin. The desktop preview is a separate standalone JAR with no client libraries.
