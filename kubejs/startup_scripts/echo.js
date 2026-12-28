StartupEvents.registry('item', event => {
  event.create('tanik_tablet').displayName('Tanık • Gemi tableti').maxStackSize(1)
    .tooltip('Sağ tık • Ana ekran').tooltip('İşlem yapmak için odanın paneline bağlan.')
  event.create('field_compass').displayName('Sefer pusulası').maxStackSize(1)
    .tooltip('Sağ tık • Gemi paneli → Sefer').tooltip('Eğil + sağ tık • Gemiye dön')
    .texture('minecraft:item/compass_16')
  const names = ['Köz', 'Kırağı', 'Arşiv', 'Yarık', 'Yankı']
  const keys = ['koz', 'kiragi', 'arsiv', 'yarik', 'yanki']
  // Keep save identifiers stable. The archive reads each chip once.
  for (let i = 0; i < keys.length; i++) {
    event.create('sample_' + keys[i]).displayName(names[i] + ' • mühürlü numune')
    event.create('infinity_' + (i + 1)).displayName(names[i] + ' • Sıçrama Çipi')
      .tooltip('Hedefe özgü ışınlanma hesabı')
      .tooltip('Seyir arşivinde okut • ' + (i === 4 ? '2.500' : '500') + ' WE')
      .tooltip('Kalıcı rota  /  Gemi paneli → Sefer')
  }
})
