ItemEvents.modifyTooltips(event => {
  const info = {
    tanik_tablet: 'Havaya sağ tıkla • Sağ kenardaki kareyle ana ekrana dön. İstasyonları yerinde kullan.',
    grid_board: 'Laboratuvar • Bakır külçesi + 1.000 FE → 4',
    metal_die: 'Laboratuvar • Taranmış ham metal + 3.000 FE → 3',
    pattern_board: 'Laboratuvar • Metal araştırması → Kızıltaş + 3.000 FE → 4',
    network_board: 'Laboratuvar • Metal araştırması → Basic Control Circuit + 5.000 FE → 6',
    automation_board: 'Laboratuvar • Döküm ve ME → Logic Processor + 8.000 FE → 6',
    synthesis_board: 'Laboratuvar • Otomasyon ve ilk kazım → Fluix Crystal + 10.000 FE → 4',
    production_controller: 'Dökümhane • 10 blok içinde PMW çoklu bloğu kur. Musluk ve kalıplı masa kullan. /nw1',
    research_console: 'ARS → Kurtarma • Merkeze kur. Bakır → devre. Kızıltaş bloğu + FE → WE. /nw1',
    archive_console: 'ARS → Kurtarma • Kayıtlar’dan hedef seç. Kâğıt, ardından ametist. /nw1'
  }
  for (const key in info) event.add('kubejs:' + key, Text.aqua(info[key]))
  event.add('dwm:tardis_exterior_capsule', Text.aqua('Açık alana koy. Anahtarla sağ tıkla. Görevler için /nw1'))
  event.add('replication:chip_storage', Text.aqua('Mining Module yakınında, köprüde kur. Ham metalin örüntüsünü sakla.'))
})
