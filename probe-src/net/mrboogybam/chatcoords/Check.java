package net.mrboogybam.chatcoords;

import java.util.*;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import static net.mrboogybam.chatcoords.ChatCoordsClient.*;

public class Check implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
    public void onPreLaunch() {
        try {
            net.minecraft.SharedConstants.createGameVersion();
            net.minecraft.Bootstrap.initialize();
            var key=new KeyBinding("probe.send",InputUtil.Type.KEYSYM,78,"probe");
            for(int i=0;i<8;i++) KeyBinding.onKeyPressed(key.getDefaultKey());
            if (!drain(key) || drain(key)) throw new AssertionError("repeat");
            var labels=Map.of("minecraft:overworld","Overworld","minecraft:the_nether","Nether",
                "minecraft:the_end","End","example:moon","example:moon");
            int checks=0;
            for (var locale:List.of(Locale.US,Locale.GERMANY,Locale.forLanguageTag("ar"))) {
                Locale.setDefault(locale);
                for (var entry:labels.entrySet()) {
                    String text=format(-1.5,64.2,999.9,entry.getKey());
                    if (!text.equals("x-2, y64, z1000, "+entry.getValue())) throw new AssertionError(text);
                    for (int mask=0;mask<8;mask++) {
                        var sent=new ArrayList<String>();
                        var draft=new ArrayList<String>();
                        dispatch((mask&1)!=0,(mask&2)!=0,(mask&4)!=0,text,sent::add,draft::add);
                        if (!sent.equals(mask==5?List.of(text):List.of()) ||
                            !draft.equals(mask>=6?List.of(text):List.of())) throw new AssertionError(mask);
                        checks++;
                    }
                }
            }
            if (format(1,2,3,"custom:"+"a".repeat(300)).length()!=256) throw new AssertionError("length");
            System.out.println("PASS coordinates cases="+checks+" key repeat and length");
            Runtime.getRuntime().halt(0);
        } catch(Throwable t) {
            t.printStackTrace();
            Runtime.getRuntime().halt(3);
        }
    }
}
