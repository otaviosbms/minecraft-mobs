package com.otavi.mobmod.client.mob.kangaroo;

import com.otavi.mobmod.client.core.ModMobRenderer;
import com.otavi.mobmod.mob.kangaroo.Kangaroo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/**
 * Textures come from {@link ModMobRenderer}: kangaroo.png, kangaroo_albino.png and kangaroo_melanistic.png.
 * The joey model is a scaled-down adult, so both share the same UV layout.
 */
public class KangarooRenderer extends ModMobRenderer<Kangaroo, KangarooRenderState, KangarooModel> {
    /**
     * Vertical speed (blocks per tick) of the push-off of a hop, read as a full rise.
     */
    private static final float HOP_SPEED = 0.35F;

    public KangarooRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new KangarooModel(context.bakeLayer(KangarooClient.ADULT_LAYER)),
                new KangarooModel(context.bakeLayer(KangarooClient.JOEY_LAYER)),
                0.5F
        );
    }

    @Override
    public KangarooRenderState createRenderState() {
        return new KangarooRenderState();
    }

    @Override
    public void extractRenderState(Kangaroo kangaroo, KangarooRenderState state, float partialTick) {
        super.extractRenderState(kangaroo, state, partialTick);
        int tick = kangaroo.getAttackAnimationTick();
        state.attackProgress = tick > 0 ? Math.max(0.0F, (tick - partialTick) / Kangaroo.ATTACK_ANIMATION_LENGTH) : 0.0F;
        state.standAmount = kangaroo.getStandAmount(partialTick);
        state.airAmount = kangaroo.getAirAmount(partialTick);
        state.rise = Mth.clamp((float) (kangaroo.getY() - kangaroo.yo) / HOP_SPEED, -1.0F, 1.0F);
    }

    /**
     * Lies on its side like the default pose: the body (8 px wide once scaled) rests on the ground, the thighs sticking
     * out a little past it.
     */
    @Override
    protected float getSleepingHalfWidth(KangarooRenderState state) {
        return state.boundingBoxWidth * 0.34F;
    }
}
