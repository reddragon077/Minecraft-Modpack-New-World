package net.newworld.player;

import java.util.*;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.newworld.core.WarpEnergySystem;
import net.newworld.core.WarpEnergySavedData;
import net.puffish.skillsmod.api.SkillsAPI;
import static net.newworld.player.ChapterOne.*;

/** Survey exits always use the current physical exterior. */
@EventBusSubscriber(modid="newworldcore")
public final class Expedition {
    private Expedition() {}
    private static final String TAG="NewWorldEcho1";
    record Route(String name,String id,String material,String label,String log) {
        String key(){return id.split(":")[1];}
        ResourceKey<Level> world(){return ResourceKey.create(Registries.DIMENSION,ResourceLocation.parse(id));}
    }
    static final List<String> CHART_GATES=List.of("Sıçrama hesabı","ME bağlantı kartı","Analiz L2","Sentez","01 İlk sinyal");
    static final List<Route> ROUTES=List.of(
        new Route("Köz","sefer:koz","minecraft:red_sand","kızıl kum","Camlaşmış kumda bir el izi var. Avucunu bastırınca iki çizgi de aynı yerde bitiyor."),
        new Route("Kırağı","sefer:kiragi","minecraft:snowball","kar topu","Buzun içindeki ses seni bir numarayla çağırıyor. İkinci ses cevap veriyor. Sen henüz konuşmadın."),
        new Route("Arşiv","sefer:arsiv","minecraft:sand","kum","Kum taneleri bir yıldız haritası çiziyor. Gözlemcilerin kayıtlarında senin hücren içeriden açılmış."),
        new Route("Yarık","sefer:yarik","minecraft:cobblestone","kırık taş","Taştan çıkan kayıt, kaçışından bir dakika önce gemiden gönderilmiş. 'Kapıyı açık bıraktım.'"),
        new Route("Yankı","ikincievren:yanki","minecraft:dirt","toprak","Evren II • Sensörlerde iki mürettebat. Öteki yaşam sinyali gemiye ait. Seni kaçıranların dilinde adı, Tanık."));
    static CompoundTag state(ServerPlayer p) {
        var data=p.getPersistentData();
        if (!data.contains("PlayerPersisted")) data.put("PlayerPersisted",new CompoundTag());
        var root=data.getCompound("PlayerPersisted");
        if (!root.contains(TAG)) root.put(TAG,new CompoundTag());
        return root.getCompound(TAG);
    }
    private static void say(ServerPlayer p,String text) {
        p.sendSystemMessage(Component.literal("§b◇ TANIK §r"+text));
    }
    private static Item item(String id) {return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));}
    static void give(ServerPlayer p,String id,int count) {
        var stack=new ItemStack(item(id),count);
        if (!p.addItem(stack)) p.drop(stack,false);
    }
    static TardisStateManager owner(ServerPlayer p) {
        var link=PlayerShipLink0680.resolve(p);
        return link.ship()!=null && link.ship().manager() instanceof TardisStateManager m && p.getUUID().equals(m.getOwner())?m:null;
    }
    static boolean safe(ServerLevel level,BlockPos at) {
        var ground=at.below();
        if (!level.getWorldBorder().isWithinBounds(at) || level.isOutsideBuildHeight(at.above())
                || !level.getBlockState(ground).isFaceSturdy(level,ground,Direction.UP)) return false;
        for (var pos:List.of(ground,at,at.above())) {
            var block=level.getBlockState(pos);
            if (!block.getFluidState().isEmpty()) return false;
            String path=BuiltInRegistries.BLOCK.getKey(block.getBlock()).getPath();
            if (path.matches(".*(magma|cactus|fire|portal|powder_snow|berry|wither|campfire|pointed|doors_).*")) return false;
        }
        return level.noCollision(new AABB(at.getX()+.16,at.getY(),at.getZ()+.16,at.getX()+.84,at.getY()+1.95,at.getZ()+.84));
    }
    // Sample the noise generator without creating or ticking remote chunks.
    private static BlockPos dryOrigin(ServerLevel w,BlockPos base) {
        var source=w.getChunkSource();
        var generator=source.getGenerator();
        for(int i=0;i<48;i++) {
            int x=base.getX()+(int)Math.round(86*Math.sqrt(i)*Math.cos(2.4*i));
            int z=base.getZ()+(int)Math.round(86*Math.sqrt(i)*Math.sin(2.4*i));
            var point=new BlockPos(x,0,z);
            if (!w.getWorldBorder().isWithinBounds(point)) continue;
            int floor=generator.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,w,source.randomState());
            if (floor>w.getSeaLevel()+3) return point;
        }
        return base;
    }
    // Only a ship in transit may search the heightmap or build a raft.
    static BlockPos landingPad(ServerLevel w, BlockPos base) {
        // Avoid generating dozens of distant chunks on first entry into an ocean.
        for(int i=0;i<32;i++) {
            double r=i<16?i:Math.sqrt(i-15)*22;
            int x=base.getX()+(int)Math.round(Math.cos(i*2.4)*r),z=base.getZ()+(int)Math.round(Math.sin(i*2.4)*r);
            if (!w.getWorldBorder().isWithinBounds(new BlockPos(x,64,z))) continue;
            // getHeight alone may return the minimum build height in a cold dimension.
            w.getChunk(x>>4,z>>4);
            var pos=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,new BlockPos(x,0,z));
            if (!safe(w,pos) || pos.distSqr(base)>160*160) continue;
            if (!w.isEmptyBlock(pos) || !w.isEmptyBlock(pos.above()) || !w.isEmptyBlock(pos.above(2))
                    || !safe(w,pos.relative(Direction.NORTH))) continue;
            return pos;
        }
        // Dense canopy, snow or ocean spawn. Place a small landing raft in clear air only.
        for(int i=0;i<12;i++) {
            w.getChunk((base.getX()+i*3)>>4,base.getZ()>>4);
            var at=w.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING,base.offset(i*3,0,0)).above();
            if (w.isOutsideBuildHeight(at.below()) || !w.getWorldBorder().isWithinBounds(at.offset(1,0,1))
                    || !w.getWorldBorder().isWithinBounds(at.offset(-1,0,-1))) continue;
            if (w.isOutsideBuildHeight(at.above(3)) || !w.getWorldBorder().isWithinBounds(at)) continue;
            boolean empty=true;
            for (var b:BlockPos.betweenClosed(at.offset(-1,-1,-1),at.offset(1,2,1)))
                if (!w.isEmptyBlock(b)) { empty=false;break; }
            if (!empty) continue;
            for (var b:BlockPos.betweenClosed(at.offset(-1,-1,-1),at.offset(1,-1,1)))
                w.setBlock(b.immutable(),net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState(),3);
            return at;
        }
        return null;
    }
    static boolean move(ServerPlayer p,ServerLevel w,BlockPos to,float yaw) {
        if (!p.isAlive() || p.isRemoved() || p.isSleeping() || p.isPassenger() || p.isVehicle() || !safe(w,to)) return false;
        p.teleportTo(w,to.getX()+.5,to.getY(),to.getZ()+.5,yaw,0);
        if (p.serverLevel()!=w || !p.blockPosition().equals(to)) return false;
        p.setDeltaMovement(0,0,0);
        p.fallDistance=0;
        return true;
    }
    private static boolean board(ServerPlayer p, TardisStateManager ship) {
        if (ship==null || ship.getWorld()==null || !p.getUUID().equals(ship.getOwner())) return false;
        var w=ship.getWorld();
        var start=ship.getEntrancePosition();
        var face=ship.getEntranceFacing();
        if (start==null || face==null) return false;
        for (int i=2;i>=1;i--) {
            var pos=start.relative(face,i);
            if (safe(w,pos) && move(p,w,pos,face.toYRot())) { p.clearFire(); return true; }
        }
        return false;
    }
    private static final ResourceLocation PERSECUTOR=ResourceLocation.parse("born_in_chaos_v1:scarlet_persecutor");

    // Cursed Mark summons directly where it expires, bypassing natural spawn checks.
    // Also protect an existing save when an unnamed pursuer reloads with the lab.
    @SubscribeEvent
    public static void guardInterior(EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel w) || !"dwm".equals(w.dimension().location().getNamespace())) return;
        var entity=e.getEntity();
        if (PERSECUTOR.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))
                && !entity.hasCustomName() && net.drgmes.dwm.utils.helpers.TardisHelper.isTardisDimension(w))
            e.setCanceled(true);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        var t=state(p);
        if (!t.contains("mode")) {
            // Never provision an extra ship for an existing character, even after a death.
            boolean fresh=!DeckBlocks.demo(p) && p.serverLevel()==p.server.overworld() && !p.isSpectator()
                && p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME))==0 && !done(p,"aboard") && !done(p,"bench");
            t.putString("mode",fresh?"start":"legacy");
        }
        if (!t.getString("mode").equals("start")) say(p,"Seyir defteri §e/sefer§r • Araştırma §e/nw1");
    }
    private static void awaken(ServerPlayer p,CompoundTag t) {
        var ship=owner(p);
        if (ship==null && !t.contains("pad") && p.serverLevel()==p.server.overworld()) {
            var w=p.serverLevel();
            var at=landingPad(w,p.blockPosition().offset(4,0,4));
            if (at==null) {t.putString("mode","legacy");say(p,"Güvenli iniş alanı yok. Açık araziye geç, /sefer basla.");return;}
            var capsule=BuiltInRegistries.BLOCK.get(ResourceLocation.parse("dwm:tardis_exterior_capsule"));
            var block=capsule.defaultBlockState();
            if (block.isAir() || !w.setBlock(at,block,3)) return;
            t.putLong("pad",at.asLong());
            capsule.setPlacedBy(w,at,block,p,new ItemStack(capsule));
            ship=owner(p);
            if (ship!=null) {
                ship.init();
                BridgeTraining.commission(ship);
            }
        }
        if (ship==null || (p.serverLevel()!=ship.getWorld() && !board(p,ship))) {
            if (p.tickCount%100==0) say(p,"Bağlantı bekleniyor. Kapının iç tarafındaki iki bloğu boş bırak.");
            return;
        }
        if (t.contains("pad") && !t.getBoolean("restored")) {
            t.putBoolean("restored",true);
            ChapterOne.bindBridge(p.serverLevel(),ship.getId(),true);
            MatrixBank.commission(p.serverLevel());
            LifeDeck.commission(p.serverLevel());
            // Recover one calibration charge from the failed jump. Never on reload or existing ships.
            var reserve=p.server.overworld().getDataStorage().computeIfAbsent(WarpEnergySavedData.FACTORY,WarpEnergySavedData.DATA_NAME);
            reserve.addEnergy(ship.getId(),300,300);
            say(p,"Kaza kondansatöründe 300 WE kaldı. Fazlası için araştırma konsoluna Ender incisi yükle.");
        }
        activate(t);
        award(p,"aboard");
        BridgeTraining.start(p,ship);
        give(p,"minecraft:bread",6);
        give(p,"minecraft:cooked_salmon",1);
        give(p,"minecraft:carrot",1);
        give(p,"minecraft:oak_sapling",2);
        give(p,"minecraft:dirt",2);
        give(p,"kubejs:field_compass",1);
        issueTablet(p,t);
        say(p,"§f00 • ON BİR SANİYE\n§7Adını hatırlamıyorsun. Sol avucunda bir kapı izi var. Masanın üstündeki pusula seni gösteriyor.");
        say(p,"Gemi Tanıtımı günlüğünü aç. N → Sefer ile ilk kontrolü yap. Tanık tabletine sağ tıklayıp Sefer’i açabilirsin.");
    }
    private static void issueTablet(ServerPlayer p,CompoundTag t){
        if(t.getBoolean("tablet81"))return;
        var tablet=item("kubejs:tanik_tablet");
        if(tablet==Items.AIR)return;
        if(p.getInventory().countItem(tablet)==0){
            if(p.getInventory().getFreeSlot()<0 || !p.addItem(new ItemStack(tablet)))return;
        }
        t.putBoolean("tablet81",true);
    }
    private static void activate(CompoundTag t) {
        t.putString("mode","crew");
        t.putInt("air",ExpeditionStatus.INITIAL);
    }
    @SubscribeEvent
    public static void compass(PlayerInteractEvent.RightClickItem e) {
        if (e.getItemStack().is(item("kubejs:tanik_tablet"))) {
            e.setCancellationResult(InteractionResult.SUCCESS);
            e.setCanceled(true);
            return;
        }
        if (e.getHand()!=InteractionHand.MAIN_HAND || !e.getItemStack().is(item("kubejs:field_compass"))) return;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        if (p.isShiftKeyDown() && !aboard(p) && "crew".equals(state(p).getString("mode"))) recall(p,state(p));

    }
    private static boolean learned(ServerPlayer p,String name) {
        return CrewSkills.has(p,"sefer",name);
    }
    private static int capacity(ServerPlayer p) {
        return ExpeditionStatus.capacity(learned(p,"pulse"), learned(p,"air"), learned(p,"tank"));
    }
    private static String clock(int time) {return String.format(Locale.ROOT,"%d:%02d",time/60,time%60);}
    static boolean aboard(ServerPlayer p) {
        return TardisStateManager.get(p.serverLevel()).map(m->p.getUUID().equals(m.getOwner())).orElse(false);
    }
    private static void recall(ServerPlayer p,CompoundTag t) {
        if (aboard(p)) return;
        if (p.isSleeping()) p.stopSleepInBed(true,true);
        if (p.isPassenger()) p.stopRiding();
        if (p.isVehicle()) p.ejectPassengers();
        if (board(p,owner(p))) {
            say(p,"Bağlantı kuruldu. Yaşam desteği gemide doluyor.");
            award(p,"return_home");
        } else if(p.tickCount%100==0 || t.getInt("air")>0) say(p,"Giriş güvenli değil. Kapının iki blok önünü boşalt. Süre dolduysa tekrar deneyeceğim.");
    }
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator()) return;
        var t=state(p);
        if (t.getString("mode").equals("start")) {
            if (p.tickCount==2 || p.tickCount%20==0) {
                try { awaken(p,t); }
                catch(Exception error) {
                    t.putString("mode","legacy");
                    say(p,"Köprü çevrimdışı. §e/sefer basla");
                    System.err.println("[NewWorld] bridge provisioning "+error);
                }
            }
            return;
        }
        if (p.tickCount%20!=0 || !"crew".equals(t.getString("mode"))) return;
        boolean home=aboard(p);
        if (t.getBoolean("issued79")) ExpeditionKit.maintain(p);
        CloneRecovery.tick(p,t,home);
        Research.tick(p,home);
        if (!home && !p.isCreative() && p.tickCount%600==0 && ExpeditionKit.suit(p)) {
            t.putInt("suitDust",Math.min(100,t.getInt("suitDust")+5));
        }
        if (home) {
            Voyage.arrival(p);
            BridgeTraining.tick(p);
            issueTablet(p,t);
            if (done(p,"grid") && !done(p,"horizon")) {
                for (String old:List.of("tool","stash","light","field_pack","trail","horizon")) award(p,old);
            }
        }
        if(home || p.tickCount%100==0) CrewSkills.update(p);
        if (!done(p,"tool") && done(p,"stone") && p.getMainHandItem().is(net.minecraft.tags.ItemTags.PICKAXES))
            award(p,"tool");
        if (!done(p,"field_pack") && done(p,"stone") && done(p,"tool")
                && done(p,"stash") && done(p,"light")) award(p,"field_pack");
        if (!home && p.serverLevel()==p.server.overworld() && done(p,"field_pack") && !done(p,"horizon")) {
            // Real surface evidence. A flat world, an ocean and peaceful difficulty are all valid.
            var ship=owner(p);
            var base=ship==null ? null:ship.getCurrentExteriorPosition();
            if (base!=null && ship.getExteriorWorld()==p.serverLevel() && EchoSurvey.surface(p)) {
                double distance=Math.hypot(p.getX()-base.getX(),p.getZ()-base.getZ());
                if (distance>=32 && !done(p,"trail")) award(p,"trail");
                else if (distance>=96 && done(p,"trail")) award(p,"horizon");
            }
        }
        if (!home && BridgeTraining.locked(p) && !p.isCreative()) {
            if (board(p,owner(p))) say(p,"İlk çıkış için Gemi Tanıtımı bölümünü tamamla.");
            return;
        }
        EchoSurvey.tick(p,t,home);
        if (p.isCreative() && !home) return;
        int extra=p.isCreative()?0:Atmosphere.tick(p,t,home);
        extra+=Provisions.tick(p,t,home);
        int air=t.getInt("air"), max=capacity(p);
        if (home) {
            if (t.getBoolean("away")) {
                t.putBoolean("away",false);
                award(p,"return_home");
            }
            if (air==max) {BridgeFeed.environment(p);return;}
            air=ExpeditionStatus.recharge(air,max,learned(p,"charge"));
        } else {
            t.putBoolean("away",true);
            int before=air;
            air=Math.max(0,Math.min(air,max)-1-extra);
            if ((before>60 && air<=60) || (before>15 && air<=15)) say(p,"§e"+air+" saniye§r sonra otomatik dönüş. Sefer → Gemiye dön");
            if (air>0 && air<=60 && learned(p,"focus") && !p.hasEffect(MobEffects.NIGHT_VISION))
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,Math.max(240,air*20),0,false,false));
        }
        t.putInt("air",air);
        if (!home && air==0)recall(p,t);
        BridgeFeed.environment(p);
    }
    private static final Map<ServerPlayer,Integer> polls=new WeakHashMap<>();
    static void sendStatus(ServerPlayer p) {
        Integer last=polls.get(p);
        if (last!=null && p.tickCount-last<5) return;
        polls.put(p,p.tickCount);
        var tag=state(p);
        int mask=0, max=capacity(p);
        int induction=BridgeTraining.progress(p,true);
        for(int i=0;i<ROUTES.size();i++) if(open(p,ROUTES.get(i))) mask|=1<<i;
        var status=new ExpeditionStatus(Math.clamp(tag.getInt("air"),0,max),max,mask,aboard(p),
                "crew".equals(tag.getString("mode")),radius(p)==48,induction,tag.getInt("replay79")>0);
        BridgeFeed.environment(p);
        PlayerFieldSurvey0504Bridge.sendResult(p,CrewSkills.journal(p));
        PlayerFieldSurvey0504Bridge.sendResult(p,status.encode());
    }

    private static boolean open(ServerPlayer p,Route r) {return done(p,"route_"+r.key());}
    static String chart(ServerPlayer p,String id,ItemStack chip) {
        if (!aboard(p) || !"crew".equals(state(p).getString("mode"))) return "Kendi geminde /sefer basla.";
        for (int i=0;i<ROUTES.size();i++) {
            var r=ROUTES.get(i);
            if (!id.equals("kubejs:infinity_"+(i+1))) continue;
            if (open(p,r)) return r.name+" zaten açık.";
            String gate=List.of("jump_calc","network","map","synthesis","complete").get(i);
            if (!done(p,gate)) return "Eksik araştırma • "+CHART_GATES.get(i)+" • /nw1";
            if (i>0 && !done(p,"sample_"+ROUTES.get(i-1).key())) return "Önce "+ROUTES.get(i-1).name+" sahasında numune al.";
            if (p.server.getLevel(r.world())==null || entry(p,"route_"+r.key())==null) return "Hedef verisi eksik. Çip korunuyor.";
            chip.shrink(1);
            award(p,"route_"+r.key());
            return r.name+" • Hesaplama kaydedildi. Gemi paneli → Sefer → "+r.name;
        }
        return "Sıçrama çipi tanınmadı.";
    }
    private static String land(ServerPlayer p,Route r) {
        var ship=owner(p);
        if (!aboard(p) || ship==null) return "İniş için kendi gemine dön.";
        if (BridgeTraining.locked(p)) return "Gemi Tanıtımı sürüyor. N → Sefer ile sıradaki istasyona bak.";
        if (state(p).getInt("air")<60) return "En az 1 dakika yaşam desteği dolsun.";
        if(!ship.getSystem(net.drgmes.dwm.common.tardis.systems.TardisSystemMaterialization.class).isMaterialized()
            || ship.getSystem(net.drgmes.dwm.common.tardis.systems.TardisSystemFlight.class).inProgress()
            || ship.getSystem(net.drgmes.dwm.common.tardis.systems.TardisSystemMaterialization.class).inProgress())
            return "İniş tamamlanana kadar bekle.";
        ServerLevel w=ship.getExteriorWorld();
        if(w==null || w==p.serverLevel())return "Hedef çevrimdışı.";
        for(Route v:ROUTES)if(v.world().equals(w.dimension()))r=v;
        if(r!=null && !open(p,r))return "Bu dış kapı için rota henüz açılmadı.";
        BlockPos base=ship.getCurrentExteriorPosition();
        if (base==null) return "İniş sinyali alınamadı.";
        Direction facing=ship.getCurrentExteriorFacing();
        if (facing==null || !facing.getAxis().isHorizontal()) return "Kapı yönü okunamadı.";
        BlockPos at=Doorway.find((forward,side,dy)->{
            BlockPos pos=base.relative(facing,forward).relative(facing.getClockWise(),side).above(dy);
            return safe(w,pos)?pos:null;
        });
        if (at==null) return "Kapının yakınında güvenli zemin yok. Gemiyi başka bir noktaya taşı.";
        if (!move(p,w,at,0)) return "Geçiş engellendi. Araçtan in, kapıyı kontrol et.";
        var t=state(p);
        t.putBoolean("away",true);
        if (r==null) return "Dış bağlantı kuruldu. Sefer → Gemiye dön veya eğilerek sefer pusulasını kullan.";
        t.putLong("site_"+r.key(),at.asLong());
        return r.name+" • "+r.log+"\nİnişten "+radius(p)+" blok uzaklaş. Ana elde "+r.label+" ile Sefer → Numune al";
    }
    private static int radius(ServerPlayer p) {return learned(p,"field")?48:96;}
    private static String sample(ServerPlayer p,Route r) {
        var t=state(p);
        if (!open(p,r)) return "Önce gemiden /sefer "+r.key()+" ile in.";
        var ship=owner(p);
        if(ship==null || ship.getExteriorWorld()!=p.serverLevel())return "Gemiyi bu gezegene getir.";
        var site=ship.getCurrentExteriorPosition();
        int distance=(int)Math.hypot(p.getX()-site.getX(),p.getZ()-site.getZ());
        if (distance<radius(p)) return "İnişten uzaklık "+distance+" / "+radius(p)+" blok. Ana elde "+r.label+".";
        if (!p.getMainHandItem().is(item(r.material))) return "Ana eline "+r.label+" al.";
        if (!p.onGround() || !p.serverLevel().canSeeSky(p.blockPosition())) return "Açık gökyüzü altında yere bas.";
        p.getMainHandItem().shrink(1);
        give(p,"kubejs:sample_"+r.key(),learned(p,"echo")?2:1);
        if (!done(p,"sample_"+r.key())) {
            // The laboratory can use the by-product of a first measurement immediately.
            switch (r.key()) {
                case "koz" -> give(p,"minecraft:blaze_powder",2);
                case "kiragi" -> give(p,"mysticalagriculture:prosperity_shard",4);
                case "arsiv" -> give(p,"minecraft:amethyst_shard",6);
                case "yarik" -> give(p,"minecraft:echo_shard",1);
                case "yanki" -> give(p,"minecraft:heart_of_the_sea",1);
            }
        }
        award(p,"sample_"+r.key());
        return r.name+" • Numune mühürlendi. "+(r.key().equals("yanki")?"Yolcu listesi güncellendi. Bu kez kaçarken birini de kurtardın.":"Bir sonraki sıçrama çipi için gemiye dön.");
    }
    @SubscribeEvent
    public static void protect(EntityTravelToDimensionEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isCreative() || p.isSpectator()) return;
        if (BridgeTraining.locked(p) && aboard(p) && !e.getDimension().equals(p.level().dimension())) {
            e.setCanceled(true);
            say(p,"Gemi Tanıtımı bitmeden kapı açılmıyor. N → Sefer");
            return;
        }
        for (Route r:ROUTES) if (r.world().equals(e.getDimension()) && !open(p,r)) {
            e.setCanceled(true);
            say(p,"Önce seyir arşivinde "+r.name+" rotasını kalibre et.");
            return;
        }
    }
    private static void option(ServerPlayer p,String command,String label) {
        p.sendSystemMessage(Component.literal("§3[§b"+label+"§3]  §7/sefer "+command)
                .withStyle(style->style.withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND,"/sefer "+command))));
    }
    static void menu(ServerPlayer p) {
        var t=state(p);
        if (!"crew".equals(t.getString("mode"))) {
            say(p,"Eski kayıt • Geminde süreli keşfi açmak için /sefer basla. İlk gemin yoksa açık arazide kullan.");
            return;
        }
        boolean home=aboard(p);
        say(p,"Yaşam desteği "+clock(t.getInt("air"))+" / "+clock(capacity(p))+" • "+(home?"Köprüde dolar. Dışarıda süre bitince geri çekilirsin.":"Süre dolunca otomatik dönüş."));
        if (home && BridgeTraining.locked(p)) say(p,"Önce Gemi Tanıtımı • N → Sefer");
        else option(p,home?"inis":"don",home?"Dış kapı • yüzeye in":"Köprüye dön");
        if(home)option(p,"dunya","Overworld’e uç");
        else if(p.serverLevel()==p.server.overworld())option(p,"sinyal","İstasyon 11 • Sinyal");
        option(p,"beceri","Mürettebat becerileri");
        for (Route r:ROUTES) {
            if (p.serverLevel().dimension().equals(r.world())) option(p,"numune","Numune • "+r.label);
            if (!home) continue;
            if (!open(p,r)) {say(p,"Sıradaki rota • "+r.name+" • Sıçrama çipini seyir arşivine yerleştir."); break;}
            option(p,r.key(),r.name+" • "+r.label);
        }
        if (!done(p,"bench")) say(p,"Envanterden görev kitabını aç. İlk seferde odun ve taş topla. Araştırma • §e/nw1");
    }
    private static String action(ServerPlayer p,String cmd) {
        var t=state(p);
        if (cmd.equals("basla") && t.getString("mode").equals("legacy")) {
            if (aboard(p)) { activate(t);menu(p);return "Süreli keşif etkin.";}
            if (owner(p)!=null) return "Önce kendi gemine gir.";
            if (p.serverLevel()!=p.server.overworld() || t.contains("pad")) return "Yeni bir kapsül oluşturulmadı. Kendi geminde tekrar dene.";
            t.putString("mode","start");
            return "Köprü aranıyor.";
        }
        if (!t.getString("mode").equals("crew")) return "Yeni kayıt yükleniyor veya eski kayıt • /sefer";
        if (cmd.startsWith("zirh")) return ExpeditionKit.control(p,cmd);
        switch (cmd) {
            case "su","doldur": Canteen.use(p,Canteen.active(p),cmd.equals("doldur"));return "";
            case "sinyal":
                if(p.serverLevel()!=p.server.overworld())return "Sinyal yalnızca Yeryüzü’nde alınır.";
                if(p.containerMenu==p.inventoryMenu)DeckMenu.open(p,null,"echo");
                return "";
            case "kurtarma":
                if(p.containerMenu==p.inventoryMenu)DeckMenu.open(p,null,"recovery");
                return "";
            case "tur": return BridgeTraining.replay(p);
            case "inis": return land(p,null);
            case "dunya": return Voyage.jump(p,null);
            case "don": recall(p,t);return "";
            default:
                for(String page:SkillJournal.PAGES)if(cmd.equals("beceri"+page) || (cmd.equals("beceri") && page.equals("sefer"))){
                    CrewSkills.update(p);
                    var category=SkillsAPI.getCategory(ResourceLocation.fromNamespaceAndPath("newworldcore",page)).orElse(null);
                    if(category==null)return "Beceri sayfası yüklenemedi.";
                    category.openScreen(p);
                    return "";
                }
                for (Route r:ROUTES) {
                    if (cmd.equals(r.key())) return Voyage.jump(p,r);
                    if (cmd.equals("numune") && p.serverLevel().dimension().equals(r.world())) return sample(p,r);
                }
                return "Saha kayıtları için /sefer";
        }
    }
    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        var root=Commands.literal("sefer").executes(ctx->{menu(ctx.getSource().getPlayerOrException());return 1;});
        List<String> options=new ArrayList<>(List.of("basla","don","dunya","inis","tur","sinyal","kurtarma","beceri","numune","su","doldur","zirh0","zirh1","zirh2","zirh3","zirhsarj"));
        for(String page:SkillJournal.PAGES) options.add("beceri"+page);
        for (var r:ROUTES) options.add(r.key());
        for (String cmd:options) root.then(Commands.literal(cmd).executes(ctx->{
            var p=ctx.getSource().getPlayerOrException();
            if (p.isSpectator() || !p.isAlive()) return 0;
            String result=action(p,cmd);
            if (!result.isBlank()) say(p,result);
            return 1;
        }));
        e.getDispatcher().register(root);
    }
}
