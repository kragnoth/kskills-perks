#!/usr/bin/env python3
"""Writes the eight kskills trees (melee, ranged, engineer, builder, farmer, explorer, blood, thaumaturgy) for a 26.1.2 pack.

    gen_trees.py <pack minecraft folder> <output folder> [--cross]      # e.g. <pack>/kubejs/data/kskills; the output folder is replaced

Each tree is drawn as a picture of its theme (tree_shapes.py). --cross gives every tree the old plain cross instead. Only the positions
differ between the two, so switching costs nobody any points.

Reads item, attribute and recipe ids from KubeJS' export (/kubejs export in game), and stops being happy (PROBLEMS) when an id is
missing or the health and armor totals stop matching full netherite under Apothic Attributes.
"""
import sys
import json,glob,os,re,collections,shutil,difflib,zipfile
import tree_shapes
CROSS="--cross" in sys.argv; sys.argv=[a for a in sys.argv if a!="--cross"]
I=sys.argv[1]; E=I+"/local/kubejs/export"
OUT=os.path.abspath(sys.argv[2]); assert os.path.basename(OUT)=="kskills", "the output folder is replaced, so it must be called kskills"
ITEMS=set(json.load(open(E+"/registries/item.json"))); ATTR=set(json.load(open(E+"/registries/attribute.json")))
bad=[]
P=lambda t:("%",t); N=lambda t:("n",t)
A={ # short: id, operation, how it is shown
"hp":("minecraft:max_health","add",N("Max Health")),"armor":("minecraft:armor","add",N("Armor")),"tough":("minecraft:armor_toughness","add",N("Armor Toughness")),
"kbres":("minecraft:knockback_resistance","add",P("Knockback Resistance")),"dmg":("minecraft:attack_damage","add",N("Attack Damage")),
"aspd":("minecraft:attack_speed","multiply_base",P("Attack Speed")),"luck":("minecraft:luck","add",N("Luck")),"speed":("minecraft:movement_speed","multiply_base",P("Movement Speed")),
"reach":("minecraft:block_interaction_range","add",N("Block Reach")),"hitreach":("minecraft:entity_interaction_range","add",N("Attack Reach")),
"brk":("minecraft:block_break_speed","multiply_base",P("Block Break Speed")),"burn":("minecraft:burning_time","multiply_base",P("Burning Time")),
"blast":("minecraft:explosion_knockback_resistance","add",P("Blast Knockback Resistance")),"fall":("minecraft:fall_damage_multiplier","multiply_base",P("Fall Damage")),
"safe":("minecraft:safe_fall_distance","add",N("Safe Fall Distance")),"step":("minecraft:step_height","add",N("Step Height")),"air":("minecraft:oxygen_bonus","add",N("Oxygen Bonus")),
"moveeff":("minecraft:movement_efficiency","add",P("Speed Kept on Slow Ground")),"wmove":("minecraft:water_movement_efficiency","add",P("Speed Kept in Water")),"sneak":("minecraft:sneaking_speed","add",P("Sneaking Speed")),
"sweep":("minecraft:sweeping_damage_ratio","add",P("Sweeping Damage")),"wmine":("minecraft:submerged_mining_speed","add",P("Underwater Mining Speed")),
"swim":("neoforge:swim_speed","multiply_base",P("Swim Speed")),
"crit":("apothic_attributes:crit_chance","add",P("Critical Chance")),"critd":("apothic_attributes:crit_damage","add",P("Critical Damage")),"dodge":("apothic_attributes:dodge_chance","add",P("Dodge Chance")),
"arrow":("apothic_attributes:projectile_damage","add",P("Projectile Damage")),"avel":("apothic_attributes:arrow_velocity","add",P("Arrow and Bullet Speed")),"draw":("apothic_attributes:draw_speed","add",P("Draw and Reload Speed")),
"xp":("apothic_attributes:experience_gained","add",P("Experience Gained")),"heal":("apothic_attributes:healing_received","add",P("Healing Received")),"steal":("apothic_attributes:life_steal","add",P("Life Steal")),
"over":("apothic_attributes:overheal","add",P("Overheal")),"ghost":("apothic_attributes:ghost_health","add",N("Ghost Health")),"fire":("apothic_attributes:fire_damage","add",N("Fire Damage")),"cold":("apothic_attributes:cold_damage","add",N("Cold Damage")),
"shred":("apothic_attributes:armor_shred","add",P("Armor Shred")),"exec":("apothic_attributes:current_hp_damage","add",P("Current Health Damage")),
"dres":("hallmarked:damage_resistance","add",P("Damage Resistance")),
"umax":("ftbultimine:max_blocks_modifier","add",N("Ultimine Blocks")),"uexh":("ftbultimine:exhaustion_modifier","add",N("Ultimine Exhaustion")),"ucd":("ftbultimine:cooldown_modifier","add",N("Ultimine Cooldown")),
"regen":("puffish_attributes:natural_regeneration","multiply_base",P("Natural Regeneration")),"eat":("puffish_attributes:consuming_speed","multiply_base",P("Eating Speed")),
"repair":("puffish_attributes:repair_cost","multiply_base",P("Repair Cost")),"fortune":("puffish_attributes:fortune","add",N("Fortune")),
"axe":("puffish_attributes:axe_speed","multiply_base",P("Axe Speed")),"pick":("puffish_attributes:pickaxe_speed","multiply_base",P("Pickaxe Speed")),"shovel":("puffish_attributes:shovel_speed","multiply_base",P("Shovel Speed")),
"axed":("puffish_attributes:axe_damage","multiply_base",P("Axe Damage")),"sword":("puffish_attributes:sword_damage","multiply_base",P("Sword Damage")),"mount":("puffish_attributes:mount_speed","multiply_base",P("Mount Speed")),
"tamed":("puffish_attributes:tamed_damage","multiply_base",P("Pet Damage")),"sprint":("puffish_attributes:sprinting_speed","multiply_base",P("Sprinting Speed")),
"vis":("thaumaturge:vis_discount","add",P("Vis Discount")),
"sac":("neovitae:bonus_sacrifice","add",N("Sacrifice Bonus")),"self":("neovitae:bonus_self_sacrifice","add",N("Self Sacrifice Bonus")),"spir":("neovitae:bonus_spiritus","add",N("Spiritus Bonus")),
"sigil":("neovitae:sigil_cost_reduction","add",N("Sigil Cost Reduction")),"shield":("neovitae:blood_shield","add",N("Blood Shield")),"siphon":("neovitae:blood_siphon","add",N("Blood Siphon")),
}
GOOD_NEG={"burn","fall","repair","uexh","ucd"}
C="create:"; T="treemendous:"; TH="thaumaturge:"; NV="neovitae:"; FA="forbidden_arcanus:"; BL="blightworks:"
# branch: 7 skills in order 0,1,2,side,3,4,capstone. name | item | bonuses | line
TREES={
"melee":dict(title="Melee",color="#e57373",bgf="minecraft:textures/block/polished_blackstone_bricks.png",icon="minecraft:iron_sword",
 desc="Close enough to smell them. Levels from hitting things up close, taking their blows, blocking and winning raids.",
 root=("Squared Up","minecraft:wooden_sword","dmg .5","Hands up, chin down."),
 perks=[("Cleave","minecraft:iron_axe","cleave","Melee hits deal 30% damage to other enemies within 3 blocks","The swing was already paid for."),
  ("Coup de Grace","minecraft:netherite_sword","execute","+50% damage to enemies below 25% health","Finish what you started."),
  ("Riposte","minecraft:shield","riposte","After you're hit, your next melee hit within 3s deals +40%","Thank you for coming closer."),
  ("Blood Up","minecraft:blaze_powder","frenzy","Kills grant Strength I and Speed I for 6s","One down, and you're just warm.")],
 cap=(0,"laststand","A killing blow leaves you at half a heart instead (every 5 minutes)"),
 b={"Stance":[("Wide Feet","minecraft:leather_boots","hp 1","Hard to tip over."),("Planted","minecraft:cobblestone","kbres .1","You are part of the floor."),("Thick Hide","minecraft:rabbit_hide","armor 1","It grew back tougher."),("Braced","minecraft:iron_chestplate","armor 1,tough 1","Breathe out as it lands."),("Old Scars","minecraft:leather","hp 1,tough 1","Each one is a lesson."),("Still Standing","minecraft:totem_of_undying","armor 1,tough 1,kbres .1","They tell this one in taverns.")],
  "Edge":[("Honed","minecraft:grindstone","sword .1","Shave with it, if you like."),("Half Step","minecraft:iron_boots","hitreach .25","Longer than it looks."),("Balanced Grip","minecraft:stick","aspd .04","Two fingers, not five."),("Longer Lunge","minecraft:iron_spear","hitreach .25,sword .05","Back foot does the work."),("Tempo","minecraft:clock","aspd .06","One, two. One, two."),("Swordmaster","minecraft:diamond_sword","sword .1,aspd .06,dmg 1","It weighs nothing now.")],
  "Weight":[("Heavy Swing","minecraft:stone_axe","axed .1","Let it fall."),("Split Shield","minecraft:oak_planks","shred .05","Wood, straps, wrist."),("Follow the Haft","minecraft:iron_axe","axed .1,sweep .1","Around and back."),("Crater","minecraft:cracked_stone_bricks","shred .05,dmg .5","The ground felt it too."),("Knuckles","minecraft:iron_nugget","dmg .5","For when the axe is stuck."),("Wrecking Hand","minecraft:mace","axed .25,shred .1,dmg 1","Doors are a suggestion.")],
  "Nerve":[("Tell","minecraft:spider_eye","crit .02","They always look first."),("Soft Spot","minecraft:bone","critd .1","Under the ribs."),("Cold Read","minecraft:ender_eye","crit .02","You've met this one before."),("Between Heartbeats","minecraft:redstone","critd .1,dodge .02","There's plenty of time."),("Unblinking","minecraft:fermented_spider_eye","crit .03","It makes them nervous."),("Killing Calm","minecraft:wither_rose","crit .04,critd .2,exec .02","No anger in it at all.")]}),
"ranged":dict(title="Ranged",color="#64b5f6",bgf="minecraft:textures/block/stripped_spruce_log.png",icon="minecraft:bow",
 desc="They never saw you. Levels from hitting with arrows, bullets and other projectiles, and from target practice. Every bonus works for guns too.",
 root=("First Arrow","minecraft:arrow","arrow .05","It went somewhere."),
 perks=[("Hunter's Mark","minecraft:spectral_arrow","mark","Projectile hits make a target glow for 8s; glowing targets take +20% from you","Now everyone can see it."),
  ("Far Eye","minecraft:spyglass","longshot","+2% projectile damage per block past 10, up to +40%","Allow for wind."),
  ("Carom","minecraft:slime_ball","carom","Projectile hits jump to one more enemy within 6 blocks for 40% damage","You'll claim you meant it."),
  ("Fletcher's Habit","minecraft:feather","recover","35% chance to get your arrow back when it hits","Waste not.")],
 cap=(1,"threefold","Every third hit in a row on the same target deals +75%"),
 b={"Draw":[("Finger Tab","minecraft:leather","draw .05","Blisters, then calluses."),("Waxed String","minecraft:honeycomb","avel .05","Hums on the release."),("Back Muscles","minecraft:bow","draw .05","The arm only holds it."),("Snap Shot","minecraft:string","draw .1","Don't aim. Look."),("Heavy Limbs","minecraft:bamboo","avel .1,draw .05","Few can bend it."),("Storm of Arrows","minecraft:tipped_arrow","draw .15,avel .1","Shade, briefly.")],
  "Point":[("Filed Tip","minecraft:flint","arrow .05","Flint chips. File it."),("Bodkin","minecraft:iron_nugget","shred .05","Made for mail."),("Barbs","minecraft:pointed_dripstone","arrow .05,critd .05","In is the easy way."),("Weighted Shaft","minecraft:copper_ingot","arrow .05","Falls harder."),("Keen Point","minecraft:prismarine_shard","crit .03,shred .05","It finds the gap itself."),("True Flight","minecraft:trident","arrow .15,critd .15,crit .03","It was always going to land there.")],
  "Hide":[("Quiet Boots","minecraft:leather_boots","sneak .1","Wool in the soles."),("Leaf Cloak","minecraft:oak_leaves","dodge .02","Just another bush."),("Padded Coat","minecraft:leather_chestplate","armor 1","Warm, too."),("Long Wait","minecraft:clock","hp 1,sneak .1","Dawn is only four hours off."),("Slip Away","minecraft:phantom_membrane","dodge .02,tough 1","Gone before the shout."),("Unseen","minecraft:carved_pumpkin","dodge .04,sneak .2","They searched right past you.")],
  "Range":[("Light Feet","minecraft:rabbit_foot","speed .02","Shoot, then move."),("High Ground","minecraft:ladder","safe 2","Find it first."),("Loose Step","minecraft:sugar","sprint .04","Never where the arrow came from."),("Goat Path","minecraft:goat_horn","step .5,fall -.1","It counts as a path if a goat did it."),("Open Country","minecraft:grass_block","speed .03","Let them run at you."),("Horizon","minecraft:compass","speed .04,sprint .05,luck .5","That far. Yes, there.")]}),
"engineer":dict(title="Engineer",color="#d4a25a",bgf="minecraft:textures/block/cut_copper.png",icon=C+"wrench",
 desc="Machines, metal and the holes they come from. Levels from crafting Create, Blightworks and Modern Dynamics parts, mining ore and smelting.",
 root=("Loose Bolt",C+"andesite_alloy","brk .05","There's always one left over."),
 perks=[("Hot Drill",C+"mechanical_drill","smelt","50% chance mined raw metal comes out as ingots","Friction does the smelting."),
  ("Machine Hum",C+"large_cogwheel","hum","Haste I within 6 blocks of a turning Create machine","You work at its pace now."),
  ("Mind the Edge",C+"sand_paper","careful","30% chance that mining a block doesn't wear your tool","Sharp because you kept it sharp."),
  ("Stoker's Skin",C+"blaze_burner","stoker","Fire and lava damage halved","You barely notice anymore.")],
 cap=(2,"geode","1% chance that mined stone hides raw metal, lapis, redstone or a diamond"),
 b={"Machines":[("Spanner",C+"wrench","brk .05","Righty tighty."),("Backlash",C+"cogwheel","brk .05","A little slack, never none."),("True Shaft",C+"shaft","@batch_work","Roll it on glass to check."),("Flywheel",C+"flywheel","aspd .04,brk .05,@overclock","Hard to start. Harder to stop."),("Clutchwork",C+"clutch","repair -.1,@good_yield","Let go at the right time."),("Chief Engineer",C+"precision_mechanism","brk .15,luck .25,xp .1","If it moves, it's yours.")],
  "Plating":[("Leather Apron","minecraft:leather","burn -.1","Pockets full of screws."),("Sheet Metal",C+"iron_sheet","armor 1","Mind the corners."),("Hard Hat",C+"copper_diving_helmet","tough 1","Mandatory."),("Rivets","minecraft:copper_nugget","tough 1,hp 1","A hundred small promises."),("Counterweight","minecraft:anvil","kbres .1","It has to balance."),("Boilerplate",C+"fluid_tank","armor 1,tough 1,burn -.2","Rated for much worse.")],
  "Mining":[("Good Pick","minecraft:iron_pickaxe","pick .1","It rings when it's right."),("Sorted Spoil","minecraft:gravel","umax 8,shovel .1","Ore left, rubble right."),("Second Wind","minecraft:bread","uexh -2","Lunch, then more digging."),("Vein Sense","minecraft:raw_iron","luck .25,pick .1","It runs that way."),("Blast Pattern","minecraft:tnt","umax 16,blast .2","Holes first. Then powder."),("Deep Vein","minecraft:diamond_pickaxe","umax 24,pick .2,fortune .5","Nobody has been down this far.")],
  "Pressure":[("Bled Valve",C+"fluid_valve","sprint .03","Psssst."),("Air Hose",C+"copper_backtank","air 1","Don't step on it."),("Wet Work",C+"mechanical_pump","wmine .3","The pump is losing."),("Diving Boots",C+"copper_diving_boots","swim .1,air 1","Walk home along the bottom."),("Quick Vent",C+"steam_whistle","ucd -5,sprint .03","Everyone clear? Too late."),("Full Head of Steam",C+"steam_engine","speed .04,sprint .04,wmine .3","Next stop: everything.")]}),
"builder":dict(title="Builder",color="#a1c181",bgf="minecraft:textures/block/bricks.png",icon="minecraft:bricks",
 desc="Measure twice, place ten thousand. Levels from placing and mining blocks: the harder the block the better, and more for blocks that drop experience.",
 root=("Foundation","minecraft:cobblestone","brk .05","Start flat."),
 perks=[("Spare Parts","minecraft:chest","spare","10% chance a basic building block isn't used up when you place it","Found one behind the sofa."),
  ("In the Rhythm","minecraft:note_block","rhythm","Placing 10 blocks in a row grants Speed I and Haste I for 10s","Tap, tap, tap."),
  ("Sure Hands","minecraft:scaffolding","footing","75% less fall damage while you're holding a block","You never drop the brick."),
  ("Site Lamp","minecraft:lantern","sitelamp","Night Vision while you're holding a light","The night shift is quieter.")],
 cap=(3,"rigging","Sneak in mid-air to fall slowly"),
 b={"Masonry":[("Mortar","minecraft:clay_ball","brk .05","Thicker than you think."),("Cut Stone","minecraft:stonecutter","pick .05","One tap, clean break."),("Rebar","minecraft:iron_bars","armor 1","Inside, where nobody looks."),("Keystone","minecraft:chiseled_stone_bricks","tough 1,brk .05","Take it out and see."),("Buttress","minecraft:stone_brick_wall","kbres .1","It leans so you don't have to."),("Cathedral","minecraft:red_stained_glass","armor 1,tough 1,brk .1","Your grandchildren will finish it.")],
  "Reach":[("Tiptoes","minecraft:ladder","reach .5,@reach_key","Nearly."),("Long Trowel","minecraft:iron_shovel","reach .5","Made it yourself."),("Lean Out","minecraft:oak_trapdoor","@safety_net","Don't tell the foreman."),("Boom","minecraft:lightning_rod","reach .5","Swing it round."),("Plumb Line","minecraft:string","luck .25,brk .05","Gravity is never wrong."),("Arm's Length","minecraft:end_rod","reach 1,brk .1","The far wall is right here.")],
  "Carpentry":[("Splinters","minecraft:stick","axe .1","Character building."),("Square Cut","minecraft:oak_slab","axe .05,shovel .1","Ninety. Exactly."),("Packed Lunch","minecraft:baked_potato","eat .15","On the beam, legs dangling."),("Joinery","minecraft:crafting_table","hp 1,axe .1","No nails."),("Tea Break","minecraft:flower_pot","regen .1","Union rules."),("Raised the Roof","minecraft:oak_stairs","hp 1,axe .15,regen .1","And it doesn't leak. Much.")],
  "Site":[("Work Boots","minecraft:leather_boots","speed .02","Steel in the toe."),("Up the Steps","minecraft:stone_stairs","step .5","Two at a time."),("Head for Heights","minecraft:feather","safe 2","Look at the wall, not the ground."),("Muddy Site","minecraft:mud_bricks","moveeff .15","Boards help."),("Catwalk","minecraft:oak_fence","sneak .15,safe 2","One foot, then the other."),("Skyline","minecraft:white_banner","speed .04,safe 3,fall -.2","You can see your house from here.")]}),
"farmer":dict(title="Farmer",color="#8bc34a",bgf="minecraft:textures/block/coarse_dirt.png",icon="minecraft:wheat",
 desc="Up before the sun, and still behind. Levels from harvesting ripe crops, breeding animals, fishing, preparing and cooking food and discovering plants. A mixed farm pays better than one endless field.",
 root=("First Furrow","minecraft:wooden_hoe","shovel .1","Crooked. It'll grow anyway."),
 perks=[("Green Thumb","minecraft:bone_meal","crop_growth","Crops, saplings and other plants within 5 blocks of you grow nearly three times as fast","They lean towards you."),
  ("Bumper Crop","minecraft:hay_block","bumper_crop","20% chance that a ripe crop gives its produce twice","Tell nobody. They'll want some."),
  ("Twins","minecraft:egg","twins","25% chance of a second baby when you breed animals","Oh. Another one."),
  ("Good Start","minecraft:wheat_seeds","good_start","What you sow comes up a third grown","Talk to them. It works.")],
 cap=(0,"harvest_moon","At night your plants gain half as much growth again"),
 b={"Soil":[("Dirty Fingernails","minecraft:dirt","shovel .1","They don't come clean. You stopped trying."),("Soft Step","minecraft:leather_boots","speed .02,@soft_step","Between the rows, not on them."),("Worm Count","minecraft:rooted_dirt","luck .25","Eleven to a spadeful. Good."),("Black Earth","minecraft:podzol","luck .25,@crop_growth:2","You could eat it."),("The Heap","minecraft:composter","shovel .1,@thrift","Nothing is rubbish."),("Harvest Moon","minecraft:clock","luck .5,regen .1","Bright enough to cut by.")],
  "Harvest":[("Sharp Hoe","minecraft:iron_hoe","umax 8","Ten minutes with a stone saves an hour."),("Row by Row","minecraft:wheat","umax 8","Don't look at the whole field."),("Long Day","minecraft:bread","uexh -2","It ends when it's done."),("Seed for Next Year","minecraft:beetroot_seeds","umax 8,@auto_replant","The first handful goes back."),("Threshing Floor","minecraft:hay_block","ucd -5,brk .05","Chaff in your hair until spring."),("Everything Grows","minecraft:golden_carrot","fortune 1,@crop_growth:3","Even the fence posts have leaves.")],
  "Pasture":[("Come On, Girl","minecraft:lead","sprint .03","She heard you. She's thinking about it."),("Good Shears","minecraft:shears","aspd .04","Belly first, then the back."),("Warm Straw","minecraft:brown_wool","regen .05,@rancher","They grow when they sleep."),("Saddle Sores","minecraft:saddle","mount .1","Yours, not the horse's."),("Good Dog","minecraft:bone","tamed .15","Yes you are."),("Head of the Herd","minecraft:bell","mount .15,tamed .15,speed .03","They follow you home now.")],
  "Table":[("Second Helping","minecraft:bowl","eat .15,@second_helping","There's more in the pot."),("Root Cellar","minecraft:potato","heal .05","Cool, dark, smells of apples."),("Old Recipe","minecraft:rabbit_stew","regen .1","Nobody wrote down the last step."),("Up Before Dawn","minecraft:torch","speed .02,xp .05","The cows don't know it's Sunday."),("Market Day","minecraft:emerald","luck .5","Best ones on top."),("Full Table","minecraft:cake","eat .2,regen .15,heal .1","Sit down. You've earned it.")]}),
"explorer":dict(title="Explorer",color="#4db6ac",bgf="minecraft:textures/block/mossy_cobblestone.png",icon="minecraft:compass",
 desc="Over the next hill, then the next one. Levels from new land, biomes, structures and dimensions, first looks into treasure chests, waystones and adventure advancements. Every place pays once.",
 root=("Out the Door","minecraft:oak_door","speed .02","You left the kettle on."),
 perks=[("Second Step","minecraft:rabbit_foot","double_jump","Jump again in mid-air","Don't think about it too hard."),
  ("Fingerholds","minecraft:vine","wall_cling","Sneak against a wall to hold on, jump to push off","There's always one more crack."),
  ("Pack Rat","minecraft:lodestone","magnet","Items and experience within 5 blocks come to you (there is a key to switch it off)","Finders, keepers."),
  ("There and Back","minecraft:red_bed","hearth","Regeneration I within 24 blocks of your bed","The kettle was still on.")],
 cap=(0,"dash","Press the Dash key to dash the way you're moving, untouchable for half a second"),
 b={"Road":[("Worn Soles","minecraft:leather_boots","speed .02","Two pairs so far."),("Second Breath","minecraft:bread","sprint .03","It comes right after you give up."),("Rough Country","minecraft:coarse_dirt","moveeff .1","Nobody has mown it."),("Shortcut","minecraft:dirt_path","sprint .03,speed .02","Longer, but you saw more."),("Saddlebags","minecraft:saddle","mount .1","The left one is all biscuits."),("Far From Home","minecraft:filled_map","speed .03,sprint .05,mount .15","You drew the edge of this map.")],
  "Water":[("Rolled-up Trousers","minecraft:lily_pad","wmove .1","Only to the knee. At first."),("Full Lungs","minecraft:pufferfish","air 1","Count to sixty. Again."),("Long Strokes","minecraft:cod","swim .1","The shore stopped getting further away."),("Against the Current","minecraft:kelp","wmove .1,swim .05","The river disagrees."),("Pearl Diver","minecraft:nautilus_shell","air 1,wmine .2","It's darker than it looked."),("Every Shore","minecraft:oak_boat","swim .15,wmove .15,air 1","There's always another one.")],
  "Heights":[("Look Down","minecraft:feather","safe 1","Go on."),("Bent Knees","minecraft:slime_ball","fall -.1","And roll."),("Narrow Ledge","minecraft:pointed_dripstone","sneak .1","Face the wall."),("Soft Landing","minecraft:hay_block","safe 2","You aimed for it. Of course."),("Thin Air","minecraft:snowball","regen .05","Your ears popped."),("Summit","minecraft:goat_horn","safe 3,fall -.1,luck .25","Everything you walked through, all at once.")],
  "Spoils":[("Full Pockets","minecraft:bundle","luck .25","You might need it later."),("Loose Stone","minecraft:cracked_stone_bricks","xp .05","It sounds hollow."),("Old Coins","minecraft:gold_nugget","luck .25","Nobody knows the face."),("Haggling","minecraft:emerald","repair -.1","Walk away. They'll call you back."),("Sealed Room","minecraft:iron_door","xp .05,luck .25","You're the first in a thousand years."),("Relic Hunter","minecraft:decorated_pot","xp .1,luck .5","It belongs in a chest. Yours.")]}),
"blood":dict(title="Blood Magic",color="#c62828",bgf="minecraft:textures/block/red_nether_bricks.png",icon=NV+"blood_orb_weak",
 desc="It has to come from somewhere. Levels from NeoVitae crafting, bleeding, healing and killing.",
 root=("Pricked Finger",NV+"throwing_dagger","hp 1","A small deposit."),
 perks=[("Tithe",NV+"blood_orb_apprentice","tithe","Kills add 200 EV to your Anima Network (up to 100,000)","Everyone contributes."),
  ("Gleaner",NV+"@spiritus_gem","gleaner","Kills put 2 raw Spiritus in a gem you carry","They weren't using it."),
  ("Debt","minecraft:nether_wart","debt","+25% damage while below 40% health","Someone is going to pay it."),
  ("Transfusion","minecraft:ghast_tear","transfuse","Kills heal you 1 heart","Yours now.")],
 cap=(0,"secondheart","Dropping below 30% health grants Regeneration II for 8s (every minute)"),
 b={"Body":[("Iron in the Blood","minecraft:iron_nugget","hp 1","You can taste it."),("Slow Bleeder","minecraft:cobweb","heal .05","It thinks about it first."),("Clotted","minecraft:redstone","armor 1","Skin over skin over skin."),("Deep Veins","minecraft:nether_wart_block","regen .1","It has further to go."),("Marrowbound","minecraft:bone_block","tough 1,heal .05","Something is holding you together."),("Second Heart","minecraft:heart_of_the_sea","hp 1,heal .1,regen .1","It beats on the off count.")],
  "Altar":[("Wet Stone",NV+"@rune_sacrifice","sac 5","Never quite dry."),("Etched Channel",NV+"rune_blank","sac 5","Downhill, always."),("Kept Full",NV+"rune_capacity","sac 10","It gets restless otherwise."),("Censer",NV+"incense_altar","spir 5,sac 5","Copper and cloves."),("Choir",NV+"rune_orb","sac 10","The runes hum in thirds."),("Red Mass",NV+"blood_orb_master","sac 15,siphon 1,spir 5","Attendance is mandatory.")],
  "Self":[("Steady Cut","minecraft:flint","self 5","Don't look away."),("Tolerance","minecraft:beetroot","self 5","It used to make you faint."),("Red Ledger","minecraft:writable_book","sigil 5","Every drop accounted for."),("Open Hand","minecraft:poppy","self 10","Given, not taken."),("Thin Veil",NV+"sigil_divination","sigil 5,shield .25","You can see the other side."),("Willing Vessel",NV+"tabula_aetherea","self 20,sigil 10,shield .5","There's room in there now.")],
  "Hunger":[("Red Scent","minecraft:rotten_flesh","sprint .03","North. Two of them."),("First Taste","minecraft:beef","steal .01","You said you'd stop at one."),("Soul Snare","minecraft:lead","spir 5","Hold still."),("Sharp Teeth","minecraft:wolf_armor","dmg .5","Since when?"),("Gorged","minecraft:cooked_beef","over .1,spir 5","Can't. Well, maybe."),("Predator","minecraft:wither_skeleton_skull","steal .02,dmg .5,speed .03","The woods went quiet when you came in.")]}),
"thaumaturgy":dict(title="Thaumaturgy",color="#b388ff",bgf="minecraft:textures/block/amethyst_block.png",icon=TH+"thaumonomicon",
 desc="Do not lick the crystals. Levels from Thaumaturge and Forbidden & Arcanus crafting, enchanting and casting.",
 root=("Something Glowed",TH+"salis_mundus","vis .02","And you touched it."),
 perks=[("Scrubber",TH+"sanity_soap","scrubber","Slowly cleans flux from the aura around you","It comes out in the wash."),
  ("Hex",TH+"nugget_void","hex","Your hits have a 25% chance to inflict Wither and Weakness for 4s","Nothing personal."),
  ("Clear Head",TH+"brain","clearhead","Blurred Vision, Unnatural Hunger and Deadly Gaze wear off at once","The voices need appointments."),
  ("Wellspring",TH+"crystal_aer","wellspring","Kills release 2 vis into the local aura","It goes back where it came from.")],
 cap=(3,"ward","10s without being hurt grants a 2-heart absorption shield"),
 b={"Casting":[("Warm Wand",TH+"wand","vis .02","It likes your hand."),("Loose Wrist",TH+"wand_cap_gold","aspd .04","Flick, don't throw."),("Efficient Phrasing",TH+"focus_1","vis .03","Three words do the work of nine."),("Spark","minecraft:fire_charge","fire 1","Every time, even in the rain."),("Frostbite","minecraft:blue_ice","cold 1,vis .02","Your breath shows indoors."),("Archmage",TH+"focus_3","vis .06,fire 1,cold 1","You stopped needing the wand. You keep it for looks.")],
  "Research":[("Field Notes",TH+"scribing_tools","xp .05","Smudged, but dated."),("Hypothesis","minecraft:paper","luck .25","It might explode."),("It Exploded","minecraft:gunpowder","xp .05,blast .2","Write that down."),("Peer Review","minecraft:lectern","repair -.1,luck .25","'Reckless,' says the reviewer."),("Pattern","minecraft:chiseled_bookshelf","xp .05","It was the same rune all along."),("Unified Theory",TH+"thaumonomicon","xp .15,luck .5,repair -.1","It all fits on one page.")],
  "Aura":[("Ley Sense","minecraft:compass","speed .02","Like walking downhill."),("Deep Breath",TH+"vishroom","regen .05","Tastes purple."),("Static Charge","minecraft:amethyst_shard","sprint .03","Don't pet the cat."),("In Tune","minecraft:amethyst_cluster","vis .02,regen .05","The whole hill is a note."),("Weightless","minecraft:phantom_membrane","fall -.1,safe 2","The ground is being polite."),("Leywalker","minecraft:ender_pearl","speed .04,vis .03,step .5","The road was always there.")],
  "Warding":[("Runed Cuff",TH+"fabric","armor 1","Stitched inside out."),("Silver Thread","minecraft:string","tough 1","It frays when something's near."),("Odd Angles",TH+"mirror","dodge .02","You're not quite where you look."),("Thaumium Weave",TH+"ingot_thaumium","tough 1","Lighter than it should be."),("Salt Line","minecraft:white_dye","hp 1,burn -.1","Don't scuff it."),("Sealed",TH+"void_robe_chest","dodge .03,burn -.2","No way in. You checked.")]}),
}
PLAN={
"melee":([("Ground Pound","minecraft:mace","shockwave","Landing from 4 blocks or more hurts and throws back enemies around you, and halves the fall. Sneak to hold it in","Knock before entering."),
  ("Charge","minecraft:goat_horn","charge","After 1.5s of sprinting, your next melee hit deals +50% and shoves","They heard you. It didn't help."),
  ("Riposte","minecraft:shield","riposte","After you're hit, your next melee hit within 3s deals +40%","Thank you for coming closer."),
  ("Grudge","minecraft:iron_chain","grudge","Each hit in a row on the same enemy deals 5% more, up to +30%","It's personal now.")],
  "unbroken","A hit that would take more than half your health is halved (every minute)"),
"ranged":([("Pinned","minecraft:tripwire_hook","pin","Projectile hits inflict Slowness II for 3s","Stay there."),
  ("Higher Ground","minecraft:ladder","high_ground","+25% projectile damage when you're 4 blocks or more above the target","Every hill is on your side."),
  ("Stillness","minecraft:clock","stillness","Stand still for 2s and your projectiles deal +35% until you move","Breathe out. Wait."),
  ("Fletcher's Habit","minecraft:feather","recover","35% chance to get your arrow back when it hits","Waste not.")],
  "threefold","Every third hit in a row on the same target deals +75%"),
"engineer":([("Drop Chute","minecraft:hopper","chute","What you mine goes straight into your inventory","Gravity-assisted filing."),
  ("Machine Hum",C+"large_cogwheel","machine_hum","You notice when a Create network within 16 blocks is overstressed or close to it, and when a millstone is full","That one sounds wrong."),
  ("Deep Shift","minecraft:deepslate","deep_shift","+25% mining speed below y 0","Nobody checks on you down here."),
  ("Stoker's Skin",C+"blaze_burner","heatproof","Fire and lava damage halved","You barely notice anymore.")],
  "safety_rated","Create's machines can't hurt you, and explosions deal half damage"),
"builder":([("Spare Parts","minecraft:chest","spare_parts","10% chance to get a basic building block back when you place it","Found one behind the sofa."),
  ("In the Rhythm","minecraft:note_block","rhythm","Every 10 blocks placed without a pause grant Speed I and Haste I for 10s","Tap, tap, tap."),
  ("Sure Hands","minecraft:scaffolding","sure_hands","75% less fall damage while you're holding a block","You never drop the brick."),
  ("Site Lamp","minecraft:lantern","site_lamp","Night Vision while you're holding a light","The night shift is quieter.")],
  "rigging","Sneak in mid-air to fall slowly"),
"blood":([("Open Vein",NV+"blood_orb_apprentice","open_vein","Damage you take adds EV to your Anima (50 per heart)","Might as well catch it."),
  ("Gleaner",NV+"@spiritus_gem","gleaner","Kills put 2 raw Spiritus in a gem you carry","They weren't using it."),
  ("Debt","minecraft:nether_wart","debt","+25% damage while below 40% health","Someone is going to pay it."),
  ("Toll","minecraft:gold_nugget","toll","Hitting at full health costs half a heart and deals +15%","Exact change only.")],
  "second_heart","Dropping below 30% health grants Regeneration II for 8s (every minute)"),
"thaumaturgy":([("Scrubber",TH+"sanity_soap","scrubber","Slowly cleans flux from the aura around you","It comes out in the wash."),
  ("Grounding","minecraft:lightning_rod","grounding","Magic damage halved","It has to go somewhere. Not through you."),
  ("Clear Head",TH+"brain","clear_head","Blurred Vision, Unnatural Hunger and Deadly Gaze wear off at once","The voices need appointments."),
  ("Wellspring",TH+"crystal_aer","wellspring","Kills release 2 vis into the local aura","It goes back where it came from.")],
  "leyborn","Regeneration I and Speed I where the aura is strong (75% of its normal vis)")}
for n_,(p_,k_,x_) in PLAN.items(): TREES[n_]["perks"]=p_; TREES[n_]["cap"]=(TREES[n_]["cap"][0],k_,x_)
TREES["engineer"]["desc"]="Machines, metal and the holes they come from. Levels from building and crafting machines, steel, concrete and guns, forging tools and casting metal, mining ore, smelting ingots and machine advancements."
TREES["blood"]["desc"]="It has to come from somewhere. Levels from giving blood, sacrifices, altars, rituals, sigils, arrays, Spiritus and NeoVitae advancements."
TREES["thaumaturgy"]["desc"]="Do not lick the crystals. Levels from research, scanning, crucible, arcane and infusion crafting, golems, spells, Hephaestus Forge rituals and fighting taint."
def item(i,ctx):
    if "@" in i:  # best match by name in that mod
        ns,k=i.split(":@"); c=sorted((x for x in ITEMS if x.startswith(ns+":") and all(w in x.split(":")[1] for w in k.split("_"))),key=lambda x:(len(x),x))
        if c: return c[0]
        bad.append(f"{ctx}: nothing like {i}"); return "minecraft:paper"
    if i not in ITEMS: bad.append(f"{ctx}: no item {i}; near {difflib.get_close_matches(i,ITEMS,3)}")
    return i
tot=collections.Counter()
def skill(tree,t,branch,row,cost,frame,ctx):
    name,ic,bon,line=row; ex=[];rw=[]; given=[]
    for b in bon.split(","):
        if b[0]=="@":  # a perk on an ordinary skill, @perk or @perk:level
            pk,_,lv=b[1:].partition(":"); given.append((PERK_TEXT[b[1:]],perk_reward(pk,int(lv or 1)) if pk!="reach_key" else None)); continue  # reach_key is only a note
        k,v=b.split(); v=float(v); v=int(v) if v==int(v) else v; aid,op,(kind,label)=A[k]; tot[aid]+=v
        if aid not in ATTR: bad.append(f"{ctx}: no attribute {aid}")
        shown=(f"{v*100:+g}%" if kind=="%" else f"{v:+g}"); assert v>0 or k in GOOD_NEG,ctx
        ex.append(f"{shown} {label}"); rw.append({"type":"puffish_skills:attribute","data":{"attribute":aid,"value":v,"operation":op}})
    icon=item(ic,ctx); icons.append((ctx,name,icon)) if "@" in ic else None
    big=frame!="task"
    return {"title":{"text":name,"color":t["color"] if big else "white","bold":big},"description":["",*[{"text":"\u2726 "+x+("\n" if ex else ""),"color":"light_purple"} for x,_ in given],{"text":"\n".join(ex),"color":"green"}],
     "icon":{"type":"item","data":{"item":icon}},"frame":{"type":"advancement","data":{"frame":frame}},"size":1.25 if frame=="challenge" else 1.1 if big else 1.0,"cost":cost,"rewards":rw+[x for _,x in given if x],
     "extra_description":["",{"text":line+"\n","color":"dark_gray","italic":True},{"text":f"{t['title']} \u2022 {branch} \u2022 Cost {cost}","color":"dark_aqua"}]}
icons=[]
PERKS=[]
def perk_reward(k,level=1): PERKS.append(k); return {"type":"kskills_perks:perk","data":{"perk":k,"level":level}}
PERK_TEXT={"batch_work":"10% chance to get one more when you craft a machine part","safety_net":"A fall that would kill you costs one block from your hand instead","reach_key":"A key switches the extra reach of all skills off and on (Y unless you change it)",
 "soft_step":"Nobody tramples farmland near you, and it stays wet within 7 blocks","crop_growth:2":"Green Thumb reaches 7 blocks and works about twice as well","crop_growth:3":"Green Thumb reaches 9 blocks and works about four times as well as at first",
 "thrift":"35% chance to get bone meal back","auto_replant":"Ripe crops you break replant themselves","rancher":"Baby animals within 8 blocks grow up three times as fast",
 "overclock":"Machines within 6 blocks work twice as fast, except Create's","stoker":"Fuel lasts half as long again in furnaces within 8 blocks",
 "good_yield":"Millstones and crushing wheels within 8 blocks have a 10% chance to make one more of their main result","second_helping":"Furnaces and smokers within 8 blocks have a 20% chance to cook one more"}
WITH={"heatproof":"stoker"}  # special skills that give a second perk
def perk(n,t,row,cost):
    name,ic,k,text,line=row; icon=item(ic,n+"/"+k); icons.append((n+"/"+k,name,icon)) if "@" in ic else None
    return {"title":{"text":name,"color":t["color"],"bold":True},"description":["",{"text":"\u2726 "+text,"color":"light_purple"},*[{"text":"\n\u2726 "+PERK_TEXT[WITH[k]],"color":"light_purple"} for _ in [0] if k in WITH]],"icon":{"type":"item","data":{"item":icon}},"frame":{"type":"advancement","data":{"frame":"goal"}},"size":1.2,"cost":cost,"rewards":[perk_reward(x) for x in (k,WITH.get(k)) if x],
     "extra_description":["",{"text":line+"\n","color":"dark_gray","italic":True},{"text":f"{t['title']} \u2022 Specialised \u2022 Cost {cost}","color":"dark_aqua"}]}
# --- crafted item tags from the recipe export: outputs per mod, without trivial back-and-forth recipes
def ids(o):
    if isinstance(o,str): return {o} if re.fullmatch(r"#?[a-z0-9_.-]+:[a-z0-9_./-]+",o) else set()
    if isinstance(o,list): return set().union(*map(ids,o)) if o else set()
    if isinstance(o,dict): return ids(o.get("item") or o.get("id") or o.get("tag") or [])
    return set()
made=set(); one=collections.defaultdict(set)
for f in glob.glob(E+"/recipes/**/*.json",recursive=True):
    r=json.load(open(f)); out=set()
    for k in ("result","results","output","outputs"): out|=ids(r.get(k,[]))
    out={o for o in out if o in ITEMS}; made|=out
    ing=set()
    for k in ("ingredient","ingredients","input"): ing|=ids(r.get(k,[]))
    if isinstance(r.get("key"),dict): ing|=set().union(*map(ids,r["key"].values()))
    if len(ing)==1:
        for o in out: one[next(iter(ing))].add(o)
# mods newer than the export: hand crafting recipes straight from the jars
FRESH={"hephaestus","hephaestus_tools","hephaestus_armory"}-{i.split(":")[0] for i in ITEMS}
for jar in glob.glob(I+"/mods/hephaestus*.jar") if FRESH else []:
    with zipfile.ZipFile(jar) as z:
        for f in z.namelist():
            if re.match(r"data/[^/]+/recipe/.*\.json$",f) and b"crafting_shape" in (raw:=z.read(f)): made|={o for o in ids(json.loads(raw).get("result",[])) if o.split(":")[0] in FRESH}
loops={a for a,os_ in one.items() for o in os_ if a in one.get(o,())}
# Lineshaft's things were Create's when the export was made
made={re.sub(r"^create:((iron|gold|copper|zinc)_dust|brass_amalgam|layered_marble|marble|marble_pillar)$",r"lineshaft:\1",i) for i in made}
# Bloodforge's things count for the tree of the mod they are for
def forged(pattern): return {"bloodforge:"+i for i in FORGED if re.search(pattern,i)}
FORGED=set()
for jar in glob.glob(I+"/mods/bloodforge*.jar"):
    with zipfile.ZipFile(jar) as z: FORGED|={m[1] for n in z.namelist() if (m:=re.fullmatch(r"assets/bloodforge/items/(.+)\.json",n)) and not re.search("unfinished|bucket|ingot|nugget|_block",m[1])}
def tag(ns): return sorted(i for i in made-loops if i.split(":")[0] in ns and not re.search(r"_(slab|stairs|wall|bucket)$|spawn_egg|window",i))
FOODS=set()
def foods(t="foods",seen=set()):
    if t in seen: return
    seen.add(t); f=E+"/tags/minecraft/item/c/"+t+".json"
    for v in json.load(open(f)) if os.path.exists(f) else []:
        v=v if isinstance(v,str) else v["id"]
        if v.startswith("#c:"): foods(v[3:])
        elif not v.startswith("#"): FOODS.add(v)
foods(); assert len(FOODS)>40,"no foods in the export"
TAGS={"farmer":sorted(i for i in FOODS if i in made-loops),"engineer":tag({"create","blightworks","moderndynamics","hephaestus","hephaestus_tools","hephaestus_armory","creativeengineering","creative_arsenal","rustandrebar","tarbound","lineshaft"})+sorted(forged("(?<!chest)plate|round|arbor|lantern|seared")),"thaumaturgy":tag({"thaumaturge","forbidden_arcanus"})+sorted(forged("seal_|eldritch_key")),"blood":tag({"neovitae"})+sorted(forged("blood_meal|loam"))}
# --- experience sources, same shapes as the Incursions trees
def op(*o): return {"operations":[{"type":x} if isinstance(x,str) else x for x in o]}
def test(first,second,**d): return {**op(first,second,{"type":"puffish_skills:test","data":d}),"fallback":0}
def src(t,var,exp,**k): return {"type":"puffish_skills:"+t,"data":{"variables":var,"experience":exp,**k}}
def craft(name,amount):
    q=lambda t:test("get_crafted_item_stack","get_item",item=t)
    return src("craft_item",{"ok":q("#kskills:crafts/"+name),"ing":q("#c:ingots"),"nug":q("#c:nuggets"),"blk":q("#c:storage_blocks"),"raw":q("#c:raw_materials"),"gem":q("#c:gems"),"n":{**op("get_crafted_item_stack","get_count"),"fallback":1}},
        [{"condition":"ok","expression":f"(1 - min(1, ing + nug + blk + raw + gem)) * {amount} / max(n, 1)"}])
def stat(s,x):  # vanilla only, x: a factor or an expression of amt. Other mods' stats: act("stat",...,prefix=id), which survives without the mod
    return src("increase_stat",{"ok":{**op("get_stat",{"type":"puffish_skills:test","data":{"stat":"minecraft.custom:minecraft."+s}}),"fallback":0},"amt":op("get_increase_amount")},[{"condition":"ok","expression":x if isinstance(x,str) else f"amt * {x}"}])
def mine(**t): return src("mine_block",{k:test("get_mined_block_state","get_block",block=v[0]) for k,v in t.items()},[{"condition":k,"expression":str(v[1])} for k,v in t.items()])
def hurt(m,*types):  # only blows of these types: falling or a cactus teaches nothing
    v={f"t{i}":test("get_damage_source","get_type",damage_type=d) for i,d in enumerate(types)}
    return src("take_damage",{**v,"dmg":op("get_taken_damage")},"min(1, "+" + ".join(v)+f") * min(dmg, 12) * {m}")
# in tags, because a tree file that names a missing mod's damage type takes all trees down with it
DAMAGE={"shots":["#minecraft:is_projectile","create:potato_cannon","supplementaries:slingshot","supplementaries:player_cannonball"],"spells":["thaumaturge:eldritch_spell","thaumaturge:focus_fire"]}
def dealt(m,skip=None,**types):
    v={k:test("get_damage_source","get_type",damage_type=d) for k,d in types.items()}
    hit="min(1, "+" + ".join(v)+")"
    if skip: v["no"]=test("get_damage_source","get_type",damage_type=skip); hit+=" * (1 - no)"
    return src("deal_damage",{**v,"dmg":op("get_dealt_damage")},f"{hit} * min(dmg, 20) * {m}",anti_farming_per_entity={"limit_per_entity":25,"reset_after_seconds":300})
def act(a,x,prefix=None,cap=None):
    d={"activity":a,"variables":{"n":{"operations":[{"type":"kskills_perks:get_amount"}]}},"experience":x}
    if prefix: d["id_prefix"]=prefix
    if cap: d["max_per_minute"]=cap
    return {"type":"kskills_perks:activity","data":d}
XP={"melee":[dealt(.4,a="minecraft:player_attack",b="minecraft:spear",c="minecraft:mace_smash"),hurt(.5,"minecraft:mob_attack","minecraft:mob_attack_no_aggro","minecraft:player_attack","minecraft:sting"),
  stat("damage_blocked_by_shield","min(amt, 100) * 0.05"),stat("raid_win",80)],  # that stat counts tenths of a health point
# Thaumaturge calls its fire focus a projectile; that is Thaumaturgy's
"ranged":[dealt(.5,skip="#kskills:spells",p="#kskills:shots"),stat("target_hit",.5)],
"engineer":[craft("engineer",1),act("ore_mined","1.5",cap=120),src("smelt_item",{"ing":test("get_smelted_item_stack","get_item",item="#c:ingots")},"0.4 * ing"),act("advancement","15",prefix="create:"),act("advancement","25",prefix="creativeengineering:"),act("advancement","15",prefix="tarbound:"),act("advancement","15",prefix="blightworks:"),act("advancement","25",prefix="bloodforge:metal/"),act("advancement","25",prefix="bloodforge:machines/"),act("advancement","50",prefix="bloodforge:lantern/"),
  act("block_placed","n",prefix="create:",cap=30),act("block_placed","n",prefix="hephaestus:",cap=30),act("block_placed","n",prefix="creativeengineering:",cap=30),act("block_placed","n",prefix="blightworks:",cap=15),act("block_placed","n",prefix="moderndynamics:",cap=15),act("tool_forged","10 * n",cap=30),act("casting_taken","n",cap=15)],
"builder":[act("block_placed","n * 0.5",cap=60),act("block_mined","min(n, 10) * 0.1",cap=40),act("block_experience","n * 0.5",cap=40)],
"farmer":[act("crop_harvested","n * 1.5",cap=90),act("animal_bred","n * 8",cap=60),stat("fish_caught",5),craft("farmer",1),src("smelt_item",{"food":test("get_smelted_item_stack","get_item",item="#c:foods")},"1 * food"),act("plant_discovered","20"),act("advancement","30",prefix="minecraft:husbandry/"),act("advancement","30",prefix="cultivar:"),act("advancement","30",prefix="bloodforge:farm/")],
"explorer":[act("area_explored","1.5 * n",cap=12),act("biome_discovered","15"),act("structure_discovered","25 * n"),act("dimension_discovered","50"),act("stat","3 * n",prefix="lootr:looted_stat"),act("stat","8 * n",prefix="waystones:waystone_activated"),act("stat","2 * n",prefix="goblintraders:trade_with_goblin",cap=10),
  act("advancement","20",prefix="minecraft:adventure/"),act("advancement","25",prefix="minecraft:nether/"),act("advancement","25",prefix="minecraft:end/")],
"blood":[craft("blood",1.5),act("advancement","25",prefix="neovitae:"),act("advancement","25",prefix="bloodforge:rites/"),
  act("self_sacrifice","n / 200",cap=30),act("mob_sacrifice","min(n, 200) / 20",cap=30),act("altar_craft","2 + 4 * n",cap=80),act("ritual_activated","min(100, 25 + n / 1000)",cap=100),
  act("imperfect_ritual","5",cap=10),act("array_craft","8",cap=60),act("sigil_used","n / 100",cap=15),act("forge_craft","3",cap=30),act("tabula_craft","2",cap=20),
  act("spiritus_gained","n / 5",cap=30),act("sentient_armour_level","10 * n"),act("dungeon_room","20",cap=60)],
"thaumaturgy":[craft("thaumaturgy",1.5),src("enchant_item",{"lv":op("get_levels")},"lv * 2.5"),dealt(.4,s="#kskills:spells"),
  act("advancement","30",prefix="bloodforge:golems/"),act("research_stage","10"),act("research_completed","30"),act("theory_learned","25"),act("aspect_discovered","15"),act("item_scanned","1",cap=60),act("entity_scanned","4"),act("other_scanned","3",cap=30),
  act("crucible_craft","min(6, 1 + n / 10)",cap=60),act("infusion_craft","min(80, 15 + n / 8)"),act("arcane_craft","min(10, 2 + n / 10)",cap=60),act("spell_cast","n / 5",cap=30),
  act("taint_kill","min(50, 2 + n / 10)",cap=100),act("rift_collapsed","min(80, 20 + n / 2)"),act("golem_built","min(60, 10 + n / 2)"),act("forge_ritual","25",cap=100),act("warp_gained","3 * n",prefix="normal",cap=15),act("warp_gained","10 * n",prefix="permanent",cap=30)]}
shutil.rmtree(OUT,ignore_errors=True)
def w(p,o):
    p=f"{OUT}/{p}"; os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,"w"),indent=2)
w("puffish_skills/config.json",{"version":3,"categories":list(TREES)})
for n,v in DAMAGE.items(): w(f"tags/damage_type/{n}.json",{"replace":False,"values":[i if i.startswith("#") else {"id":i,"required":False} for i in v]})
for n,v in TAGS.items(): w(f"tags/item/crafts/{n}.json",{"replace":False,"values":[{"id":i,"required":False} for i in v]})
STEP=56; DIRS=[(0,-1),(1,0),(0,1),(-1,0)]; DIAG=[(1,-1),(1,1),(-1,1),(-1,-1)]
for n,t in TREES.items():
    D={"root":skill(n,t,"Origin",t["root"],1,"goal",n+"/root")}; S={"root":{"x":0,"y":0,"definition":"root","root":True}}; L=[]; pts=1; arms=list(t["b"])
    for bi,((b,rows),(dx,dy)) in enumerate(zip(t["b"].items(),DIRS)):
        assert len(rows)==6,(n,b,len(rows)); prev="root"; d=1.3
        for i,row in enumerate(rows):
            cost=[1,1,1,2,2,4][i]; pts+=cost; k=f"{b.lower()}_{i}"; D[k]=skill(n,t,b,row,cost,"challenge" if i==5 else "task",f"{n}/{k}")
            if i==5 and t["cap"][0]==bi:
                D[k]["rewards"].append(perk_reward(t["cap"][1])); D[k]["description"].insert(1,{"text":"\u2726 "+t["cap"][2]+"\n","color":"light_purple"})
            S[k]={"x":round(d*dx*STEP),"y":round(d*dy*STEP),"definition":k}; L.append([prev,k]); prev=k; d+=1.25 if i==4 else 1
    for pi,(row,(dx,dy)) in enumerate(zip(t["perks"],DIAG)):  # between two arms, reachable from either
        k="special_"+row[2]; D[k]=perk(n,t,row,2); pts+=2; S[k]={"x":round(dx*2.4*STEP),"y":round(dy*2.4*STEP),"definition":k}
        L+= [[f"{arms[pi].lower()}_2",k],[f"{arms[(pi+1)%4].lower()}_2",k]]
    if not CROSS:
        for k,(x,y) in tree_shapes.place(n,[a.lower() for a in arms],["special_"+p[2] for p in t["perks"]]).items(): S[k].update(x=x,y=y)
        bad+=[f"{n}: {f}" for f in tree_shapes.faults({k:(v["x"],v["y"]) for k,v in S.items()},L)]
    c=lambda f:{"fill":f,"stroke":"#000000"}; q="puffish_skills/categories/"+n+"/"
    w(q+"definitions.json",D); w(q+"skills.json",S); w(q+"connections.json",{"normal":{"bidirectional":L}})
    w(q+"experience.json",{"level_limit":pts-1,"experience_per_level":{"type":"expression","data":{"expression":"30 + level * 1.5"}},"sources":XP[n]})
    w(q+"category.json",{"title":{"text":t["title"],"color":t["color"],"bold":True},"description":{"text":t["desc"],"color":"gray","bold":False},"extra_description":["",{"text":f"{len(D)} skills \u2022 {pts} points to master","color":"dark_aqua"}],
      "icon":{"type":"item","data":{"item":item(t["icon"],n)}},"background":{"texture":t["bgf"],"width":16,"height":16,"position":"tile"},
      "colors":{"connections":{"locked":c("#3a3a3a"),"available":c("#9a9a9a"),"affordable":c("#ffffff"),"unlocked":c(t["color"]),"excluded":c("#6b1010")},"points":c(t["color"])},"unlocked_by_default":True,"starting_points":1})
    print(n,len(D),"skills",pts,"points; crafted tag",len(TAGS.get(n,[])), "icon",item(t["icon"],n))
print("picked icons:"); [print("  ",*x) for x in icons]
print("totals if everything is bought:",{k.split(":")[1]:round(v,3) for k,v in sorted(tot.items())})
GOAL={"minecraft:max_health":10,"minecraft:armor":10,"minecraft:armor_toughness":12,"minecraft:knockback_resistance":.4}
for k,v in GOAL.items():
    if abs(tot[k]-v)>1e-6: bad.append(f"netherite match: {k} is {tot[k]:g}, should be {v}")
print("specialised:",PERKS)
print("PROBLEMS:",*bad,sep="\n  ") if bad else print("no problems")
