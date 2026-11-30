# 30 Kasım 2026 — mod güncelleme kaydı

Minecraft **1.21.1**, NeoForge **21.1.268**. Özellik buildleri NewWorldCore .72.1 ve DoctorWhoMod v5.8.19 olarak kaldı.

## Sonuç ve test kapsamı

- **126 mod güncellendi:** 125 CurseForge sürüm değişimi ve CC: Tweaked 1.116.1 → 1.122.0.
- JEI/Replication eklentilerinin istediği **3 kütüphane** eklendi: MezzConfig, Iskandert's Library, Another Config Manager.
- Kullanıcının yüklediği **CelesTech 0.1.12-alpha**, **Immersive Portals CE 6.1.3.1**, GeckoLib 4.9.5 ve loader 21.1.268 kilide işlendi. CelesTech JAR'ının iç sürümü 0.601.5; bu farklılık dosyanın bozuk olduğu anlamına gelmez. NewWorldCore tablet entegrasyonu yapılmadı.
- Kullanıcının kaldırdığı SecurityCraft tekrar kurulmadı. Önceki startup hatası kamera ChunkMap mixin'i ile ImmPtl'nin ChunkMap overwrite'ı arasındaydı; AllTheLeaks root neden olarak değerlendirilmedi.
- Oyun **ana menüye ulaştı**, ardından normal Quit Game ile kapatıldı. 30 Kasım 09:54, 347 yüklü mod kimliği (gömülü kütüphaneler dahil), 96.512 saniye açılış. Önceki crash tekrarlanmadı.
- KubeJS startup/client betikleri 0 hata / 0 uyarı ile yüklendi. **Dünya, sunucu, portal geçişi, tablet ve gemi etkileşimi henüz test edilmedi.** Eski özellik kabulleri korunur; bu bakım yeni kabul iddiası eklemez.
- İlk açılışta JEI eski ayarları `config/jei/client` dizinine taşıdı; kaldırılan anahtarlar için migration mesajları verdi ve kaynak/yedek dosyaları korudu. Eksik model/entity icon/Replication texture-path mesajları da mevcut; başarılı açılış, bütün logların temiz olduğu anlamına gelmez.

## Korunan sürümler

| Mod | Korunan sürüm | Bu turdaki karar |
|---|---|---|
| Sodium | 0.8.12+mc1.21.1 | CE'nin belgelenmiş renderer eşleşmesi korundu; 0.8.13 uygulanmadı |
| Forgified Fabric API | 0.116.14+2.3.0+1.21.1 | Portal dünya testi öncesi ağ modülü değiştirilmedi; 0.116.15+2.3.6 uygulanmadı |

FFA'nın mevcut gömülü networking sürümü 4.3.1+30a980d919, güncellemeninki 4.3.1+204211bf19. Mevcut dosyayı korumak her portal yolunun doğrulandığı anlamına gelmez. CurseForge'da **Update all**, bu iki bekleyen güncellemeyi de uygulayabilir; dünya testine kadar tek tek değerlendirin. Kaynak/shader paketleri ve bilinçli devre dışı REMI değiştirilmedi.

## Yedek ve yeniden kurulum

Runtime yedeği: `backups/mod-updates/2026-11-30-batch01`. Kullanıcı SecurityCraft'ı kaldırdıktan sonraki 5.244 dosya, toplam 1.261.498.016 bayt hash karşılaştırmasıyla doğrulandı: dört dünya, mods/config/defaultconfigs/kubejs ve metadata. Değiştirilen eski JAR'lar ayrıca `retired/` içinde; `applied-updates.json` ve kurulum journal'ı geri dönüş kapsamını gösterir. Dünyalar açılmadı, save/kullanıcı cooldown'u düzenlenmedi.

CF dosyaları indirilen boyut ve yayımlanan SHA-1 ile karşılaştırıldı. CC: Tweaked, yazarının artık [Modrinth'te yayımladığı](https://www.curseforge.com/minecraft/mc-mods/cc-tweaked) sürümden alındı: [1.122.0 / 2jhB1Ii4](https://modrinth.com/mod/cc-tweaked/version/2jhB1Ii4). SHA-512 ve kaynak URL `pack-lock.json.externalMods` içinde. Manifestte geçersiz CF -1 kaydı kullanılmaz; `tools/restore-external-mods.ps1`, apply ve paket oluşturma araçları bu pini işler. Üçüncü taraf JAR'ları GitHub'a eklenmez.

Envanter: 271 CF mod girdisi, 4 resource pack, 4 shader pack; 278 etkin / 1 devre dışı CF öğesi. Ayrıca 1 Modrinth modu ve 2 özel fork; runtime'da 273 etkin kök mod JAR'ı vardır. Gömülü modları sayan ana menüdeki 347 sayısı farklı bir ölçüdür.

Son doğrulamada save dosyaları, NewWorldCore ayarları ve iki özel JAR'ı kapsayan 4.216 korunan dosya yedekle aynı hash'i verdi. Kurulum aracı mevcut CC: Tweaked SHA-512 pinini doğruladı; paket oluşturucu dosyayı yeniden indirerek ZIP üretti. Arşiv manifesti ve içindeki üç JAR'ın hash'leri ayrıca kontrol edildi; dünyalar, launcher metadata, seçenekler, loglar ve yedekler arşive alınmadı. PowerShell araçlarının sözdizimi kontrolü geçti. Yeni özellik testleri bu bakımda tekrar çalıştırılmadı.

## Sıradaki tek toplu kontrol

### Aynı gün portal takibi

Kullanıcı dünyaya girdi ve CelesTech tabletinin ana ekranını açtı. Portal görünürken dünya görüntüsü tamamen karardı; HUD ve eldeki eşya görünmeye devam etti. Bu nedenle portal kabulü başarısızdır. CelesTech'in main framebuffer üzerinde çalışan kenar yumuşatması olası neden olarak ayrıştırıldı: yalnız `config/celestech-client.toml` içindeki `[suavizado] activo=false` uygulandı. Oyun editten önce kapalıydı; yeniden açılışta aynı portalın görüntüsü **henüz doğrulanmadı**.

Bu sorunu hedefleyen [topluluk yaması](https://www.curseforge.com/minecraft/mc-mods/celestech-immersive-portals-aeronautics) indirildi ve incelendi; gerçek 0.3.1 kodu yalnız CelesTech post-process efektini kapatıyor. JAR kurulmadı. Mevcut ayar aynı tanı denemesini sağlar. Config/log yedeği `backups/config-tests/portal-postprocess-20261130-01` içinde. Dünya/tablet ana ekranı gözlemi tüm tablet uygulamalarını, registry geçişini veya portal yolculuğunu doğrulamaz. Mod sürümleri ve önceki yedekler korundu.

1. Yeni açılışta aynı portala bakıp kenar yumuşatma kapalıyken siyah ekranın devam edip etmediğini kaydetme. Registry/missing-content uyarısı çıkarsa devam etmeden kaydetmeden çıkış ve log incelemesi.
2. Görüntü düzelirse CelesTech tabletinin uygulama ekranlarını kontrol etme; ana ekran zaten gözlendi.
3. Görüntü düzelirse normal TARDIS/ImmPtl portalından gidiş–dönüş ve boyut geçişi.
4. Gemi oyuncu arayüzünü ve bir temel terminal etkileşimini açma; önceki Navigation/Mining/Emergency test paketlerini tekrarlamama.

Bu dört kontrol tamamlanınca bakım dünya kabulü kayda alınır; yeni özellik çalışmaları daha önceki Aşama 12 açık kapsamından sürdürülür.

## Uygulanan dosya değişimleri

| Mod | Önce | Sonra |
|---|---|---|
| Advanced Peripherals | `AdvancedPeripherals-1.21.1-0.7.57b.jar` | `AdvancedPeripherals-1.21.1-0.7.62b.jar` |
| AdvancedAE | `AdvancedAE-1.6.11-1.21.1.jar` | `AdvancedAE-1.6.12-1.21.1.jar` |
| AE2 Useful Utilities | `AE2 Useful Utilities-1.21.1-1.0.1-NeoForge.jar` | `AE2-Useful-Utilities-1.21.1-1.0.3-NeoForge.jar` |
| AEInfinityBooster | `aeinfinitybooster-neoforge-1.21.1-1.0.0.58.jar` | `aeinfinitybooster-neoforge-2.1.2-mc1.21.1.jar` |
| AllTheLeaks (Memory Leak Fix) | `alltheleaks-1.1.10+1.21.1-neoforge.jar` | `alltheleaks-1.1.16-1.21.1-neoforge.jar` |
| AmbientSounds 6 | `AmbientSounds_NEOFORGE_v6.3.8_mc1.21.1.jar` | `AmbientSounds_NEOFORGE_v6.3.11_mc1.21.1.jar` |
| Another Config Manager | `Yeni zorunlu kütüphane` | `another_config_manager-1.1.0.0.0-neoforge-1.21.1.jar` |
| Apothic Attributes | `ApothicAttributes-1.21.1-2.9.1.jar` | `ApothicAttributes-1.21.1-2.11.0.jar` |
| Applied Energistics 2 | `appliedenergistics2-19.2.17.jar` | `appliedenergistics2-19.2.20.jar` |
| Applied Energistics 2 Wireless Terminals | `ae2wtlib-19.5.0.jar` | `ae2wtlib-19.5.1.jar` |
| Applied Experienced | `applied-experienced-1.21.1-1.3.2.jar` | `applied-experienced-1.21.1-1.4.0-build-15.jar` |
| Applied Flux | `AppliedFlux-1.21-2.1.5-neoforge.jar` | `AppliedFlux-1.21-2.1.7-neoforge.jar` |
| Applied Pneumatics | `appliedpneumatics-1.21.1-neoforge-1.0.8.jar` | `appliedpneumatics-1.21.1-neoforge-1.0.9.jar` |
| Applied Replicatics | `Applied-Replicatics-21.1-1.1.0.jar` | `Applied-Replicatics-21.1-1.2.3.jar` |
| Applied Soul | `appliedsoul-1.21.1-2.0.3.jar` | `appliedsoul-1.21.1-2.1.0-hotfix.jar` |
| Architectury API | `architectury-13.0.11-neoforge.jar` | `architectury-13.0.12-neoforge.jar` |
| Ars Nouveau | `ars_nouveau-1.21.1-5.12.1.jar` | `ars_nouveau-1.21.1-5.14.0.jar` |
| Artifacts | `artifacts-neoforge-13.2.1.jar` | `artifacts-neoforge-13.2.5.jar` |
| AStages | `astages-2.4.1-1.21.1.jar` | `astages-2.5.3-1.21.1.jar` |
| BadOptimizations | `BadOptimizations-2.4.1-1.21.1.jar` | `BadOptimizations-3.0.1-1.20.6-1.21.8.jar` |
| Balm | `balm-neoforge-1.21.1-21.0.63.jar` | `balm-neoforge-1.21.1-21.0.67.jar` |
| Better Archeology | `betterarcheology-neoforge-1.21.1-1.3.4.jar` | `betterarcheology-neoforge-1.21.1-1.3.9.jar` |
| Building Gadgets | `buildinggadgets2-1.3.9.jar` | `buildinggadgets2-21.1.1.jar` |
| CC: Tweaked (Modrinth) | `cc-tweaked-1.21.1-forge-1.116.1.jar` | `cc-tweaked-1.21.1-forge-1.122.0.jar` |
| ChoiceTheorem's Overhauled Village | `[Neoforge]ctov-3.6.3.jar` | `neoforge-ctov-1.21.1-3.6.4.jar` |
| Construction Sticks | `ConstructionSticks-1.21.1-1.4.1.jar` | `ConstructionSticks-1.21.1-1.5.0.jar` |
| Controlling | `Controlling-neoforge-1.21.1-19.0.5.jar` | `Controlling-neoforge-1.21.1-19.0.7.jar` |
| Create JEI Compat | `createjeicompat-1.0.2.jar` | `createjeicompat-1.0.3.jar` |
| CreativeCore | `CreativeCore_NEOFORGE_v2.13.41_mc1.21.1.jar` | `CreativeCore_NEOFORGE_v2.13.56_mc1.21.1.jar` |
| Cupboard | `cupboard-1.21.1-3.8.jar` | `cupboard-1.21.1-4.2.jar` |
| Curios API | `curios-neoforge-9.5.1+1.21.1.jar` | `curios-neoforge-9.6.1-1.21.1.jar` |
| Custom Machinery | `CustomMachinery-neoforge-1.21.1-0.10.69.jar` | `CustomMachinery-neoforge-1.21.1-0.10.78.jar` |
| Custom Machinery Ars Nouveau | `custom_machinery_ars-1.2.5.jar` | `custom_machinery_ars-1.2.6.jar` |
| Custom Machinery Mekanism | `CustomMachineryMekanism-1.21.1-1.4.16.jar` | `CustomMachineryMekanism-1.21.1-1.4.17.jar` |
| Ecologics | `ecologics-1.21.1-2.3.7.jar` | `Ecologics-NeoForge-1.21.1-2.3.12.jar` |
| EMI Loot | `emi_loot-0.7.9+1.21+neoforge.jar` | `emi_loot-0.7.10-1.21-neoforge.jar` |
| EMILink | `emilink-1.1.13.jar` | `emilink-21.1.16.jar` |
| Ender IO | `enderio-8.2.11-beta.jar` | `enderio-8.2.14-beta.jar` |
| Ender IO: Pressure Conduits | `eio_pressure_conduits-1.0.2-1.21.1.jar` | `eio_pressure_conduits-1.0.3-1.21.1.jar` |
| Entity Culling Fabric/Forge | `entityculling-neoforge-1.10.5-mc1.21.1.jar` | `entityculling-neoforge-1.12.2-mc1.21.1.jar` |
| Explorify – Dungeons & Structures | `Explorify v1.6.5.mod.jar` | `Explorify-v1.6.6.mod.jar` |
| ExtendedAE | `ExtendedAE-1.21-2.2.35-neoforge.jar` | `ExtendedAE-1.21-2.2.44-neoforge.jar` |
| ExtraLib | `ExtraLib-3.0.11-1.21.1-NeoForge.jar` | `ExtraLib-3.3.1-1.21.1-NeoForge.jar` |
| ExtraQuests [FTB Quests] | `ExtraQuests-1.7.0-1.21.1-NeoForge.jar` | `ExtraQuests-2.0.2-1.21.1-NeoForge.jar` |
| FramedBlocks | `FramedBlocks-10.6.1.jar` | `FramedBlocks-10.6.3.jar` |
| FTB Chunks (NeoForge) | `ftb-chunks-neoforge-2101.1.20.jar` | `ftb-chunks-neoforge-2101.1.24.jar` |
| FTB Filter System | `ftb-filter-system-neoforge-21.1.4.jar` | `ftb-filter-system-neoforge-21.1.5.jar` |
| FTB Library (NeoForge) | `ftb-library-neoforge-2101.1.33.jar` | `ftb-library-neoforge-2101.1.40.jar` |
| FTB Quests (NeoForge) | `ftb-quests-neoforge-2101.1.27.jar` | `ftb-quests-neoforge-2101.1.39.jar` |
| FTB Stuff & Things | `ftb-stuff-things-21.1.18.jar` | `ftb-stuff-things-21.1.19.jar` |
| FTB Teams (NeoForge) | `ftb-teams-neoforge-2101.1.10.jar` | `ftb-teams-neoforge-2101.1.12.jar` |
| FTB XMod Compat | `ftb-xmod-compat-neoforge-21.1.9.jar` | `ftb-xmod-compat-neoforge-21.1.14.jar` |
| Functional Storage | `functionalstorage-1.21.1-1.5.4.jar` | `functionalstorage-1.21.1-1.5.8.jar` |
| Fusion (Connected Textures) | `fusion-1.3.5-neoforge-mc1.21.1.jar` | `fusion-1.3.16-neoforge-mc1.21.1.jar` |
| Fzzy Config | `fzzy_config-0.7.6+1.21+neoforge.jar` | `fzzy_config-0.7.7+fix1+1.21+neoforge.jar` |
| Growth Accelerator Tiers | `growthacceleratortiers-1.0.4_neoforge_1.21.1.jar` | `growthacceleratortiers-2.0.1+1.21.1.jar` |
| GTBC's SpellLib/API | `gtbcs_spell_lib-1.5.0-1.21.1.jar` | `gtbcs_spell_lib-3.1.0-1.21.1.jar` |
| GuideME | `guideme-21.1.17.jar` | `guideme-21.1.22.jar` |
| Hostile Neural Networks | `HostileNeuralNetworks-1.21.1-6.4.2.jar` | `HostileNeuralNetworks-1.21.1-6.6.0.jar` |
| ImmediatelyFast | `ImmediatelyFast-NeoForge-1.6.11+1.21.1.jar` | `ImmediatelyFast-NeoForge-1.6.15+1.21.1.jar` |
| Industrial Foregoing | `industrialforegoing-1.21-3.6.38.jar` | `industrialforegoing-1.21-3.6.40.jar` |
| Industrial Hellscape | `industrialhellscape-1.0.3.jar` | `industrialhellscape-1.3.06.jar` |
| Iron's Lib | `irons_lib-1.21.1-2.1.0.jar` | `irons_lib-1.21.1-2.4.0.jar` |
| Iron's Spells 'n Spellbooks | `irons_spellbooks-1.21.1-3.16.2.jar` | `irons_spellbooks-1.21.1-3.16.4.jar` |
| Iskandert's Library | `Yeni zorunlu kütüphane` | `iska_lib-1.14.0.2.0-neoforge-1.21.1.jar` |
| Jade 🔍 | `Jade-1.21.1-NeoForge-15.10.5.jar` | `Jade-1.21.1-NeoForge-15.10.6.jar` |
| Jade Addons (Neo/Forge) | `JadeAddons-1.21.1-NeoForge-6.1.0.jar` | `JadeAddons-1.21.1-NeoForge-6.1.2.jar` |
| JEI / REI / EMI WorldGen | `jeiworldgen-neoforge-1.21.1-1.4.0.jar` | `jeiworldgen-neoforge-1.21.1-1.4.5.jar` |
| JEI Gateways | `jei_gateways-1.1.2+mc1.21.1.jar` | `jei_gateways-1.2-mc1.21.1.jar` |
| JEI QuickCraft | `jei-quickcraft-1.21.1-neoforge-1.0.jar` | `jei-quickcraft-1.21.1-neoforge-1.1.jar` |
| JEI Structures(EMI/JEI) | `jei_structures-1.21.1-1.4.jar` | `jei_structures-1.21.1-3.1fix.jar` |
| JourneyMap | `journeymap-neoforge-1.21.1-6.0.0.jar` | `journeymap-neoforge-1.21.1-6.0.10.jar` |
| Just Enough Breeding (JEBr) | `justenoughbreeding-neoforge-1.21.1-3.1.0.jar` | `justenoughbreeding-neoforge-1.21.1-3.3.1.jar` |
| Just Enough Items (JEI) | `jei-1.21.1-neoforge-19.39.0.368.jar` | `jei-1.21.1-neoforge-19.76.1.484.jar` |
| Just Enough Mekanism Multiblocks | `JustEnoughMekanismMultiblocks-1.21.1-7.15.jar` | `JustEnoughMekanismMultiblocks-1.21.1-7.23.jar` |
| Just Enough Resources (JER) | `JustEnoughResources-NeoForge-1.21.1-1.6.0.17.jar` | `JustEnoughResources-NeoForge-1.21.1-1.6.0.66.jar` |
| Kotlin for Forge | `kotlinforforge-5.12.0-all.jar` | `kotlinforforge-5.13.0-all.jar` |
| KubeJS | `kubejs-neoforge-2101.7.2-build.368.jar` | `kubejs-neoforge-2101.7.2-build.381.jar` |
| KubeJS Oritech | `kubejs_oritech-neoforge-1.21.1-0.4.4.jar` | `kubejs_oritech-neoforge-1.21.1-0.4.6.jar` |
| L_Ender 's Cataclysm | `L_Ender's Cataclysm 1.21.1-3.32.jar` | `L_Ender's Cataclysm 1.21.1-3.33.jar` |
| Lithostitched | `lithostitched-1.7.13-neoforge-21.1.jar` | `lithostitched-1.8.1-neoforge-21.1.jar` |
| Little Big Redstone | `little-big-redstone-1.9.4-1.21.1.jar` | `little-big-redstone-1.9.15-1.21.1.jar` |
| Logistics Network | `logisticsnetworks-1.21.1-1.10.1.jar` | `logisticsnetworks-1.21.1-1.18.1.jar` |
| Loot Integrations | `lootintegrations-1.21.1-4.7.jar` | `lootintegrations-1.21.1-4.9.jar` |
| Loot Integrations: Better Archeology | `lootintegrations_betterarcheology-1.2.jar` | `lootintegrations_betterarcheology-1.4.jar` |
| Loot Integrations: Born in Chaos | `lootintegrations_borninchaos-1.0.jar` | `lootintegrations_borninchaos-1.1.jar` |
| Loot Integrations: ChoiceTheorem's Overhauled Village & Immersive Structures | `lootintegrations_ctov-1.4.jar` | `lootintegrations_ctov-1.6.jar` |
| Lootr (Forge & NeoForge) | `lootr-neoforge-1.21.1-1.11.37.122.jar` | `lootr-neoforge-1.21.1-1.11.38.127.jar` |
| McJtyLib | `mcjtylib-1.21-9.0.21.jar` | `mcjtylib-1.21-9.0.23.jar` |
| ME Requester | `merequester-neoforge-1.21.1-1.4.3.jar` | `merequester-neoforge-1.21.1-1.5.1.jar` |
| MekaJadeUpgrades (Mekanism addon) | `mekajadeupgrade-1.3.jar` | `mekajadeupgrade-1.5-21.1.jar` |
| MezzConfig | `Yeni zorunlu kütüphane` | `mezz_config-1.21.1-neoforge-0.7.1-standalone.jar` |
| ModernFix | `modernfix-neoforge-5.27.20+mc1.21.1.jar` | `modernfix-neoforge-5.28.0-mc1.21.1.jar` |
| Modular Routers | `modular-routers-13.2.6+mc1.21.1.jar` | `modular-routers-13.2.7+mc1.21.1.jar` |
| Moonlight Lib | `moonlight-neoforge-1.21.1-3.1.1.jar` | `moonlight-1.21.1-3.8.5-neoforge.jar` |
| Naturalist | `naturalist-1.0.2-neoforge-1.21.1.jar` | `naturalist-2.0.7-neoforge-1.21.1.jar` |
| Nature's Spirit | `natures_spirit-2.2.5-1.21.1.jar` | `natures_spirit-2.3.2-1.21.1.jar` |
| NeoSync | `NeoSync-1.21.1-1.2.1.jar` | `NeoSync-1.21.1-1.7.8.jar` |
| Oritech | `oritech-neoforge-1.21.1-1.2.9.jar` | `oritech-neoforge-1.21.1-1.2.14.jar` |
| Placebo | `Placebo-1.21.1-9.9.1.jar` | `Placebo-1.21.1-9.9.4.jar` |
| PneumaticCraft: Repressurized | `pneumaticcraft-repressurized-8.2.20+mc1.21.1.jar` | `pneumaticcraft-repressurized-8.2.24-mc1.21.1.jar` |
| Productive Metalworks | `productivemetalworks-1.21.1-1.15.0.jar` | `productivemetalworks-1.21.1-1.15.1.jar` |
| Pufferfish's Attributes [Fabric & Forge & NeoForge] | `puffish_attributes-0.8.2-1.21-neoforge.jar` | `puffish_attributes-0.8.4-1.21-neoforge.jar` |
| Pufferfish's Skills [Fabric & Forge & NeoForge] | `puffish_skills-0.18.1-1.21-neoforge.jar` | `puffish_skills-0.19.2-1.21-neoforge.jar` |
| Puzzles Lib | `PuzzlesLib-v21.1.52-1.21.1-NeoForge.jar` | `puzzleslib-v21.1.66-mc1.21.1+neoforge.jar` |
| Quark | `Quark-4.1-482.jar` | `Quark-4.1-489.jar` |
| Regions Unexplored | `regions-unexplored-0.6.2-neoforge-21.1.jar` | `regions-unexplored-0.6.3-neoforge-21.1.jar` |
| ReplicateMekanism | `replicatemekanism-1.0.7 - release.jar` | `replicatemekanism-neoforge-1.21.1-1.5.6.jar` |
| Replication | `Replication-1.21.1-1.2.7.jar` | `Replication-1.21.1-1.2.8.jar` |
| Replication AE2 Bridge | `rep_ae2_bridge-1.8.0.0.0-neoforge-1.21.1.jar` | `rep_ae2_bridge-3.2.0.3.0-neoforge-1.21.1.jar` |
| Replication Upgrade | `rep_up-1.0.0.0.1-neoforge-1.21.1.jar` | `rep_up-1.0.0.1.0-neoforge-1.21.1.jar` |
| RFTools Base | `rftoolsbase-1.21-6.0.11.jar` | `rftoolsbase-1.21-6.0.13.jar` |
| RFTools Utility | `rftoolsutility-1.21-7.0.12.jar` | `rftoolsutility-1.21-7.0.15.jar` |
| ShatterLib \| OctoLib | `OctoLib-NEOFORGE-0.6.2+1.21.jar` | `OctoLib-NEOFORGE-0.6.3.3-1.21.jar` |
| Sophisticated Backpacks | `sophisticatedbackpacks-1.21.1-3.25.70.1985.jar` | `sophisticatedbackpacks-1.21.1-3.26.23.2263.jar` |
| Sophisticated Core | `sophisticatedcore-1.21.1-1.4.73.2151.jar` | `sophisticatedcore-1.21.1-1.5.44.2506.jar` |
| Sophisticated JEI Index | `sophisticated_jei_index-1.1.0-neoforge-1.21.1.jar` | `sophisticated_jei_index-1.2.4+1.21.1.jar` |
| Sophisticated Storage | `sophisticatedstorage-1.21.1-1.5.76.1972.jar` | `sophisticatedstorage-1.21.1-1.6.24.2256.jar` |
| Sound Physics Remastered | `sound-physics-remastered-neoforge-1.21.1-1.5.1.jar` | `sound-physics-remastered-neoforge-1.21.1-1.5.2.jar` |
| SuperMartijn642's Core Lib | `supermartijn642corelib-1.1.21-neoforge-mc1.21.jar` | `supermartijn642corelib-1.1.26b-neoforge-mc1.21.jar` |
| Supplementaries | `supplementaries-neoforge-1.21.1-3.8.0.jar` | `supplementaries-1.21.1-4.1.4-neoforge.jar` |
| Tesseract API (NeoForge) | `tesseract-api-neoforge-1.12.8-1.21.1.jar` | `tesseract-api-neoforge-1.12.23-1.21.1.jar` |
| Titanium | `titanium-1.21-4.0.43.jar` | `titanium-1.21-4.0.56.jar` |
| Torchmaster | `torchmaster-neoforge-1.21.1-21.1.9.jar` | `torchmaster-neoforge-1.21.1-21.1.13.jar` |
| Towns and Towers | `t_and_t-neoforge-fabric-1.13.9+1.21.1.jar` | `t_and_t-fabric-neoforge-1.13.11.jar` |
| Visual Workbench | `VisualWorkbench-v21.1.1-1.21.1-NeoForge.jar` | `VisualWorkbench-v21.1.2-1.21.1-NeoForge.jar` |
| YUNG's API (NeoForge) [1.20.4-1.21.1 ONLY] | `YungsApi-1.21.1-NeoForge-5.1.6.jar` | `YungsApi-1.21.1-NeoForge-5.1.9.jar` |
| YUNG's Better Caves (Forge/NeoForge) | `YungsBetterCaves-1.21.1-NeoForge-3.1.4.jar` | `YungsBetterCaves-1.21.1-NeoForge-3.1.6.jar` |
| Zeta | `Zeta-1.1-40.jar` | `Zeta-1.1-41.jar` |
