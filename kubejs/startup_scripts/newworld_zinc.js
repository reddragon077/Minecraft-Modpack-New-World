// Keep the zinc deposit family usable independently of the Create mod.
StartupEvents.registry('item', event => {
  event.create('raw_zinc').displayName('Raw Zinc').tag('c:raw_materials').tag('c:raw_materials/zinc')
  event.create('zinc_ingot').displayName('Zinc Ingot').tag('c:ingots').tag('c:ingots/zinc')
})
StartupEvents.registry('block', event => {
  // Keep placed blocks and saved stacks resolvable when upgrading an old world.
  event.create('production_controller').displayName('Eski döküm konsolu (devre dışı)')
    .hardness(4).resistance(6).requiresTool().tagBlock('minecraft:mineable/pickaxe')
    .texture('kubejs:block/production_controller')
  for (const deep of [false, true]) {
    event.create(deep ? 'deepslate_zinc_ore' : 'zinc_ore')
      .displayName(deep ? 'Deepslate Zinc Ore' : 'Zinc Ore')
      .hardness(deep ? 4.5 : 3).resistance(3).requiresTool()
      .tagBlock('minecraft:mineable/pickaxe').tagBlock('minecraft:needs_stone_tool')
      .tagBoth('c:ores').tagBoth('c:ores/zinc')
      .tagBoth(deep ? 'c:ores_in_ground/deepslate' : 'c:ores_in_ground/stone')
  }
})
