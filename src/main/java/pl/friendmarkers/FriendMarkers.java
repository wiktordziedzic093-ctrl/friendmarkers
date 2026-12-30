package pl.friendmarkers;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class FriendMarkers implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("friendmarkers", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.friendmarkers.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_G, category));
        KeyMapping add = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.friendmarkers.add", InputConstants.Type.KEYSYM, InputConstants.KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new FriendsScreen());
            while (add.consumeClick()) toggleTarget(mc);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("friendmarkers", "markers"),
                MarkerHud::render);
    }

    private static void toggleTarget(Minecraft mc) {
        if (mc.player == null || !(mc.crosshairPickEntity instanceof Player target)) return;
        String name = target.getGameProfile().name();
        boolean was = Config.INSTANCE.isFriend(name);
        if (was) Config.INSTANCE.remove(name);
        else Config.INSTANCE.add(name);
        mc.player.displayClientMessage(Component.literal((was ? "Usunięto: " : "Dodano: ") + name), true);
    }
}
