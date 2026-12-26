package com.otavi.mobmod.client.mob.kangaroo;

import com.otavi.mobmod.client.core.ModMobRenderState;

public class KangarooRenderState extends ModMobRenderState {
    /**
     * Goes from 1 (kick just started) to 0 (kick finished).
     */
    public float attackProgress;
    /**
     * From 0 (crouched) to 1 (standing up to keep watch).
     */
    public float standAmount;
    /**
     * From 0 (on the ground) to 1 (in the middle of a hop).
     */
    public float airAmount;
    /**
     * From 1 (rising fast, just pushed off) to -1 (falling fast, about to land).
     */
    public float rise;
}
