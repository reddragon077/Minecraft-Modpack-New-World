package net.newworld.player;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.RecipeToast;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ToastAddEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
public final class ShipControls {
    public static final KeyMapping DRINK = new KeyMapping("key.newworldcore.drink",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, "key.categories.newworldcore");
    public static final KeyMapping SKILLS = new KeyMapping("key.newworldcore.expedition_skills",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F6, "key.categories.newworldcore");

    @EventBusSubscriber(modid="newworldcore",value=Dist.CLIENT)
    public static final class Keys {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) { event.register(SKILLS); event.register(DRINK); }
    }

    @SubscribeEvent public static void toast(ToastAddEvent event) {
        if (event.getToast() instanceof RecipeToast) event.setCanceled(true);
    }

    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void compass(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) {
        if(e.getLevel().isClientSide() && !e.getEntity().isSpectator() &&
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).toString().equals("kubejs:tanik_tablet")){
            Minecraft.getInstance().setScreen(new TabletHome());
            return;
        }
        if (!e.getLevel().isClientSide() || e.getHand()!=net.minecraft.world.InteractionHand.MAIN_HAND
                || e.getEntity().isShiftKeyDown() || e.getEntity().isSpectator()) return;
        if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).toString().equals("kubejs:field_compass"))
            Minecraft.getInstance().setScreen(new PlayerShipScreen(6));
    }

    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOW)
    public static void supplementUse(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) {
        var frame=PlayerShipScreen.environment;
        if(e.getLevel().isClientSide()&&frame!=null&&e.getEntity().isShiftKeyDown())
            Provisions.startSupplement(e,frame.getIntArray("diet"),frame.getBoolean("home"));
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        var mc=Minecraft.getInstance();
        while(DRINK.consumeClick()){
            if(mc.player!=null&&mc.screen==null&&mc.getConnection()!=null)mc.getConnection().sendCommand("sefer su");
        }
        while(SKILLS.consumeClick()) {
            if (mc.player!=null && mc.screen==null && mc.getConnection()!=null)
                mc.getConnection().sendCommand("sefer beceri");
        }
    }
}
