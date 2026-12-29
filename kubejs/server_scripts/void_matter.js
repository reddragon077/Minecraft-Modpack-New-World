// Void Miners Remastered 2.0.3. Replace the full dimension table, including all mod integrations.
// Deposits are solids for the existing Disintegrator, never a source of ores or scannable patterns.
ServerEvents.recipes(event => {
  const mod = 'voidminersremastered:', k = 'kubejs:void_'
  const worlds = ['minecraft:overworld','minecraft:the_nether','minecraft:the_end',
                  'sefer:koz','sefer:kiragi','sefer:arsiv','sefer:yarik','ikincievren:yanki']
  const kinds = [
    ['earth',1,4,32], ['metallic',1,2,24], ['organic',2,3,16], ['living',3,2,12],
    ['precious',4,1,8], ['nether',5,1,6], ['ender',6,1,5], ['quantum',7,1,3]
  ]
  event.remove({type: mod + 'miner'})
  event.remove({id: /^voidminersremastered:solar_/})
  kinds.forEach(t => {
    const essence = k + t[0]
    event.custom({type:'replication:matter_value',input:{item:essence},
      matter:[{type:'replication:' + t[0],amount:t[2]}]}).id('newworld:void_matter/' + t[0])
    worlds.forEach(dim => {
      event.custom({type:mod+'miner',dimension:dim,minTier:t[1],allowHigherTiers:true,
        item:{count:1,id:essence},count:1,weight:t[3]})
        .id(mod + 'essence/' + dim.split(':')[1] + '/' + t[0])
    })
  })

  // The native crystal drops were removed too. The next tier must be reachable from the previous one.
  // Keep the native frame and block conversions. No solar side progression.
  const upgrades = [
    ['aurantium','earth','metallic','minecraft:redstone'],
    ['citrinetine','organic','earth','powah:steel_energized'],
    ['verdium','living','metallic','ae2:logic_processor'],
    ['azurine','precious','organic','enderio:conductive_alloy_ingot'],
    ['caerium','nether','living','oritech:machine_core_2'],
    ['amethystine','ender','precious','botania:manasteel_ingot'],
    ['rosarium','quantum','ender','mekanism:alloy_atomic']
  ]
  upgrades.forEach(t => {
    event.shaped(Item.of(mod+t[0],8),[' A ','BCB',' A '],{A:k+t[1],B:k+t[2],C:t[3]})
      .id(mod+'crystallize/'+t[0])
  })
  function controller(id, metal, circuit, tier, core) {
    const result=mod+tier+'_miner'
    event.remove({output:result})
    event.shaped(result,['MGM','GCG','BPB'],{
      G:'minecraft:glass', M:metal, P:circuit, B:mod+tier+'_block', C:core
    }).id('newworldcore:void/'+id)
  }
  controller('start','immersiveengineering:plate_steel','pneumaticcraft:printed_circuit_board',
    'rubetine','kubejs:pattern_board')
  controller('azure','enderio:conductive_alloy_ingot','oritech:machine_core_2','azurine',mod+'verdium_miner')
  controller('amethyst','botania:manasteel_ingot','ars_nouveau:source_gem','amethystine',mod+'caerium_miner')
  controller('rose','mekanism:alloy_atomic','kubejs:synthesis_board','rosarium',mod+'amethystine_miner')
  event.shaped(Item.of(mod+'ultimate_stellar_core', 4), ['QEQ','RNR','QEQ'], {
    Q:k+'quantum', E:k+'ender', R:mod+'rosarium', N:'minecraft:nether_star'
  }).id('newworldcore:void/stellar_core')
  controller('ultimate','mekanism:pellet_polonium','minecraft:nether_star','ultimate',mod+'rosarium_miner')
})
