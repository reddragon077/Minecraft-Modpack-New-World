package net.newworld.player;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.util.SimpleBitStorage;

/** Operates on one raw chunk before the missing registry entries can become air.
 * No chunk loads, player scans or hard-coded replacements in already converted saves. */
public final class BridgeUpgrade {
    private BridgeUpgrade(){}
    private static final String MONITOR="computercraft:monitor_advanced";
    public static CompoundTag tile(int x,int y,int z){
        String role,face;
        if(z==12&&Math.abs(x)<=3&&y>=128&&y<=133){
            role=(x==0&&y==128)?"ship":"glass";face="north";
        }else if(Math.abs(x)==14&&Math.abs(z)<=2&&y>=130&&y<=133){
            role=(z==0&&y==130)?(x<0?"mine":"nav"):"glass";face=x<0?"east":"west";
        }else return null;
        CompoundTag s=new CompoundTag();
        s.putString("Name","newworldcore:wall_"+role);
        if(!role.equals("glass")){
            CompoundTag props=new CompoundTag();props.putString("facing",face);s.put("Properties",props);
        }
        return s;
    }
    private static int bits(int n){return Math.max(4,32-Integer.numberOfLeadingZeros(n-1));}
    public static void migrate(CompoundTag chunk){
        int cx=chunk.getInt("xPos"),cz=chunk.getInt("zPos");
        if(cx< -1||cx>0||cz< -1||cz>0)return;
        for(Tag entry:chunk.getList("sections",Tag.TAG_COMPOUND)){
            var section=(CompoundTag)entry;
            if(section.getByte("Y")!=8)continue;
            var states=section.getCompound("block_states");
            var palette=states.getList("palette",Tag.TAG_COMPOUND);
            if(palette.size()<2||palette.stream().noneMatch(a->MONITOR.equals(((CompoundTag)a).getString("Name"))))continue;
            int width=bits(palette.size()),per=64/width;
            var raw=states.getLongArray("data");
            if(raw.length!=(4096+per-1)/per)continue;
            var old=new SimpleBitStorage(width,4096,raw);
            var changed=new HashSet<Integer>();
            var next=new ListTag();
            int[] slots=new int[4096],remap=new int[palette.size()];
            Arrays.fill(remap,-1);
            for(int i=0;i<slots.length;i++){
                int idx=old.get(i);
                if(idx>=palette.size())return;
                var prev=palette.getCompound(idx);
                var dest=MONITOR.equals(prev.getString("Name"))?tile(cx*16+(i&15),128+(i>>8),cz*16+((i>>4)&15)):null;
                if(dest!=null){
                    changed.add(i);
                    int k=next.indexOf(dest);
                    if(k<0){k=next.size();next.add(dest);}
                    slots[i]=k;
                }else{
                    if(remap[idx]<0){remap[idx]=next.size();next.add(prev);}
                    slots[i]=remap[idx];
                }
            }
            if(changed.isEmpty())continue;
            var entities=chunk.getList("block_entities",Tag.TAG_COMPOUND);
            entities.removeIf(tag->{
                var b=(CompoundTag)tag;
                int x=b.getInt("x"),y=b.getInt("y"),z=b.getInt("z");
                return MONITOR.equals(b.getString("id"))&&(x>>4)==cx&&(z>>4)==cz&&(y>>4)==8
                    &&changed.contains(((y&15)<<8)|((z&15)<<4)|(x&15));
            });
            // Empty anchors still need BE tags in a fully generated chunk. Preserve unrelated NBT.
            for(int i:changed){
                int x=16*cx+(i&15),y=128+(i>>8),z=16*cz+((i>>4)&15);
                if(!tile(x,y,z).contains("Properties"))continue;
                var be=new CompoundTag();
                be.putString("id","newworldcore:wall_display");be.putInt("x",x);be.putInt("y",y);be.putInt("z",z);
                entities.add(be);
            }
            chunk.put("block_entities",entities);
            states.put("palette",next);
            states.putLongArray("data",new SimpleBitStorage(bits(next.size()),4096,slots).getRaw());
            chunk.remove("isLightOn");
        }
    }
}
