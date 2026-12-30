package net.newworld.player;

import java.util.*;
import net.drgmes.dwm.common.tardis.TardisStateManager;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.newworld.core.*;

import static net.newworld.player.DeckBlocks.key;

/** The bays themselves are authoritative. No second inventory, update packet or ticking part. */
public enum MatrixBank {
    FE(RoomType.FE,"Güç matrisi",Direction.NORTH,0,-15,-2,-15,8,-5,119,
        new Bay("Depolama","fe_storage_cell",6,1),new Bay("Giriş / çıkış","fe_io_module",6,1),
        new Bay("Dağıtıcı","fe_provider",6,0),new Bay("Acil rezerv","fe_emergency_capacitor",6,1)),
    WARP(RoomType.WARP,"Warp matrisi",Direction.WEST,12,-20,12,-23,20,-15,117,
        new Bay("Kondansatör","warp_capacitor",6,1),new Bay("Dönüştürücü","warp_converter",6,1),
        new Bay("Verim bobini","warp_efficiency_coil",6,0),new Bay("Katalizör","warp_catalyst_chamber",6,0)),
    ENGINE(RoomType.ENGINE,"Motor matrisi",Direction.EAST,-5,-20,-11,-22,-5,-14,115,
        new Bay("Menzil","engine_range_coil",5,0),new Bay("Verim","engine_efficiency_module",5,0),
        new Bay("Dengeleyici","engine_stabilizer",5,0),new Bay("Gezegensel","engine_dimensional_drive",1,0),
        new Bay("Evrensel","engine_universal_drive",1,0));

    record Bay(String name,String path,int n,int start){
        String id(int mk){return "newworldcore:"+path+(mk>1?"_mk"+mk:"");}
        Block block(int mk){return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id(mk)));}
    }
    final RoomType type;
    final String title;
    final Direction face;
    final int width;
    final BlockPos port,min,max,oldMin,oldMax;
    final Bay[] bays;
    final BlockPos[][] slots;
    static final IntegerProperty MK=IntegerProperty.create("tier",0,8);
    static final BooleanProperty PLATE=BooleanProperty.create("plate");
    static final ResourceLocation PART=ResourceLocation.parse("newworldcore:matrix_bank");
    private static final MatrixBank[] ALL=values();

    MatrixBank(RoomType type,String title,Direction face,int x,int z,int x1,int z1,int x2,int z2,int roof,Bay... bays){
        this.type=type;this.title=title;this.face=face;this.bays=bays;
        width=type==RoomType.ENGINE?7:5;
        port=new BlockPos(x,112,z);
        oldMin=new BlockPos(x1,109,z1);oldMax=new BlockPos(x2,roof,z2);
        BlockPos a=at(0,0,0),b=at(width-1,4,4);
        min=new BlockPos(Math.min(a.getX(),b.getX()),110,Math.min(a.getZ(),b.getZ()));
        max=new BlockPos(Math.max(a.getX(),b.getX()),114,Math.max(a.getZ(),b.getZ()));
        slots=new BlockPos[bays.length][];
        int k=0;
        for(int i=0;i<bays.length;i++){
            slots[i]=new BlockPos[bays[i].n];
            for(int j=0;j<bays[i].n;j++,k++)slots[i][j]=at(k%width,0,k/width);
        }
    }
    BlockPos at(int x,int y,int depth){
        return port.relative(face.getClockWise(),x-2).relative(face.getOpposite(),depth).offset(0,y-2,0);
    }
    static final class Part extends Block {
        Part(){
            super(Properties.of().strength(-1,3600000).sound(SoundType.METAL).pushReaction(PushReaction.BLOCK)
                .noOcclusion().noLootTable().lightLevel(s->s.getValue(PLATE)?11:0));
            registerDefaultState(defaultBlockState().setValue(MK,0).setValue(PLATE,true));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PLATE,MK);}
        @Override protected RenderShape getRenderShape(BlockState s){
            return s.getValue(PLATE)?RenderShape.MODEL:RenderShape.INVISIBLE;
        }
        @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext context){
            if(s.getValue(PLATE))return Shapes.block();
            MatrixBank m=containing(p);
            if(m==null)return Shapes.block();
            int d=Math.abs(m.face.getAxis()==Direction.Axis.X?p.getX()-m.port.getX():p.getZ()-m.port.getZ());
            // Recess the service face and the rear of the free-standing rotor.
            if(d==0||d==4){
                Direction f=d==0?m.face:m.face.getOpposite();
                return switch(f){
                    case NORTH -> box(0,0,11,16,16,16);
                    case SOUTH -> box(0,0,0,16,16,5);
                    case WEST -> box(11,0,0,16,16,16);
                    default -> box(0,0,0,5,16,16);
                };
            }
            return Shapes.block();
        }
    }
    static void register(RegisterEvent e){e.register(Registries.BLOCK,PART,Part::new);}
    static MatrixBank containing(BlockPos p){
        for(var m:ALL)if(p.getX()>=m.min.getX()&&p.getX()<=m.max.getX()&&p.getY()>=110&&p.getY()<=114
            &&p.getZ()>=m.min.getZ()&&p.getZ()<=m.max.getZ())return m;
        return null;
    }
    public static MatrixBank of(RoomControllerBlockEntity be){
        var w=be.getLevel();
        var m=containing(be.getBlockPos());
        if(m==null||w==null||!m.port.equals(be.getBlockPos())||m.type!=be.type())return null;
        return w.getBlockState(m.port.below()).getBlock() instanceof Part?m:null;
    }
    public BlockPos lower(){return min;}
    public BlockPos upper(){return max;}

    // Ensure every original starter part exists exactly once.
    private boolean original(ServerLevel w){
        if(!(w.getBlockEntity(port) instanceof RoomControllerBlockEntity be)||be.type()!=type||!be.isIntegrated())return false;
        var expected=new HashSet<String>();
        for(var b:bays)if(b.start>0)expected.add(b.id(1));
        String prefix="newworldmatrix:"+(this==ENGINE?"engine_room_":this==FE?"fe_matrix_":"warp_matrix_");
        for(var p:BlockPos.betweenClosed(oldMin,oldMax)){
            if(p.equals(port))continue;
            var s=w.getBlockState(p);
            if(s.isAir())continue;
            String id=key(s);
            if(!id.startsWith(prefix)&&!expected.remove(id))return false;
            if(w.getBlockEntity(p)!=null&&!id.equals(prefix+"display"))return false;
        }
        return expected.isEmpty()&&oldMin.equals(be.scanMin())&&oldMax.equals(be.scanMax());
    }
    /** Replace only the lower corridor trim. Keep the nine lift blocks, the reactor and CC cable run intact. */
    private static void engineeringDeck(ServerLevel w,BlockState floor){
        var light=BuiltInRegistries.BLOCK.get(ResourceLocation.parse("newworldmatrix:ship_light_panel")).defaultBlockState();
        var grate=BuiltInRegistries.BLOCK.get(ResourceLocation.parse("newworldshipdecor:ship_floor_grate_normal")).defaultBlockState();
        var trim=BuiltInRegistries.BLOCK.get(ResourceLocation.parse("newworldshipdecor:ship_hull_dark_normal")).defaultBlockState();
        if(light.isAir()||grate.isAir()||trim.isAir())return;
        for(int x=-13;x<=22;x++)for(int z=-24;z<=-4;z++){
            if(z> -12&&(x< -4||x>9))continue;
            BlockPos foot=new BlockPos(x,109,z);
            var old=w.getBlockState(foot);
            String name=key(old);
            if(!(old.isAir()||old.is(floor.getBlock())||name.equals("newworldshipdecor:ship_hull_light_normal")))continue;
            boolean rim=(z==-18||z==-22)&&x>=-4&&x<=11||Math.abs(x)==2&&z>=-22&&z<=-16;
            boolean lamp=rim&&(x==-3||x==3||x==7||x==11||Math.abs(x)==2&&z==-16)
                ||(x==-12||x==19)&&(z==-22||z==-15)||(x==0||x==7)&&z==-7;
            w.setBlock(foot,lamp?light:rim?grate:floor,Block.UPDATE_CLIENTS);
            if(x< -4||x>11||z< -22||z> -16)continue;
            for(int y=110;y<=115;y++){
                var pos=new BlockPos(x,y,z);
                var s=w.getBlockState(pos);
                if(!s.isAir()&&!s.is(trim.getBlock())&&!s.is(light.getBlock())
                    &&!key(s).equals("newworldshipdecor:ship_hull_light_normal"))continue;
                // Keep the northern reactor alcove enclosed and clear the view from the lift.
                boolean north=z==-22&&(x==-2||x>=2&&x<=9);
                boolean beam=y==115&&(z==-22||z==-18||Math.abs(x)==2);
                boolean strip=beam&&z==-18&&(x==-3||x==3||x==7||x==11);
                boolean beacon=north&&y==112&&(x==3||x==7);
                w.setBlock(pos,strip||beacon?light:north||beam?trim:Blocks.AIR.defaultBlockState(),Block.UPDATE_CLIENTS);
            }
        }
    }

    // The template's CC wired modem faces the engine-room display on the old south wall.
    // The peripheral lives on that display, not on the controller or the casing.
    private static final BlockPos DISPLAY=new BlockPos(-10,113,-14);
    private static final BlockPos MODEM=DISPLAY.south();
    private static final String LINK_CHECKED="newworldcore:bridge_display_911";
    private static final String SCREEN="newworldmatrix:engine_room_display";

    /** Migrate the .91.0 missing endpoint once. Never rebuild a removed cable or displace player blocks. */
    static void checkBridgeLink(ServerLevel w,String ship){
        if(!w.hasChunkAt(ENGINE.port)||!w.hasChunkAt(MODEM))return;
        if(!(w.getBlockEntity(ENGINE.port) instanceof RoomControllerBlockEntity be)
                ||!be.isIntegrated()||!ship.equals(be.tardisId())||of(be)!=ENGINE
                ||be.getPersistentData().getBoolean(LINK_CHECKED))return;
        var old=w.getBlockState(DISPLAY);
        if(old.isAir()){
            var wire=w.getBlockState(MODEM);
            var cable=w.getBlockEntity(MODEM);
            if(cable==null||!key(wire).equals("computercraft:cable")
                    ||!key(w.getBlockState(MODEM.south())).equals("computercraft:cable"))return;
            var tag=cable.saveWithoutMetadata(w.registryAccess());
            if(!"newworld_ship".equals(tag.getString("PeripheralType"))||tag.getInt("PeripheralId")!=3)return;
            var prop=wire.getBlock().getStateDefinition().getProperty("modem");
            if(prop==null||!restoreDisplay(w,wire,prop))return;
            System.getLogger("NewWorld").log(System.Logger.Level.INFO,"Restored .91 bridge engine telemetry endpoint");
        }else if(!SCREEN.equals(key(old)))return;
        be.getPersistentData().putBoolean(LINK_CHECKED,true);
        be.setChanged();
    }

    private static <T extends Comparable<T>> boolean restoreDisplay(ServerLevel w,BlockState wire,Property<T> modem){
        String mode=modem.getName(wire.getValue(modem));
        if(!Set.of("north_off","north_on","north_off_peripheral","north_on_peripheral").contains(mode))return false;
        var shared=modem.getValue(mode.endsWith("_peripheral")?mode:mode+"_peripheral");
        if(shared.isEmpty())return false;
        var display=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(SCREEN));
        if(display==Blocks.AIR||!w.setBlock(DISPLAY,display.defaultBlockState(),Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE))return false;
        // Preserve the existing cable BE, peripheral ID and network. Ask CC to re-query the neighbor.
        var on=wire.setValue(modem,shared.get());
        if(on!=wire)w.setBlock(MODEM,on,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE);
        w.neighborChanged(MODEM,display,DISPLAY);
        return true;
    }

    // Fresh ships only. Preflight all three before touching one.
    static void commission(ServerLevel w){
        BlockState plate=BuiltInRegistries.BLOCK.get(PART).defaultBlockState();
        BlockState floor=BuiltInRegistries.BLOCK.get(ResourceLocation.parse("newworldshipdecor:ship_floor_panel_normal")).defaultBlockState();
        if(floor.isAir()||!(plate.getBlock() instanceof Part))return;
        for(var m:ALL)if(!m.original(w)){
            System.getLogger("NewWorld").log(System.Logger.Level.WARNING,"Bridge template differs at "+m+", keeping original matrices");
            return;
        }
        engineeringDeck(w,floor);
        for(var m:ALL){
            var be=(RoomControllerBlockEntity)w.getBlockEntity(m.port);
            for(var p:BlockPos.betweenClosed(m.oldMin,m.oldMax)){
                if(p.equals(m.port)||(m==ENGINE&&p.equals(DISPLAY)&&SCREEN.equals(key(w.getBlockState(p)))))continue;
                BlockState next=p.getY()==109?floor:Blocks.AIR.defaultBlockState();
                if(containing(p)==m)next=plate.setValue(PLATE,p.getY()==110);
                // No drops, no door pair updates halfway through template placement.
                if(!w.getBlockState(p).equals(next))w.setBlock(p,next,Block.UPDATE_CLIENTS|Block.UPDATE_KNOWN_SHAPE|Block.UPDATE_SUPPRESS_DROPS);
            }
            for(int i=0;i<m.bays.length;i++)if(m.bays[i].start>0)
                w.setBlock(m.slots[i][0],plate.setValue(MK,1),Block.UPDATE_CLIENTS);
            if(!be.integrate())throw new IllegalStateException("Invalid bridge assembly "+m);
            if(m==ENGINE)checkBridgeLink(w,be.tardisId());
        }
    }

    int tier(Level w,int i,int j){
        var at=slots[i][j];
        if(w.isClientSide&&(!w.hasChunkAt(at)||!w.hasChunkAt(port)||!(w.getBlockState(port.below()).getBlock() instanceof Part)))
            return j<bays[i].start?1:0;
        var s=w.getBlockState(at);
        return s.getBlock() instanceof Part?s.getValue(MK):0;
    }
    int count(Level w,int i){
        int n=0;
        while(n<bays[i].n&&tier(w,i,n)>0)n++;
        return n;
    }
    /** Validate the entire casing at integration, never from the render or server tick. */
    public int[] scan(ServerLevel w){
        if(!w.hasChunksAt(min,max))return null;
        for(var p:BlockPos.betweenClosed(min,max)){
            if(p.equals(port))continue;
            var s=w.getBlockState(p);
            if(!(s.getBlock() instanceof Part)||s.getValue(PLATE)!=(p.getY()==110))return null;
        }
        return stats(w,null,0);
    }
    private int[] stats(ServerLevel w,BlockPos replace,int mk){
        int[] a=new int[5];
        for(int i=0;i<bays.length;i++){
            boolean gap=false;
            for(int j=0;j<bays[i].n;j++){
                int k=slots[i][j].equals(replace)?mk:tier(w,i,j);
                if(k==0){
                    if(j<bays[i].start)return null;
                    gap=true;continue;
                }
                if(gap||bays[i].block(k)==Blocks.AIR)return null;
                if(this==ENGINE){if(k!=1)return null;a[i]++;}
                else if(!MatrixTierSupport.count(type,bays[i].block(k).defaultBlockState(),a))return null;
            }
        }
        if(this==FE)FETierSupport.finish(a);
        return a;
    }

    static boolean interact(PlayerInteractEvent.RightClickBlock e,BlockState state){
        BlockPos pos=e.getPos();
        var m=containing(pos);
        if(m==null||(!(state.getBlock() instanceof Part)&&!m.port.equals(pos))
                ||!(e.getLevel().getBlockEntity(m.port) instanceof RoomControllerBlockEntity be)||of(be)!=m)return false;
        e.setCanceled(true);e.setCancellationResult(InteractionResult.SUCCESS);
        if(e.getEntity() instanceof ServerPlayer p && p.mayBuild()&&!p.isSpectator()
                &&p.canInteractWithBlock(pos,1)&&m.connected(p,be)){
            BridgeTraining.visitBank(p,m.port);
            DeckMenu.open(p,pos,"bank");
        }
        return true;
    }
    boolean connected(ServerPlayer p,RoomControllerBlockEntity be){
        if(be==null)return false;
        var w=p.serverLevel();
        var ship=TardisStateManager.get(w).orElse(null);
        return ship!=null&&ship.getId().equals(be.tardisId())&&be.isIntegrated()&&w.hasChunksAt(min,max)
                &&Expedition.aboard(p)&&of(be)==this;
    }
    static RoomControllerBlockEntity anchor(ServerLevel w,BlockPos pos){
        var m=containing(pos);
        return m!=null && w.hasChunkAt(m.port)&&w.getBlockEntity(m.port) instanceof RoomControllerBlockEntity be?be:null;
    }
    static boolean valid(ServerPlayer p,BlockPos pos,Object anchor){
        var be=anchor(p.serverLevel(),pos);
        return be!=null&&be==anchor&&containing(pos).connected(p,be);
    }
    private String lock(ServerPlayer p,int i,int mk){
        if(this==ENGINE&&i==3)return ChapterOne.done(p,"propulsion")?"":"Önce Gezegensel itki gerekli.";
        if(this==ENGINE&&i==4)return ChapterOne.done(p,"sample_yarik")?"":"Önce Yarık örneğini incele.";
        if(!ChapterOne.done(p,"grid"))return "Önce Güç araştırmasını tamamla.";
        if(mk>=3&&!ChapterOne.done(p,"network"))return "MK3 için ME araştırması gerekli.";
        if(mk>=5&&!ChapterOne.done(p,"sample_koz"))return "MK5 için Köz örneği gerekli.";
        if(mk>=7&&!ChapterOne.done(p,"sample_kiragi"))return "MK7 için Kırağı örneği gerekli.";
        return "";
    }
    private int level(ItemStack stack,int i){
        if(stack.isEmpty()||!stack.getComponentsPatch().isEmpty()||!(stack.getItem() instanceof BlockItem b))return 0;
        for(int k=1;k<=(this==ENGINE?1:8);k++)if(b.getBlock()==bays[i].block(k))return k;
        return 0;
    }
    private ItemStack find(ServerPlayer p,int i){
        if(level(p.getMainHandItem(),i)>0)return p.getMainHandItem();
        ItemStack found=ItemStack.EMPTY;
        int best=0;
        for(ItemStack s:p.getInventory().items){
            int k=level(s,i);
            if(k==0)continue;
            boolean usable=lock(p,i,k).isEmpty();
            if(best==0||(usable&&!lock(p,i,best).isEmpty())||(usable&&k>best)){best=k;found=s;}
        }
        return found;
    }
    // '+' appends, '↑' exchanges the lowest tier, '−' returns the last installed part.
    String change(ServerPlayer p,int action){
        int i=action/3,mode=action%3;
        if(action<0||i>=bays.length)return "Geçersiz yuva.";
        var w=p.serverLevel();
        var be=anchor(w,port);
        if(be==null||!connected(p,be)||scan(w)==null)return "Kasa bağlantısını kontrol et.";
        if(!DeckLife.idle(TardisStateManager.get(w).orElseThrow()))return "Bakım için inişi bekle.";
        int n=count(w,i);
        boolean remove=mode==2,swap=mode==1;
        if(remove&&n<=bays[i].start)return n==0?"Yuva boş.":"Temel parça gerekli. Yükselt ile değiştir.";
        if(swap&&n==0)return "Önce bir parça tak.";
        if(mode==0&&n==bays[i].n)return "Yuva dolu. Yükseltmeyi dene.";
        ItemStack in=remove?ItemStack.EMPTY:find(p,i);
        int mk=level(in,i);
        if(!remove){
            String msg=lock(p,i,mk);
            if(!msg.isEmpty())return msg;
            if(mk==0)return bays[i].name+" parçası envanterde yok.";
        }
        int j=remove?n-1:n;
        if(swap){
            j=0;
            for(int k=1;k<n;k++)if(tier(w,i,k)<tier(w,i,j))j=k;
            if(tier(w,i,j)>=mk)return "Daha yüksek kademeli parça gerekli.";
        }
        var slot=slots[i][j];
        var prior=w.getBlockState(slot);
        int old=prior.getValue(MK);
        // Do not silently discard extracted items in creative inventories or spill them from the ship.
        ItemStack out=old==0?ItemStack.EMPTY:new ItemStack(bays[i].block(old));
        var inv=p.getInventory();
        if(!out.isEmpty()&&inv.getFreeSlot()<0&&inv.getSlotWithRemainingSpace(out)<0
                &&(remove||in.getCount()>1))return "Eski parça için envanterde yer aç.";
        var next=stats(w,slot,mk);
        if(next==null)return "Uyumsuz parça.";
        if(this==FE && LongFEEnergySystem.getEnergy(w,be.tardisId())>LongFEEnergySystem.capacityFromModules(next))
            return "Önce depodaki FE miktarını düşür.";
        if(this==WARP && WarpEnergySystem.getEnergy(w)>WarpEnergySystem.capacity(next[0]))
            return "Önce depodaki WE miktarını düşür.";
        if(!w.setBlock(slot,prior.setValue(MK,mk),Block.UPDATE_CLIENTS))return "Bağlantı kurulamadı.";
        if(!be.integrate()){
            w.setBlock(slot,prior,Block.UPDATE_CLIENTS);be.integrate();
            return "İşlem geri alındı.";
        }
        if(!remove)in.shrink(1);
        if(!out.isEmpty()&&!inv.add(out))p.drop(out,false);
        p.getInventory().setChanged();
        return bays[i].name+(remove?" söküldü.":swap?" yükseltildi.":" takıldı.");
    }
    void snapshot(ServerPlayer p,CompoundTag v){
        var w=p.serverLevel();
        var be=anchor(w,port);
        String id=be.tardisId();
        v.putString("title",title);
        v.putInt("size",bays.length);
        String status=switch(this){
            case FE -> String.format(Locale.forLanguageTag("tr"),"%,d / %,d FE",LongFEEnergySystem.getEnergy(w,id),LongFEEnergySystem.getCapacity(w,id));
            case WARP -> WarpEnergySystem.getEnergy(w)+" / "+WarpEnergySystem.capacityForController(be)+" WE";
            case ENGINE -> count(w,4)>0?"Evrensel sürücü":count(w,3)>0?"Gezegensel sürücü":"Yerel uçuş";
        };
        v.putString("status",status);
        for(int i=0;i<bays.length;i++){
            v.putString("label"+i,bays[i].name);
            v.putInt("max"+i,bays[i].n);
            for(int j=0;j<bays[i].n;j++)v.putInt("s"+i+j,tier(w,i,j));
            int candidate=level(find(p,i),i);
            String lock=lock(p,i,candidate);
            v.putString("info"+i,!lock.isEmpty()?lock:candidate==0?"Gerekli   "+bays[i].name
                :"Hazır   "+bays[i].name+(this==ENGINE?"":"   MK"+candidate));
            v.putString("part"+i,bays[i].id(Math.max(1,candidate)));
        }
    }
}
