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
  alloy(1, m+'copper_ingot', k+'grid_board', base, source)
  alloy(2, mana, k+'network_board', k+'sample_koz', a+'fluix_crystal')
  alloy(3, life, a+'logic_processor', k+'sample_kiragi', 'mysticalagriculture:prudentium_essence')
  alloy(4, 'projecte:alchemical_coal', k+'synthesis_board', k+'sample_arsiv', a+'engineering_processor')
  alloy(5, 'botania:mana_diamond', 'neovitae:tabula_robur', k+'sample_yarik', a+'cell_component_1k')

  // Preserve alternatives for peaceful worlds and avoid a starting dependency on mob drops.
  craft('inferium', '2x mysticalagriculture:inferium_essence', [' S ', 'WAW', ' S '],
    { W:m+'wheat_seeds', S:m+'bone_meal', A:source })
  craft('source',source,[' A ','LRL',' A '],{A:m+'amethyst_shard', L:m+'lapis_lazuli', R:m+'redstone'})
  // Do not let an early diamond skip the ME, botany and life research branches.
  for (const id of ['philosophers_stone','philosophers_stone_alt']) event.remove({id:'projecte:'+id})
  craft('stone','projecte:philosophers_stone',['MGM','LCL','RBR'],
    { M:mana,G:m+'gold_ingot',L:life,C:k+'sample_arsiv',R:m+'redstone',B:k+'automation_board' })
  event.remove({ id:'projecte:collector_mk1' })
  craft('collector','projecte:collector_mk1',['GSG','GCG','GFG'],
    { G:m+'glowstone',S:k+'sample_yarik',C:m+'diamond_block',F:m+'furnace' })
})
