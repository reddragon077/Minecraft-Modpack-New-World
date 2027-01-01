package net.newworld.player;

import java.util.*;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.newworld.core.*;
import net.newworld.navigation.Navigation0610DiscoveryRuntime;
import net.newworld.navigation.NavigationDiscoverySavedData;
import net.newworld.navigation.NavigationDiscoverySavedData.Discovery;

/** The server awards evidence, never a checkbox, an inventory scan or a client packet. */
@EventBusSubscriber(modid="newworldcore")
public final class ChapterOne {
    private ChapterOne() {}
    static final int MAP_FE=2000, DECODE_FE=6000;
    private static final String LAB="kubejs:research_console", ARCHIVE="kubejs:archive_console";
    private static final List<BlockPos> BRIDGE=List.of(new BlockPos(0,112,-15),
            new BlockPos(12,112,-20),new BlockPos(-5,112,-20));
    private static final Set<String> ERRORS=new HashSet<>();
    private static final String NEED_ROOM="5×4×5 kapalı oda • Ortadaki ışığın üstüne konsol koy, demir kapıyı kapat.";
    private static final String NEED_METAL="Metal yatağına yaklaş, Tarama → Jeolojik tarama yap. Aynı ham metali getir.";
    private static final String NEED_SITE="Yapının yanında tarama yap. Kayıtlar’dan hedef seç.";
    private static void report(Exception ex) {
        if (ERRORS.add(ex.getClass().getName())) System.err.println("[NewWorld] Chapter 1: "+ex);
    }
    static AdvancementHolder entry(ServerPlayer p,String node) {
        return p.server.getAdvancements().get(ResourceLocation.parse("newworldcore:chapter1/"+node));
    }
    static boolean done(ServerPlayer p,String node) {
        var a=entry(p,node);
        return a!=null && p.getAdvancements().getOrStartProgress(a).isDone();
    }
    static void award(ServerPlayer p,String node) {
        var a=entry(p,node);
        if (a!=null && !p.getAdvancements().getOrStartProgress(a).isDone()) p.getAdvancements().award(a,"verified");
    }

    @SubscribeEvent
    public static void poll(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || p.tickCount%40!=0
                || !"dwm".equals(p.level().dimension().location().getNamespace())) return;
        try {
            var link=PlayerShipLink0680.resolve(p);
            if (!aboard(link)) return;
            String ship=link.ship().id();
            var level=p.serverLevel();
            if (!done(p,"aboard") || p.tickCount%200==0) bindBridge(level,ship,false);
            MatrixBank.unlock(p,ship);
            award(p,"aboard");
            StarterPower.poll(p,ship);
            if (!done(p,"mined") && done(p,"patterns") && !PlayerMining0700.sample(p).yields().isEmpty()) award(p,"mined");
        } catch (Exception ex) { report(ex); }
    }
    // Only the three original sockets in a newly created bridge need to load chunks.
    // Subsequent owner checks must not load an unattended room.
    static void bindBridge(net.minecraft.server.level.ServerLevel level,String ship,boolean fresh) {
        for (var pos:BRIDGE) {
            if (fresh) {
                for(int dx=-1;dx<=1;dx++) for(int dz=-1;dz<=1;dz++)
                    level.getChunk((pos.getX()>>4)+dx,(pos.getZ()>>4)+dz);
            }
            if (!level.hasChunksAt(pos.offset(-16,-16,-16),pos.offset(16,16,16))) continue;
            if (level.getBlockEntity(pos) instanceof RoomControllerBlockEntity be
                    && be.isIntegrated() && !ship.equals(be.tardisId()) && be.scanRoom()) be.integrate();
        }
    }
    private static boolean aboard(PlayerShipLink0680.Resolution link) {
        return link.ship()!=null && link.snapshot().allowed() && "ON BOARD".equals(link.snapshot().reason());
    }
    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("nw1").executes(ctx->{
            var p=ctx.getSource().getPlayerOrException();
            p.sendSystemMessage(Component.literal("§bNEW WORLD 01 §f• FTB Quests  /  Başarımlar → Kurtarma"));
            for (String line:List.of("aboard Yeni dünyada köprüde uyanırsın. Eski kayıtta kendi gemine gir.",
                    "bench Sefer → Dış kapıdan in. Odun topla, geri dön ve çalışma masası kur.",
                    "field_pack Hayatta Kalma • Fırın, taş kazma, meşale ve fıçı hazırla.",
                    "horizon Overworld • Dış kapıdan açık havada önce 32, sonra 96 blok uzaklaş.",
                    "echo_data Yeryüzü • N → Sefer → Sinyal. Işıklı izin yanında kayıtları en eskiden başlat.",
                    "lab Bakım fıçısındaki araştırma konsolunu ara kata yerleştir ve aç.",
                    "grid Laboratuvar • Odun kömürü → devre kartları. Çalışan Powah → FE. Warp matrisi → WE.",
                    "metals Laboratuvar • Jeolojik tarama + aynı ham metal → döküm kalıpları.",
                    "casting Dökümhane • PMW çoklu blok, musluk ve kalıplı masa. Soğuyunca masadan al.",
                    "patterns Laboratuvar • Kızıltaş → örüntü kartları. Hazır Replication ağını kullan.",
                    "network Laboratuvar • Powah enerjili çelik → ME kartları.",
                    "map Seyir arşivi • Kayıtlar’dan yapı seç. Kâğıt → L2.",
                    "archive Seyir arşivi • Aynı hedef + ametist parçası → L3.",
                    "mined Mining • Chip Storage'a örüntü kaydet ve bir blok çıkart. Gemide bekle.",
                    "automation Laboratuvar • Döküm ve ME sonrası Logic Processor → otomasyon.",
                    "synthesis Laboratuvar • İlk kazımdan sonra Fluix Crystal → sentez.",
                    "replicator Replicator Motor ve Replicator üret.",
                    "complete Seyir arşivi • Ana görevleri bitir, 1k ME hücresini doğrula.")) {
                int sep=line.indexOf(' ');
                boolean ok=done(p,line.substring(0,sep));
                p.sendSystemMessage(Component.literal((ok?"§a✓ ":"§7○ ")+line.substring(sep+1)));
            }
            return 1;
        }));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand()!=InteractionHand.MAIN_HAND || e.getEntity().isShiftKeyDown()
                || e.getUseBlock()==TriState.FALSE || e.getUseItem()==TriState.FALSE) return;
        String block=BuiltInRegistries.BLOCK.getKey(e.getLevel().getBlockState(e.getPos()).getBlock()).toString();
        if(e.getLevel().getBlockState(e.getPos()).is(FieldSites.PANEL)
                && e.getEntity() instanceof ServerPlayer user && user.canInteractWithBlock(e.getPos(),0)
                && done(user,"echo_data")&&FieldSites.at(user,e.getPos())>=0&&!user.isSpectator()){
            e.setCancellationResult(InteractionResult.SUCCESS);
            e.setCanceled(true);
            DeckMenu.open(user,e.getPos(),"echo");
            return;
        }
        if (!LAB.equals(block) && !ARCHIVE.equals(block)) return;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.mayBuild()) return;
        if(DeckBlocks.demo(p)){
            DeckMenu.open(p,e.getPos(),LAB.equals(block)?"lab":"archive");
            return;
        }
        int kind=LAB.equals(block)?StationMenu.LAB:StationMenu.ARCHIVE;
        if(kind==StationMenu.LAB){
            int assembly=LabAssembly.identify(p.serverLevel(),e.getPos(),e.getPos());
            if(assembly>=0)kind=assembly;
        }
        StationMenu.open(p,e.getPos(),e.getPos(),kind);
    }
    static String run(ServerPlayer p,BlockPos pos,StationSlots tray) throws Exception {
        var level=p.serverLevel();
        var link=PlayerShipLink0680.resolve(p);
        if (!aboard(link)) return "Kendi geminde olmalısın.";
        var ship=link.ship().id();
        var controller=BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString();
        if (!LAB.equals(controller) && !ARCHIVE.equals(controller)) return "Konsol bulunamadı.";

        award(p,"aboard");
        String in=BuiltInRegistries.ITEM.getKey(tray.input().getItem()).toString();
        if (ARCHIVE.equals(controller)) {
            if (!done(p,"power") && !done(p,"archive_room")) return "Önce Powah reaktörünü çalıştır.";
            if (done(p,"grid")) award(p,"archive_room");
            if (tray.input().isEmpty())
                return done(p,"grid") ? "Arşiv hazır • Kağıt ile L2, ametistle L3, sıçrama çipiyle rota." : "Arşiv bağlı • Önce laboratuvarda güç devresi bas.";
            if (in.startsWith("kubejs:infinity_")) return Expedition.chart(p,in,tray.input());
            if (in.equals("minecraft:compass") || in.equals("kubejs:field_compass")) return "Gezegenler sekmesinden rota koşullarını incele.";
            return archive(p,ship,in,tray.input());
        }
        if (!ShipConstruction.surveyed(p))
            return "Önce İstasyon 11 sinyalini çöz, cam üret ve Powah reaktörünü çalıştır.";
        award(p,"console");
        award(p,"lab");
        if (ShipRoomRegistry.feIoModules(ship)<1) return "FE matrisini tara ve bütünleştir. Depo ve I/O gerekli.";
        String refit=ExpeditionKit.refit(p,tray);
        if(refit!=null)return refit;
        if (tray.input().isEmpty()) return "Odun kömürü → devre. FE için Powah, WE için Warp matrisi.";
        if (WarpFeed.accepts(in) && !(in.equals("kubejs:phase_crystal") && !done(p,"stability")))return WarpFeed.load(level,tray.input(),in);
        var advanced=Research.advanced(in);
        if(!advanced.isEmpty())return Research.study(p,tray,advanced);
        if (in.equals("minecraft:redstone_block")) {
            if(WarpFeed.limit(level,10)<10)return WarpFeed.status(level);
            int cost=10*WarpEnergySystem.costForShip(ship);
            int stored=WarpEnergySystem.getEnergy(level);
            int max=WarpEnergySystem.capacityForShip(ship);
            if (max<stored+10) return "Warp matrisinde 10 WE boş yer gerekli.";
            if (cost<=0 || !power(p,ship,cost,true) || !power(p,ship,cost,false)) return "Rezerv üstü "+cost+" FE gerekiyor.";
            var bank=p.server.overworld().getDataStorage().computeIfAbsent(WarpEnergySavedData.FACTORY,WarpEnergySavedData.DATA_NAME);
            bank.addEnergy(ship,10,max);
            WarpFeed.use(level,stored,bank.getEnergy(ship));
            tray.input().shrink(1);
            return "Yedek dönüşüm • "+cost+" FE ve bir kızıltaş bloğu → 10 WE";
        }
        if (in.equals("minecraft:charcoal") || in.equals("minecraft:copper_ingot")) return print(p,tray,ship,"grid");
        if (!done(p,"grid")) return "Odun kömürüyle başla. Powah reaktörünü besle. /nw1";
        if (ProductionChamber.PRODUCTS.containsKey(in)) {
            if (!done(p,"power") && !done(p,"metals")) return "Önce alt kattaki Powah reaktörünü çalıştır.";
            var row=NavigationDiscoverySavedData.get(level).state(ship);
            for (var item:((Map<?,?>)PlayerOverview0670.field(row,"discoveries")).values()) {
                if (item instanceof Discovery d && "GEOLOGY".equals(d.kind) && d.visited
                        && in.equals(d.primaryResource) && Navigation0610DiscoveryRuntime.analysisLevel(d)>0)
                    return print(p,tray,ship,"metals");
            }
            return NEED_METAL;
        }
        if (!done(p,"metals")) return NEED_METAL;
        if (in.equals("minecraft:redstone")) return print(p,tray,ship,"patterns");
        if (in.equals("powah:steel_energized") && !done(p,"density"))return "Önce dielektrik kasa ile yoğunlaştırmayı araştır.";
        if (in.equals("powah:steel_energized")) return print(p,tray,ship,"network");
        if (in.equals("ae2:logic_processor")) {
            if (!done(p,"network") || !done(p,"casting") || !done(p,"terminal")) return "ME kartı bas, kurulu ME terminalini aç ve ilk dökümü bitir.";
            return print(p,tray,ship,"automation");
        }
        if (in.equals("ae2:fluix_crystal")) {
            if (!done(p,"patterns") || !done(p,"automation") || !done(p,"mined"))
                return "Tanımlama, otomasyon ve Mining Module ile ilk kazım gerekli.";
            return print(p,tray,ship,"synthesis");
        }
        return "Kızıltaş • Enerjilendirilmiş çelik • Logic Processor • Fluix Crystal. Ayrıntılar /nw1";
    }

    private static String archive(ServerPlayer p,String ship,String in,ItemStack input) throws Exception {
        if (!done(p,"grid")) return "Önce laboratuvarda odun kömürüyle devre bas.";
        if (in.equals("ae2:item_storage_cell_1k")) {
            if (!done(p,"archive") || !done(p,"synthesis")) return "Önce yapı analizini ve sentezi tamamla. /nw1";
            if (!done(p,"replicator") || !done(p,"recycle")) return "Önce ayrıştırıcıyı kullan ve Replicator üret.";
            if (!done(p,"terminal") || !done(p,"drive")) return "ME Drive ve ME Terminal gerekli.";
            if (!done(p,"factory") || !done(p,"node"))
                return "Pity Machine Frame ve FE Node Module görevlerini kontrol et.";
            award(p,"complete");
            return "Kurtarma tamamlandı. Hücre sende kaldı. Bir sonraki sinyal bu dünyadan gelmiyor.";
        }
        if (!in.equals("minecraft:paper") && !in.equals("minecraft:amethyst_shard")) return NEED_SITE;
        var db=NavigationDiscoverySavedData.get(p.serverLevel());
        var row=db.state(ship);
        var d=db.selected(ship);
        if (d==null || !"STRUCTURE".equals(d.kind) || !d.visited || !"FIELD".equals(d.source)
                || Navigation0610DiscoveryRuntime.analysisLevel(d)<1) return NEED_SITE;
        boolean second=in.equals("minecraft:amethyst_shard");
        int next=second?3:2;
        if (second && (!done(p,"map") || Navigation0610DiscoveryRuntime.analysisLevel(d)<2))
            return "Bu yapı için önce kâğıt kullan.";
        String key=(String)PlayerOverview0670.field(row,"selectedKey");
        if (Navigation0610DiscoveryRuntime.analysisLevel(d)>=next) {
            award(p,second?"archive":"map");
            return d.label+" • L"+next+" kayıtlı. Malzeme harcanmadı.";
        }
        int cost=second?DECODE_FE:MAP_FE;
        if(CrewSkills.has(p,"kesif",second?"decode":"survey"))cost=cost*80/100;
        if (!power(p,ship,cost,true) || !power(p,ship,cost,false)) return "FE yetersiz. Powah reaktörünü kontrol et.";
        if (!Navigation0610DiscoveryRuntime.upgradeAnalysis(db,ship,key,next,System.currentTimeMillis(),"FIELD")) {
            LongFEEnergySystem.add(p.serverLevel(),ship,cost,false);
            return "Hedef güncellenemedi.";
        }
        input.shrink(1);
        award(p,second?"archive":"map");
        return d.label+" • L"+next+(second?" • Derin analiz tamamlandı.":" • Ametist parçasıyla incele.");
    }
    private static boolean power(ServerPlayer p,String ship,int cost,boolean simulate) {
        return ShipRoomRegistry.feIoModules(ship)>0 && LongFEEnergySystem.consume(p.serverLevel(),ship,cost,
                ShipRoomRegistry.feEmergencyReserve(ship),simulate)==cost;
    }
    private static String print(ServerPlayer p,StationSlots tray,String ship,String node) {
        if(!done(p,node))return Research.begin(p,tray,node);
        var study=Research.find(node);
        int amount=study.count();
        int cost=study.repeatFe()*CrewSkills.efficiency(p,"press","yield")/100;
        var item=BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(study.id()));
        if (item.isEmpty() || entry(p,node)==null) return "Paket verisi eksik.";
        if (!tray.output().isEmpty()) return "Önce ürünü al.";
        if (!power(p,ship,cost,true) || !power(p,ship,cost,false)) return cost+" FE gerekli. Powah reaktörünü kontrol et.";
        tray.input().shrink(1);
        ItemStack result=new ItemStack(item.get(),amount);
        String text=amount+" × "+result.getHoverName().getString()+" • "+cost+" FE";
        tray.setItem(2,result);
        award(p,node);
        return text;
    }
}
