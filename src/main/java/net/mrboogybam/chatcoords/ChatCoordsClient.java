package net.mrboogybam.chatcoords;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import java.util.Locale;
import java.util.function.Consumer;

public class ChatCoordsClient implements ClientModInitializer {
    static String format(double x, double y, double z, String dimension) {
        String label = switch (dimension) {
            case "minecraft:overworld" -> "Overworld";
            case "minecraft:the_nether" -> "Nether";
            case "minecraft:the_end" -> "End";
            default -> dimension;
        };
        String prefix = String.format(Locale.ROOT,"x%.0f, y%.0f, z%.0f, ",x,y,z);
        return prefix + label.substring(0,Math.min(label.length(),256-prefix.length()));
    }

    static boolean drain(KeyBinding key) {
        boolean pressed = key.wasPressed();
        while (key.wasPressed()) { /* Coalesce repeats within this tick. */ }
        return pressed;
    }

    static void dispatch(boolean send, boolean preview, boolean allowed, String message,
                         Consumer<String> chat, Consumer<String> draft) {
        if (!allowed) return;
        if (preview) draft.accept(message);
        else if (send) chat.accept(message);
    }

    @Override public void onInitializeClient() {
        var send = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ccoords.send",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_N,"key.categories.ccoords"));
        var preview = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.ccoords.preview",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_UNKNOWN,"key.categories.ccoords"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean show = drain(preview);
            boolean share = drain(send);
            if ((!share && !show) || client.player == null || client.world == null ||
                    client.currentScreen != null || client.getOverlay()!=null || !client.isWindowFocused()) return;
            var player = client.player;
            String message = format(player.getX(),player.getY(),player.getZ(),
                client.world.getRegistryKey().getValue().toString());
            dispatch(share,show,client.getChatRestriction().allowsChat(client.isInSingleplayer()),
                message,player.networkHandler::sendChatMessage, text -> client.setScreen(new ChatScreen(text)));
        });
    }
}
