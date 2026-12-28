StartupEvents.registry('item', event => {
  event.create('field_compass').displayName('Sefer pusulası').maxStackSize(1)
    .tooltip('Sağ tık • Sefer menüsü').tooltip('Eğil + sağ tık • Gemiye dön')
    .texture('minecraft:item/compass_16')
  const names = ['Köz', 'Kırağı', 'Arşiv', 'Yarık', 'Yankı']
  const keys = ['koz', 'kiragi', 'arsiv', 'yarik', 'yanki']
  const numbers = ['I', 'II', 'III', 'IV', 'V']
  for (let i = 0; i < keys.length; i++) {
    event.create('sample_' + keys[i]).displayName(names[i] + ' • mühürlü numune')
    event.create('infinity_' + (i + 1)).displayName('Infinity ' + numbers[i] + ' • ' + names[i] + ' külçesi')
  }
})
