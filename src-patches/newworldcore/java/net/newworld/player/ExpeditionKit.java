package net.newworld.player;

import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.menu.locator.MenuLocators;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.newworld.core.*;
import net.pedroksl.advanced_ae.common.items.armors.QuantumArmorBase;
import static net.newworld.player.ChapterOne.*;

/** The armor stays in the vanilla armor slots, including when its AdvancedAE card menu is open. */
@EventBusSubscriber(modid="newworldcore")
public final class ExpeditionKit {
    private ExpeditionKit() {}
    private static final EquipmentSlot[] SLOTS={EquipmentSlot.FEET,EquipmentSlot.LEGS,EquipmentSlot.CHEST,EquipmentSlot.HEAD};
    private static final String[] ARMOR={"boots","leggings","chestplate","helmet"};
    private static final String[] TOOLS={"pickaxe","axe","shovel","sword"};
    private static final String OWNER="nwSuitOwner";
    private static final String TOOL="kubejs:expedition_";
    private static Item item(String id){return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));}
    private static boolean mine(ServerPlayer p,ItemStack s){
        return s.getItem() instanceof QuantumArmorBase
                && s.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getString(OWNER).equals(p.getStringUUID());
    }
    private static void bind(ServerPlayer p,ItemStack stack){
        var curse=p.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.BINDING_CURSE);
        if(stack.getEnchantments().getLevel(curse)==0) stack.enchant(curse,1);
        if(!mine(p,stack)) CustomData.update(DataComponents.CUSTOM_DATA,stack,t->t.putString(OWNER,p.getStringUUID()));
    }
    static boolean suit(ServerPlayer p){
        for(var slot:SLOTS) if(!mine(p,p.getItemBySlot(slot))) return false;
        return true;
    }
    static int percent(ServerPlayer p){
        double stored=0,capacity=0;
        for(var slot:SLOTS){
            var s=p.getItemBySlot(slot);
            if(!mine(p,s)||!(s.getItem() instanceof IAEItemPowerStorage cell))return -1;
            stored+=cell.getAECurrentPower(s);
            capacity+=cell.getAEMaxPower(s);
        }
        return capacity>0?Math.clamp((int)Math.ceil(stored*100/capacity),0,100):-1;
    }
    static void issue(ServerPlayer p) {
        var state=Expedition.state(p);
        if (state.getBoolean("issued79")) return;
        var inv=p.getInventory();
        // Preflight all space, including the old armor. Never drop or delete equipment during migration.
        int need=4, free=0;
        for(var slot:SLOTS) if(!p.getItemBySlot(slot).isEmpty()) need++;
        for(var s:inv.items) if(s.isEmpty()) free++;
        if(free<need){
            if(!state.getBoolean("needSpace") || p.tickCount%200==0)
                note(p,"Eski eşyalarını saklayabilmem için envanterde "+need+" boş yer bırak.");
            state.putBoolean("needSpace",true);
            return;
        }
        var gear=new ItemStack[4];
        var tools=new ItemStack[4];
        for(int i=0;i<4;i++) {
            gear[i]=new ItemStack(item("advanced_ae:quantum_"+ARMOR[i]));
            tools[i]=new ItemStack(item(TOOL+TOOLS[i]+"_1"));
            if(!(gear[i].getItem() instanceof QuantumArmorBase q) || tools[i].isEmpty()) {
                note(p,"Donanım yüklenemedi. Paket sürümünü kontrol et.");
                return;
            }
            bind(p,gear[i]);
            q.injectAEPower(gear[i],Math.min(10000,q.getAEMaxPower(gear[i])),Actionable.MODULATE);
            tools[i].set(DataComponents.UNBREAKABLE,new Unbreakable(true));
        }
        for(int i=0;i<4;i++) {
            var old=p.getItemBySlot(SLOTS[i]);
            if(!old.isEmpty()) inv.setItem(inv.getFreeSlot(),old);
            p.setItemSlot(SLOTS[i],gear[i]);
            inv.setItem(inv.getFreeSlot(),tools[i]);
        }
        state.putBoolean("issued79",true);
        inv.setChanged();
        p.inventoryMenu.broadcastChanges();
        note(p,"Quantum seti bağlandı. N → Sefer → Kask ile kart yuvasını incele. Alet seçimi sana ait.");
    }
    private static void note(ServerPlayer p,String text){p.sendSystemMessage(Component.literal("§b◇ TANIK §r"+text));}

    // Only take the actual dropped stacks. With keepInventory on, there is nothing to claim.
    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void drops(LivingDropsEvent e) {
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        var drops=e.getDrops().iterator();
        while(drops.hasNext()){
            var s=drops.next().getItem();
            if(!mine(p,s))continue;
            var tag=Expedition.state(p);
            for(int i=0;i<4;i++) if(s.is(item("advanced_ae:quantum_"+ARMOR[i])) && !tag.contains("restore"+i)) {
                tag.put("restore"+i,s.save(p.registryAccess()));
                drops.remove();
                break;
            }
        }
    }
    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if(e.getEntity() instanceof ServerPlayer p && Expedition.state(p).getBoolean("issued79")) maintain(p);
    }
    static void maintain(ServerPlayer p){
        var tag=Expedition.state(p);
        for(int i=0;i<4;i++){
            var current=p.getItemBySlot(SLOTS[i]);
            if(mine(p,current)) {bind(p,current);continue;}
            if(p.isCreative())continue;
            String key="restore"+i;
            if(tag.contains(key)){
                var restored=ItemStack.parse(p.registryAccess(),tag.get(key)).orElse(ItemStack.EMPTY);
                if(!mine(p,restored))continue;
                if(!current.isEmpty() && p.getInventory().getFreeSlot()<0)continue;
                if(!current.isEmpty())p.getInventory().setItem(p.getInventory().getFreeSlot(),current);
                p.setItemSlot(SLOTS[i],restored);
                tag.remove(key);
                continue;
            }
            // Recover the very same stack if a mod bypassed vanilla's Binding check.
            var inv=p.getInventory();
            for(int j=0;j<inv.items.size();j++){
                var s=inv.getItem(j);
                if(s.is(item("advanced_ae:quantum_"+ARMOR[i])) && mine(p,s)) {
                    inv.setItem(j,current);
                    p.setItemSlot(SLOTS[i],s);
                    break;
                }
            }
        }
    }
    static String control(ServerPlayer p,String cmd){
        if(!Expedition.aboard(p))return "Zırh ayarları için kendi gemine dön.";
        if(!suit(p))return "Quantum seti bekleniyor. Envanterinde yer aç.";
        if(cmd.equals("zirhsarj"))return charge(p);
        int i=cmd.charAt(4)-'0';
        if(i<0 || i>=4)return "Geçersiz yuva.";
        var stack=p.getItemBySlot(SLOTS[i]);
        var locator=MenuLocators.forInventorySlot(36+i);
        if(locator.locateItem(p)!=stack || !((QuantumArmorBase)stack.getItem()).openFromEquipmentSlot(p,locator))
            return "Kart yuvası açılamadı.";
        BridgeTraining.inspected(p);
        return "";
    }
    static String charge(ServerPlayer p){
        var ship=Expedition.owner(p);
        if(ship==null || !Expedition.aboard(p))return "Köprü bağlantısı yok.";
        String key=ship.getId();
        int total=0;
        int limit=CrewSkills.has(p,"muhendislik","regulator")?750:CrewSkills.has(p,"muhendislik","charge")?625:500;
        for(var slot:SLOTS){
            var s=p.getItemBySlot(slot);
            if(!mine(p,s) || !(s.getItem() instanceof IAEItemPowerStorage cell))continue;
            int amount=(int)Math.min(limit, Math.floor(cell.getAEMaxPower(s)-cell.getAECurrentPower(s)));
            if(amount<1)continue;
            int cost=(1000*amount+limit-1)/limit;
            long reserve=ShipRoomRegistry.feEmergencyReserve(key);
            if(LongFEEnergySystem.consume(p.serverLevel(),key,cost,reserve,true)!=cost)continue;
            if(LongFEEnergySystem.consume(p.serverLevel(),key,cost,reserve,false)!=cost)continue;
            double unused=cell.injectAEPower(s,amount,Actionable.MODULATE);
            int refund=(int)Math.floor(unused*1000/limit);
            if(refund>0) LongFEEnergySystem.add(p.serverLevel(),key,refund,false);
            total+=cost-refund;
        }
        return total==0?"Şarj gerekmedi veya FE rezervi yetersiz.":"Quantum şarjı • "+total+" FE aktarıldı.";
    }
    static String refit(ServerPlayer p, StationSlots tray){
        var stack=tray.input();
        String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if(!id.startsWith(TOOL))return null;
        int level=id.charAt(id.length()-1)-'0';
        if(level<1 || level>=4)return "Bu alet son kademede.";
        int i=level-1;
        String[] gate={"grid","network","synthesis"};
        String[] steps={"Güç","ME bağlantısı","Sentez"};
        String[] material={"kubejs:grid_board","kubejs:network_board","kubejs:synthesis_board"};
        String[] cards={"güç devresi","ME bağlantı kartı","sentez kartı"};
        if(!done(p,gate[i]))return "Gerekli araştırma • "+steps[i];
        var card=tray.card();
        if(!card.is(item(material[i])))return "Kart yuvasına "+cards[i]+" koy.";
        var next=item(id.substring(0,id.length()-1)+(level+1));
        if(next==Items.AIR || stack.getCount()!=1)return "Başlık bulunamadı.";
        // Preserve custom name, enchants and other patches, using the new tier's tool defaults.
        var result=stack.transmuteCopy(next,1);
        result.set(DataComponents.UNBREAKABLE,new Unbreakable(true));
        if(!tray.output().isEmpty())return "Önce ürünü al.";
        tray.setItem(2,result);
        tray.removeItem(0,1);
        card.shrink(1);
        award(p,"refit");
        return "Alet güncellendi • "+result.getHoverName().getString();
    }
}
