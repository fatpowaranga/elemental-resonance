#!/usr/bin/env python3
"""Writes the Patchouli guide book (the Resonance Codex) and its lang keys. Run from the repository root:
    python3 tools/book.py
"""
import json, os
NS='elemental_resonance'
L='common/src/main/resources/assets/elemental_resonance/lang/en_us.json'
lang=json.load(open(L))
lang={k:v for k,v in lang.items() if not k.startswith('codex.') and not k.startswith('item.elemental_resonance.resonance_codex')}
lang.update({
 "block.elemental_resonance.cinder_ash":"Cinder Ash",
 "block.elemental_resonance.smouldering_vent":"Smouldering Vent",
 "block.elemental_resonance.emberbloom":"Emberbloom",
 "block.elemental_resonance.rimeglass":"Rimeglass",
 "block.elemental_resonance.rimeglass_cluster":"Rimeglass Cluster",
 "block.elemental_resonance.frostbell":"Frostbell",
 "entity.elemental_resonance.forgemaster":"The Forgemaster",
 "entity.elemental_resonance.archive_keeper":"The Archive Keeper",
 "advancements.elemental_resonance.discover.cinder_foundry.title":"Banked Fires",
 "advancements.elemental_resonance.discover.cinder_foundry.description":"Enter a Cinder Foundry",
 "advancements.elemental_resonance.discover.frozen_archive.title":"Cold Storage",
 "advancements.elemental_resonance.discover.frozen_archive.description":"Enter a Frozen Archive",
 "entity.elemental_resonance.emberkin":"Emberkin",
 "entity.elemental_resonance.rimekin":"Rimekin",
 "item.elemental_resonance.emberkin_spawn_egg":"Emberkin Spawn Egg",
 "item.elemental_resonance.rimekin_spawn_egg":"Rimekin Spawn Egg",
 "block.elemental_resonance.ember_bounty_board":"Emberkin Bounty Board",
 "block.elemental_resonance.frost_bounty_board":"Rimekin Bounty Board",
 "entity.elemental_resonance.kin.stall":"%1$s · %2$s · %3$s",
 "entity.elemental_resonance.kin.refuses":"They turn away. Your attunement to %s clashes with them: earn their trust at the Bounty Board first.",
 "entity.elemental_resonance.kin.tier.0":"Stranger",
 "entity.elemental_resonance.kin.tier.1":"Known",
 "entity.elemental_resonance.kin.tier.2":"Trusted",
 "entity.elemental_resonance.kin.tier.3":"Kin",
 "entity.elemental_resonance.kin.stance.kindred":"Kindred prices",
 "entity.elemental_resonance.kin.stance.harmonious":"Harmonious prices",
 "entity.elemental_resonance.kin.stance.neutral":"Fair prices",
 "entity.elemental_resonance.kin.stance.clashing":"Clashing prices",
 "block.elemental_resonance.bounty_board.taken":"New bounty: bring %s %s to the board. Worth %s Kinship.",
 "block.elemental_resonance.bounty_board.reminder":"Bounty: bring %s %s · %s (%s)",
 "block.elemental_resonance.bounty_board.done":"Bounty done: +%s Kinship.",
 "block.elemental_resonance.bounty_board.tier_up":"The %2$s folk now call you %1$s.",
 "item.elemental_resonance.ember_heartstone":"Ember Heartstone",
 "item.elemental_resonance.frost_heartstone":"Frost Heartstone",
 "item.elemental_resonance.ember_lodestar":"Ember Lodestar",
 "item.elemental_resonance.frost_lodestar":"Frost Lodestar",
 "item.elemental_resonance.lodestar.tooltip":"Use to seek the %s",
 "item.elemental_resonance.lodestar.pulls":"The Lodestar pulls %1$s: the %3$s, about %2$s blocks away",
 "item.elemental_resonance.lodestar.here":"You stand in the %s",
 "item.elemental_resonance.lodestar.silent":"The Lodestar is silent: no %s within %s blocks",
 "item.elemental_resonance.lodestar.wrong_dimension":"The Lodestar can only hear the %s from the Overworld",
 "item.elemental_resonance.lodestar.direction.north":"north",
 "item.elemental_resonance.lodestar.direction.north_east":"north-east",
 "item.elemental_resonance.lodestar.direction.east":"east",
 "item.elemental_resonance.lodestar.direction.south_east":"south-east",
 "item.elemental_resonance.lodestar.direction.south":"south",
 "item.elemental_resonance.lodestar.direction.south_west":"south-west",
 "item.elemental_resonance.lodestar.direction.west":"west",
 "item.elemental_resonance.lodestar.direction.north_west":"north-west",
 "biome.elemental_resonance.cinder_steppes.arrival":"The air tastes of ash",
 "biome.elemental_resonance.rimeglass_fields.arrival":"The ice is singing",
 "advancements.elemental_resonance.discover.cinder_steppes.title":"Into the Ash",
 "advancements.elemental_resonance.discover.cinder_steppes.description":"Find the Cinder Steppes",
 "advancements.elemental_resonance.discover.rimeglass_fields.title":"Where the Ice Sings",
 "advancements.elemental_resonance.discover.rimeglass_fields.description":"Find the Rimeglass Fields",
 "book.elemental_resonance.resonance_codex.name":"Resonance Codex",
 "book.elemental_resonance.resonance_codex.landing":"Everything hums. Stone, water, fire and wind each carry an element, and the elements pull on one another.$(br2)This Codex is your field guide. Start with $(l:basics/the_wheel)the Wheel$() and a $(item)Tuning Fork$().",
})
json.dump(lang,open(L,'w'),indent=2,ensure_ascii=False); open(L,'a').write('\n')

D=f'common/src/main/resources/data/{NS}/patchouli_books/resonance_codex/book.json'
os.makedirs(os.path.dirname(D),exist_ok=True)
json.dump({"name":f"book.{NS}.resonance_codex.name","landing_text":f"book.{NS}.resonance_codex.landing",
  "version":1,"use_resource_pack":True,"model":f"{NS}:resonance_codex","book_texture":"patchouli:textures/gui/book_purple.png",
  "show_progress":False,"i18n":True,"subtitle":"Age I"},open(D,'w'),indent=2)

A=f'common/src/main/resources/assets/{NS}/patchouli_books/resonance_codex/en_us'
def w(p,o):
    p=f'{A}/{p}'; os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w'),indent=2,ensure_ascii=False)
w('categories/basics.json',{"name":"Listening to the World","description":"The Wheel of Elements, and how to hear it.","icon":f"{NS}:tuning_fork","sortnum":0})
w('categories/age_of_attunement.json',{"name":"Age I: Attunement","description":"Resonite, the Attunement Bench and the first element lands.","icon":f"{NS}:ember_shard","sortnum":1})
def t(s): return {"type":"patchouli:text","text":s}
def sp(item,title,s): return {"type":"patchouli:spotlight","item":item,"title":title,"text":s}
E={
 'basics/the_wheel':("The Wheel of Elements","minecraft:amethyst_shard",0,[
   t("$(thing)Ember$(), $(thing)Terra$(), $(thing)Tide$(), $(thing)Frost$(), $(thing)Gale$() and $(thing)Volt$() sit on a wheel, in that order, and Volt comes round to Ember again."),
   t("Neighbours $(2)harmonize$(): things work better and wear slower.$(br2)Opposites (Ember and Frost, Terra and Gale, Tide and Volt) $(4)clash$(): things run hotter, faster and less safely."),
   t("Elements two steps apart ignore each other.$(br2)$(thing)Aether$(), found at the end of things, harmonizes with all.")]),
 'basics/tuning_fork':("The Tuning Fork",f"{NS}:tuning_fork",1,[
   sp(f"{NS}:tuning_fork","The Tuning Fork","Strike a block with the Tuning Fork to hear its elements and the field around it. Strike the air to hear the land you stand on."),
   t("It also reads the chunk's $(l:age_of_attunement/harmony_and_clash)Instability$().$(br2)A clash in the field is not a mistake. It is power that has not been contained yet."),
   {"type":"patchouli:crafting","recipe":f"{NS}:tuning_fork"}]),
 'age_of_attunement/resonite':("Resonite",f"{NS}:raw_resonite",0,[
   sp(f"{NS}:resonite_ore","Resonite Ore","Resonite ore hums in stone everywhere, and loudest in the deep. Mine it for $(item)Raw Resonite$()."),
   t("Resonite remembers where it was mined. Mined in an element's land, it also gives a shard of that element: $(thing)Ember$() in the $(l:age_of_attunement/cinder_steppes)Cinder Steppes$() and the badlands, $(thing)Frost$() in the $(l:age_of_attunement/rimeglass_fields)Rimeglass Fields$() and the snow.")]),
 'age_of_attunement/attunement_bench':("The Attunement Bench",f"{NS}:attunement_bench",1,[
   sp(f"{NS}:attunement_bench","The Attunement Bench","Use Raw Resonite on an Attunement Bench and it comes back as shards of whatever element rules the field around the bench."),
   t("Put it beside lava for Ember, beside packed ice for Frost.$(br2)Use it with an empty hand to hear what it would make. Amethyst works too, at half the yield."),
   {"type":"patchouli:crafting","recipe":f"{NS}:attunement_bench"}]),
 'age_of_attunement/harmony_and_clash':("Harmony and Clash","minecraft:tnt",2,[
   t("A field of neighbouring elements is in $(2)harmony$(): the bench makes an extra shard and the land calms down."),
   t("A field of opposites $(4)clashes$(): the bench makes an extra shard too, but $(thing)Instability$() builds in the chunk. Watch it with the Tuning Fork."),
   t("At 100 Instability the chunk discharges. Ember clashes burn, Frost clashes freeze, and anyone close gets thrown.$(br2)Instability drains away on its own if you let it rest.")]),
 'age_of_attunement/shrines':("Element Shrines",f"{NS}:ember_shrine",3,[
   sp(f"{NS}:ember_shrine","Shrine Cores","Small ruins in the element lands hold a shrine core. Offer it a shard of its element and its guardians rise."),
   t("Defeat them all and everyone who fought nearby is $(thing)attuned$() to the element.$(br2)An attuned hand gets one more shard from every Attunement Bench of that element.")]),
 'age_of_attunement/cinder_steppes':("The Cinder Steppes",f"{NS}:cinder_ash",4,[
   t("A rare, vast, scorched land. Where it rises it takes the place of every savanna, desert and badland for thousands of blocks. Ash drifts in an orange haze, and the ground is $(item)Cinder Ash$(), coarse dirt and red sand."),
   t("Look for winding $(thing)lava fissures$(), basalt spires, blackstone boulders and $(item)Smouldering Vents$() that burn anyone who stands on them. $(item)Emberbloom$() glows between the acacias."),
   t("Somewhere in every steppe lies a $(thing)Cinder Caldera$(): a crater twenty blocks across, its basalt rim ringed with columns, its floor of magma and vents around a lake of lava. You will see the glow at night long before you reach it."),
   sp(f"{NS}:emberbloom","Emberbloom","A glowing flower that grows only here. It glows faintly, and makes a Suspicious Stew of fire resistance."),
   t("Look for $(thing)Ashen Kilns$(): roofless round kilns of blackstone and brick around a magma hearth. The kiln-keepers left their chests behind, Heartstones and all."),
   t("$(thing)Kilnback Tortoises$() graze here: feed one coal and it sheds a $(item)Cinder Scale$().$(br2)$(thing)Slag Crawlers$() hunt at night and leave fire in their tracks.")]),
 'age_of_attunement/rimeglass_fields':("The Rimeglass Fields",f"{NS}:rimeglass",5,[
   t("A rare, vast, glittering country. Where it lies it takes the place of every snowy plain and taiga for thousands of blocks. Snow falls under a bright blue-white sky, and the ground is packed ice, blue ice and drifts of snow."),
   t("Spires of packed ice rise everywhere, with a core of $(item)Rimeglass$(). $(item)Rimeglass Clusters$() grow on the ice and $(item)Frostbell$() flowers chime in the wind.$(br2)Mind the $(4)powder snow$() patches."),
   t("Above them all stands the odd $(thing)Great Spire$(): up to forty blocks of ice veined with blue, ringed by lesser shards and glowing with Rimeglass from inside."),
   sp(f"{NS}:rimeglass_cluster","Rimeglass Clusters","They glow faintly in the dark. Break one and it may give a Frost Shard; silk touch keeps the cluster whole."),
   t("$(thing)Frozen Watchtowers$() lean over the fields, half fallen. Climb to the lookout for the view, and check the chest at the foot."),
   t("$(thing)Frostfleece$() wander in herds; shear them for $(item)Rimewool$().$(br2)$(thing)Rime Stalkers$() hunt here after dark and freeze the water you run across.")]),
 'age_of_attunement/waystones':("Waystones and Lodestars",f"{NS}:ember_lodestar",6,[
   t("The element lands are rare, but they are not hidden. Lone $(thing)waystones$() stand in the lands that border them: black obelisks crowned with a vent in deserts, savannas and badlands, pale ones crowned with Rimeglass in snowy plains and taigas."),
   t("Each stands in a patch of its land's ground and flowers, and its chest holds a $(item)Heartstone$(). They are few and far between, and a few more stand inside the lands themselves."),
   sp(f"{NS}:ember_heartstone","Heartstones","Rare gems that still hum with the land they came from. Found only in waystones and ruins."),
   {"type":"patchouli:crafting","recipe":f"{NS}:ember_lodestar","recipe2":f"{NS}:frost_lodestar"},
   t("Use a $(item)Lodestar$() and it listens for the nearest land of its element, up to 6400 blocks away. Its needle then points there, and it tells you roughly how far. Use it again as you travel to take a fresh bearing.")]),
 'age_of_attunement/dungeons':("Foundry and Archive","minecraft:spawner",7,[
   t("Under each element land lies a dungeon, dug long ago and never the same twice. Look for a ruined gatehouse over a shaft with a ladder down."),
   t("The $(thing)Cinder Foundry$() lies under the Cinder Steppes: blackstone halls of forges and anvils, crucibles of open lava, storerooms and nests of Slag Crawlers."),
   t("The $(thing)Frozen Archive$() lies under the Rimeglass Fields: ice and calcite halls lined with shelves, and floors that are not all floor. $(4)Powder snow$() waits in the crucible rooms."),
   t("The deepest room is the $(thing)Heart$(). Its keeper (the $(4)Forgemaster$() or the $(4)Archive Keeper$()) is far tougher than its kin, and it guards the best chest in the land, Heartstones included.")]),
 'age_of_attunement/villages':("Emberkin and Rimekin","minecraft:bell",8,[
   t("People live in the element lands: the $(thing)Emberkin$() of the Cinder Steppes in domed huts of blackstone, the $(thing)Rimekin$() of the Rimeglass Fields in ice-walled huts under snow roofs. Each village gathers round a $(item)Bounty Board$()."),
   t("They don't take emeralds. They take $(thing)offerings$(): shards, Raw Resonite and the goods of their land. What they ask depends on you. $(2)Attuned to their element$(), you are kindred and pay least. $(2)Attuned to a neighbour$(), you pay a little less."),
   t("$(4)Attuned to their opposite$(), and not to their own element, they won't deal with you at all at first. Once they know you, they will, at a price."),
   t("The $(item)Bounty Board$() is how they come to know you. Use it to take a bounty and use it again holding what it asks for. Each bounty earns $(thing)Kinship$() and a reward."),
   t("Kinship has four tiers: $(thing)Stranger$(), $(thing)Known$() (10), $(thing)Trusted$() (30) and $(thing)Kin$() (60). Each tier opens up rarer wares (blaze rods and spyglasses, then Heartstones and diamonds, and at the top a Lodestar of their own) and takes a little more off every price.")]),
 'age_of_attunement/age_seal':("The Seal of Attunement","minecraft:structure_void",9,[
   t("$(o)Sealed.$()$(br2)Forge the Seal of the first Age to read on.")]),
}
for path,(name,icon,sort,pages) in E.items():
    cat=path.split('/')[0]
    w(f'entries/{path}.json',{"name":name,"icon":icon,"category":f"{NS}:{cat}","sortnum":sort,"pages":pages})
print('done')
