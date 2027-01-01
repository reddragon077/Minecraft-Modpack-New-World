package net.newworld.player;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.newworld.core.*;
import static net.newworld.player.ChapterOne.*;
import static net.newworld.player.Expedition.*;

/** One persisted study per owner. Work is paid incrementally, even on an excursion.
 * An instant repeat only prints an already studied material. */
final class Research {
    private Research(){}
    record Study(String node,String label,int seconds,int fe,String product,int count) {
        String id(){return product.contains(":")?product:"kubejs:"+product;}
        int repeatFe(){
            return switch(node){
                case "grid" -> 1000;
                case "metals","patterns" -> 3000;
                case "network" -> 5000;
                case "automation" -> 8000;
                case "synthesis" -> 10000;
                default -> fe/10;
            };
        }
        List<String> inputs(){
            var gear=FieldGear.from(node);
            if(gear!=null)return List.of(gear.input);
            return switch(node){
                case "grid" -> List.of("minecraft:charcoal","minecraft:copper_ingot");
                case "metals" -> ProductionChamber.PRODUCTS.keySet().stream().sorted().toList();
                case "patterns" -> List.of("minecraft:redstone");
                case "network" -> List.of("powah:steel_energized");
                case "automation" -> List.of("ae2:logic_processor");
                case "synthesis" -> List.of("ae2:fluix_crystal");
                case "density" -> List.of("powah:dielectric_casing");
                case "stability" -> List.of("kubejs:phase_crystal");
                case "propulsion" -> List.of("kubejs:warp_lens");
                case "jump_calc" -> List.of("kubejs:damaged_nav");
                default -> throw new IllegalStateException(node);
            };
        }
    }
    static final List<Study> ALL=catalogue();
    private static List<Study> catalogue(){
        var studies=new ArrayList<>(List.of(
        new Study("grid","Güç",120,25000,"grid_board",4),
        new Study("metals","Metalürji",180,50000,"metal_die",3),
        new Study("patterns","Örüntü",300,100000,"pattern_board",4),
        new Study("network","ME ağı",300,150000,"network_board",6),
        new Study("automation","Elektronik",600,500000,"automation_board",6),
        new Study("synthesis","Sentez",900,1000000,"synthesis_board",4),
        new Study("density","Yoğunlaştırma",480,250000,"phase_crystal",2),
        new Study("stability","Warp kararlılığı",900,1000000,"warp_lens",1),
        new Study("propulsion","Gezegensel motor",1200,2000000,"drive_key",1),
        new Study("jump_calc","Köz hesabı",1800,3000000,"course_data",1)));
        for(var gear:FieldGear.ALL)studies.add(gear.study());
        return List.copyOf(studies);
    }
    private static final Map<String,Integer> BY_INPUT=new HashMap<>();
    static {
        for(int i=0;i<ALL.size();i++)for(String id:ALL.get(i).inputs())BY_INPUT.put(id,i);
    }
    static int indexOfInput(String id){return BY_INPUT.getOrDefault(id,-1);}
    static Study find(String key){
        for(var s:ALL)if(s.node.equals(key))return s;
        for(var s:FieldStudies.ALL)if(s.node.equals(key))return s;
        return null;
    }
    static String begin(ServerPlayer p,StationSlots tray,String node){
        var t=state(p);
        if(!t.getString("study").isEmpty())return status(p);
        Study s=find(node);
        if(s==null || entry(p,node)==null || s.count>0 && !BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(s.id())))return "Araştırma verisi eksik.";
        if(!tray.output().isEmpty() || tray.input().isEmpty())return "Girdi ve çıktı yuvalarını kontrol et.";
        tray.input().shrink(1);
        t.putString("study",node);
        t.putInt("work",0);
        t.putBoolean("paused",false);
        if(node.equals("jump_calc"))
            p.sendSystemMessage(Component.literal("§bTanık • Hesap sürerken N → Sefer → Köz hazırlığı ile dönüş incilerini, giysini ve kumanyanı kontrol et."));
        return status(p);
    }
    static String status(ServerPlayer p){
        var t=state(p);
        Study s=find(t.getString("study"));
        if(s==null)return "";
        int left=s.seconds-t.getInt("work");
        return s.label+" • "+left/60+" dk "+left%60+" sn"+(t.getBoolean("paused")?" • Güç veya bağlantı bekleniyor":" • Çıkabilirsin");
    }
    static void tick(ServerPlayer p,boolean home){
        var t=state(p);
        if(home && !t.getBoolean("locker85"))locker(p);
        if(p.tickCount%100==0)ResearchStages.sync(p);
        Study s=find(t.getString("study"));
        if(s==null)return;
        var ship=owner(p);
        if(ship==null || ship.getWorld()==null){ t.putBoolean("paused",true);return; }
        int i=t.getInt("work");
        long budget=(long)s.fe*CrewSkills.efficiency(p,"kiln","casting")/100;
        long amount=(i+1L)*budget/s.seconds-(long)i*budget/s.seconds;
        long reserve=ShipRoomRegistry.feEmergencyReserve(ship.getId());
        var level=ship.getWorld();
        if(ShipRoomRegistry.feIoModules(ship.getId())<1 ||
                LongFEEnergySystem.consume(level,ship.getId(),amount,reserve,true)!=amount ||
                LongFEEnergySystem.consume(level,ship.getId(),amount,reserve,false)!=amount){
            t.putBoolean("paused",true);return;
        }
        t.putBoolean("paused",false);
        t.putInt("work",i+1);
        if(i+1<s.seconds)return;
        t.remove("study");t.remove("work");
        award(p,s.node);
        if(s.count>0)give(p,s.id(),s.count);
        ResearchStages.sync(p);
        p.sendSystemMessage(Component.literal("§aTanık • "+s.label+(s.count>0?" tamamlandı. Ürün çantana aktarıldı.":" tamamlandı. İnceleme arşive işlendi.")));
    }
    static String advanced(String id){
        int i=indexOfInput(id);
        return i>=StationMenu.NODES.length?ALL.get(i).node:"";
    }
    static String study(ServerPlayer p,StationSlots tray,String node){
        var gear=FieldGear.from(node);
        if(gear!=null&&!StationMenu.key(tray.input()).equals(gear.input))return "Uygun malzemeyi yerleştir.";
        String need=gear!=null?gear.need:switch(node){
            case "density" -> "hotsteel";
            case "stability" -> "automation";
            case "propulsion" -> "stability";
            default -> "drive_install";
        };
        if(!done(p,need))return gear!=null?"Önce "+gear.gate+" gerekli.":switch(node){
            case "density" -> "Önce Powah küresinde enerjilendirilmiş çelik üret.";
            case "stability" -> "Önce elektronik araştırmasını bitir.";
            case "propulsion" -> "Önce Warp kararlılığını araştır.";
            default -> "Önce gezegensel sürücüyü üret.";
        };
        if(node.equals("jump_calc") && (!done(p,"map") || !done(p,"patterns") || !done(p,"mined") || !done(p,"recycle") || !done(p,"terminal")))
            return "L2, örüntü, kazım, ME terminali ve ayrıştırıcı kontrolü gerekli.";
        if(node.equals("jump_calc")&&!FieldStudies.canCalculate(p))return "İstasyon 11 • Önce S4 ısı eğrisini çıkar.";
        if(!done(p,node))return begin(p,tray,node);
        Study s=find(node);
        var ship=owner(p);
        if(ship==null || !tray.output().isEmpty())return "Ürün yuvasını boşalt.";
        long cost=s.repeatFe(), reserve=ShipRoomRegistry.feEmergencyReserve(ship.getId());
        if(LongFEEnergySystem.consume(p.serverLevel(),ship.getId(),cost,reserve,true)!=cost ||
                LongFEEnergySystem.consume(p.serverLevel(),ship.getId(),cost,reserve,false)!=cost)return cost+" FE gerekli.";
        tray.input().shrink(1);
        tray.setItem(2,new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(s.id())),s.count));
        return "Tekrar üretim • "+cost+" FE";
    }
    private static void locker(ServerPlayer p){
        var w=p.serverLevel();
        var t=state(p);
        BlockPos base=new BlockPos(-4,124,-21);
        if(!w.hasChunkAt(base))return;
        // Only empty floor tiles. Never replace a block or refill an existing container.
        for(int z=0;z<3;z++)for(int x=0;x<3;x++){
            BlockPos pos=base.offset(-x,0,z);
            if(!w.isEmptyBlock(pos)||!w.isEmptyBlock(pos.above())||!w.getBlockState(pos.below()).isCollisionShapeFullBlock(w,pos.below()))continue;
            if(!w.setBlockAndUpdate(pos,Blocks.BARREL.defaultBlockState()))continue;
            if(!(w.getBlockEntity(pos) instanceof BarrelBlockEntity b))return;
            String[] ids={"replication:memory_chip","productivemetalworks:ingot_cast","mbtool:mbtool","kubejs:salvage",
                "kubejs:salvage","kubejs:damaged_nav","minecraft:bucket","minecraft:water_bucket",
                "kubejs:research_console","kubejs:archive_console",
                "powah:uraninite","minecraft:coal","minecraft:redstone"};
            for(int i=0;i<ids.length;i++){
                if(i>=10 && t.getBoolean("starterFuel84"))break;
                b.setItem(i,new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(ids[i])),i==10?8:i>10?4:1));
            }
            b.setChanged();
            t.putBoolean("starterFuel84",true);
            t.putBoolean("locker85",true);
            t.putLong("lockerPos",pos.asLong());
            p.sendSystemMessage(Component.literal("§bBakım deposu • Ara katta "+pos.toShortString()+" konumundaki fıçıyı aç."));
            return;
        }
    }
}
