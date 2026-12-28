StartupEvents.registry('item', event => {
  event.create('tanik_tablet').displayName('Tanık • Gemi tableti').maxStackSize(1)
    .tooltip('Sağ tık • Ana ekran').tooltip('İşlem yapmak için odanın paneline bağlan.')
  event.create('field_compass').displayName('Sefer pusulası').maxStackSize(1)
    .tooltip('Sağ tık • Gemi paneli → Sefer').tooltip('Eğil + sağ tık • Gemiye dön')
    .texture('minecraft:item/compass_16')
  const items = {
    salvage: ['Kurtarılmış bakım parçası','minecraft:block/iron_trapdoor'],
    damaged_nav: ['Hasarlı seyir kartı','ae2:item/printed_logic_processor'],
    phase_crystal: ['Faz kristali','ae2:item/fluix_crystal'],
    drive_key: ['Gezegensel sürücü anahtarı','ae2:item/engineering_processor'],
    warp_lens: ['Warp merceği','minecraft:item/ender_eye'],
    course_data: ['Köz • Onarılmış seyir kartı','ae2:item/logic_processor'],
    thermal_crystal: ['Termal kristal','minecraft:item/blaze_powder'],
    cryo_core: ['Kriyojenik çekirdek','minecraft:item/heart_of_the_sea'],
    quantum_catalyst: ['Kuantum katalizörü','minecraft:item/echo_shard']
  }
  Object.keys(items).forEach(id => event.create(id).displayName(items[id][0]).texture(items[id][1]))
  const names = ['Köz', 'Kırağı', 'Arşiv', 'Yarık', 'Yankı']
  const keys = ['koz', 'kiragi', 'arsiv', 'yarik', 'yanki']
  // Keep save identifiers stable. The archive reads each chip once.
  for (let i = 0; i < keys.length; i++) {
    event.create('sample_' + keys[i]).displayName(names[i] + ' • mühürlü numune')
    event.create('infinity_' + (i + 1)).displayName(names[i] + ' • Sıçrama Çipi')
      .tooltip('Seyir arşivinde rotayı kaydet')
      .tooltip('Kalkış • ' + (i === 4 ? '2.500' : '1.000') + ' WE')
      .tooltip('Kalıcı rota  /  Gemi paneli → Sefer')
  }
})
