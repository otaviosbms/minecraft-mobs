package com.otavi.mobmod.client.mob.lion;

import com.otavi.mobmod.client.core.ClientMob;
import com.otavi.mobmod.mob.lion.LionMob;
import net.minecraft.client.model.geom.ModelLayerLocation;

public final class LionClient implements ClientMob {
    public static final ModelLayerLocation ADULT_LAYER = ClientMob.layer("lion");
    public static final ModelLayerLocation CUB_LAYER = ClientMob.layer("lion_cub");

    @Override
    public void register(Registrar registrar) {
        registrar.layer(ADULT_LAYER, LionModel::createAdultLayer);
        registrar.layer(CUB_LAYER, LionModel::createCubLayer);
        registrar.renderer(LionMob.TYPE, LionRenderer::new);
    }
}
