package com.otavi.mobmod.client.mob.kangaroo;

import com.otavi.mobmod.entity.genetics.Sex;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartNames;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Kangaroo like the reference, crouched forward on its hind legs: big hips and a narrower chest, a tall throat under a
 * small head with a long muzzle, a dark nose and tall upright ears, short arms hanging in front of the chest, strong
 * thighs on the sides of the hips with a thin shank and a long foot flat on the ground, and a thick tail reaching far
 * behind, tapering in two segments.
 * <p>
 * Head, arms and tail are children of the body, so they follow it when it pitches: forward on each hop, up when it
 * stands to keep watch, back onto the tail when it kicks. The hind legs stay on the root and carry the weight.
 * Adult females show the pouch on the belly. Males are bigger through the scale attribute. Joeys are the adult model
 * scaled down by half, with a bigger head.
 * <p>
 * The geometry is built at twice the usual pixel size and scaled down, like the lion, so the face can be painted in
 * detail. Every animation is procedural (no keyframes). UV layout (128x128) is documented in
 * tools/textures/KangarooTexture.java.
 */
public class KangarooModel extends EntityModel<KangarooRenderState> {
    public static final String NECK = "neck";
    public static final String MUZZLE = "muzzle";
    public static final String POUCH = "pouch";
    public static final String TAIL_TIP = "tail_tip";
    public static final String RIGHT_LOWER_LEG = "right_lower_leg";
    public static final String LEFT_LOWER_LEG = "left_lower_leg";
    public static final String RIGHT_EYELID = "right_eyelid";
    public static final String LEFT_EYELID = "left_eyelid";

    public static final int TEXTURE_SIZE = 128;

    private static final float ADULT_SCALE = 0.5F;
    /**
     * Joeys have big heads for their size.
     */
    private static final float JOEY_HEAD_SCALE = 1.4F;

    // The rest of this block is in detailed pixels and radians. A negative xRot raises whatever reaches forward and
    // lowers whatever reaches backward.
    /**
     * At rest the tail reaches back and a little down, its tip almost level.
     */
    private static final float TAIL_PITCH = -0.3F;
    private static final float TAIL_TIP_PITCH = 0.15F;
    private static final float ARM_PITCH = -0.25F;
    private static final float EAR_PITCH = -0.15F;
    private static final float EAR_ROLL = 0.2F;
    /**
     * Standing up to keep watch, the body pitches up around the hips until it is almost upright.
     */
    private static final float STAND_PITCH = -0.85F;
    /**
     * How far the eyelids sit outside the head, so they do not flicker against the painted eyes.
     */
    private static final float EYELID_GAP = 0.05F;

    private final ModelPart body;
    private final ModelPart pouch;
    private final ModelPart tail;
    private final ModelPart tailTip;
    private final ModelPart head;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart rightEyelid;
    private final ModelPart leftEyelid;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart rightLowerLeg;
    private final ModelPart leftLowerLeg;

    public KangarooModel(ModelPart root) {
        super(root);
        this.body = root.getChild(PartNames.BODY);
        this.pouch = this.body.getChild(POUCH);
        this.tail = this.body.getChild(PartNames.TAIL);
        this.tailTip = this.tail.getChild(TAIL_TIP);
        this.head = this.body.getChild(PartNames.HEAD);
        this.rightEar = this.head.getChild(PartNames.RIGHT_EAR);
        this.leftEar = this.head.getChild(PartNames.LEFT_EAR);
        this.rightEyelid = this.head.getChild(RIGHT_EYELID);
        this.leftEyelid = this.head.getChild(LEFT_EYELID);
        this.rightArm = this.body.getChild(PartNames.RIGHT_ARM);
        this.leftArm = this.body.getChild(PartNames.LEFT_ARM);
        this.rightLeg = root.getChild(PartNames.RIGHT_LEG);
        this.leftLeg = root.getChild(PartNames.LEFT_LEG);
        this.rightLowerLeg = this.rightLeg.getChild(RIGHT_LOWER_LEG);
        this.leftLowerLeg = this.leftLeg.getChild(LEFT_LOWER_LEG);
    }

    /**
     * Detailed geometry, crouched: the ground is at y=24 and the hips (the pivot of the body) at y=4.
     */
    private static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Body: big hips at the back, a narrower and lower chest in front of them, and the tall throat reaching up to
        // the head
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-8.0F, -12.0F, -10.0F, 16.0F, 18.0F, 20.0F)
                .texOffs(72, 0).addBox(-6.0F, -10.0F, -26.0F, 12.0F, 15.0F, 16.0F), PartPose.offset(0.0F, 4.0F, 8.0F));
        body.addOrReplaceChild(NECK, CubeListBuilder.create()
                .texOffs(92, 38).addBox(-4.0F, -13.0F, -32.0F, 8.0F, 15.0F, 8.0F), PartPose.ZERO);
        // Pouch (adult females): a bulge on the belly, between the arms and the hind legs
        body.addOrReplaceChild(POUCH, CubeListBuilder.create()
                .texOffs(0, 87).addBox(-5.5F, 3.0F, -16.0F, 11.0F, 5.0F, 12.0F), PartPose.ZERO);

        // Tail: thick at the base, low on the rump, tapering in two segments
        PartDefinition tail = body.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create()
                .texOffs(0, 38).addBox(-3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 16.0F), PartPose.offsetAndRotation(0.0F, -1.0F, 9.0F, TAIL_PITCH, 0.0F, 0.0F));
        tail.addOrReplaceChild(TAIL_TIP, CubeListBuilder.create()
                .texOffs(46, 38).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 15.0F, TAIL_TIP_PITCH, 0.0F, 0.0F));

        // Head: small, on top of the throat, with a long muzzle and the dark nose on its tip
        PartDefinition head = body.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create()
                .texOffs(80, 61).addBox(-4.5F, -7.0F, -9.0F, 9.0F, 8.0F, 10.0F), PartPose.offset(0.0F, -10.0F, -28.0F));
        head.addOrReplaceChild(MUZZLE, CubeListBuilder.create()
                .texOffs(80, 80).addBox(-3.0F, -3.0F, -15.0F, 6.0F, 4.0F, 6.0F), PartPose.ZERO);
        // Ears: tall and upright on the back of the head, leaning out and back a little
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create()
                .texOffs(104, 80).addBox(-1.5F, -9.0F, -1.0F, 3.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(-3.0F, -7.0F, -1.0F, EAR_PITCH, 0.0F, -EAR_ROLL));
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create()
                .texOffs(104, 80).mirror().addBox(-1.5F, -9.0F, -1.0F, 3.0F, 9.0F, 2.0F), PartPose.offsetAndRotation(3.0F, -7.0F, -1.0F, EAR_PITCH, 0.0F, EAR_ROLL));
        // Eyelids: flat patches of fur just outside the painted eyes (3x2 on the sides of the head), shown while asleep
        head.addOrReplaceChild(RIGHT_EYELID, CubeListBuilder.create()
                .texOffs(114, 80).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 3.0F), PartPose.offset(-4.5F - EYELID_GAP, -5.0F, -7.0F));
        head.addOrReplaceChild(LEFT_EYELID, CubeListBuilder.create()
                .texOffs(114, 80).mirror().addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 3.0F), PartPose.offset(4.5F + EYELID_GAP, -5.0F, -7.0F));

        // Arms: short, hanging from the front of the chest and reaching a little forward
        body.addOrReplaceChild(PartNames.RIGHT_ARM, CubeListBuilder.create()
                .texOffs(46, 87).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F), PartPose.offsetAndRotation(-4.5F, 1.0F, -22.0F, ARM_PITCH, 0.0F, 0.0F));
        body.addOrReplaceChild(PartNames.LEFT_ARM, CubeListBuilder.create().mirror()
                .texOffs(46, 87).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F), PartPose.offsetAndRotation(4.5F, 1.0F, -22.0F, ARM_PITCH, 0.0F, 0.0F));

        // Hind legs: a strong thigh on the side of the hips; below the knee a thin shank going down to the heel and the
        // long foot lying flat on the ground, its toes forward
        root.addOrReplaceChild(PartNames.RIGHT_LEG, CubeListBuilder.create()
                .texOffs(46, 61).addBox(-2.5F, -4.0F, -6.0F, 5.0F, 14.0F, 12.0F), PartPose.offset(-8.5F, 2.0F, 8.0F))
                .addOrReplaceChild(RIGHT_LOWER_LEG, CubeListBuilder.create()
                        .texOffs(62, 87).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .texOffs(0, 61).addBox(-2.5F, 9.0F, -16.0F, 5.0F, 4.0F, 18.0F), PartPose.offset(0.0F, 9.0F, 4.0F));
        root.addOrReplaceChild(PartNames.LEFT_LEG, CubeListBuilder.create().mirror()
                .texOffs(46, 61).addBox(-2.5F, -4.0F, -6.0F, 5.0F, 14.0F, 12.0F), PartPose.offset(8.5F, 2.0F, 8.0F))
                .addOrReplaceChild(LEFT_LOWER_LEG, CubeListBuilder.create().mirror()
                        .texOffs(62, 87).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .texOffs(0, 61).addBox(-2.5F, 9.0F, -16.0F, 5.0F, 4.0F, 18.0F), PartPose.offset(0.0F, 9.0F, 4.0F));

        return mesh;
    }

    public static LayerDefinition createAdultLayer() {
        return LayerDefinition.create(createMesh(), TEXTURE_SIZE, TEXTURE_SIZE).apply(MeshTransformer.scaling(ADULT_SCALE));
    }

    public static LayerDefinition createJoeyLayer() {
        return LayerDefinition.create(createMesh(), TEXTURE_SIZE, TEXTURE_SIZE).apply(MeshTransformer.scaling(ADULT_SCALE * 0.5F));
    }

    @Override
    public void setupAnim(KangarooRenderState state) {
        // Resets every part to its default pose: rotations below are relative to it
        super.setupAnim(state);

        this.pouch.visible = state.traits.sex == Sex.FEMALE && !state.isBaby;
        if (state.isBaby) {
            this.head.xScale = JOEY_HEAD_SCALE;
            this.head.yScale = JOEY_HEAD_SCALE;
            this.head.zScale = JOEY_HEAD_SCALE;
        }

        float age = state.ageInTicks;
        float sleep = state.traits.sleepAmount;
        float awake = 1.0F - sleep;

        // Ears are never still: each one turns now and then on its own, more often while it keeps watch
        float alert = 1.0F + state.standAmount;
        this.rightEar.yRot = Mth.sin(age * 0.06F * alert) * Mth.sin(age * 0.017F) * 0.4F * awake;
        this.leftEar.yRot = Mth.sin(age * 0.06F * alert + 1.7F) * Mth.sin(age * 0.013F) * 0.4F * awake;
        // The tail sways a little
        this.tail.yRot = Mth.sin(age * 0.05F) * 0.06F * awake;
        this.tailTip.yRot = Mth.sin(age * 0.05F - 0.9F) * 0.1F * awake;

        this.animateHop(state);
        this.animateStanding(state.standAmount);
        this.animateKick(state.attackProgress);

        // Head follows where the kangaroo looks, staying level whatever the body does
        this.head.xRot += state.xRot * Mth.DEG_TO_RAD - this.body.xRot;
        this.head.yRot = Math.clamp(state.yRot, -60.0F, 60.0F) * Mth.DEG_TO_RAD;

        this.animateSleeping(state, sleep, age);
    }

    /**
     * Both hind feet push off together: legs stretched out behind while it rises, swung forward to land, with the arms
     * tucked against the chest and the tail held out straight for balance.
     */
    private void animateHop(KangarooRenderState state) {
        float air = state.airAmount;
        if (air <= 0.0F) {
            return;
        }
        float rise = state.rise;
        float leg = air * (0.15F + 0.65F * rise);
        float lower = air * 0.45F * Math.max(rise, 0.0F);
        this.rightLeg.xRot += leg;
        this.leftLeg.xRot += leg;
        this.rightLowerLeg.xRot += lower;
        this.leftLowerLeg.xRot += lower;
        this.body.xRot += air * 0.12F * rise;
        this.rightArm.xRot -= air * 0.5F;
        this.leftArm.xRot -= air * 0.5F;
        this.tail.xRot += air * 0.3F;
        this.tailTip.xRot -= air * 0.1F;
        // The ears lie back a little in the wind
        this.rightEar.xRot -= air * 0.3F;
        this.leftEar.xRot -= air * 0.3F;
    }

    /**
     * Standing up tall: the body almost upright on the hips, the arms held in front of the chest, the tail lying on
     * the ground behind like a third leg.
     */
    private void animateStanding(float stand) {
        if (stand <= 0.0F) {
            return;
        }
        this.body.xRot += STAND_PITCH * stand;
        this.rightArm.xRot += 0.7F * stand;
        this.leftArm.xRot += 0.7F * stand;
        this.tail.xRot += 0.75F * stand;
        this.tailTip.xRot += 0.1F * stand;
        this.rightLeg.xRot -= 0.15F * stand;
        this.leftLeg.xRot -= 0.15F * stand;
        this.rightLowerLeg.xRot += 0.15F * stand;
        this.leftLowerLeg.xRot += 0.15F * stand;
    }

    /**
     * The kick: it leans back on its tail and strikes forward with both hind feet, the arms thrown up.
     */
    private void animateKick(float progress) {
        if (progress <= 0.0F) {
            return;
        }
        float kick = Mth.sin(progress * Mth.PI);
        this.body.xRot -= kick * 0.7F;
        this.tail.xRot += kick * 0.6F;
        this.rightLeg.xRot -= kick * 1.3F;
        this.leftLeg.xRot -= kick * 1.3F;
        this.rightLowerLeg.xRot -= kick * 0.3F;
        this.leftLowerLeg.xRot -= kick * 0.3F;
        this.rightArm.xRot -= kick * 0.8F;
        this.leftArm.xRot -= kick * 0.6F;
    }

    /**
     * Kangaroos sleep stretched out on their side (the renderer rolls the model over): the hind legs reach forward, the
     * arms hang loose, the tail lies straight, the ears fold back and the eyes close. The flank rises and falls slowly
     * with each breath.
     */
    private void animateSleeping(KangarooRenderState state, float sleep, float age) {
        this.rightEyelid.visible = state.traits.eyesClosed();
        this.leftEyelid.visible = state.traits.eyesClosed();
        if (sleep <= 0.0F) {
            return;
        }
        this.rightLeg.xRot = Mth.lerp(sleep, this.rightLeg.xRot, -0.35F);
        this.leftLeg.xRot = Mth.lerp(sleep, this.leftLeg.xRot, -0.2F);
        this.rightLowerLeg.xRot = Mth.lerp(sleep, this.rightLowerLeg.xRot, 0.25F);
        this.leftLowerLeg.xRot = Mth.lerp(sleep, this.leftLowerLeg.xRot, 0.15F);
        this.rightArm.xRot = Mth.lerp(sleep, this.rightArm.xRot, -0.6F);
        this.leftArm.xRot = Mth.lerp(sleep, this.leftArm.xRot, -0.4F);
        this.tail.xRot = Mth.lerp(sleep, this.tail.xRot, 0.0F);
        this.tailTip.xRot = Mth.lerp(sleep, this.tailTip.xRot, 0.0F);
        this.rightEar.xRot = Mth.lerp(sleep, this.rightEar.xRot, -0.7F);
        this.leftEar.xRot = Mth.lerp(sleep, this.leftEar.xRot, -0.7F);
        this.head.xRot += sleep * 0.15F;

        // Lying on its side the width of the body points up: slow breaths
        this.body.xScale = 1.0F + (Mth.sin(age * 0.06F) * 0.5F + 0.5F) * 0.04F * sleep;
    }
}
