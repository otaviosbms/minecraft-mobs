package com.otavi.mobmod.client.mob.sealion;

import com.otavi.mobmod.client.core.ModMobRenderState;

public class SeaLionRenderState extends ModMobRenderState {
    /**
     * From 0 (walking) to 1 (swimming).
     */
    public float swimAmount;
    /**
     * From 0 (on all four flippers) to 1 (sitting up on the hind flippers).
     */
    public float sitAmount;
    /**
     * Where it is in the clap: 0 flippers apart, 0.5 flippers together, back to apart at 1.
     */
    public float clapPhase;
    /**
     * Goes from 1 (attack just started) to 0 (attack animation finished).
     */
    public float attackProgress;
}
