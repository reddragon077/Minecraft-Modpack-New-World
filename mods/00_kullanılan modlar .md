# New World — Kullanılan Modlar ve Paket İçeriği

> Bu dosya `pack-lock.json` üzerinden otomatik üretilir. Elle düzenlemek yerine `tools/update-mod-list.ps1` çalıştırılmalıdır.

## Paket özeti

| Alan | Değer |
|---|---:|
| Minecraft | `1.21.1` |
| Mod yükleyici | `neoforge-21.1.268` |
| CurseForge mod girdisi | 311 |
| Resource pack | 5 |
| Shader pack | 4 |
| CurseForge toplamı | 320 |
| Etkin / devre dışı | 319 / 1 |
| Projeye özel fork JAR'ı | 2 |
| Modrinth mod girdisi | 1 |
| Toplam paket girdisi | 323 |

## Projeye özel fork JAR dosyaları

Bu iki dosya CurseForge üzerinden indirilemez; New World için değiştirilmiş build dosyaları oldukları için Git deposunda tutulur.

| Dosya | Boyut | SHA-256 | Belge |
|---|---:|---|---|
| `NewWorldCore-1.21.1-NeoForge-0.5.78.0-alpha-logbook.jar` | 3,59 MiB | `d1934c2a7c50027bbacbc491143ab21e4c59b34be88d02116ee03bf1ae099180` | [Alpha test rehberi](New_World_Room_Controller_Alpha_Test_Rehberi.md) |
| `DoctorWhoMod-1.21.1-NeoForge-1.0.16-NewWorld-EngineTravel-v5.8.20-ProjectE.jar` | 4,56 MiB | `b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6` | [JAR analizi](New_World_DoctorWhoMod_JAR_Analizi.md) |

## CurseForge dışından sabitlenen modlar

Bu dosyalar Git deposunda tutulmaz. `tools/restore-external-mods.ps1` kesin sürümü indirip SHA-512 ile doğrular; paket oluşturucu bunları overrides/mods içine ekler.

| Ad | Dosya | Kaynak | Sürüm kimliği |
|---|---|---|---|
| CC: Tweaked | `cc-tweaked-1.21.1-forge-1.122.0.jar` | [modrinth](https://modrinth.com/mod/gu7yAYhd/version/2jhB1Ii4) | `2jhB1Ii4` |

## Durum açıklaması

- **Etkin:** CurseForge manifestine dahil edilir ve normal kurulumda yüklenir.
- **Devre dışı:** Lock dosyasında izlenir fakat manifest kurulumu sırasında etkin olarak yüklenmez.
- Üçüncü taraf JAR/ZIP dosyaları Git deposuna eklenmez; kesin CurseForge proje ve dosya kimlikleri aşağıdaki tablolarda bulunur.

## Modlar (311)

| Ad | Dosya | CurseForge Project ID | File ID | Durum |
|---|---|---:|---:|---|
| (Sodium) Chloride | `chloride-NEOFORGE-mc1.21.1-v1.8.1.jar` | 931925 | 8462029 | Etkin |
| Advanced Peripherals | `AdvancedPeripherals-1.21.1-0.7.62b.jar` | 431725 | 8228816 | Etkin |
| AdvancedAE | `AdvancedAE-1.6.12-1.21.1.jar` | 1084104 | 8564177 | Etkin |
| Adventurer Skills [Pufferfish's Skills] | `adventurerskills-EN-1.3-1.21.1-neoforge.jar` | 1397003 | 8010921 | Etkin |
| AE All Pattern \| AE 全样板 | `aeallpattern-1.21.1-neoforge-0.2.8.jar` | 1680054 | 9352704 | Etkin |
| AE2 Crafting Core | `ae2-crafting-core-1.0.4-neoforge-1.21.1.jar` | 1891504 | 10644648 | Etkin |
| AE2 Crafting Time | `ae2-crafting-time-2.0.3-neoforge-1.21.1.jar` | 1591476 | 10644655 | Etkin |
| AE2 Import Export Card | `ae2importexportcard-1.21.1-1.9.1.jar` | 982512 | 8961599 | Etkin |
| AE2 Jade Tooltip Fix | `ae2tooltipfix-neoforge-1.0.0+1.21.1.jar` | 1595044 | 8355546 | Etkin |
| AE2 JEI Integration | `ae2jeiintegration-1.2.1.jar` | 1074338 | 7727898 | Etkin |
| AE2 MEGA Things | `AE2MEGAThings-1.21.1-2.0.4.jar` | 1150075 | 6203833 | Etkin |
| AE2 Network Analyser | `AE2NetworkAnalyzer-1.21-2.1.6-neoforge.jar` | 961856 | 9845453 | Etkin |
| AE2 Things [Forge] | `AE2-Things-1.4.2-beta.jar` | 609977 | 5637783 | Etkin |
| AE2 Useful Utilities | `AE2-Useful-Utilities-1.21.1-1.0.3-NeoForge.jar` | 1577237 | 9364587 | Etkin |
| AE2 WCWT | `wcwt-1.4.1.jar` | 1546802 | 10091262 | Etkin |
| AE2: Crafting Tree | `ae2ct-1.21.1-1.1.1.jar` | 1086241 | 7182163 | Etkin |
| AEInfinityBooster | `aeinfinitybooster-neoforge-2.1.2-mc1.21.1.jar` | 559313 | 9483395 | Etkin |
| AI Improvements: Performance Tuning | `AI-Improvements-1.21-0.5.3.jar` | 233019 | 5426792 | Etkin |
| Alex's Mobs (Unofficial Port) | `alexsmobs-1.22.17.jar` | 1415721 | 7528193 | Etkin |
| AllTheLeaks (Memory Leak Fix) | `alltheleaks-1.1.16-1.21.1-neoforge.jar` | 1091339 | 9498307 | Etkin |
| Alternate Current | `alternate_current-mc1.21-1.9.0.jar` | 548115 | 5665477 | Etkin |
| AmbientSounds 6 | `AmbientSounds_NEOFORGE_v6.3.11_mc1.21.1.jar` | 254284 | 9254776 | Etkin |
| Angel Extra Utilities | `angel_utilities-1.0.9-neoforge-1.21.1.jar` | 1338772 | 6976437 | Etkin |
| Another Config Manager | `another_config_manager-1.1.0.0.0-neoforge-1.21.1.jar` | 1719301 | 9838143 | Etkin |
| Apotheosis | `Apotheosis-1.21.1-8.9.1.jar` | 313970 | 10463756 | Etkin |
| Apothic Attributes | `ApothicAttributes-1.21.1-2.11.0.jar` | 898963 | 9006294 | Etkin |
| Apothic Enchanting | `ApothicEnchanting-1.21.1-1.6.4.jar` | 1063926 | 9095862 | Etkin |
| Apothic Spawners | `ApothicSpawners-1.21.1-1.4.0.jar` | 986583 | 8469405 | Etkin |
| AppleSkin | `appleskin-neoforge-mc1.21-3.0.9.jar` | 248787 | 7854442 | Etkin |
| Applied Botanical Machinery | `appliedbotanicalmachinery-1.21.1-1.1.2.jar` | 1766519 | 10039478 | Etkin |
| Applied Energistics 2 | `appliedenergistics2-19.2.20.jar` | 223794 | 9676922 | Etkin |
| Applied Energistics 2 Wireless Terminals | `ae2wtlib-19.5.1.jar` | 459929 | 8450398 | Etkin |
| Applied Enhancements | `appliedenhancements-1.2.4.jar` | 1665696 | 10441491 | Etkin |
| Applied Experienced | `applied-experienced-1.21.1-1.4.0-build-15.jar` | 1157608 | 9666597 | Etkin |
| Applied Flux | `AppliedFlux-1.21-2.1.7-neoforge.jar` | 965012 | 9288549 | Etkin |
| Applied Mekanistics | `Applied-Mekanistics-1.6.3.jar` | 574300 | 7096962 | Etkin |
| Applied Pneumatics | `appliedpneumatics-1.21.1-neoforge-1.0.9.jar` | 1355087 | 8812885 | Etkin |
| Applied Replicatics | `Applied-Replicatics-21.1-1.2.3.jar` | 1440118 | 9813111 | Etkin |
| Applied Soul | `appliedsoul-1.21.1-2.1.0-hotfix.jar` | 1337114 | 8711537 | Etkin |
| AppliedE | `appliede-1.0.8-beta.jar` | 1009940 | 6500056 | Etkin |
| AppliedJS | `appliedjs-1.21.1-1.0.0.jar` | 1560749 | 8180130 | Etkin |
| Architectury API | `architectury-13.0.12-neoforge.jar` | 419699 | 9608861 | Etkin |
| Ars Énergistique | `arseng-2.1.1-beta.jar` | 905641 | 6203425 | Etkin |
| Ars Nouveau | `ars_nouveau-1.21.1-5.14.0.jar` | 401955 | 9924713 | Etkin |
| Artifacts | `artifacts-neoforge-13.2.5.jar` | 312353 | 8791899 | Etkin |
| AStages | `astages-2.5.3-1.21.1.jar` | 1120180 | 8846327 | Etkin |
| AStages Curios | `astages_curios-2.0.0-1.21.1.jar` | 1303904 | 8216481 | Etkin |
| AStages FTB Quests | `astages_ftbquests-2.1.0-1.21.1.jar` | 1565842 | 8388831 | Etkin |
| AStages Pufferfish's Skills | `astages_pufferfish-2.1.0-1.21.1.jar` | 1303921 | 8401880 | Etkin |
| Athena | `athena-neoforge-1.21.1-4.0.6.jar` | 841890 | 8061947 | Etkin |
| BadOptimizations | `BadOptimizations-3.0.1-1.20.6-1.21.8.jar` | 949555 | 9858852 | Etkin |
| Balm | `balm-neoforge-1.21.1-21.0.67.jar` | 531761 | 9406246 | Etkin |
| BBL Colors | `colors-1.21.1-1.4.0.jar` | 1218206 | 7128771 | Etkin |
| BBL Core | `bblcore-1.21-1.3.20.jar` | 1135181 | 7048684 | Etkin |
| BBL Rooms | `roomopolis-1.21.1-2.8.3.jar` | 1000075 | 7709555 | Etkin |
| Better Advancements | `BetterAdvancements-NeoForge-1.21.1-0.4.3.21.jar` | 272515 | 5850587 | Etkin |
| Better Archeology | `betterarcheology-neoforge-1.21.1-1.3.9.jar` | 835687 | 9099893 | Etkin |
| Better P2P | `betterp2p-1.6.0.jar` | 538092 | 10210254 | Etkin |
| BloodMagic AE2 Addition(and NeoVitae) | `bmaddon1.21.1-beta2.jar` | 1526330 | 9982081 | Etkin |
| Born in Chaos | `born_in_chaos_[Neoforge]_1.21.1_1.7.6.jar` | 686437 | 8268280 | Etkin |
| Botania Revived | `Botania-Revived-1.21.1-3.0.10-NeoForge.jar` | 1725641 | 10586591 | Etkin |
| Brandon's Core | `BrandonsCore-1.21.1-3.2.1.309.jar` | 231382 | 7130990 | Etkin |
| Building Gadgets | `buildinggadgets2-21.1.1.jar` | 298187 | 9310471 | Etkin |
| BuildingGadgets2GUI | `buildinggadgets2gui-0.2.0-beta.1.jar` | 1418443 | 7548215 | Etkin |
| CelesTech | `celestech-0.1.12-alpha-1.21.1-neoforge.jar` | 1797008 | 9921040 | Etkin |
| Chipped | `chipped-neoforge-1.21.1-4.0.2.jar` | 456956 | 5813117 | Etkin |
| Chisel Chipped Integration | `chisel_chipped_integration-v1.3.9-1.21.1.jar` | 971089 | 6693853 | Etkin |
| ChoiceTheorem's Overhauled Village | `neoforge-ctov-1.21.1-3.6.4.jar` | 623908 | 9435193 | Etkin |
| Citadel (Unofficial Port) | `citadel-1.21.1-2.7.6.jar` | 1415723 | 7982052 | Etkin |
| Cloth Config API (Fabric/Forge/NeoForge) | `cloth-config-15.0.140-neoforge.jar` | 348521 | 5729127 | Etkin |
| Clumps | `Clumps-neoforge-1.21.1-19.0.0.1.jar` | 256717 | 5623731 | Etkin |
| CodeChicken Lib 1.8.+ | `CodeChickenLib-1.21.1-4.6.1.537.jar` | 242818 | 10539768 | Etkin |
| Configured | `configured-neoforge-1.21.1-2.6.3.jar` | 457570 | 7276577 | Etkin |
| ConnectedTexturesMod | `CTM-1.21-1.2.1+3.jar` | 267602 | 5587515 | Etkin |
| Construction Sticks | `ConstructionSticks-1.21.1-1.5.0.jar` | 1156098 | 8763707 | Etkin |
| Controlling | `Controlling-neoforge-1.21.1-19.0.7.jar` | 250398 | 9874881 | Etkin |
| CreativeCore | `CreativeCore_NEOFORGE_v2.13.56_mc1.21.1.jar` | 257814 | 9788664 | Etkin |
| Cristel Lib | `cristellib-neoforge-1.21.1-3.1.7.jar` | 856996 | 8241767 | Etkin |
| Cucumber Library | `Cucumber-1.21.1-8.0.16.jar` | 272335 | 8035802 | Etkin |
| Cupboard | `cupboard-1.21.1-4.2.jar` | 326652 | 8889050 | Etkin |
| Curios API | `curios-neoforge-9.6.1-1.21.1.jar` | 309927 | 9806453 | Etkin |
| Custom Machinery | `CustomMachinery-neoforge-1.21.1-0.10.78.jar` | 457017 | 9811335 | Etkin |
| Custom Machinery Ars Nouveau | `custom_machinery_ars-1.2.6.jar` | 969074 | 8967045 | Etkin |
| Custom Machinery EMI | `custom_machinery_emi-1.0.0.jar` | 1376990 | 7176525 | Etkin |
| Custom Machinery Mekanism | `CustomMachineryMekanism-1.21.1-1.4.17.jar` | 721079 | 8946960 | Etkin |
| Custom Machinery PneumaticCraft | `CustomMachineryPneumaticCraft-1.21.1-1.0.7.jar` | 1093049 | 8232332 | Etkin |
| Distraction Free Recipes (EMI / REI / JEI) | `distraction_free_recipes-neoforge-1.2.2-1.21.1.jar` | 1167848 | 7411492 | Etkin |
| Draconic Evolution | `Draconic-Evolution-1.21.1-3.1.4.633.jar` | 223565 | 8797042 | Etkin |
| Ecologics | `Ecologics-NeoForge-1.21.1-2.3.12.jar` | 570463 | 9819144 | Etkin |
| EMI | `emi-1.1.24+1.21.1+neoforge.jar` | 580555 | 8081408 | Etkin |
| EMI Enchanting | `emi_enchanting-0.1.2+1.21+neoforge.jar` | 936713 | 5733125 | Etkin |
| EMI Loot | `emi_loot-0.7.10-1.21-neoforge.jar` | 681783 | 9429011 | Etkin |
| EMI Ores | `emi_ores-1.3+1.21.1+neoforge.jar` | 974009 | 8254306 | Etkin |
| EMILink | `emilink-21.1.16.jar` | 1542052 | 8755537 | Etkin |
| Ender IO | `enderio-8.2.14-beta.jar` | 64578 | 9636417 | Etkin |
| Ender IO: Pressure Conduits | `eio_pressure_conduits-1.0.3-1.21.1.jar` | 1598070 | 9101695 | Etkin |
| Entity Culling Fabric/Forge | `entityculling-neoforge-1.12.2-mc1.21.1.jar` | 448233 | 9752280 | Etkin |
| ExperienceLib | `experiencelib-1.21.1-1.2.1.jar` | 1156551 | 7705470 | Etkin |
| Explorify – Dungeons & Structures | `Explorify-v1.6.6.mod.jar` | 698309 | 9509145 | Etkin |
| Extended Crafting | `ExtendedCrafting-1.21.1-7.0.9.jar` | 268387 | 8796905 | Etkin |
| ExtendedAE | `ExtendedAE-1.21-2.2.44-neoforge.jar` | 892005 | 9884657 | Etkin |
| ExtendedAE-Plus | `extendedae_plus-1.6.4.2.jar` | 1337639 | 9677920 | Etkin |
| ExtraLib | `ExtraLib-3.3.1-1.21.1-NeoForge.jar` | 1083780 | 9340488 | Etkin |
| ExtraQuests [FTB Quests] | `ExtraQuests-2.0.2-1.21.1-NeoForge.jar` | 964194 | 9704008 | Etkin |
| Falling Leaves | `Falling Leaves-1.0.jar` | 1359282 | 7068613 | Etkin |
| FastBoot | `fastboot-1.21.x-v1.3neo.jar` | 1030285 | 6998687 | Etkin |
| FerriteCore ((Neo)Forge) | `ferritecore-7.0.3-neoforge.jar` | 429235 | 7524151 | Etkin |
| Flux Networks | `FluxNetworks-1.21.1-8.0.0.jar` | 248020 | 6089446 | Etkin |
| Forge Config API Port | `ForgeConfigAPIPort-v21.1.6-1.21.1-NeoForge.jar` | 547434 | 7213611 | Etkin |
| Forgified Fabric API | `forgified-fabric-api-0.116.14+2.3.0+1.21.1.jar` | 889079 | 8445798 | Etkin |
| Framed Block + Building Gadgets Implementation | `framedbg2support-0.1.0.jar` | 1564206 | 8193819 | Etkin |
| FramedBlocks | `FramedBlocks-10.6.3.jar` | 441647 | 9137677 | Etkin |
| Framework | `framework-neoforge-1.21.1-0.13.11.jar` | 549225 | 7530361 | Etkin |
| FTB Backups 2 | `ftbbackups2-neoforge-1.21-1.0.28.jar` | 622737 | 5501351 | Etkin |
| FTB Chunks (NeoForge) | `ftb-chunks-neoforge-2101.1.24.jar` | 314906 | 9594476 | Etkin |
| FTB Essentials (Forge & Fabric) | `ftb-essentials-neoforge-2101.1.10.jar` | 410811 | 8442866 | Etkin |
| FTB Filter System | `ftb-filter-system-neoforge-21.1.5.jar` | 943925 | 9698388 | Etkin |
| FTB JEI Extras | `ftb-jei-extras-21.1.7.jar` | 1103259 | 6695679 | Etkin |
| FTB Library (NeoForge) | `ftb-library-neoforge-2101.1.40.jar` | 404465 | 9650381 | Etkin |
| FTB Quests (NeoForge) | `ftb-quests-neoforge-2101.1.39.jar` | 289412 | 9650792 | Etkin |
| FTB Quests Optimizer | `FTBQuestsOptimizer-neoforge-3.2.0-1.21.1.jar` | 912469 | 7576461 | Etkin |
| FTB Stuff & Things | `ftb-stuff-things-21.1.19.jar` | 1197860 | 8478945 | Etkin |
| FTB Teams (NeoForge) | `ftb-teams-neoforge-2101.1.12.jar` | 404468 | 9434081 | Etkin |
| FTB Ultimine (NeoForge) | `ftb-ultimine-neoforge-2101.1.15.jar` | 386134 | 8231400 | Etkin |
| FTB XMod Compat | `ftb-xmod-compat-neoforge-21.1.14.jar` | 889915 | 9344504 | Etkin |
| Functional Storage | `functionalstorage-1.21.1-1.5.8.jar` | 556861 | 8459097 | Etkin |
| Fusion (Connected Textures) | `fusion-1.3.16-neoforge-mc1.21.1.jar` | 854949 | 9070353 | Etkin |
| Fzzy Config | `fzzy_config-0.7.7+fix1+1.21+neoforge.jar` | 1005914 | 9326327 | Etkin |
| Gateways to Eternity | `GatewaysToEternity-1.21.1-5.1.0.jar` | 417802 | 6926284 | Etkin |
| GeckoLib | `geckolib-neoforge-1.21.1-4.9.5.jar` | 388172 | 9843659 | Etkin |
| GeodeJei | `geodejei-1.1.jar` | 1351234 | 7239636 | Etkin |
| GeOre | `GeOre-1.21.1-6.2.2.jar` | 530544 | 7563411 | Etkin |
| GeOre Nouveau | `GeOre_Nouveau-1.21.1-0.5.9.jar` | 667803 | 7966736 | Etkin |
| Glodium | `Glodium-1.21-2.2-neoforge.jar` | 957920 | 5821676 | Etkin |
| Graveyards | `graveyards-1.0.0.jar` | 1117740 | 5797861 | Etkin |
| Growth Accelerator Tiers | `growthacceleratortiers-2.0.1+1.21.1.jar` | 1316818 | 9212851 | Etkin |
| GTBC's SpellLib/API | `gtbcs_spell_lib-3.1.0-1.21.1.jar` | 1194714 | 9914962 | Etkin |
| GuideME | `guideme-21.1.22.jar` | 1173950 | 9366366 | Etkin |
| Hostile Neural Networks | `HostileNeuralNetworks-1.21.1-6.6.0.jar` | 552574 | 9712530 | Etkin |
| ImmediatelyFast | `ImmediatelyFast-NeoForge-1.6.15+1.21.1.jar` | 686911 | 9165518 | Etkin |
| Immersive Engineering | `ImmersiveEngineering-1.21.1-12.4.2-194.jar` | 231951 | 6733669 | Etkin |
| Immersive Engineering JS | `immersive_engineering_js-2101.1.1.jar` | 1412446 | 8417023 | Etkin |
| Immersive Portal - CE | `immersive_portals-6.1.3.1.jar` | 1672810 | 9189677 | Etkin |
| Industrial Foregoing | `industrialforegoing-1.21-3.6.40.jar` | 266515 | 9917947 | Etkin |
| Industrial Foregoing Souls | `industrial-foregoing-souls-1.21.1-1.10.4.jar` | 904394 | 6235883 | Etkin |
| Industrial Hellscape | `industrialhellscape-1.3.06.jar` | 1302110 | 9563619 | Etkin |
| Inventory HUD+ | `inventoryhud.neoforged.1.21.1-3.4.28.jar` | 357540 | 6369797 | Etkin |
| Iron's Lib | `irons_lib-1.21.1-2.4.0.jar` | 1492763 | 9687938 | Etkin |
| Iron's Spells 'n Spellbooks | `irons_spellbooks-1.21.1-3.16.4.jar` | 855414 | 9702219 | Etkin |
| Iskandert's Library | `iska_lib-1.14.0.2.0-neoforge-1.21.1.jar` | 1516512 | 9693049 | Etkin |
| Jade 🔍 | `Jade-1.21.1-NeoForge-15.10.6.jar` | 324717 | 8591319 | Etkin |
| Jade Addons (Neo/Forge) | `JadeAddons-1.21.1-NeoForge-6.1.2.jar` | 583345 | 9056575 | Etkin |
| JDT KubeJS | `jdtkubejs-1.0.0.jar` | 1595276 | 8356728 | Etkin |
| JEI / REI / EMI WorldGen | `jeiworldgen-neoforge-1.21.1-1.4.5.jar` | 1509527 | 8897773 | Etkin |
| JEI Gateways | `jei_gateways-1.2-mc1.21.1.jar` | 1556744 | 9401267 | Etkin |
| JEI QuickCraft | `jei-quickcraft-1.21.1-neoforge-1.1.jar` | 1520978 | 9016974 | Etkin |
| JEI Structures(EMI/JEI) | `jei_structures-1.21.1-3.1fix.jar` | 1568462 | 9406070 | Etkin |
| JEMI | `emijeicompat-1.0.4.jar` | 1535330 | 8051717 | Etkin |
| JourneyMap | `journeymap-neoforge-1.21.1-6.0.10.jar` | 32274 | 9743701 | Etkin |
| Just Dire Things | `justdirethings-1.5.7.jar` | 1002348 | 7463040 | Etkin |
| Just Enough Archaeology | `jearchaeology-1.21.1-1.2.0.jar` | 890755 | 7768445 | Etkin |
| Just Enough Breeding (JEBr) | `justenoughbreeding-neoforge-1.21.1-3.3.1.jar` | 899386 | 9037421 | Etkin |
| Just Enough Immersive Multiblocks | `jeimultiblocks-1.21.1-1.0.6.jar` | 634571 | 7131196 | Etkin |
| Just Enough Items (JEI) | `jei-1.21.1-neoforge-19.76.1.484.jar` | 238222 | 9882346 | Etkin |
| Just Enough Mekanism Multiblocks | `JustEnoughMekanismMultiblocks-1.21.1-7.23.jar` | 898746 | 9068212 | Etkin |
| Just Enough Professions (JEP) | `JustEnoughProfessions-neoforge-1.21.1-4.0.5.jar` | 417645 | 7966681 | Etkin |
| Just Enough Resources (JER) | `JustEnoughResources-NeoForge-1.21.1-1.6.0.66.jar` | 240630 | 9452611 | Etkin |
| Kiwi 🥝 (Neo/Forge) | `Kiwi-1.21.1-NeoForge-15.8.7.jar` | 303657 | 8423062 | Etkin |
| Konkrete | `konkrete_neoforge_1.9.9_MC_1.21.jar` | 410295 | 5453385 | Etkin |
| Kotlin for Forge | `kotlinforforge-5.13.0-all.jar` | 351264 | 9641139 | Etkin |
| Krypton Reno | `krypton_fnp-neoforge-1.21.1-0.2.28.1-1.21.1.jar` | 1269169 | 7461802 | Etkin |
| KubeJS | `kubejs-neoforge-2101.7.2-build.381.jar` | 238086 | 9396059 | Etkin |
| KubeJS Curios | `kubejs_curios_neoforge_1.21.1-1.0.4.jar` | 1255211 | 6825089 | Etkin |
| KubeJS In Game Recipe Maker | `kjsigrm-1.4.1.jar` | 1500621 | 7983220 | Etkin |
| KubeJS JEI | `kubejei-1.0.0.jar` | 1476466 | 7704322 | Etkin |
| KubeJS Mekanism | `kubejs-mekanism-neoforge-2101.1.7-build.18.jar` | 418651 | 7213666 | Etkin |
| KubeJS Metalworks (KubeJS Addon for Productive Metalworks) | `productive-metalworks-kubejs-addon-1.0.0.jar` | 1589907 | 8329295 | Etkin |
| KubeJS Oritech | `kubejs_oritech-neoforge-1.21.1-0.4.6.jar` | 1153301 | 9698606 | Etkin |
| L_Ender 's Cataclysm | `L_Ender's Cataclysm 1.21.1-3.33.jar` | 551586 | 8931182 | Etkin |
| LaserIO | `laserio-1.9.11.jar` | 626839 | 5730007 | Etkin |
| LDLib 2 | `ldlib2-neoforge-1.21.1-2.2.53-all.jar` | 626676 | 10641470 | Etkin |
| libIPN | `libIPN-neoforge-1.21.1-6.6.3.jar` | 679177 | 7810552 | Etkin |
| LibX | `LibX-1.21.1-6.0.15.jar` | 412525 | 8813062 | Etkin |
| Lionfish API | `lionfishapi-3.1.jar` | 1001614 | 8345326 | Etkin |
| Lithostitched | `lithostitched-1.8.1-neoforge-21.1.jar` | 936015 | 9170709 | Etkin |
| Little Big Redstone | `little-big-redstone-1.9.15-1.21.1.jar` | 1180560 | 9882878 | Etkin |
| Logistics Network | `logisticsnetworks-1.21.1-1.18.1.jar` | 1448257 | 9806879 | Etkin |
| Loot Integrations | `lootintegrations-1.21.1-4.9.jar` | 580689 | 9600289 | Etkin |
| Loot Integrations: Better Archeology | `lootintegrations_betterarcheology-1.4.jar` | 1130800 | 8921058 | Etkin |
| Loot Integrations: Born in Chaos | `lootintegrations_borninchaos-1.1.jar` | 1420691 | 8922017 | Etkin |
| Loot Integrations: ChoiceTheorem's Overhauled Village & Immersive Structures | `lootintegrations_ctov-1.6.jar` | 1135500 | 8922088 | Etkin |
| Loot Integrations: When Dungeons Arise & Co | `lootintegration_wda-1.8.jar` | 1142880 | 7925521 | Etkin |
| LootJS: KubeJS Addon | `lootjs-neoforge-1.21.1-3.7.0.jar` | 570630 | 8009262 | Etkin |
| Lootr (Forge & NeoForge) | `lootr-neoforge-1.21.1-1.11.38.127.jar` | 361276 | 8968561 | Etkin |
| McJtyLib | `mcjtylib-1.21-9.0.23.jar` | 233105 | 9752889 | Etkin |
| ME Requester | `merequester-neoforge-1.21.1-1.5.1.jar` | 688367 | 9714170 | Etkin |
| ME Soul Card | `mesoulcard-1.1.1.jar` | 1445271 | 8046217 | Etkin |
| MEGA Cells | `megacells-4.11.0.jar` | 622112 | 7952621 | Etkin |
| MekaGenJei (Mekanism Generator addon) | `mekagenjei-1.2.jar` | 1347827 | 7224975 | Etkin |
| MekaJadeUpgrades (Mekanism addon) | `mekajadeupgrade-1.5-21.1.jar` | 1400118 | 9809497 | Etkin |
| Mekanism | `Mekanism-1.21.1-10.7.19.85.jar` | 268560 | 7904058 | Etkin |
| Mekanism Generators | `MekanismGenerators-1.21.1-10.7.19.85.jar` | 268566 | 7904061 | Etkin |
| Mekanism Tools | `MekanismTools-1.21.1-10.7.19.85.jar` | 268567 | 7904062 | Etkin |
| Mekanistic Routers | `mekanisticrouters-1.2.0.jar` | 1148201 | 7511369 | Etkin |
| MezzConfig | `mezz_config-1.21.1-neoforge-0.7.1-standalone.jar` | 1689768 | 9527937 | Etkin |
| Modern Dynamics | `Modern-Dynamics-0.9.6.jar` | 552758 | 6787236 | Etkin |
| ModernFix | `modernfix-neoforge-5.28.0-mc1.21.1.jar` | 790626 | 9861439 | Etkin |
| Modonomicon | `modonomicon-1.21.1-neoforge-1.124.1.jar` | 538392 | 10570522 | Etkin |
| Modular Routers | `modular-routers-13.2.7+mc1.21.1.jar` | 250294 | 9119568 | Etkin |
| Moonlight Lib | `moonlight-1.21.1-3.8.5-neoforge.jar` | 499980 | 9780727 | Etkin |
| More Industrial Foregoing Addons (MIFA) | `mifa-neoforge-1.21.x-2.1.0.jar` | 1086142 | 6288756 | Etkin |
| More Overlays Updated | `moreoverlays-1.24.2-mc1.21.1-neoforge.jar` | 391382 | 6981252 | Etkin |
| Mouse Tweaks | `MouseTweaks-neoforge-mc1.21-2.26.1.jar` | 60089 | 5637846 | Etkin |
| Mystical Agradditions | `MysticalAgradditions-1.21.1-8.0.16.jar` | 256247 | 10129656 | Etkin |
| Mystical Agriculture | `MysticalAgriculture-1.21.1-8.0.30.jar` | 246640 | 10120346 | Etkin |
| Mystical Agriculture Tiered Crystals | `matc-1.7.1.jar` | 299045 | 5863210 | Etkin |
| Mystical Customization | `MysticalCustomization-1.21.1-6.0.2.jar` | 280441 | 7666340 | Etkin |
| Naturalist | `naturalist-2.0.7-neoforge-1.21.1.jar` | 627986 | 9280587 | Etkin |
| Nature's Spirit | `natures_spirit-2.3.2-1.21.1.jar` | 1044992 | 9326605 | Etkin |
| Neo ECO AE Extension | `neoecoae-21.3.2.jar` | 1460639 | 10484920 | Etkin |
| Neo Vitae | `neovitae-1.21.1-1.1.61.jar` | 1404763 | 10480038 | Etkin |
| NeoSync | `NeoSync-1.21.1-1.7.8.jar` | 1521718 | 9763484 | Etkin |
| OMNI Cells | `ae2omnicells-1.21.1-neoforge-1.1.8.jar` | 1359517 | 10568970 | Etkin |
| OmniSequence: Transfinite | `omnisequence-transfinite-21.3.1.3.jar` | 1624558 | 10437731 | Etkin |
| OpenBlocks Elevator | `elevatorid-neoforge-1.21.1-1.11.4.jar` | 250832 | 6199696 | Etkin |
| Oritech | `oritech-neoforge-1.21.1-1.2.14.jar` | 1030830 | 9872030 | Etkin |
| Packaged Exact Inputs | `PackagedExactInputs-1.21.1-1.2.3.jar` | 1790120 | 10602033 | Etkin |
| PackagedAuto | `PackagedAuto-1.21.1-4.0.8.23.jar` | 308380 | 9690543 | Etkin |
| PackagedAvaritia | `PackagedAvaritia-Re-1.21.1-3.0.1.5.jar` | 308383 | 6828116 | Etkin |
| PackagedDraconic | `PackagedDraconic-1.21.1-4.0.0.1.jar` | 833931 | 7155031 | Etkin |
| PackagedExCrafting | `PackagedExCrafting-1.21.1-4.0.0.12.jar` | 322861 | 9776515 | Etkin |
| Patchouli | `Patchouli-1.21.1-93-NEOFORGE.jar` | 306770 | 7730942 | Etkin |
| Pipez | `pipez-neoforge-1.21.1-1.2.31.jar` | 443900 | 8351631 | Etkin |
| Placebo | `Placebo-1.21.1-9.9.4.jar` | 283644 | 9153039 | Etkin |
| Placers - Immersive Engineering | `placers-1.21.1-1.3.1.jar` | 1262089 | 7883778 | Etkin |
| playerAnimator | `player-animation-lib-forge-2.0.4+1.21.1.jar` | 658587 | 7389814 | Etkin |
| PneumaticCraft: Repressurized | `pneumaticcraft-repressurized-8.2.24-mc1.21.1.jar` | 281849 | 9363728 | Etkin |
| PolyLib | `polylib-2100.1.0-build.183-neoforge.jar` | 576589 | 7140477 | Etkin |
| Polymorph | `polymorph-neoforge-1.1.0+1.21.1.jar` | 388800 | 6794589 | Etkin |
| Polymorphic Energistics | `polyeng-0.4.1.jar` | 941096 | 5545923 | Etkin |
| Powah! (Rearchitected) | `Powah-6.2.10.jar` | 633483 | 8011715 | Etkin |
| Presence Footsteps (NeoForge) | `PresenceFootsteps-1.21.1-1.12.0-beta.1-1.21NeoForge.jar` | 1390302 | 7252696 | Etkin |
| Productive Metalworks | `productivemetalworks-1.21.1-1.15.1.jar` | 1184570 | 8558526 | Etkin |
| Project Expansion | `projectexpansion-1.21.1-2.0.3.jar` | 579177 | 10406916 | Etkin |
| project-1542062 | `emi_accelerator-1.1.4.jar` | 1542062 | 8443308 | Etkin |
| ProjectE | `ProjectE-1.21.1-PE1.1.0.jar` | 226410 | 6611984 | Etkin |
| ProjectExtended | `ProjectExtended-1.6.2.jar` | 353775 | 6364735 | Etkin |
| Pufferfish's Attributes [Fabric & Forge & NeoForge] | `puffish_attributes-0.8.4-1.21-neoforge.jar` | 991341 | 9780058 | Etkin |
| Pufferfish's Skills [Fabric & Forge & NeoForge] | `puffish_skills-0.19.2-1.21-neoforge.jar` | 835091 | 9101377 | Etkin |
| Puzzles Lib | `puzzleslib-v21.1.66-mc1.21.1+neoforge.jar` | 495476 | 9331322 | Etkin |
| Quark | `Quark-4.1-489.jar` | 243121 | 9804438 | Etkin |
| Re:Avaritia[Forge/Fabric/Neoforge] | `Re-Avaritia-neoforge-1.21.1-1.4.6.r3.jar` | 623969 | 10581020 | Etkin |
| Regions Unexplored | `regions-unexplored-0.6.3-neoforge-21.1.jar` | 659110 | 9252522 | Etkin |
| Reliable EMI (REMI) | `emixx-neoforge-1.21.1-3.1.2.jar.disabled` | 1411826 | 8384469 | **Devre dışı** |
| Relics | `relics-1.21.1-0.10.7.8.jar` | 445274 | 7586568 | Etkin |
| ReplicateMekanism | `replicatemekanism-neoforge-1.21.1-1.5.6.jar` | 1562720 | 9625473 | Etkin |
| Replication | `Replication-1.21.1-1.2.8.jar` | 638351 | 9629335 | Etkin |
| Replication AE2 Bridge | `rep_ae2_bridge-3.2.0.3.0-neoforge-1.21.1.jar` | 1264781 | 9693392 | Etkin |
| Replication Matter Editor | `replication_matter_editor-1.0.3.jar` | 1421629 | 7426981 | Etkin |
| Replication Tanks | `replication_tanks-1.21.1-NeoForge-1.0.0.jar` | 1440999 | 7508447 | Etkin |
| Replication Upgrade | `rep_up-1.0.0.1.0-neoforge-1.21.1.jar` | 1476058 | 9279576 | Etkin |
| Replication: Matter Overflow Tank | `replication_matter_overflow-1.21.1-NeoForge-1.2.1.jar` | 1377863 | 7239566 | Etkin |
| Resourceful Config | `resourcefulconfig-neoforge-1.21-3.0.11.jar` | 714059 | 6467772 | Etkin |
| Resourceful Lib | `resourcefullib-neoforge-1.21-3.0.12.jar` | 570073 | 5973188 | Etkin |
| RFTools Base | `rftoolsbase-1.21-6.0.13.jar` | 326041 | 9869096 | Etkin |
| RFTools Utility | `rftoolsutility-1.21-7.0.15.jar` | 342466 | 9807587 | Etkin |
| Rhino | `rhino-2101.2.7-build.85.jar` | 416294 | 8218748 | Etkin |
| Scorched Guns Neoforged | `ScorchedGuns-1.5.jar` | 1538807 | 8299074 | Etkin |
| Searchables | `Searchables-neoforge-1.21.1-1.0.2.jar` | 858542 | 5831692 | Etkin |
| ShatterLib \| OctoLib | `OctoLib-NEOFORGE-0.6.3.3-1.21.jar` | 916747 | 9809320 | Etkin |
| Shulker Box Tooltip [Fabric/Forge/NeoForge] | `shulkerboxtooltip-neoforge-5.1.9+1.21.1.jar` | 315811 | 7768285 | Etkin |
| Simply Light | `simplylight-1.5.3+1.21.1-b4.jar` | 300331 | 6219029 | Etkin |
| Smithing Template Viewer for JEI/EMI | `smithingtemplateviewer-1.0.4.jar` | 1133580 | 7452053 | Etkin |
| Sodium | `sodium-neoforge-0.8.15-mc1.21.1.jar` | 394468 | 10139633 | Etkin |
| Sophisticated Backpacks | `sophisticatedbackpacks-1.21.1-3.26.23.2263.jar` | 422301 | 9758733 | Etkin |
| Sophisticated Core | `sophisticatedcore-1.21.1-1.5.44.2506.jar` | 618298 | 9893448 | Etkin |
| Sophisticated JEI Index | `sophisticated_jei_index-1.2.4+1.21.1.jar` | 1482785 | 9089418 | Etkin |
| Sophisticated Storage | `sophisticatedstorage-1.21.1-1.6.24.2256.jar` | 619320 | 9922514 | Etkin |
| Soulplied Energistics | `soulplied_energistics-1.0.3.jar` | 1143614 | 8333758 | Etkin |
| Sound Physics Remastered | `sound-physics-remastered-neoforge-1.21.1-1.5.2.jar` | 535489 | 9279974 | Etkin |
| spark | `spark-1.10.124-neoforge.jar` | 361579 | 6225208 | Etkin |
| Structory | `Structory_26.2_v1.3.7.jar` | 636540 | 8396883 | Etkin |
| Super Factory Manager ( SFM ) | `Super Factory Manager (SFM)-MC1.21.1-4.34.0.jar` | 306935 | 8370241 | Etkin |
| SuperMartijn642's Core Lib | `supermartijn642corelib-1.1.26b-neoforge-mc1.21.jar` | 454372 | 9689805 | Etkin |
| Supplementaries | `supplementaries-1.21.1-4.1.4-neoforge.jar` | 412082 | 9724360 | Etkin |
| Supplementaries Squared | `suppsquared-neoforge-1.21-1.2.18.jar` | 838411 | 8268988 | Etkin |
| Tardis Remote | `tardis-remote-addon-1.0.0.jar` | 1463582 | 7662958 | Etkin |
| TerraBlender (NeoForge) | `TerraBlender-neoforge-1.21.1-4.1.0.8.jar` | 940057 | 6054947 | Etkin |
| Tesseract API (NeoForge) | `tesseract-api-neoforge-1.12.23-1.21.1.jar` | 1067672 | 9920446 | Etkin |
| Titanium | `titanium-1.21-4.0.56.jar` | 287342 | 9627555 | Etkin |
| Torchmaster | `torchmaster-neoforge-1.21.1-21.1.13.jar` | 254268 | 8949981 | Etkin |
| Towns and Towers | `t_and_t-fabric-neoforge-1.13.11.jar` | 626761 | 8657120 | Etkin |
| TrashSlot | `trashslot-neoforge-1.21.1-21.1.11.jar` | 235577 | 8163135 | Etkin |
| TxniLib | `txnilib-neoforge-1.0.24-1.21.1.jar` | 1104882 | 6533725 | Etkin |
| Universal Bulk Storage Cell | `universalbulkcell-1.1.0-1.21.1.jar` | 1657375 | 8942690 | Etkin |
| Visual Workbench | `VisualWorkbench-v21.1.2-1.21.1-NeoForge.jar` | 500273 | 8793655 | Etkin |
| WorldEdit | `worldedit-mod-7.3.8.jar` | 225608 | 5830452 | Etkin |
| YUNG's API (NeoForge) [1.20.4-1.21.1 ONLY] | `YungsApi-1.21.1-NeoForge-5.1.9.jar` | 1015100 | 8894736 | Etkin |
| YUNG's Better Caves (Forge/NeoForge) | `YungsBetterCaves-1.21.1-NeoForge-3.1.6.jar` | 340583 | 8806071 | Etkin |
| YUNG's Better Desert Temples (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterDesertTemples-1.21.1-NeoForge-4.1.5.jar` | 1015114 | 6276955 | Etkin |
| YUNG's Better Dungeons (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterDungeons-1.21.1-NeoForge-5.1.4.jar` | 1015112 | 5954804 | Etkin |
| YUNG's Better End Island (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterEndIsland-1.21.1-NeoForge-3.1.2.jar` | 1015127 | 6300968 | Etkin |
| YUNG's Better Jungle Temples (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterJungleTemples-1.21.1-NeoForge-3.1.2.jar` | 1015123 | 5924482 | Etkin |
| YUNG's Better Mineshafts (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterMineshafts-1.21.1-NeoForge-5.1.1.jar` | 1015096 | 5812193 | Etkin |
| YUNG's Better Nether Fortresses (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterNetherFortresses-1.21.1-NeoForge-3.1.5.jar` | 1015118 | 6606621 | Etkin |
| YUNG's Better Ocean Monuments (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterOceanMonuments-1.21.1-NeoForge-4.1.2.jar` | 1015115 | 5924487 | Etkin |
| YUNG's Better Strongholds (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterStrongholds-1.21.1-NeoForge-5.1.3.jar` | 1015105 | 6272264 | Etkin |
| YUNG's Better Witch Huts (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsBetterWitchHuts-1.21.1-NeoForge-4.1.1.jar` | 1015144 | 5812532 | Etkin |
| YUNG's Cave Biomes (Forge/NeoForge) | `YungsCaveBiomes-1.21.1-NeoForge-3.1.1.jar` | 1111586 | 6913179 | Etkin |
| YUNG's Extras (NeoForge) [1.20.4 - 1.21.1 ONLY] | `YungsExtras-1.21.1-NeoForge-5.1.1.jar` | 1015146 | 5812546 | Etkin |
| Zeta | `Zeta-1.1-41.jar` | 968868 | 9804404 | Etkin |

## Resource pack dosyaları (5)

| Ad | Dosya | CurseForge Project ID | File ID | Durum |
|---|---|---:|---:|---|
| AE2 Blackout | `AE2Blackout-V1.3.2.zip` | 1060372 | 10084316 | Etkin |
| BBL Colors - Connected Textures | `BBL-Colors-Connected-Textures_2.0.zip` | 1271095 | 7441335 | Etkin |
| Clear Glass with Connected Textures! [16x] | `Clear Glass Pack 1.21.zip` | 286633 | 5431060 | Etkin |
| Connected Textures By Blond | `Connected Textures By Blond 26.2 - 1.14 - 1.0.0.zip` | 1572682 | 8238804 | Etkin |
| MC Connected CTM | `MC Connected CTM v1.6-1.21.1.zip` | 435198 | 6021419 | Etkin |

## Shader pack dosyaları (4)

| Ad | Dosya | CurseForge Project ID | File ID | Durum |
|---|---|---:|---:|---|
| AstraLex Shaders | `§r§lAstra§4§lLex§r§l_By_LexBoosT_§4§lV93.0§r§l.zip` | 406081 | 5434888 | Etkin |
| Bliss Shaders | `Bliss_v2.1.2_(Chocapic13_Shaders_edit).zip` | 610844 | 7251787 | Etkin |
| Complementary Shaders - Unbound | `ComplementaryUnbound_r5.8.1.zip` | 385587 | 8123288 | Etkin |
| Photon Shader | `photon_v1.3b.zip` | 1312687 | 7927503 | Etkin |

## Güncelleme kuralı

1. CurseForge instance güncellendikten sonra `tools/refresh-from-instance.ps1` ile kilit ve manifest yenilenir.
2. `tools/update-mod-list.ps1` çalıştırılarak bu liste yeniden üretilir.
3. Değişiklikler test edilip GitHub ana deposuna gönderilir.

Paketin makineye uygulanması ve iki bilgisayarlı çalışma düzeni için [Workspace Sync](../docs/WORKSPACE_SYNC.md) belgesine bakın.
