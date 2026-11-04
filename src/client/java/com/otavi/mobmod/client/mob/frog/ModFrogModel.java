package com.otavi.mobmod.client.mob.frog;

import com.otavi.mobmod.client.core.HasMobTraits;
import com.otavi.mobmod.client.core.VanillaSkinSpec;
import net.minecraft.client.model.animal.frog.FrogModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.FrogRenderState;

/**
 * The vanilla frog model and animations, plus what sleep needs: an eyelid over each bulging eye, and the head resting a
 * little lower. Each eyelid is the eye's own box, a bit bigger, so it covers the whole eye; its texture is painted by
 * {@link com.otavi.mobmod.client.core.VanillaVariantTextures}.
 */
public class ModFrogModel extends FrogModel {
    private static final String RIGHT_EYELID = "right_eyelid";
    private static final String LEFT_EYELID = "left_eyelid";
    private static final int TEXTURE_SIZE = 48;
    private static final float EYELID_GAP = 0.05F;
    private static final float SLEEP_HEAD_DROP = 0.15F;

    /**
     * Eyelid: 3x2x3, like the eye. Both use the same free area of the texture, 12x5 on the top right.
     */
    static final VanillaSkinSpec.UvBox EYELID_UV = new VanillaSkinSpec.UvBox(26, 0, 3, 2, 3);

    private final ModelPart head;
    private final ModelPart rightEyelid;
    private final ModelPart leftEyelid;

    public ModFrogModel(ModelPart root) {
        super(root);
        this.head = root.getChild("root").getChild("body").getChild("head");
        ModelPart eyes = this.head.getChild("eyes");
        this.rightEyelid = eyes.getChild("right_eye").getChild(RIGHT_EYELID);
        this.leftEyelid = eyes.getChild("left_eye").getChild(LEFT_EYELID);
    }

    /**
     * The vanilla mesh (opened by the access widener) with the eyelids added to the eyes.
     */
    public static LayerDefinition createLayer() {
        var mesh = FrogModel.createBodyLayer().mesh;
        PartDefinition eyes = mesh.getRoot().getChild("root").getChild("body").getChild("head").getChild("eyes");
        addEyelid(eyes.getChild("right_eye"), RIGHT_EYELID);
        addEyelid(eyes.getChild("left_eye"), LEFT_EYELID);
        return LayerDefinition.create(mesh, TEXTURE_SIZE, TEXTURE_SIZE);
    }

    private static void addEyelid(PartDefinition eye, String name) {
        eye.addOrReplaceChild(name, CubeListBuilder.create().texOffs(EYELID_UV.u(), EYELID_UV.v())
                .addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(EYELID_GAP)), PartPose.ZERO);
    }

    @Override
    public void setupAnim(FrogRenderState state) {
        super.setupAnim(state);
        var traits = ((HasMobTraits) state).traits();
        this.rightEyelid.visible = traits.eyesClosed();
        this.leftEyelid.visible = traits.eyesClosed();
        this.head.xRot += traits.sleepAmount * SLEEP_HEAD_DROP;
    }
}
