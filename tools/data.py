#!/usr/bin/env python3
"""Writes the mod's JSON assets and data for Minecraft 1.20.1: models, block states, loot tables, recipes, tags,
worldgen features, the two biomes and advancements. Run from the repository root:  python3 tools/data.py

The biomes start from vanilla's savanna and ice_spikes. Point VANILLA_DATA at a 1.20.1 data folder, for example a
checkout of misode/mcmeta at the 1.20.1-data tag (its data/minecraft/worldgen/biome folder is all that is read).
"""
import json, os, copy
R=os.path.join(os.path.dirname(os.path.abspath(__file__)),'..','common','src','main','resources')
A=R+'/assets/elemental_resonance'
D=R+'/data/elemental_resonance'
MC=R+'/data/minecraft'
FG=R+'/data/forge'
C=R+'/data/c'
V=os.environ.get('VANILLA_DATA','/tmp/v120')
NS='elemental_resonance'
def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path,'w') as f:
        json.dump(obj,f,indent=2); f.write('\n')
E=['ember','terra','tide','frost','gale','volt']
def st(name, props=None):
    s={"Name":name}
    if props: s["Properties"]=props
    return s
def simple(name, props=None): return {"type":"minecraft:simple_state_provider","state":st(name,props)}

# ---------- item models ----------
for it in ['raw_resonite']+[e+'_shard' for e in E]+['cinder_scale','slag_core','rime_fang']:
    w(f'{A}/models/item/{it}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"{NS}:item/{it}"}})
w(f'{A}/models/item/tuning_fork.json',{"parent":"minecraft:item/handheld","textures":{"layer0":f"{NS}:item/tuning_fork"}})
for egg in ['kilnback_tortoise','frostfleece','slag_crawler','rime_stalker']:
    w(f'{A}/models/item/{egg}_spawn_egg.json',{"parent":"minecraft:item/template_spawn_egg"})
w(f'{A}/models/item/resonance_codex.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"{NS}:item/resonance_codex"}})  # the Patchouli book's model
for b in ['resonite_ore','deepslate_resonite_ore','rimewool','attunement_bench','ember_shrine','frost_shrine','cinder_ash','smouldering_vent','rimeglass']:
    w(f'{A}/models/item/{b}.json',{"parent":f"{NS}:block/{b}"})
for b in ['emberbloom','frostbell','rimeglass_cluster']:
    w(f'{A}/models/item/{b}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"{NS}:block/{b}"}})

# ---------- block states + models ----------
def cube(b, rt=None, tex=None):
    m={"parent":"minecraft:block/cube_all","textures":{"all":f"{NS}:block/{tex or b}"}}
    if rt: m["render_type"]=rt
    w(f'{A}/models/block/{b}.json',m)
for b in ['resonite_ore','deepslate_resonite_ore','rimewool','cinder_ash']:
    w(f'{A}/blockstates/{b}.json',{"variants":{"":{"model":f"{NS}:block/{b}"}}}); cube(b)
w(f'{A}/blockstates/rimeglass.json',{"variants":{"":{"model":f"{NS}:block/rimeglass"}}}); cube('rimeglass','minecraft:translucent')
w(f'{A}/blockstates/smouldering_vent.json',{"variants":{"":{"model":f"{NS}:block/smouldering_vent"}}})
w(f'{A}/models/block/smouldering_vent.json',{"parent":"minecraft:block/cube_bottom_top","textures":{
    "top":f"{NS}:block/smouldering_vent_top","side":f"{NS}:block/smouldering_vent","bottom":"minecraft:block/basalt_top"}})
for b in ['emberbloom','frostbell']:
    w(f'{A}/blockstates/{b}.json',{"variants":{"":{"model":f"{NS}:block/{b}"}}})
    w(f'{A}/models/block/{b}.json',{"parent":"minecraft:block/cross","render_type":"minecraft:cutout","textures":{"cross":f"{NS}:block/{b}"}})
w(f'{A}/models/block/rimeglass_cluster.json',{"parent":"minecraft:block/cross","render_type":"minecraft:cutout","textures":{"cross":f"{NS}:block/rimeglass_cluster"}})
rot={"up":{},"down":{"x":180},"north":{"x":90},"south":{"x":90,"y":180},"west":{"x":90,"y":270},"east":{"x":90,"y":90}}
w(f'{A}/blockstates/rimeglass_cluster.json',{"variants":{f"facing={k}":dict({"model":f"{NS}:block/rimeglass_cluster"},**v) for k,v in rot.items()}})
w(f'{A}/blockstates/attunement_bench.json',{"variants":{"":{"model":f"{NS}:block/attunement_bench"}}})
w(f'{A}/models/block/attunement_bench.json',{
  "parent":"minecraft:block/block","render_type":"minecraft:cutout",
  "textures":{"particle":f"{NS}:block/attunement_bench_side","top":f"{NS}:block/attunement_bench_top",
              "side":f"{NS}:block/attunement_bench_side","bottom":f"{NS}:block/attunement_bench_bottom"},
  "elements":[{"from":[0,0,0],"to":[16,12,16],"faces":{
      "down":{"uv":[0,0,16,16],"texture":"#bottom","cullface":"down"},
      "up":{"uv":[0,0,16,16],"texture":"#top"},
      "north":{"uv":[0,4,16,16],"texture":"#side","cullface":"north"},
      "south":{"uv":[0,4,16,16],"texture":"#side","cullface":"south"},
      "west":{"uv":[0,4,16,16],"texture":"#side","cullface":"west"},
      "east":{"uv":[0,4,16,16],"texture":"#side","cullface":"east"}}}]})
for e in ['ember','frost']:
    b=f'{e}_shrine'
    w(f'{A}/blockstates/{b}.json',{"variants":{
        "phase=dormant":{"model":f"{NS}:block/{b}"},
        "phase=trial":{"model":f"{NS}:block/{b}_active"},
        "phase=cleared":{"model":f"{NS}:block/{b}_active"}}})
    w(f'{A}/models/block/{b}.json',{"parent":"minecraft:block/cube_column","textures":{"end":f"{NS}:block/{b}_top","side":f"{NS}:block/{b}"}})
    w(f'{A}/models/block/{b}_active.json',{"parent":"minecraft:block/cube_column","textures":{"end":f"{NS}:block/{b}_top_active","side":f"{NS}:block/{b}_active"}})

# ---------- loot tables (1.20.1: functions / conditions) ----------
SILK={"condition":"minecraft:match_tool","predicate":{"enchantments":[{"enchantment":"minecraft:silk_touch","levels":{"min":1}}]}}
def self_drop(b):
    return {"type":"minecraft:block","pools":[{"rolls":1,"bonus_rolls":0,"conditions":[{"condition":"minecraft:survives_explosion"}],
        "entries":[{"type":"minecraft:item","name":f"{NS}:{b}"}]}],"random_sequence":f"{NS}:blocks/{b}"}
for b in ['rimewool','attunement_bench','ember_shrine','frost_shrine','cinder_ash','smouldering_vent','emberbloom','frostbell']:
    w(f'{D}/loot_tables/blocks/{b}.json',self_drop(b))
w(f'{D}/loot_tables/blocks/rimeglass.json',{"type":"minecraft:block","pools":[{"rolls":1,"bonus_rolls":0,"entries":[{"type":"minecraft:alternatives","children":[
    {"type":"minecraft:item","conditions":[SILK],"name":f"{NS}:rimeglass"},
    {"type":"minecraft:item","name":f"{NS}:frost_shard","functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":2}},
        {"function":"minecraft:apply_bonus","enchantment":"minecraft:fortune","formula":"minecraft:ore_drops"},{"function":"minecraft:explosion_decay"}]}]}]}],
    "random_sequence":f"{NS}:blocks/rimeglass"})
w(f'{D}/loot_tables/blocks/rimeglass_cluster.json',{"type":"minecraft:block","pools":[{"rolls":1,"bonus_rolls":0,"entries":[{"type":"minecraft:alternatives","children":[
    {"type":"minecraft:item","conditions":[SILK],"name":f"{NS}:rimeglass_cluster"},
    {"type":"minecraft:item","name":f"{NS}:frost_shard","conditions":[{"condition":"minecraft:random_chance","chance":0.5}],
        "functions":[{"function":"minecraft:explosion_decay"}]}]}]}],"random_sequence":f"{NS}:blocks/rimeglass_cluster"})
def ore(b):
    shard_entries=[{"type":"minecraft:item","name":f"{NS}:{e}_shard",
        "conditions":[{"condition":"minecraft:location_check","predicate":{"biome":None}}]} for e in E]
    # 1.20.1 location predicates take one biome, not a tag, so tags are checked per biome list below.
    return None
# Ore: raw resonite, plus a shard of the local element. 1.20.1 location_check can't take a biome tag, so the
# shard pool lists the biomes of each element explicitly (pack makers can override this loot table).
att={
 'ember':[f"{NS}:cinder_steppes","minecraft:badlands","minecraft:eroded_badlands","minecraft:wooded_badlands","minecraft:desert","minecraft:savanna","minecraft:savanna_plateau","minecraft:windswept_savanna","minecraft:nether_wastes","minecraft:basalt_deltas","minecraft:crimson_forest","minecraft:warped_forest","minecraft:soul_sand_valley"],
 'terra':["minecraft:forest","minecraft:flower_forest","minecraft:birch_forest","minecraft:old_growth_birch_forest","minecraft:dark_forest","minecraft:lush_caves","minecraft:dripstone_caves","minecraft:jungle","minecraft:sparse_jungle","minecraft:bamboo_jungle","minecraft:plains"],
 'tide':["minecraft:ocean","minecraft:deep_ocean","minecraft:warm_ocean","minecraft:lukewarm_ocean","minecraft:deep_lukewarm_ocean","minecraft:cold_ocean","minecraft:deep_cold_ocean","minecraft:river","minecraft:beach","minecraft:swamp","minecraft:mangrove_swamp"],
 'frost':[f"{NS}:rimeglass_fields","minecraft:snowy_plains","minecraft:ice_spikes","minecraft:snowy_taiga","minecraft:frozen_peaks","minecraft:snowy_slopes","minecraft:grove","minecraft:snowy_beach","minecraft:frozen_river","minecraft:frozen_ocean","minecraft:deep_frozen_ocean"],
 'gale':["minecraft:windswept_hills","minecraft:windswept_gravelly_hills","minecraft:windswept_forest","minecraft:jagged_peaks","minecraft:stony_peaks","minecraft:meadow","minecraft:cherry_grove"],
 'volt':["minecraft:deep_dark"]}
def ore_table(b):
    children=[]
    for e,biomes in att.items():
        children.append({"type":"minecraft:item","name":f"{NS}:{e}_shard","conditions":[{"condition":"minecraft:any_of","terms":[
            {"condition":"minecraft:location_check","predicate":{"biome":x}} for x in biomes]}]})
    return {"type":"minecraft:block","pools":[
      {"rolls":1,"bonus_rolls":0,"entries":[{"type":"minecraft:alternatives","children":[
          {"type":"minecraft:item","conditions":[SILK],"name":f"{NS}:{b}"},
          {"type":"minecraft:item","name":f"{NS}:raw_resonite","functions":[
              {"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":1,"max":2}},
              {"function":"minecraft:apply_bonus","enchantment":"minecraft:fortune","formula":"minecraft:ore_drops"},
              {"function":"minecraft:explosion_decay"}]}]}]},
      {"rolls":1,"bonus_rolls":0,"conditions":[{"condition":"minecraft:inverted","term":SILK}],
       "entries":[{"type":"minecraft:alternatives","children":children}]}],
      "random_sequence":f"{NS}:blocks/{b}"}
for b in ['resonite_ore','deepslate_resonite_ore']:
    w(f'{D}/loot_tables/blocks/{b}.json',ore_table(b))
def ent(name, pools): return {"type":"minecraft:entity","pools":pools,"random_sequence":f"{NS}:entities/{name}"}
def drop(item,lo,hi,looting=True,player=False):
    fs=[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":lo,"max":hi}}]
    if looting: fs.append({"function":"minecraft:looting_enchant","count":{"type":"minecraft:uniform","min":0.0,"max":1.0}})
    p={"rolls":1,"bonus_rolls":0,"entries":[{"type":"minecraft:item","functions":fs,"name":item}]}
    if player: p["conditions"]=[{"condition":"minecraft:killed_by_player"}]
    return p
w(f'{D}/loot_tables/entities/kilnback_tortoise.json',ent('kilnback_tortoise',[drop(f'{NS}:cinder_scale',0,1)]))
w(f'{D}/loot_tables/entities/frostfleece.json',ent('frostfleece',[drop(f'{NS}:rimewool',0,1),drop('minecraft:mutton',1,2)]))
w(f'{D}/loot_tables/entities/slag_crawler.json',ent('slag_crawler',[drop(f'{NS}:slag_core',0,1),drop(f'{NS}:ember_shard',0,1,player=True)]))
w(f'{D}/loot_tables/entities/rime_stalker.json',ent('rime_stalker',[drop(f'{NS}:rime_fang',0,2),drop(f'{NS}:frost_shard',0,1,player=True)]))

# ---------- recipes (1.20.1: result.item) ----------
def it(x): return {"tag":x[1:]} if x.startswith('#') else {"item":x}
w(f'{D}/recipes/tuning_fork.json',{"type":"minecraft:crafting_shaped","category":"equipment",
  "key":{"#":it("minecraft:copper_ingot"),"A":it("minecraft:amethyst_shard")},"pattern":["# #","#A#"," # "],"result":{"item":f"{NS}:tuning_fork"}})
w(f'{D}/recipes/resonance_codex.json',{"type":"patchouli:shapeless_book_recipe","category":"misc",
  "ingredients":[it("minecraft:book"),it("minecraft:amethyst_shard")],"book":f"{NS}:resonance_codex"})
w(f'{D}/recipes/attunement_bench.json',{"type":"minecraft:crafting_shaped","category":"misc",
  "key":{"R":it(f"{NS}:raw_resonite"),"C":it("minecraft:copper_ingot"),"S":it("minecraft:smooth_stone")},
  "pattern":["RRR","CSC","SSS"],"result":{"item":f"{NS}:attunement_bench"}})
w(f'{D}/recipes/string_from_rimewool.json',{"type":"minecraft:crafting_shapeless","category":"misc",
  "ingredients":[it(f"{NS}:rimewool")],"result":{"item":"minecraft:string","count":4}})
w(f'{D}/recipes/rimeglass.json',{"type":"minecraft:crafting_shaped","category":"building",
  "key":{"F":it(f"{NS}:frost_shard"),"I":it("minecraft:packed_ice")},"pattern":["FF","FI"],"result":{"item":f"{NS}:rimeglass","count":2}})

# ---------- attunement recipes ----------
w(f'{D}/{NS}/attunement/raw_resonite.json',{"input":f"{NS}:raw_resonite","yield":2})
w(f'{D}/{NS}/attunement/amethyst_shard.json',{"input":"minecraft:amethyst_shard","yield":1})

# ---------- tags (1.20.1 folder names: blocks, items, entity_types) ----------
w(f'{MC}/tags/blocks/mineable/pickaxe.json',{"values":[f"{NS}:{b}" for b in ['resonite_ore','deepslate_resonite_ore','attunement_bench','ember_shrine','frost_shrine','smouldering_vent','rimeglass','rimeglass_cluster']]})
w(f'{MC}/tags/blocks/mineable/shovel.json',{"values":[f"{NS}:cinder_ash"]})
w(f'{MC}/tags/blocks/needs_stone_tool.json',{"values":[f"{NS}:resonite_ore",f"{NS}:deepslate_resonite_ore"]})
w(f'{MC}/tags/blocks/needs_diamond_tool.json',{"values":[f"{NS}:ember_shrine",f"{NS}:frost_shrine"]})
w(f'{MC}/tags/blocks/wool.json',{"values":[f"{NS}:rimewool"]})
w(f'{MC}/tags/items/wool.json',{"values":[f"{NS}:rimewool"]})
w(f'{MC}/tags/blocks/small_flowers.json',{"values":[f"{NS}:emberbloom",f"{NS}:frostbell"]})
w(f'{MC}/tags/items/small_flowers.json',{"values":[f"{NS}:emberbloom",f"{NS}:frostbell"]})
w(f'{MC}/tags/blocks/infiniburn_overworld.json',{"values":[f"{NS}:smouldering_vent"]})
w(f'{MC}/tags/blocks/dead_bush_may_place_on.json',{"values":[f"{NS}:cinder_ash"]})
w(f'{MC}/tags/blocks/crystal_sound_blocks.json',{"values":[f"{NS}:rimeglass"]})
for conv,ores in [(C,{"resonite_ores":None}),(FG,None)]:
    pass
w(f'{C}/tags/blocks/resonite_ores.json',{"values":[f"{NS}:resonite_ore",f"{NS}:deepslate_resonite_ore"]})
w(f'{C}/tags/items/resonite_ores.json',{"values":[f"{NS}:resonite_ore",f"{NS}:deepslate_resonite_ore"]})
w(f'{C}/tags/blocks/ores.json',{"values":["#c:resonite_ores"]})
w(f'{C}/tags/items/ores.json',{"values":["#c:resonite_ores"]})
w(f'{C}/tags/items/raw_resonite_ores.json',{"values":[f"{NS}:raw_resonite"]})
w(f'{FG}/tags/blocks/ores/resonite.json',{"values":[f"{NS}:resonite_ore",f"{NS}:deepslate_resonite_ore"]})
w(f'{FG}/tags/items/ores/resonite.json',{"values":[f"{NS}:resonite_ore",f"{NS}:deepslate_resonite_ore"]})
w(f'{FG}/tags/blocks/ores.json',{"values":["#forge:ores/resonite"]})
w(f'{FG}/tags/items/ores.json',{"values":["#forge:ores/resonite"]})
w(f'{FG}/tags/items/raw_materials/resonite.json',{"values":[f"{NS}:raw_resonite"]})
w(f'{FG}/tags/items/raw_materials.json',{"values":["#forge:raw_materials/resonite"]})
w(f'{D}/tags/items/shards.json',{"values":[f"{NS}:{e}_shard" for e in E]})
w(f'{D}/tags/blocks/kilnback_tortoise_spawnable_on.json',{"values":["#minecraft:animals_spawnable_on","#minecraft:sand","minecraft:coarse_dirt",f"{NS}:cinder_ash","minecraft:basalt"]})
w(f'{D}/tags/blocks/frostfleece_spawnable_on.json',{"values":["#minecraft:animals_spawnable_on","minecraft:snow_block","minecraft:snow","minecraft:powder_snow","minecraft:packed_ice","minecraft:blue_ice","minecraft:ice"]})
w(f'{MC}/tags/entity_types/freeze_immune_entity_types.json',{"values":[f"{NS}:rime_stalker",f"{NS}:frostfleece"]})
w(f'{MC}/tags/worldgen/biome/is_overworld.json',{"values":[f"{NS}:cinder_steppes",f"{NS}:rimeglass_fields"]})
w(f'{MC}/tags/worldgen/biome/has_structure/ruined_portal_desert.json',{"values":[f"{NS}:cinder_steppes"]})
w(f'{MC}/tags/worldgen/biome/has_structure/igloo.json',{"values":[f"{NS}:rimeglass_fields"]})
w(f'{MC}/tags/worldgen/biome/has_structure/mineshaft.json',{"values":[f"{NS}:cinder_steppes",f"{NS}:rimeglass_fields"]})
w(f'{MC}/tags/worldgen/biome/has_structure/stronghold.json',{"values":[f"{NS}:cinder_steppes",f"{NS}:rimeglass_fields"]})
w(f'{MC}/tags/worldgen/biome/has_structure/pillager_outpost.json',{"values":[f"{NS}:cinder_steppes"]})
w(f'{MC}/tags/worldgen/biome/spawns_snow_foxes.json',{"values":[f"{NS}:rimeglass_fields"]})
w(f'{MC}/tags/worldgen/biome/spawns_white_rabbits.json',{"values":[f"{NS}:rimeglass_fields"]})
w(f'{MC}/tags/worldgen/biome/snow_golem_melts.json',{"values":[f"{NS}:cinder_steppes"]})
w(f'{D}/tags/worldgen/biome/has_resonite_ore.json',{"values":["#minecraft:is_overworld"]})
for ns in ['c','forge']:
    base=f'{R}/data/{ns}/tags/worldgen/biome'
    w(f'{base}/is_hot.json' if ns=='forge' else f'{base}/hot.json',{"values":[f"{NS}:cinder_steppes"]})
    w(f'{base}/is_dry.json' if ns=='forge' else f'{base}/dry.json',{"values":[f"{NS}:cinder_steppes"]})
    w(f'{base}/is_cold.json' if ns=='forge' else f'{base}/cold.json',{"values":[f"{NS}:rimeglass_fields"]})
    w(f'{base}/is_snowy.json' if ns=='forge' else f'{base}/snowy.json',{"values":[f"{NS}:rimeglass_fields"]})
    w(f'{base}/is_plains.json' if ns=='forge' else f'{base}/plains.json',{"values":[f"{NS}:cinder_steppes",f"{NS}:rimeglass_fields"]})

# ---------- worldgen ----------
CF=f'{D}/worldgen/configured_feature'; PF=f'{D}/worldgen/placed_feature'
ore_cfg=json.load(open(f'{V}/worldgen/configured_feature/ore_iron.json'))
def ore_feature(size, discard):
    f=copy.deepcopy(ore_cfg); f['config']['size']=size; f['config']['discard_chance_on_air_exposure']=discard
    f['config']['targets'][0]['state']=st(f'{NS}:resonite_ore'); f['config']['targets'][1]['state']=st(f'{NS}:deepslate_resonite_ore')
    return f
w(f'{CF}/ore_resonite.json',ore_feature(6,0.0))
w(f'{CF}/ore_resonite_buried.json',ore_feature(8,0.6))
def placed(name, feature, placement): w(f'{PF}/{name}.json',{"feature":feature,"placement":placement})
SQ={"type":"minecraft:in_square"}; BIO={"type":"minecraft:biome"}
def hm(h): return {"type":"minecraft:heightmap","heightmap":h}
def rarity(n): return {"type":"minecraft:rarity_filter","chance":n}
def count(n): return {"type":"minecraft:count","count":n}
def feature_structure(name, feature, biomes, spacing, separation, salt, size=16, step="surface_structures"):
    """A code-built feature placed as a structure, so a structure set keeps copies apart (see FeatureStructure)."""
    w(f'{D}/tags/worldgen/biome/has_structure/{name}.json',{"values":biomes})
    w(f'{D}/worldgen/structure/{name}.json',{"type":f"{NS}:feature_structure","feature":f"{NS}:{feature}","size":size,
        "biomes":f"#{NS}:has_structure/{name}","step":step,"terrain_adaptation":"none","spawn_overrides":{}})
    w(f'{D}/worldgen/structure_set/{name}.json',{"structures":[{"structure":f"{NS}:{name}","weight":1}],
        "placement":{"type":"minecraft:random_spread","spacing":spacing,"separation":separation,"salt":salt}})
placed('ore_resonite',f'{NS}:ore_resonite',[count(5),SQ,{"type":"minecraft:height_range","height":{"type":"minecraft:trapezoid","min_inclusive":{"absolute":-16},"max_inclusive":{"absolute":80}}},BIO])
placed('ore_resonite_buried',f'{NS}:ore_resonite_buried',[count(3),SQ,{"type":"minecraft:height_range","height":{"type":"minecraft:uniform","min_inclusive":{"above_bottom":8},"max_inclusive":{"absolute":0}}},BIO])
for e in ['ember','frost']:
    w(f'{CF}/{e}_shrine.json',{"type":f"{NS}:element_shrine","config":{"element":e}})
    placed(f'{e}_shrine',f'{NS}:{e}_shrine',[rarity(24),SQ,hm("WORLD_SURFACE_WG"),BIO])
# Cinder Steppes
w(f'{CF}/lava_fissure.json',{"type":f"{NS}:lava_fissure","config":{}})
placed('lava_fissure',f'{NS}:lava_fissure',[rarity(3),SQ,hm("WORLD_SURFACE_WG"),BIO])
# The landmarks: rare, huge, and the reason to cross the biome.
w(f'{CF}/cinder_caldera.json',{"type":f"{NS}:cinder_caldera","config":{}})
feature_structure('cinder_caldera','cinder_caldera',[f"{NS}:cinder_steppes"],32,12,710311,step="local_modifications")
w(f'{CF}/basalt_spire.json',{"type":"minecraft:random_patch","config":{"tries":8,"xz_spread":2,"y_spread":1,"feature":{
    "feature":{"type":"minecraft:block_column","config":{"direction":"up","allowed_placement":{"type":"minecraft:matching_blocks","blocks":"minecraft:air"},
        "prioritize_tip":False,"layers":[
            {"height":{"type":"minecraft:uniform","value":{"min_inclusive":1,"max_inclusive":6}},"provider":simple("minecraft:basalt",{"axis":"y"})},
            {"height":{"type":"minecraft:uniform","value":{"min_inclusive":0,"max_inclusive":1}},"provider":simple("minecraft:polished_basalt",{"axis":"y"})}]}},
    "placement":[{"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:all_of","predicates":[
        {"type":"minecraft:matching_blocks","blocks":"minecraft:air"},
        {"type":"minecraft:matching_blocks","offset":[0,-1,0],"blocks":["minecraft:grass_block","minecraft:coarse_dirt",f"{NS}:cinder_ash","minecraft:red_sand","minecraft:basalt","minecraft:dirt"]}]}}]}}})
placed('basalt_spire',f'{NS}:basalt_spire',[rarity(2),SQ,hm("MOTION_BLOCKING_NO_LEAVES"),BIO])
w(f'{CF}/blackstone_boulder.json',{"type":"minecraft:forest_rock","config":{"state":st("minecraft:blackstone")}})
placed('blackstone_boulder',f'{NS}:blackstone_boulder',[rarity(3),SQ,hm("MOTION_BLOCKING"),BIO])
w(f'{CF}/smouldering_vent.json',{"type":"minecraft:disk","config":{"half_height":1,
    "radius":{"type":"minecraft:uniform","value":{"min_inclusive":0,"max_inclusive":1}},
    "state_provider":{"fallback":simple(f"{NS}:smouldering_vent"),"rules":[]},
    "target":{"type":"minecraft:matching_blocks","blocks":["minecraft:grass_block","minecraft:coarse_dirt",f"{NS}:cinder_ash","minecraft:red_sand","minecraft:dirt"]}}})
placed('smouldering_vent',f'{NS}:smouldering_vent',[count(2),SQ,hm("MOTION_BLOCKING_NO_LEAVES"),BIO])
def flower_patch(name, block, tries):
    w(f'{CF}/patch_{name}.json',{"type":"minecraft:random_patch","config":{"tries":tries,"xz_spread":6,"y_spread":2,"feature":{
        "feature":{"type":"minecraft:simple_block","config":{"to_place":simple(block)}},
        "placement":[{"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:all_of","predicates":[
            {"type":"minecraft:matching_blocks","blocks":"minecraft:air"},{"type":"minecraft:would_survive","state":st(block)}]}}]}}})
    placed(f'patch_{name}',f'{NS}:patch_{name}',[rarity(2),SQ,hm("MOTION_BLOCKING"),BIO])
flower_patch('emberbloom',f'{NS}:emberbloom',24)
flower_patch('frostbell',f'{NS}:frostbell',24)
placed('cinder_trees','minecraft:acacia',[rarity(4),SQ,{"type":"minecraft:surface_water_depth_filter","max_water_depth":0},hm("OCEAN_FLOOR"),BIO,
    {"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:would_survive","state":st("minecraft:acacia_sapling",{"stage":"0"})}}])
# Rimeglass Fields
w(f'{CF}/rimeglass_spire.json',{"type":f"{NS}:rimeglass_spire","config":{}})
placed('rimeglass_spire',f'{NS}:rimeglass_spire',[rarity(3),SQ,hm("WORLD_SURFACE_WG"),BIO])
w(f'{CF}/great_rimeglass_spire.json',{"type":f"{NS}:great_rimeglass_spire","config":{}})
feature_structure('great_rimeglass_spire','great_rimeglass_spire',[f"{NS}:rimeglass_fields"],32,12,710312,step="local_modifications")
w(f'{CF}/frozen_pond.json',{"type":"minecraft:lake","config":{"fluid":simple("minecraft:water",{"level":"0"}),"barrier":simple("minecraft:packed_ice")}})
placed('frozen_pond',f'{NS}:frozen_pond',[rarity(6),SQ,hm("WORLD_SURFACE_WG"),BIO])
w(f'{CF}/rimeglass_cluster_patch.json',{"type":"minecraft:random_patch","config":{"tries":16,"xz_spread":5,"y_spread":2,"feature":{
    "feature":{"type":"minecraft:simple_block","config":{"to_place":simple(f"{NS}:rimeglass_cluster",{"facing":"up","waterlogged":"false"})}},
    "placement":[{"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:all_of","predicates":[
        {"type":"minecraft:matching_blocks","blocks":"minecraft:air"},
        {"type":"minecraft:matching_blocks","offset":[0,-1,0],"blocks":["minecraft:packed_ice","minecraft:blue_ice","minecraft:snow_block",f"{NS}:rimeglass"]}]}}]}}})
placed('rimeglass_cluster_patch',f'{NS}:rimeglass_cluster_patch',[rarity(2),SQ,hm("MOTION_BLOCKING"),BIO])

def spawn(t,lo,hi,weight): return {"type":t,"weight":weight,"minCount":lo,"maxCount":hi}
def monsters(base): return [m for m in base if m['type'] not in ('minecraft:slime','minecraft:witch')]

sav=json.load(open(f'{V}/worldgen/biome/savanna.json'))
cs=copy.deepcopy(sav)
cs['spawners']['creature']=[spawn(f'{NS}:kilnback_tortoise',1,3,14),spawn('minecraft:rabbit',2,3,4),spawn('minecraft:horse',2,4,1)]
cs['spawners']['monster']=[spawn(f'{NS}:slag_crawler',1,3,100)]+monsters(sav['spawners']['monster'])
cs['temperature']=2.0; cs['downfall']=0.0; cs['has_precipitation']=False
cs['effects']={"sky_color":0xD9926A,"fog_color":0xC98A6A,"water_color":0x3F76E4,"water_fog_color":0x050533,
    "grass_color":0xA0522D,"foliage_color":0xB5652B,
    "particle":{"options":{"type":"minecraft:white_ash"},"probability":0.012},
    "additions_sound":{"sound":"minecraft:ambient.basalt_deltas.additions","tick_chance":0.0111},
    "mood_sound":{"sound":"minecraft:ambient.cave","tick_delay":6000,"block_search_extent":8,"offset":2.0},
    "music":{"sound":"minecraft:music.overworld.desert","min_delay":12000,"max_delay":24000,"replace_current_music":False}}
f=cs['features']
f[2]=f[2]+[f'{NS}:lava_fissure',f'{NS}:basalt_spire',f'{NS}:blackstone_boulder']
f[4]=f[4]+[f'{NS}:ember_shrine']
f[9]=['minecraft:glow_lichen','minecraft:patch_grass_savanna',f'{NS}:cinder_trees','minecraft:patch_dead_bush_2',f'{NS}:patch_emberbloom','minecraft:brown_mushroom_normal','minecraft:red_mushroom_normal']
f[10]=[f'{NS}:smouldering_vent']+f[10]
w(f'{D}/worldgen/biome/cinder_steppes.json',cs)

ice=json.load(open(f'{V}/worldgen/biome/ice_spikes.json'))
rf=copy.deepcopy(ice)
rf['spawners']['creature']=[spawn(f'{NS}:frostfleece',2,4,14),spawn('minecraft:rabbit',2,3,6),spawn('minecraft:fox',2,3,2),spawn('minecraft:polar_bear',1,2,1)]
rf['spawners']['monster']=[spawn(f'{NS}:rime_stalker',1,2,90)]+monsters(ice['spawners']['monster'])
rf['temperature']=-0.3; rf['downfall']=0.5; rf['has_precipitation']=True
rf['effects']={"sky_color":0xB8DCFF,"fog_color":0xDDEFFF,"water_color":0x3D57D6,"water_fog_color":0x050533,
    "grass_color":0x9FD1C8,"foliage_color":0x8FC4C9,
    "particle":{"options":{"type":"minecraft:snowflake"},"probability":0.006},
    "additions_sound":{"sound":"minecraft:block.amethyst_block.chime","tick_chance":0.006},
    "mood_sound":{"sound":"minecraft:ambient.cave","tick_delay":6000,"block_search_extent":8,"offset":2.0},
    "music":{"sound":"minecraft:music.overworld.snowy_slopes","min_delay":12000,"max_delay":24000,"replace_current_music":False}}
f=rf['features']
f[1]=f[1]+[f'{NS}:frozen_pond']
f[2]=f[2]+[f'{NS}:rimeglass_spire']
f[4]=f[4]+[f'{NS}:frost_shrine']
f[9]=['minecraft:glow_lichen','minecraft:trees_snowy',f'{NS}:patch_frostbell',f'{NS}:rimeglass_cluster_patch','minecraft:patch_grass_badlands','minecraft:brown_mushroom_normal','minecraft:red_mushroom_normal']
w(f'{D}/worldgen/biome/rimeglass_fields.json',rf)

# ---------- waystones, ruins, Heartstones and Lodestars ----------
# Waystones stand in the vanilla biomes next to each element land (the teasers) and inside the land. Like every
# structure here they go through a structure set: at most one per 40x40 chunks, so finding one means something.
TEASE={'ember':['desert','savanna','savanna_plateau','windswept_savanna','badlands','eroded_badlands','wooded_badlands'],
       'frost':['snowy_plains','ice_spikes','snowy_taiga','taiga','old_growth_pine_taiga','old_growth_spruce_taiga','grove','snowy_slopes','snowy_beach']}
LAND={'ember':'cinder_steppes','frost':'rimeglass_fields'}
for (e,biomes),salt in zip(TEASE.items(),[710321,710322]):
    w(f'{CF}/{e}_waystone.json',{"type":f"{NS}:waystone","config":{"element":e}})
    feature_structure(f'{e}_waystone',f'{e}_waystone',[f"minecraft:{b}" for b in biomes]+[f"{NS}:{LAND[e]}"],40,16,salt)
w(f'{CF}/ashen_kiln.json',{"type":f"{NS}:element_ruin","config":{"element":"ember"}})
feature_structure('ashen_kiln','ashen_kiln',[f"{NS}:cinder_steppes"],24,8,710331)
w(f'{CF}/frozen_watchtower.json',{"type":f"{NS}:element_ruin","config":{"element":"frost"}})
feature_structure('frozen_watchtower','frozen_watchtower',[f"{NS}:rimeglass_fields"],24,8,710332)

def count_fn(lo,hi): return [{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":lo,"max":hi}}]
def entry(item,weight,lo=1,hi=1):
    e={"type":"minecraft:item","name":item,"weight":weight}
    if hi>1: e["functions"]=count_fn(lo,hi)
    return e
def chest(name, heart, lo, hi, rolls, entries):
    w(f'{D}/loot_tables/chests/{name}.json',{"type":"minecraft:chest","pools":[
        {"rolls":1,"bonus_rolls":0,"entries":[{"type":"minecraft:item","name":heart,"functions":count_fn(lo,hi)}]},
        {"rolls":{"type":"minecraft:uniform","min":rolls[0],"max":rolls[1]},"bonus_rolls":0,"entries":entries}]})
chest('ember_waystone',f'{NS}:ember_heartstone',1,2,(2,4),[entry(f'{NS}:ember_shard',10,1,3),entry(f'{NS}:raw_resonite',10,1,4),
    entry(f'{NS}:cinder_scale',4,1,2),entry('minecraft:coal',8,2,6),entry('minecraft:gold_nugget',6,2,7),entry('minecraft:compass',2),entry(f'{NS}:emberbloom',4,1,3)])
chest('frost_waystone',f'{NS}:frost_heartstone',1,2,(2,4),[entry(f'{NS}:frost_shard',10,1,3),entry(f'{NS}:raw_resonite',10,1,4),
    entry(f'{NS}:rimewool',5,1,3),entry('minecraft:snowball',6,2,8),entry('minecraft:iron_nugget',6,2,7),entry('minecraft:compass',2),entry(f'{NS}:frostbell',4,1,3)])
chest('ashen_kiln',f'{NS}:ember_heartstone',1,3,(4,7),[entry(f'{NS}:ember_shard',10,2,5),entry(f'{NS}:raw_resonite',10,2,6),
    entry(f'{NS}:cinder_scale',6,1,3),entry(f'{NS}:slag_core',4,1,2),entry('minecraft:gold_ingot',6,1,4),entry('minecraft:iron_ingot',6,1,4),
    entry('minecraft:magma_cream',5,1,3),entry('minecraft:fire_charge',5,1,4),entry('minecraft:bricks',4,2,8),entry('minecraft:diamond',1)])
chest('frozen_watchtower',f'{NS}:frost_heartstone',1,3,(4,7),[entry(f'{NS}:frost_shard',10,2,5),entry(f'{NS}:raw_resonite',10,2,6),
    entry(f'{NS}:rimewool',6,2,5),entry(f'{NS}:rime_fang',4,1,2),entry('minecraft:spyglass',3),entry('minecraft:lantern',5,1,2),
    entry('minecraft:iron_ingot',6,1,4),entry('minecraft:sweet_berries',6,2,8),entry('minecraft:blue_ice',4,1,4),entry('minecraft:diamond',1)])

for e in ['ember','frost']:
    w(f'{A}/models/item/{e}_heartstone.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"{NS}:item/{e}_heartstone"}})
    frames=32
    for i in range(frames):
        w(f'{A}/models/item/{e}_lodestar_{i:02d}.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"{NS}:item/{e}_lodestar_{i:02d}"}})
    # Same thresholds as vanilla's compass: frame 0 is due ahead, and the last half-frame wraps back to it.
    overrides=[{"predicate":{"angle":0.0},"model":f"{NS}:item/{e}_lodestar_00"}]
    for i in range(1,frames):
        overrides.append({"predicate":{"angle":round((i-0.5)/frames,6)},"model":f"{NS}:item/{e}_lodestar_{i:02d}"})
    overrides.append({"predicate":{"angle":round((frames-0.5)/frames,6)},"model":f"{NS}:item/{e}_lodestar_00"})
    w(f'{A}/models/item/{e}_lodestar.json',{"parent":"minecraft:item/generated","textures":{"layer0":f"{NS}:item/{e}_lodestar_00"},"overrides":overrides})
    w(f'{D}/recipes/{e}_lodestar.json',{"type":"minecraft:crafting_shaped","category":"equipment",
      "key":{"S":it(f"{NS}:{e}_shard"),"H":it(f"{NS}:{e}_heartstone"),"C":it("minecraft:compass")},
      "pattern":[" S ","HCH"," S "],"result":{"item":f"{NS}:{e}_lodestar"}})

# ---------- element dungeons (procedural structures) ----------
for name,e,biome,salt in [('cinder_foundry','ember','cinder_steppes',710301),('frozen_archive','frost','rimeglass_fields',710302)]:
    w(f'{D}/tags/worldgen/biome/has_structure/{name}.json',{"values":[f"{NS}:{biome}"]})
    w(f'{D}/worldgen/structure/{name}.json',{"type":f"{NS}:element_dungeon","element":e,
        "biomes":f"#{NS}:has_structure/{name}","step":"underground_structures","terrain_adaptation":"none","spawn_overrides":{}})
    w(f'{D}/worldgen/structure_set/{name}.json',{"structures":[{"structure":f"{NS}:{name}","weight":1}],
        "placement":{"type":"minecraft:random_spread","spacing":48,"separation":16,"salt":salt}})
def book_fn(): return [{"function":"minecraft:enchant_randomly"}]
chest('cinder_foundry',f'{NS}:ember_heartstone',0,1,(5,8),[entry(f'{NS}:ember_shard',10,2,6),entry(f'{NS}:raw_resonite',10,2,6),
    entry(f'{NS}:cinder_scale',6,1,3),entry(f'{NS}:slag_core',6,1,3),entry('minecraft:gold_ingot',8,2,5),entry('minecraft:iron_ingot',8,2,6),
    entry('minecraft:netherite_scrap',1),entry('minecraft:blaze_powder',5,1,4),entry('minecraft:golden_apple',2),
    dict(entry('minecraft:book',3),functions=book_fn()),entry('minecraft:diamond',2,1,2)])
chest('frozen_archive',f'{NS}:frost_heartstone',0,1,(5,8),[entry(f'{NS}:frost_shard',10,2,6),entry(f'{NS}:raw_resonite',10,2,6),
    entry(f'{NS}:rimewool',6,2,5),entry(f'{NS}:rime_fang',6,1,3),entry('minecraft:paper',6,3,9),entry('minecraft:book',6,1,3),
    dict(entry('minecraft:book',8),functions=book_fn()),entry('minecraft:experience_bottle',5,2,6),entry('minecraft:golden_apple',2),
    entry('minecraft:diamond',2,1,2),entry('minecraft:map',3)])
chest('cinder_foundry_heart',f'{NS}:ember_heartstone',2,4,(5,8),[entry(f'{NS}:ember_shard',8,4,10),entry(f'{NS}:slag_core',6,2,4),
    entry('minecraft:diamond',6,1,3),entry('minecraft:netherite_scrap',3,1,2),entry('minecraft:enchanted_golden_apple',1),
    dict(entry('minecraft:book',6),functions=[{"function":"minecraft:enchant_with_levels","levels":30,"treasure":True}]),
    entry('minecraft:gold_block',4,1,2),entry('minecraft:fire_charge',4,2,6)])
chest('frozen_archive_heart',f'{NS}:frost_heartstone',2,4,(5,8),[entry(f'{NS}:frost_shard',8,4,10),entry(f'{NS}:rime_fang',6,2,4),
    entry('minecraft:diamond',6,1,3),entry('minecraft:enchanted_golden_apple',1),
    dict(entry('minecraft:book',8),functions=[{"function":"minecraft:enchant_with_levels","levels":30,"treasure":True}]),
    entry('minecraft:experience_bottle',6,4,10),entry('minecraft:blue_ice',4,4,12),entry('minecraft:spyglass',3)])

# ---------- villages: Emberkin and Rimekin, Bounty Boards, offerings and bounties ----------
for e,post in [('ember','minecraft:block/polished_blackstone'),('frost','minecraft:block/stripped_spruce_log')]:
    b=f'{e}_bounty_board'
    w(f'{A}/models/block/{b}.json',{"parent":"minecraft:block/block","render_type":"minecraft:cutout",
      "textures":{"particle":f"{NS}:block/{b}","board":f"{NS}:block/{b}","post":post},
      "elements":[
        {"from":[7,0,9],"to":[9,10,11],"faces":{d:{"uv":[0,0,2,10],"texture":"#post"} for d in ["north","south","east","west"]}|{"down":{"uv":[0,0,2,2],"texture":"#post","cullface":"down"},"up":{"uv":[0,0,2,2],"texture":"#post"}}},
        {"from":[1,6,8],"to":[15,16,9],"faces":{"north":{"uv":[1,0,15,10],"texture":"#board"},"south":{"uv":[1,0,15,10],"texture":"#post"},
            "east":{"uv":[0,0,1,10],"texture":"#post"},"west":{"uv":[0,0,1,10],"texture":"#post"},"up":{"uv":[1,0,15,1],"texture":"#post"},"down":{"uv":[1,0,15,1],"texture":"#post"}}}]})
    w(f'{A}/blockstates/{b}.json',{"variants":{f"facing={f}":({"model":f"{NS}:block/{b}"}|({"y":y} if y else {})) for f,y in [("north",0),("east",90),("south",180),("west",270)]}})
    w(f'{A}/models/item/{b}.json',{"parent":f"{NS}:block/{b}"})
    w(f'{D}/loot_tables/blocks/{b}.json',{"type":"minecraft:block","pools":[{"rolls":1,"bonus_rolls":0,"entries":[{"type":"minecraft:item","name":f"{NS}:{b}"}],
        "conditions":[{"condition":"minecraft:survives_explosion"}]}]})
for egg in ['emberkin','rimekin']:
    w(f'{A}/models/item/{egg}_spawn_egg.json',{"parent":"minecraft:item/template_spawn_egg"})

def want(item,count=1): return {"item":item,"count":count}
def offer(wants,gives,kinship=0,stock=8): return {"wants":[want(*x) for x in wants],"gives":want(*gives),"kinship":kinship,"stock":stock}
def bounty(wants,kinship,reward): return {"wants":want(*wants),"kinship":kinship,"reward":want(*reward)}
ES,FS,RR=f'{NS}:ember_shard',f'{NS}:frost_shard',f'{NS}:raw_resonite'
w(f'{D}/{NS}/kin/ember.json',{"element":"ember","offerings":[
    offer([(ES,2)],('minecraft:coal',8)),
    offer([(f'{NS}:cinder_scale',2)],('minecraft:fire_charge',4)),
    offer([(ES,3)],('minecraft:magma_cream',2)),
    offer([(RR,4)],(ES,2),stock=12),
    offer([(ES,4)],('minecraft:gold_ingot',2),kinship=1),
    offer([(ES,6)],('minecraft:blaze_rod',1),kinship=1,stock=4),
    offer([(ES,5)],(f'{NS}:emberbloom',3),kinship=1),
    offer([(ES,8),(RR,4)],(f'{NS}:ember_heartstone',1),kinship=2,stock=2),
    offer([(ES,12)],('minecraft:diamond',1),kinship=2,stock=3),
    offer([(f'{NS}:slag_core',4),(ES,8)],('minecraft:netherite_scrap',1),kinship=3,stock=2),
    offer([(ES,16)],(f'{NS}:ember_lodestar',1),kinship=3,stock=1)],
  "bounties":[
    bounty(('minecraft:basalt',16),3,(ES,4)),
    bounty(('minecraft:coal',16),3,(ES,3)),
    bounty((f'{NS}:cinder_scale',4),5,('minecraft:gold_ingot',3)),
    bounty((f'{NS}:slag_core',3),6,(ES,8)),
    bounty(('minecraft:obsidian',4),5,(RR,6)),
    bounty(('minecraft:blaze_powder',4),8,(f'{NS}:ember_heartstone',1))]})
w(f'{D}/{NS}/kin/frost.json',{"element":"frost","offerings":[
    offer([(FS,2)],('minecraft:snowball',16)),
    offer([(f'{NS}:rimewool',2)],('minecraft:string',6)),
    offer([(FS,3)],('minecraft:blue_ice',2)),
    offer([(RR,4)],(FS,2),stock=12),
    offer([(FS,4)],('minecraft:iron_ingot',3),kinship=1),
    offer([(FS,5)],('minecraft:spyglass',1),kinship=1,stock=2),
    offer([(FS,5)],(f'{NS}:frostbell',3),kinship=1),
    offer([(FS,8),(RR,4)],(f'{NS}:frost_heartstone',1),kinship=2,stock=2),
    offer([(FS,10)],('minecraft:experience_bottle',6),kinship=2,stock=4),
    offer([(FS,12)],('minecraft:diamond',1),kinship=2,stock=3),
    offer([(f'{NS}:rime_fang',4),(FS,8)],('minecraft:totem_of_undying',1),kinship=3,stock=1),
    offer([(FS,16)],(f'{NS}:frost_lodestar',1),kinship=3,stock=1)],
  "bounties":[
    bounty(('minecraft:packed_ice',16),3,(FS,4)),
    bounty(('minecraft:spruce_log',16),3,(FS,3)),
    bounty((f'{NS}:rimewool',6),5,('minecraft:iron_ingot',4)),
    bounty((f'{NS}:rime_fang',3),6,(FS,8)),
    bounty(('minecraft:book',4),5,(RR,6)),
    bounty(('minecraft:sweet_berries',24),4,(FS,4)),
    bounty(('minecraft:amethyst_shard',8),8,(f'{NS}:frost_heartstone',1))]})
for e,name,salt in [('ember','emberkin_village',710341),('frost','rimekin_village',710342)]:
    w(f'{CF}/{name}.json',{"type":f"{NS}:kin_village","config":{"element":e}})
    # The village is built around its chunk's centre and reaches 22 blocks out.
    feature_structure(name,name,[f"{NS}:{LAND[e]}"],40,14,salt,size=24)

# ---------- world presets: the overworld with the element lands laid over it ----------
def preset(name, settings, cell, radius):
    lands={"type":f"{NS}:element_lands","base":{"type":"minecraft:multi_noise","preset":"minecraft:overworld"},
           "ember":f"{NS}:cinder_steppes","frost":f"{NS}:rimeglass_fields","cell_size":cell,"radius":radius,"chance":0.85}
    w(f'{R}/data/minecraft/worldgen/world_preset/{name}.json',{"dimensions":{
        "minecraft:overworld":{"type":"minecraft:overworld","generator":{"type":"minecraft:noise","biome_source":lands,"settings":settings}},
        "minecraft:the_end":{"type":"minecraft:the_end","generator":{"type":"minecraft:noise","biome_source":{"type":"minecraft:the_end"},"settings":"minecraft:end"}},
        "minecraft:the_nether":{"type":"minecraft:the_nether","generator":{"type":"minecraft:noise","biome_source":{"type":"minecraft:multi_noise","preset":"minecraft:nether"},"settings":"minecraft:nether"}}}})
preset('normal','minecraft:overworld',2560,720)
preset('amplified','minecraft:amplified',2560,720)
# Large Biomes makes vanilla's biomes four times the size, so the lands grow with them.
preset('large_biomes','minecraft:large_biomes',5120,1440)

# ---------- advancements (1.20.1: "advancements", icon.item) ----------
def adv(path, obj): w(f'{D}/advancements/{path}.json',obj)
adv('root',{"criteria":{"resonant_item":{"trigger":"minecraft:inventory_changed","conditions":{"items":[{"items":[f"{NS}:raw_resonite",f"{NS}:tuning_fork"]}]}}},
  "display":{"background":"minecraft:textures/block/amethyst_block.png","icon":{"item":f"{NS}:tuning_fork"},
    "title":{"translate":"advancements.elemental_resonance.root.title"},"description":{"translate":"advancements.elemental_resonance.root.description"},
    "show_toast":False,"announce_to_chat":False},
  "requirements":[["resonant_item"]]})
adv('first_shard',{"parent":f"{NS}:root","criteria":{"shard":{"trigger":"minecraft:inventory_changed","conditions":{"items":[{"tag":f"{NS}:shards"}]}}},
  "display":{"icon":{"item":f"{NS}:ember_shard"},"title":{"translate":"advancements.elemental_resonance.first_shard.title"},
    "description":{"translate":"advancements.elemental_resonance.first_shard.description"}},"requirements":[["shard"]]})
for e in ['ember','frost']:
    adv(f'attunement/{e}',{"parent":f"{NS}:first_shard","criteria":{"attuned":{"trigger":"minecraft:impossible"}},
      "display":{"icon":{"item":f"{NS}:{e}_shrine"},"frame":"goal",
        "title":{"translate":f"advancements.elemental_resonance.attunement.{e}.title"},
        "description":{"translate":f"advancements.elemental_resonance.attunement.{e}.description"}},
      "requirements":[["attuned"]]})
for biome,icon in [('cinder_steppes','cinder_ash'),('rimeglass_fields','rimeglass')]:
    adv(f'discover/{biome}',{"parent":f"{NS}:root","criteria":{"entered":{"trigger":"minecraft:location","conditions":{"player":[
        {"condition":"minecraft:entity_properties","entity":"this","predicate":{"location":{"biome":f"{NS}:{biome}"}}}]}}},
      "display":{"icon":{"item":f"{NS}:{icon}"},"frame":"goal",
        "title":{"translate":f"advancements.elemental_resonance.discover.{biome}.title"},
        "description":{"translate":f"advancements.elemental_resonance.discover.{biome}.description"}},
      "requirements":[["entered"]]})
for name,icon in [('cinder_foundry','magma_block'),('frozen_archive','bookshelf')]:
    adv(f'discover/{name}',{"parent":f"{NS}:root","criteria":{"entered":{"trigger":"minecraft:location","conditions":{"player":[
        {"condition":"minecraft:entity_properties","entity":"this","predicate":{"location":{"structure":f"{NS}:{name}"}}}]}}},
      "display":{"icon":{"item":f"minecraft:{icon}"},"frame":"goal",
        "title":{"translate":f"advancements.elemental_resonance.discover.{name}.title"},
        "description":{"translate":f"advancements.elemental_resonance.discover.{name}.description"}},
      "requirements":[["entered"]]})
for e in ['terra','tide','gale','volt']:
    adv(f'attunement/{e}',{"criteria":{"attuned":{"trigger":"minecraft:impossible"}},"requirements":[["attuned"]]})
print('ok')
