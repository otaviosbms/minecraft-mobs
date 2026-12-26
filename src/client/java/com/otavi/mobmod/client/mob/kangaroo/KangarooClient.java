package com.otavi.mobmod.client.mob.kangaroo;

import com.otavi.mobmod.client.core.ClientMob;
import com.otavi.mobmod.mob.kangaroo.KangarooMob;
import net.minecraft.client.model.geom.ModelLayerLocation;

public final class KangarooClient implements ClientMob {
    public static final ModelLayerLocation ADULT_LAYER = ClientMob.layer("kangaroo");
    public static final ModelLayerLocation JOEY_LAYER = ClientMob.layer("kangaroo_joey");

    @Override
    public void register(Registrar registrar) {
        registrar.layer(ADULT_LAYER, KangarooModel::createAdultLayer);
        registrar.layer(JOEY_LAYER, KangarooModel::createJoeyLayer);
        registrar.renderer(KangarooMob.TYPE, KangarooRenderer::new);
    }
}
