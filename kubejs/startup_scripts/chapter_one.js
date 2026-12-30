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
      .tagBlock('minecraft:mineable/pickaxe').texture('newworldcore:block/industrial/' + entry[0])
  }
})

// Tool IDs encode their harvest tier. Only the expedition lab can refit a commissioned tool.
StartupEvents.registry('item', event => {
  const tiers = ['stone', 'iron', 'diamond', 'netherite']
  const titles = ['Taş', 'Demir', 'Elmas', 'Netherit']
  const kinds = {pickaxe: 'Kazma', axe: 'Balta', shovel: 'Kürek', sword: 'Kılıç'}
  for (const kind in kinds) {
    for (let i = 0; i < tiers.length; ++i) {
      event.create('expedition_' + kind + '_' + (i + 1), kind)
        .tier(tiers[i]).tag('minecraft:' + (kind === 'sword' ? 'swords' : kind === 'shovel' ? 'shovels' : kind + 's')).displayName('Sefer • ' + kinds[kind] + ' ' + ['I','II','III','IV'][i])
        .texture('minecraft:item/' + tiers[i] + '_' + kind)
        .tooltip('Kesici başlık • ' + titles[i])
        .tooltip(i < 3 ? 'Sonraki kademe • Saha laboratuvarı' : 'En yüksek kademe')
    }
  }
})

StartupEvents.registry('block', event => {
  const stations = {laboratory: 'Donanım paneli', archive: 'Seyir paneli', foundry: 'Eski döküm paneli (devre dışı)'}
  for (const key in stations) {
    event.create(key + '_panel').displayName(stations[key]).hardness(3).resistance(5)
      .requiresTool().tagBlock('minecraft:mineable/pickaxe')
      .texture('kubejs:block/' + key + '_panel')
  }
})

StartupEvents.modifyCreativeTab('kubejs:tab', event => {
  event.remove('kubejs:production_controller')
  event.remove('kubejs:foundry_panel')
})
