// The bootstrap path uses surface resources. FE and the first radar never require a deposit.
ServerEvents.recipes(event => {
  const nw = 'newworldcore:'
  const iron = 'minecraft:iron_ingot', copper = 'minecraft:copper_ingot'
  const red = 'minecraft:redstone', gold = 'minecraft:gold_ingot', gem = 'minecraft:diamond'
  const pearl = 'minecraft:ender_pearl', quartz = 'minecraft:quartz', zinc = 'kubejs:zinc_ingot'
  for (const ore of ['raw_zinc', 'zinc_ore', 'deepslate_zinc_ore']) {
    event.smelting(zinc, 'kubejs:' + ore).xp(0.7).id(nw + 'smelt_' + ore)
    event.blasting(zinc, 'kubejs:' + ore).xp(0.7).id(nw + 'blast_' + ore)
  }

  // Use the Doctor mod's normal placement/ownership checks. No commands or free kit.
  event.shaped('dwm:tardis_exterior_capsule', ['IOI', 'GCG', 'IPI'], {
    I: iron, O: 'minecraft:observer', G: 'minecraft:glass', C: nw + 'ship_computer_link', P: pearl
  }).id(nw + 'starter_capsule')
  event.shaped('dwm:tardis_key_1', [' G ', ' IR', ' I '], {
    G: gold, I: iron, R: red
  }).id(nw + 'blank_key')

  event.shaped('kubejs:production_controller', ['IDI', 'BCB', 'RFR'], {
    D: 'kubejs:metal_die', I: iron, B: 'minecraft:blast_furnace', C: nw + 'ship_computer_link', R: red, F: nw + 'fe_io_module'
  }).id(nw + 'production_controller')

  // Each machine has a unique center plus a pair of functional components.
  function build(id, frame, circuit, component, core) {
    const gates = {
      mining_module: 'pattern_board', ae_transfer_buffer: 'network_board',
      replication_feed_buffer: 'pattern_board', engine_dimensional_drive: 'automation_board',
      engine_universal_drive: 'synthesis_board', navigation_cpu_speed_upgrade: 'network_board',
      mining_vein_upgrade: 'automation_board', mining_fortune_upgrade: 'metal_die'
    }
    const key = { A: frame, B: circuit, C: component, D: core }
    if (gates[id]) key.X = 'kubejs:' + gates[id]
    event.shaped(nw + id, [gates[id] ? 'XBA' : 'ABA', 'CDC', 'ABA'], key).id(nw + id)
  }
  const parts = [
    ['fe_provider', iron, red, copper, 'minecraft:furnace'],
    ['fe_storage_cell', iron, red, copper, 'minecraft:redstone_block'],
    ['fe_emergency_capacitor', iron, red, gold, nw + 'fe_storage_cell'],
    ['fe_io_module', iron, copper, red, 'minecraft:hopper'],
    ['fe_room_controller', iron, gold, nw + 'fe_io_module', nw + 'fe_provider'],
    ['ship_computer_link', iron, red, copper, 'minecraft:comparator'],
    ['structure_radar', iron, 'minecraft:glass', red, 'minecraft:compass'],
    ['navigation_computer_link', copper, red, 'minecraft:compass', nw + 'ship_computer_link'],
    ['route_calculation_computer', iron, 'minecraft:repeater', gold, nw + 'navigation_computer_link'],
    ['navigation_terminal', iron, 'minecraft:glass', red, nw + 'navigation_computer_link'],
    ['mining_computer_link', iron, red, 'minecraft:iron_pickaxe', nw + 'ship_computer_link'],
    ['mining_terminal', iron, 'minecraft:glass', red, nw + 'mining_computer_link'],
    ['mining_module', iron, 'minecraft:piston', 'minecraft:diamond_pickaxe', nw + 'fe_io_module'],
    ['mining_collection_buffer', iron, copper, 'minecraft:hopper', 'minecraft:chest'],
    ['ae_transfer_buffer', gold, 'ae2:fluix_crystal', 'ae2:logic_processor', nw + 'mining_collection_buffer'],
    ['replication_feed_buffer', gold, zinc, 'minecraft:dropper', nw + 'mining_collection_buffer'],
    ['warp_capacitor', gold, quartz, pearl, nw + 'fe_storage_cell'],
    ['warp_catalyst_chamber', gold, quartz, 'minecraft:blaze_powder', 'minecraft:blast_furnace'],
    ['warp_converter', 'minecraft:obsidian', pearl, gold, nw + 'fe_provider'],
    ['warp_efficiency_coil', copper, quartz, gold, 'minecraft:comparator'],
    ['warp_room_controller', 'minecraft:obsidian', gem, nw + 'warp_capacitor', nw + 'warp_converter'],
    ['engine_range_coil', gold, pearl, copper, nw + 'warp_efficiency_coil'],
    ['engine_stabilizer', 'minecraft:obsidian', gem, 'minecraft:amethyst_shard', nw + 'warp_capacitor'],
    ['engine_efficiency_module', gold, gem, quartz, nw + 'warp_efficiency_coil'],
    ['engine_room_controller', 'minecraft:obsidian', gem, nw + 'engine_stabilizer', nw + 'engine_range_coil'],
    ['engine_dimensional_drive', 'minecraft:obsidian', 'minecraft:ender_eye', gem, nw + 'engine_stabilizer'],
    ['engine_universal_drive', 'minecraft:purpur_block', 'minecraft:netherite_ingot', 'minecraft:echo_shard', nw + 'engine_dimensional_drive']
  ]
  parts.forEach(p => build(p[0], p[1], p[2], p[3], p[4]))

  const upgrades = [
    ['range', 'minecraft:spyglass'], ['efficiency', 'minecraft:comparator'],
    ['speed', 'minecraft:sugar'], ['accuracy', 'minecraft:target'],
    ['cpu_speed', 'ae2:calculation_processor'], ['fortune', 'minecraft:lapis_block'],
    ['vein', 'minecraft:diamond_pickaxe']
  ]
  upgrades.forEach((u, i) => {
    if (i < 5) build('navigation_' + u[0] + '_upgrade', copper, gold, red, u[1])
    if (i < 3 || i > 4) build('mining_' + u[0] + '_upgrade', iron, gold, red, u[1])
  })
  const tiers = [gold, zinc, 'ae2:fluix_crystal', gem, 'minecraft:blaze_rod', 'minecraft:ender_eye', 'minecraft:netherite_scrap']
  const cores = [red, quartz, 'ae2:logic_processor', 'ae2:calculation_processor', 'ae2:engineering_processor', 'minecraft:diamond', 'minecraft:echo_shard']
  const families = ['fe_provider','fe_storage_cell','fe_io_module','fe_emergency_capacitor',
    'warp_converter','warp_catalyst_chamber','warp_capacitor','warp_efficiency_coil']
  families.forEach(family => tiers.forEach((frame, i) => {
    const previous = family + (i === 0 ? '' : '_mk' + (i + 1))
    build(family + '_mk' + (i + 2), frame, cores[i], copper, nw + previous)
  }))
})
