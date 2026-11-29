package dev.lunarcurse.client;

import dev.lunarcurse.LunarCurse;
import dev.lunarcurse.entity.WerewolfEntity;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WerewolfRenderer extends BipedEntityRenderer<WerewolfEntity, WerewolfModel> {
    private final Identifier texture;
    private final float size;

    public WerewolfRenderer(EntityRendererFactory.Context ctx, String textureName, float size, float shadow) {
        super(ctx, new WerewolfModel(ctx.getPart(WerewolfModel.LAYER)), shadow);
        this.texture = LunarCurse.id("textures/entity/" + textureName + ".png");
        this.size = size;
    }

    @Override
    public Identifier getTexture(WerewolfEntity entity) { return texture; }

    @Override
    protected void scale(WerewolfEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(size, size, size);
    }
}
