// Leave the furnace, basic generation, hand tools, compass, ship and first lab independent.
ServerEvents.recipes(event => {
  const n = 'newworldcore:', k = 'kubejs:', net = 'newworldnetwork:', matrix = 'newworldmatrix:'
  const iron = 'minecraft:iron_ingot', copper = 'minecraft:copper_ingot', gold = 'minecraft:gold_ingot'
  const glass = 'minecraft:glass', red = 'minecraft:redstone', quartz = 'minecraft:quartz'
  const diamond = 'minecraft:diamond', furnace = 'minecraft:furnace', piston = 'minecraft:piston'
  const board = k + 'grid_board', data = k + 'pattern_board', me = k + 'network_board'
  const auto = k + 'automation_board', synth = k + 'synthesis_board'
  const chip = 'mekanism:basic_control_circuit', alloy = 'mekanism:alloy_infused'
  const logic = 'ae2:logic_processor', eng = 'ae2:engineering_processor', fluix = 'ae2:fluix_crystal'
  const replica = 'replication:replica_ingot'
  const id = item => n + 'chapter1/' + item.replace(':', '/')
  function shape(item, rows, ingredients, count) {
    event.shaped(Item.of(item, count || 1), rows, ingredients).id(id(item))
  }
  function machine(item, frame, wire, side, middle, card, count) {
    shape(item, ['ABA', 'CDC', 'AXA'], { A: frame, B: wire, C: side, D: middle, X: card }, count)
  }
  function gate(item, frame, wire, side, middle, card) {
    event.remove({output: item, type: 'minecraft:crafting_shaped'})
    event.remove({output: item, type: 'minecraft:crafting_shapeless'})
    machine(item, frame, wire, side, middle, card, 1)
  }
  machine(k+'research_console', copper, 'minecraft:spyglass', red, 'minecraft:crafting_table', iron)
  machine(k+'archive_console', copper, 'minecraft:book', glass, 'minecraft:compass', board)
  // Eight housings per 3 x 2 x 2 station. The starter console works without this optional kit.
  shape(n+'lab_housing', ['ISI','SGS','ISI'], {I:iron, S:'minecraft:stone', G:board}, 8)
  shape(n+'lab_drawer', ['C C','IRI','CCC'], {C:copper, I:iron, R:red})
  shape(n+'lab_display', ['CGC','GRG','CGC'], {C:copper, G:glass, R:red})
  machine(n+'sample_scanner', copper, 'minecraft:amethyst_shard', glass, red, board)
  machine(n+'refit_arm', iron, copper, red, piston, board)
  // Shipboard components. Matrix fittings do not replace native capacity or drive modules.
  machine(n+'galley_hob', copper, red, iron, furnace, board)
  machine(n+'galley_sink', iron, red, glass, 'minecraft:bucket', board)
  machine(n+'grow_bed', copper, red, iron, 'minecraft:wheat_seeds', board)
  machine(n+'grow_lamp', iron, red, glass, 'minecraft:torch', board)
  machine(n+'rinse_column', copper, red, iron, 'minecraft:bucket', board)
  machine(n+'rinse_jet', iron, red, glass, 'minecraft:glass_pane', board)
  machine(n+'med_chair', copper, red, iron, 'minecraft:string', board)
  machine(n+'med_arm', iron, red, glass, piston, board)
  machine(n+'star_chart', copper, red, iron, 'minecraft:compass', board)
  machine(n+'bridge_scope', copper, red, iron, 'minecraft:spyglass', board)
  machine(n+'bridge_brake', iron, red, copper, piston, board)
  // Surface alternatives are intentionally slower than finding the real resources.
  shape(k+'quartz_sample', ['SGS','GAG','SGS'], {S:'minecraft:sand', G:glass, A:'minecraft:amethyst_shard'}, 2)
  event.blasting(quartz, k+'quartz_sample').id(n+'chapter1/quartz')
  shape('minecraft:ender_pearl', [' L ','AGA',' L '], {L:'minecraft:lapis_lazuli', A:'minecraft:amethyst_shard', G:gold})
  shape('replication:raw_replica', [' R ','CMC',' R '], {R:red, C:copper, M:k+'metal_die'}, 6)
  shape('ae2:certus_quartz_crystal', [' Q ','AMA',' Q '], {Q:quartz, A:'minecraft:amethyst_shard', M:me}, 4)

  gate('mekanism:metallurgic_infuser',iron,'mekanism:ingot_osmium',furnace,k+'sample_yarik',board)
  gate('mekanism:steel_casing','mekanism:ingot_steel','mekanism:ingot_osmium',glass,chip,board)
  gate('oritech:machine_core_1','#minecraft:planks','minecraft:crafting_table',copper,k+'sample_kiragi',board)
  gate('replication:identification_chamber',replica,glass,diamond,'minecraft:observer',data)
  gate('replication:disintegrator',replica,glass,'replication:matter_tank',piston,data)
  gate('replication:replication_terminal',replica,diamond,'minecraft:glass_pane',logic,data)
  machine('replication:replicator_motor',replica,logic,copper,piston,auto)
  gate('replication:replicator',replica,eng,piston,'replication:replicator_motor',synth)
  gate('ae2:inscriber',iron,copper,piston,'powah:steel_energized',me)
  gate('ae2:drive',iron,eng,'ae2:fluix_glass_cable',logic,me)
  gate('ae2:terminal',glass,'ae2:formation_core',logic,'ae2:annihilation_core',me)
  gate('ae2:controller','ae2:smooth_sky_stone_block',eng,fluix,'mekanism:steel_casing',auto)
  gate('industrialforegoing:machine_frame_pity','#minecraft:logs',chip,iron,'minecraft:redstone_block',auto)
  gate('oritech:assembler_block',copper,'oritech:adamant_ingot','oritech:motor','oritech:machine_plating_block',auto)
  // Keep starter generators accessible. Wall panels use the first lab circuit.
  gate('powah:energizing_orb',glass,'powah:dielectric_casing','powah:dielectric_rod_horizontal',red,board)
  gate('pneumaticcraft:air_compressor','#pneumaticcraft:reinforced_stone_bricks',furnace,'pneumaticcraft:pressure_tube',k+'sample_koz',board)
  gate('immersiveengineering:workbench','#immersiveengineering:treated_wood_slab',iron,'immersiveengineering:treated_fence',k+'sample_koz',board)
  // Rebuild only if moving the bridge. The first three displays are fitted at commissioning.
  shape(n+'wall_glass', ['GGG','CRC','GGG'], {G:'minecraft:glass_pane',C:copper,R:red}, 8)
  shape(n+'strip_light', ['GGG','TRT','GGG'], {G:'minecraft:glass_pane',T:'minecraft:torch',R:red}, 6)
  shape(n+'deck_stairs', ['I  ','IB ','III'], {I:iron,B:'minecraft:black_dye'}, 8)
  shape(n+'deck_slope', ['  I',' II','IIB'], {I:iron,B:'minecraft:black_dye'}, 8)
  machine(n+'wall_ship',iron,red,copper,n+'wall_glass',board)
  machine(n+'wall_nav',copper,'minecraft:compass',iron,n+'wall_glass',board)
  machine(n+'wall_mine',iron,piston,red,n+'wall_glass',board)
  // The mining branch precedes substitute end-game miners.
  // Mekanism uses its own shaped serializer for this recipe.
  event.remove({id:'mekanism:digital_miner'})
  gate('mekanism:digital_miner','mekanism:alloy_atomic','mekanism:teleportation_core','mekanism:logistical_sorter','mekanism:robit',synth)
  gate('industrialforegoing:ore_laser_base','industrialforegoing:plastic','minecraft:diamond_pickaxe','industrialforegoing:diamond_gear','industrialforegoing:machine_frame_advanced',synth)
  gate('ae2:crafting_unit',iron,'ae2:calculation_processor','ae2:fluix_glass_cable',logic,auto)
  gate('ae2:molecular_assembler',iron,'ae2:quartz_glass','ae2:annihilation_core','ae2:formation_core',auto)
  gate('ae2:wireless_access_point',copper,'ae2:wireless_receiver','ae2:fluix_glass_cable','ae2:calculation_processor',auto)
  // Preserve the alternative ingredients for the first Oritech tiers. Require the previous core.
  const cores = [
    ['#c:ingots/copper', 'minecraft:lapis_lazuli'], ['#c:ingots/nickel',red],
    ['oritech:machine_plating_block','oritech:enderic_compound'], ['oritech:adamant_ingot','oritech:advanced_computing_engine'],
    ['oritech:duratium_ingot','oritech:dubios_container'], ['oritech:prometheum_ingot','oritech:superconductor']
  ]
  cores.forEach((c,i) => {
    const name = 'oritech:machine_core_'+(i+2)
    const prev = 'oritech:machine_core_'+(i+1)
    gate(name,c[0],c[1],c[0],prev,i<2?board:i<4?auto:synth)
    if (i < 2) {
      const alt = i === 0 ? iron : 'oritech:carbon_fibre_strands'
      event.shaped(name, ['ABA','ACA','ADA'], {A:alt,B:c[1],C:prev,D:board}).id(id(name)+'_alt')
    }
  })
  // The pack has a fabricator recipe category, but no survival output for the machine.
  machine('celestech:stellar_fabricator','mekanism:ingot_steel','celestech:holotablet',piston,logic,auto)
  // Alternate presses for seeds with a distant meteorite. Native inscriber duplication stays available.
  const presses = {logic:gold, calculation:'ae2:certus_quartz_crystal', engineering:diamond, silicon:'ae2:silicon'}
  for (const p in presses) {
    var suffix = p === 'silicon' ? '_press' : '_processor_press'
    shape('ae2:'+p+suffix, [' I ','IMI',' B '], {I:iron,M:presses[p],B:me})
  }
  machine('dwm:sonic_screwdriver_11',copper,'minecraft:amethyst_shard',gold,'minecraft:spyglass',board)
  for (const model of ['imperial','toyota']) {
    var base = model === 'imperial' ? gold : copper
    machine('dwm:tardis_console_unit_'+model,base,'minecraft:compass',red,n+'ship_computer_link',me)
    machine('dwm:tardis_engine_'+model,base,n+'engine_stabilizer',iron,n+'warp_converter',auto)
  }
  machine('dwm:tardis_ars_creator',iron,'minecraft:observer',copper,'minecraft:stonecutter',board)
  machine('dwm:tardis_teleporter',gold,'minecraft:ender_eye',quartz,n+'warp_capacitor',auto)

  // A network node is placed with the matching module. The shared technical block has no item.
  machine(net+'ship_network_configurator',iron,red,copper,'minecraft:lever',board)
  const parts = {fe:red, fluid:'minecraft:bucket', gas:'mekanism:basic_chemical_tank', item:'minecraft:hopper'}
  for (const kind in parts) machine(net+kind+'_node_module',iron,copper,glass,parts[kind],board,2)
  const tier = [red,gold,k+'zinc_ingot',alloy,fluix,diamond,'minecraft:blaze_rod','minecraft:netherite_scrap']
  for (const family of ['speed','capacity']) {
    var previous = family === 'speed' ? 'minecraft:sugar' : 'minecraft:chest'
    tier.forEach((t,i) => {
      const out = net+family+'_upgrade_mk'+(i+1)
      machine(out,copper,t,iron,previous,i<3 ? board : i<6 ? me : auto)
      previous = out
    })
  }
  for (const family of ['fe_matrix','warp_matrix','engine_room']) {
    var prefix = matrix+family+'_'
    var material = family === 'fe_matrix' ? copper : family === 'warp_matrix' ? quartz : gold
    machine(prefix+'wall','minecraft:stone',iron,material,'minecraft:smooth_stone',board,32)
    shape(prefix+'glass', ['WWW','GGG'], {W:prefix+'wall',G:glass},6)
    shape(prefix+'door', ['WW','DD','WW'], {W:prefix+'wall',D:'minecraft:iron_door'},2)
    shape(prefix+'display', ['WGW','RCR','WGW'], {W:prefix+'wall',G:glass,R:red,C:'minecraft:comparator'})
  }
  shape(matrix+'ship_hull_dark',['SSS','SIS','SSS'],{S:'minecraft:deepslate_bricks',I:iron},16)
  const forms = ['hull_light','wall_panel','pillar','service_panel','trim','floor_grate','floor_panel','ceiling_panel']
  function cut(item, base, count) { event.stonecutting(Item.of(item,count),base).id(id(item)) }
  for (const name of forms) cut(matrix+'ship_'+name,matrix+'ship_hull_dark',1)
  for (const name of ['light_panel','warning_panel','window']) {
    var accent = name === 'light_panel' ? 'minecraft:glowstone_dust' : name === 'window' ? glass : 'minecraft:yellow_dye'
    shape(matrix+'ship_'+name,['PPP','PAP','PPP'],{P:matrix+'ship_wall_panel',A:accent},8)
  }
  for (const name of ['hull_light','hull_dark','wall_panel','ceiling_panel','floor_grate','floor_panel']) {
    var smooth = 'newworldshipdecor:ship_'+name+'_normal'
    var connected = matrix+'ship_'+name
    cut(smooth,connected,1)
    if (['ceiling_panel','floor_grate','floor_panel'].includes(name)) {
      for (const block of [smooth,connected]) {
        cut(block+'_stairs',block,1)
        cut(block+'_slab',block,2)
      }
    }
  }
})
