// The miner returns solids. Each is worth exactly one kind of Replication matter.
StartupEvents.registry('item', event => {
  const types = [
    ['earth','Toprak','Earth','brown_dye',4],
    ['metallic','Metal','Metallic','light_gray_dye',2],
    ['organic','Organik','Organic','green_dye',3],
    ['living','Canlı','Living','lime_dye',2],
    ['precious','Değerli','Precious','yellow_dye',1],
    ['nether','Nether','Nether','red_dye',1],
    ['ender','Ender','Ender','cyan_dye',1],
    ['quantum','Kuantum','Quantum','purple_dye',1]
  ]
  types.forEach(t => event.create('void_' + t[0]).displayName(t[1] + ' Özü')
    .texture('minecraft:item/' + t[3]).tooltip('Disintegrator → ' + t[4] + ' ' + t[2] + ' Matter'))
})
