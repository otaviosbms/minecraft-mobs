package com.otavi.mobmod.client.mob.lion;

import com.otavi.mobmod.client.core.ModMobRenderState;

public class LionRenderState extends ModMobRenderState {
    /**
     * Goes from 1 (attack just started) to 0 (attack animation finished).
     */
    public float attackProgress;
    /**
     * Goes from 1 (roar just started) to 0 (roar finished).
     */
    public float roarProgress;
    /**
     * Goes from 1 (growl just started) to 0 (growl finished).
     */
    public float growlProgress;
    /**
     * 1 while it chases or fights (hunting, defending the pride), 0 otherwise.
     */
    public float angerAmount;
}
