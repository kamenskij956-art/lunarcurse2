package dev.lunarcurse;

import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ModAdvancements {
    private ModAdvancements() {}

    /** Grants an advancement whose only criterion is "code" (minecraft:impossible). */
    public static void grant(ServerPlayerEntity player, String name) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        AdvancementEntry entry = server.getAdvancementLoader().get(LunarCurse.id(name));
        if (entry != null) player.getAdvancementTracker().grantCriterion(entry, "code");
    }
}
