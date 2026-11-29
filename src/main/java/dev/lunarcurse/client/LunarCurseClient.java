package dev.lunarcurse.client;

import dev.lunarcurse.LunarCurse;
import dev.lunarcurse.ModEffects;
import dev.lunarcurse.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class LunarCurseClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(WerewolfModel.LAYER, WerewolfModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.WEREWOLF, ctx -> new WerewolfRenderer(ctx, "werewolf", 1.1f, 0.5f));
        EntityRendererRegistry.register(ModEntities.WEREWOLF_PUP, ctx -> new WerewolfRenderer(ctx, "werewolf", 0.65f, 0.3f));
        EntityRendererRegistry.register(ModEntities.WHITE_WEREWOLF, ctx -> new WerewolfRenderer(ctx, "werewolf_white", 1.1f, 0.5f));
        EntityRendererRegistry.register(ModEntities.ALPHA_WEREWOLF, ctx -> new WerewolfRenderer(ctx, "werewolf_alpha", 1.6f, 1.0f));
        EntityRendererRegistry.register(ModEntities.HOLY_WATER, FlyingItemEntityRenderer::new);

        // A werewolf-form player cannot open the inventory.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.currentScreen instanceof InventoryScreen
                    && client.player.hasStatusEffect(ModEffects.WEREWOLF_FORM)) {
                client.setScreen(null);
            }
        });

        // Short description under every item of the mod (tooltip.lunarcurse.<item>).
        ItemTooltipCallback.EVENT.register((stack, ctx, type, lines) -> {
            Identifier id = Registries.ITEM.getId(stack.getItem());
            if (id.getNamespace().equals(LunarCurse.MOD_ID)) {
                String key = "tooltip.lunarcurse." + id.getPath();
                if (I18n.hasTranslation(key)) lines.add(Text.translatable(key).formatted(Formatting.GRAY));
            }
        });
    }
}
