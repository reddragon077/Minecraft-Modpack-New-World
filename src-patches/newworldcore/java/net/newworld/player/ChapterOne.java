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
    private static final String LAB="kubejs:research_console", ARCHIVE="kubejs:archive_console";
    private static final List<BlockPos> BRIDGE=List.of(new BlockPos(0,112,-15),
            new BlockPos(12,112,-20),new BlockPos(-5,112,-20));
    private static final Set<String> ERRORS=new HashSet<>();
    private static final String NEED_ROOM="5×4×5 kapalı oda • Ortadaki ışığın üstüne konsol koy, demir kapıyı kapat.";
    private static final String NEED_METAL="Metal yatağına yaklaş, Tarama → Jeolojik tarama yap. Aynı ham metali getir.";
    private static final String NEED_SITE="Yapının yanında Tarama → Yapı taraması yap, Keşifler → Hedef ile o yapıyı seç.";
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
            award(p,"aboard");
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
                    "lab ARS → Kurtarma → Saha laboratuvarı. Merkezde konsola boş elle dokun.",
                    "grid Laboratuvar • Bakır külçesi → devre kartları. Kömür → FE.",
                    "metals Laboratuvar • Metal Survey + aynı ham metal → döküm kalıpları.",
                    "casting Dökümhane • Kontrolcü, 1–3 yüksek fırın ve aynı ham metal.",
                    "patterns Laboratuvar • Kızıltaş → tanımlama çipleri. Replication ağını kur.",
                    "network Laboratuvar • Mekanism Basic Control Circuit → ME kartları.",
                    "map Seyir arşivi • Saha yapısını TARGET seç. Kâğıt → L2.",
                    "archive Seyir arşivi • Aynı hedef + ametist parçası → L3.",
                    "mined Mining • Chip Storage'a örüntü kaydet ve bir blok çıkart. Gemide bekle.",
                    "automation Laboratuvar • Döküm ve ME sonrası Logic Processor → otomasyon.",
                    "synthesis Laboratuvar • İlk kazımdan sonra Fluix Crystal → sentez.",
                    "replicator Replicator Motor ve Replicator üret.",
                    "complete Seyir arşivi • Ana görevleri bitir, 1k ME Item Storage Cell göster.")) {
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
        if (!LAB.equals(block) && !ARCHIVE.equals(block)) return;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator() || !p.mayBuild()) return;
        try { p.sendSystemMessage(Component.literal("§bNW 01 §f"+run(p,e.getPos()))); }
        catch (Exception ex) { report(ex); p.sendSystemMessage(Component.literal("Konsol bağlantısı kurulamadı.")); }
    }
    static String run(ServerPlayer p,BlockPos pos) throws Exception {
        var level=p.serverLevel();
        var link=PlayerShipLink0680.resolve(p);
        if (!aboard(link)) return "Kendi geminde olmalısın.";
        var ship=link.ship().id();
        var controller=BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).toString();
        if (!LAB.equals(controller) && !ARCHIVE.equals(controller)) return "Konsol bulunamadı.";
        if (ProductionChamber.checkRoom(level,pos,false)==0) return NEED_ROOM;
        award(p,"aboard");
        String in=BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString();
        if (ARCHIVE.equals(controller)) {
            if (done(p,"grid")) award(p,"archive_room");
            if (p.getMainHandItem().isEmpty())
                return done(p,"grid") ? "Arşiv hazır • Kağıt ile L2, ametistle L3, sıçrama çipiyle rota." : "Arşiv bağlı • Önce laboratuvarda güç devresi bas.";
            if (in.startsWith("kubejs:infinity_")) return Expedition.chart(p,in);
            if (in.equals("minecraft:compass") || in.equals("kubejs:field_compass")) { Expedition.menu(p); return "Rota listesinden bir hedef seç."; }
            return archive(p,ship,in);
        }
        if (!done(p,"grid") && !done(p,"horizon"))
            return "Önce Hayatta Kalma ve Overworld günlüklerini izle. Açık havada kapıdan önce 32, sonra 96 blok uzaklaş.";
        award(p,"console");
        award(p,"lab");
        if (ShipRoomRegistry.feIoModules(ship)<1) return "FE odasında SCAN ve INTEGRATE yap. Depo ve I/O gerekli.";
        String refit=ExpeditionKit.refit(p);
        if(refit!=null)return refit;
        int fuel=CrewSkills.has(p,"muhendislik","fuel")?13200:12000;
        if (p.getMainHandItem().isEmpty()) return "Laboratuvar hazır. Bakır → devre, kömür → "+fuel+" FE. Ayrıntılar /nw1";
        if (in.equals("minecraft:coal") || in.equals("minecraft:charcoal")) {
            if (LongFEEnergySystem.add(level,ship,fuel,true)!=fuel) return "FE deposunda "+fuel+" FE boş yer gerekli.";
            if (LongFEEnergySystem.add(level,ship,fuel,false)!=fuel) return "Şarj başarısız.";
            p.getMainHandItem().shrink(1);
            return "+"+fuel+" FE • "+LongFEEnergySystem.getEnergy(level,ship)+" FE";
        }
        if (in.equals("minecraft:copper_ingot")) return print(p,ship,"grid","grid_board",4,1000);
        if (!done(p,"grid")) return "Bakır külçesiyle başla. Kömürle şarj et. /nw1";
        if (ProductionChamber.PRODUCTS.containsKey(in)) {
            var row=NavigationDiscoverySavedData.get(level).state(ship);
            for (var item:((Map<?,?>)PlayerOverview0670.field(row,"discoveries")).values()) {
                if (item instanceof Discovery d && "GEOLOGY".equals(d.kind) && d.visited
                        && in.equals(d.primaryResource) && Navigation0610DiscoveryRuntime.analysisLevel(d)>0)
                    return print(p,ship,"metals","metal_die",3,3000);
            }
            return NEED_METAL;
        }
        if (!done(p,"metals")) return NEED_METAL;
        if (in.equals("minecraft:redstone")) return print(p,ship,"patterns","pattern_board",4,3000);
        if (in.equals("mekanism:basic_control_circuit")) return print(p,ship,"network","network_board",6,5000);
        if (in.equals("ae2:logic_processor")) {
            if (!done(p,"network") || !done(p,"casting")) return "Önce ME kartı bas ve dökümhanede metal işle.";
            return print(p,ship,"automation","automation_board",6,8000);
        }
        if (in.equals("ae2:fluix_crystal")) {
            if (!done(p,"patterns") || !done(p,"automation") || !done(p,"mined"))
                return "Tanımlama, otomasyon ve Mining Module ile ilk kazım gerekli.";
            return print(p,ship,"synthesis","synthesis_board",4,10000);
        }
        return "Kızıltaş • Basic Control Circuit • Logic Processor • Fluix Crystal. Ayrıntılar /nw1";
    }

    private static String archive(ServerPlayer p,String ship,String in) throws Exception {
        if (!done(p,"grid")) return "Önce laboratuvarda bakır külçesiyle devre bas.";
        if (in.equals("ae2:item_storage_cell_1k")) {
            if (!done(p,"archive") || !done(p,"synthesis")) return "Önce yapı analizini ve sentezi tamamla. /nw1";
            if (!done(p,"replicator") || !done(p,"recycle")) return "Önce Disintegrator ve Replicator üret.";
            if (!done(p,"terminal") || !done(p,"drive")) return "ME Drive ve ME Terminal gerekli.";
            if (!done(p,"factory") || !done(p,"stellar") || !done(p,"node"))
                return "Pity Machine Frame, Stellar Fabricator ve FE Node Module görevlerini kontrol et.";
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
        int cost=second?6000:2000;
        if(CrewSkills.has(p,"kesif",second?"decode":"survey"))cost=cost*80/100;
        if (!power(p,ship,cost,true) || !power(p,ship,cost,false)) return "FE yetersiz. Laboratuvarda kömür kullan.";
        if (!Navigation0610DiscoveryRuntime.upgradeAnalysis(db,ship,key,next,System.currentTimeMillis(),"FIELD")) {
            LongFEEnergySystem.add(p.serverLevel(),ship,cost,false);
            return "Hedef güncellenemedi.";
        }
        p.getMainHandItem().shrink(1);
        award(p,second?"archive":"map");
        return d.label+" • L"+next+(second?" • Derin analiz tamamlandı.":" • Ametist parçasıyla incele.");
    }
    private static boolean power(ServerPlayer p,String ship,int cost,boolean simulate) {
        return ShipRoomRegistry.feIoModules(ship)>0 && LongFEEnergySystem.consume(p.serverLevel(),ship,cost,
                ShipRoomRegistry.feEmergencyReserve(ship),simulate)==cost;
    }
    private static String print(ServerPlayer p,String ship,String node,String output,int amount,int cost) {
        cost=cost*CrewSkills.efficiency(p,"press","yield")/100;
        var item=BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("kubejs:"+output));
        if (item.isEmpty() || entry(p,node)==null) return "Paket verisi eksik.";
        if (p.getInventory().getFreeSlot()<0) return "Bir envanter yuvası boşalt.";
        if (!power(p,ship,cost,true) || !power(p,ship,cost,false)) return cost+" FE gerekli. Laboratuvarda kömür kullan.";
        p.getMainHandItem().shrink(1);
        ItemStack result=new ItemStack(item.get(),amount);
        String text=amount+" × "+result.getHoverName().getString()+" • "+cost+" FE";
        if (!p.addItem(result)) p.drop(result,false);
        award(p,node);
        return text+" • /nw1";
    }
}
