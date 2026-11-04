package com.otavi.mobmod.client.mob.sealion;

import com.otavi.mobmod.client.core.ClientMob;
import com.otavi.mobmod.mob.sealion.SeaLionMob;
import net.minecraft.client.model.geom.ModelLayerLocation;

public final class SeaLionClient implements ClientMob {
    public static final ModelLayerLocation ADULT_LAYER = ClientMob.layer("sea_lion");
    public static final ModelLayerLocation BABY_LAYER = ClientMob.layer("sea_lion_baby");

    @Override
    public void register(Registrar registrar) {
        registrar.layer(ADULT_LAYER, SeaLionModel::createAdultLayer);
        registrar.layer(BABY_LAYER, SeaLionModel::createBabyLayer);
        registrar.renderer(SeaLionMob.TYPE, SeaLionRenderer::new);
    }
}
