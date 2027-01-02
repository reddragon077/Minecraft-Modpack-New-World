// Only the archive can bind a route. Items cannot replace the player's previous survey.
ServerEvents.recipes(event => {
  const k = 'kubejs:', a = 'ae2:', m = 'minecraft:'
  const mana = 'botania:manasteel_ingot', source = 'ars_nouveau:source_gem'
  const life = 'neovitae:tabula_rasa', base = 'mysticalagriculture:inferium_essence'
  function craft(id, output, pattern, keys) {
    event.shaped(output, pattern, keys).id('newworldcore:echo/' + id)
  }
  function alloy(tier, outer, core, sample, binder) {
    craft('alloy_' + tier, k + 'infinity_' + tier, [' A ', 'BCB', ' D '],
      { A: binder, B: outer, C: sample, D: core })
  }
  craft('tanik_tablet', k+'tanik_tablet', ['CGC', 'RPR', ' C '],
    { C: m+'copper_ingot', G: m+'glass_pane', R: m+'redstone', P: m+'compass' })
  event.shapeless(k+'field_compass', [m+'compass',m+'copper_ingot']).id('newworldcore:echo/field_compass')
  // Köz exposes terracotta even on tall mesas without any natural red sand.
  event.shapeless(m+'red_sand', [m+'terracotta',m+'sand']).id('newworldcore:echo/mesa_sand')
  // Physical fabrication and research are independent requirements.
  craft('alloy_1', k+'infinity_1', ['SLF','DCP','SLA'], {
    S:'powah:steel_energized', L:a+'logic_processor', F:a+'fluix_crystal',
    D:k+'pattern_board', C:k+'course_data', P:k+'phase_crystal', A:k+'automation_board'
  })
  alloy(2, 'immersiveengineering:plate_steel', 'pneumaticcraft:ingot_iron_compressed', k+'sample_koz', 'pneumaticcraft:printed_circuit_board')
  alloy(3, 'oritech:machine_core_2', 'enderio:conductive_alloy_ingot', k+'sample_kiragi', a+'engineering_processor')
  alloy(4, mana, life, k+'sample_arsiv', 'mysticalagriculture:prudentium_essence')
  alloy(5, 'mekanism:alloy_atomic', k+'synthesis_board', k+'sample_yarik', 'mekanism:pellet_polonium')

  // No blaze drops, nether materials or Mekanism before the first flight.
  craft('phase',k+'phase_crystal',[' R ','FEF',' D '],{R:m+'redstone',F:a+'fluix_crystal',E:m+'ender_pearl',D:k+'automation_board'})
  craft('thermal',k+'thermal_crystal',[' S ','RER',' S '],{S:'immersiveengineering:plate_steel',R:m+'redstone',E:k+'sample_koz'})
  craft('cryo',k+'cryo_core',[' S ','FEF',' S '],{S:'oritech:machine_core_2',F:a+'fluix_crystal',E:k+'sample_kiragi'})
  craft('quantum',k+'quantum_catalyst',[' S ','FEF',' S '],{S:'mekanism:alloy_atomic',F:a+'engineering_processor',E:k+'sample_yarik'})
  craft('nav_backup',k+'damaged_nav',[' T ','PAP',' T '],{T:a+'logic_processor',P:m+'paper',A:k+'automation_board'})
  craft('salvage',k+'salvage',[' I ','GRG',' I '],{I:m+'iron_ingot',G:m+'glass',R:m+'redstone'})
  // A lost locker part must be replaceable before the first ingot. Both
  // foundry components still require the Metallurgy study.
  craft('salvage_recovery',k+'salvage',['ICI','GRG','ICI'],
    {I:m+'raw_iron',C:m+'raw_copper',G:m+'glass',R:m+'redstone'})
  // Dry-start path. Recovery parts replace the metal bucket and blast furnace only here.
  const fire='productivemetalworks:fire_brick'
  craft('starter_coil','productivemetalworks:liquid_heating_coil',['CCC','CSC','BBB'],{C:m+'cobblestone',B:fire,S:k+'salvage'})
  craft('starter_controller','productivemetalworks:black_foundry_controller',['BBB','BSB','BBB'],{B:fire,S:k+'salvage'})
  craft('die_recovery','productivemetalworks:ingot_cast',['BBB','BSB','BBB'],{B:m+'brick',S:m+'clay_ball'})
  craft('starter_lab',k+'research_console',['GGG','SCS','SSS'],{G:m+'glass',S:m+'stone',C:m+'crafting_table'})
  function energize(id,input,metal,amount){
    event.custom({type:'powah:energizing',energy:25000,ingredients:[{item:input},{item:metal}],result:{count:amount,id:id}}).id('newworldcore:refine/'+id.split(':')[1])
  }
  energize('replication:replica_ingot','replication:raw_replica',m+'redstone',1)
  energize('mekanism:ingot_steel','mekanism:dust_steel',m+'coal',1)
  for(const ore of ['raw_zinc','zinc_ore','deepslate_zinc_ore']){
    event.custom({type:'productivemetalworks:item_melting',ingredient:{item:k+ore},maximum_temperature:0,minimum_temperature:1000,
      result:[{amount:180,id:'productivemetalworks:molten_zinc'}]}).id('newworldcore:pmw/'+ore)
  }
  // Match by result across namespaces including ore, raw item, dust, gems and shards.
  for (const type of ['minecraft:smelting','minecraft:blasting']) {
    event.remove({type:type,output:'#c:ingots'})
    event.remove({type:type,output:/.*ingot.*/})
    for (const id of ['iron_block','gold_block','copper_block']) event.remove({type:type,output:m+id})
  }

  // GeOre resolves these ten tag outputs only after recipe collection.
  for (const metal of ['silver','platinum','uranium','zinc','osmium','lead','tin','tungsten','aluminum','nickel']) {
    for (const type of ['smelting','blasting']) event.remove({id:'geore:'+metal+'_from_'+type+'_'+metal+'_shard'})
  }

  // Preserve alternatives for peaceful worlds and avoid a starting dependency on mob drops.
  craft('inferium', '2x mysticalagriculture:inferium_essence', [' S ', 'WAW', ' S '],
    { W:m+'wheat_seeds', S:m+'bone_meal', A:source })
  craft('source',source,[' A ','LRL',' A '],{A:m+'amethyst_shard', L:m+'lapis_lazuli', R:m+'redstone'})
})
