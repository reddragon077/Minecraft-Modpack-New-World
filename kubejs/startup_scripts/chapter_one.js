StartupEvents.registry('item', event => {
  event.create('quartz_sample').displayName('Kuvars numunesi').texture('minecraft:item/quartz')
  const cards = {
    grid_board: 'Güç devresi',
    metal_die: 'Döküm kalıbı',
    pattern_board: 'Tanımlama kartı',
    network_board: 'ME bağlantı kartı',
    automation_board: 'Otomasyon kartı',
    synthesis_board: 'Sentez kartı'
  }
  for (const id in cards) event.create(id).displayName(cards[id])
})

StartupEvents.registry('block', event => {
  for (const entry of [['research_console', 'Saha laboratuvarı'], ['archive_console', 'Seyir arşivi']]) {
    event.create(entry[0]).displayName(entry[1]).hardness(3).resistance(5).requiresTool()
      .tagBlock('minecraft:mineable/pickaxe').texture('kubejs:block/' + entry[0])
  }
})
