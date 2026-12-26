package com.otavi.mobmod.client.mob.lion;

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
 * Lion like the reference: a deep chest and a slimmer rear on four legs with wide paws and strong haunches, a square
 * head with a wide muzzle, a dark nose and a jaw that opens, and a thin tail that hangs down in a curve and ends in a
 * dark tuft.
 * <p>
 * Lionesses show their ears: wide blocks on the corners of the head that stick out a little past its sides. Males are
 * bigger through the scale attribute and wear the mane: a big block of fur around the head, with only the face sticking
 * out of it, and a ruff over the neck and chest. Cubs are the adult model scaled down by half, with a bigger head and
 * no mane.
 * <p>
 * The geometry is built at twice the usual pixel size and scaled down, like the sea lion, so the face can be painted in
 * detail. Every animation is procedural (no keyframes). UV layout (256x256) is documented in
 * tools/textures/LionTexture.java.
 */
public class LionModel extends EntityModel<LionRenderState> {
    public static final String CHEST = "chest";
    public static final String REAR = "rear";
    public static final String RUFF = "ruff";
    public static final String MUZZLE = "muzzle";
    public static final String JAW = "jaw";
    public static final String MANE = "mane";
    public static final String TAIL_MIDDLE = "tail_middle";
    public static final String TAIL_TIP = "tail_tip";
    public static final String TUFT = "tuft";
    public static final String RIGHT_EYELID = "right_eyelid";
    public static final String LEFT_EYELID = "left_eyelid";

    public static final int TEXTURE_SIZE = 256;

    private static final float ADULT_SCALE = 0.5F;
    /**
     * Cubs have big heads for their size.
     */
    private static final float CUB_HEAD_SCALE = 1.3F;

    // The rest of this block is in detailed pixels and radians. A negative xRot lowers whatever reaches backward.
    /**
     * At rest the tail hangs down behind the rump in a J: the base points down and back, the middle hangs almost
     * straight and the tip curls back up a little.
     */
    private static final float TAIL_BASE_PITCH = -1.05F;
    private static final float TAIL_MIDDLE_PITCH = -0.3F;
    private static final float TAIL_TIP_PITCH = 0.55F;
    /**
     * How far the eyelids sit outside the face, so they do not flicker against the painted eyes.
     */
    private static final float EYELID_GAP = 0.05F;

    private final ModelPart body;
    private final ModelPart ruff;
    private final ModelPart tail;
    private final ModelPart tailMiddle;
    private final ModelPart tailTip;
    private final ModelPart tuft;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart mane;
    private final ModelPart rightEar;
    private final ModelPart leftEar;
    private final ModelPart rightEyelid;
    private final ModelPart leftEyelid;
    private final ModelPart rightHindLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftFrontLeg;

    public LionModel(ModelPart root) {
        super(root);
        this.body = root.getChild(PartNames.BODY);
        this.ruff = this.body.getChild(RUFF);
        this.tail = this.body.getChild(PartNames.TAIL);
        this.tailMiddle = this.tail.getChild(TAIL_MIDDLE);
        this.tailTip = this.tailMiddle.getChild(TAIL_TIP);
        this.tuft = this.tailTip.getChild(TUFT);
        this.head = root.getChild(PartNames.HEAD);
        this.jaw = this.head.getChild(JAW);
        this.mane = this.head.getChild(MANE);
        this.rightEar = this.head.getChild(PartNames.RIGHT_EAR);
        this.leftEar = this.head.getChild(PartNames.LEFT_EAR);
        this.rightEyelid = this.head.getChild(RIGHT_EYELID);
        this.leftEyelid = this.head.getChild(LEFT_EYELID);
        this.rightHindLeg = root.getChild(PartNames.RIGHT_HIND_LEG);
        this.leftHindLeg = root.getChild(PartNames.LEFT_HIND_LEG);
        this.rightFrontLeg = root.getChild(PartNames.RIGHT_FRONT_LEG);
        this.leftFrontLeg = root.getChild(PartNames.LEFT_FRONT_LEG);
    }

    /**
     * Detailed geometry, standing: the ground is at y=24.
     */
    private static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Body: a deep chest and a slimmer, slightly lower rear, from the shoulders (y=-8) to the belly (y=9)
        PartDefinition body = root.addOrReplaceChild(PartNames.BODY, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-9.0F, -17.0F, -21.0F, 18.0F, 17.0F, 22.0F)
                .texOffs(80, 0).addBox(-8.0F, -16.0F, 0.0F, 16.0F, 15.0F, 21.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
        // Ruff (males): the mane going on over the neck and down the chest, wider than the body
        body.addOrReplaceChild(RUFF, CubeListBuilder.create()
                .texOffs(154, 0).addBox(-10.5F, -19.0F, -23.0F, 21.0F, 20.0F, 16.0F), PartPose.ZERO);

        // Tail: thin, from the top of the rump, in three segments ending in a dark tuft
        PartDefinition tail = body.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create()
                .texOffs(0, 106).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -14.0F, 20.0F, TAIL_BASE_PITCH, 0.0F, 0.0F));
        PartDefinition tailMiddle = tail.addOrReplaceChild(TAIL_MIDDLE, CubeListBuilder.create()
                .texOffs(24, 106).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 9.5F, TAIL_MIDDLE_PITCH, 0.0F, 0.0F));
        PartDefinition tailTip = tailMiddle.addOrReplaceChild(TAIL_TIP, CubeListBuilder.create()
                .texOffs(48, 106).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 9.5F, TAIL_TIP_PITCH, 0.0F, 0.0F));
        tailTip.addOrReplaceChild(TUFT, CubeListBuilder.create()
                .texOffs(68, 106).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 7.0F));

        // Front legs: straight columns on wide paws that reach forward
        CubeListBuilder frontLeg = CubeListBuilder.create()
                .texOffs(80, 68).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 13.0F, 7.0F)
                .texOffs(108, 68).addBox(-4.0F, 13.0F, -5.5F, 8.0F, 2.0F, 9.0F);
        CubeListBuilder leftFrontLeg = CubeListBuilder.create().mirror()
                .texOffs(80, 68).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 13.0F, 7.0F)
                .texOffs(108, 68).addBox(-4.0F, 13.0F, -5.5F, 8.0F, 2.0F, 9.0F);
        root.addOrReplaceChild(PartNames.RIGHT_FRONT_LEG, frontLeg, PartPose.offset(-5.5F, 9.0F, -14.0F));
        root.addOrReplaceChild(PartNames.LEFT_FRONT_LEG, leftFrontLeg, PartPose.offset(5.5F, 9.0F, -14.0F));

        // Hind legs: a strong haunch sticking out of the rear, a thinner shank and a paw
        CubeListBuilder hindLeg = CubeListBuilder.create()
                .texOffs(142, 68).addBox(-4.0F, -2.0F, -5.0F, 8.0F, 10.0F, 10.0F)
                .texOffs(178, 68).addBox(-3.0F, 8.0F, -2.0F, 6.0F, 8.0F, 6.0F)
                .texOffs(108, 80).addBox(-3.5F, 16.0F, -4.0F, 7.0F, 2.0F, 8.0F);
        CubeListBuilder leftHindLeg = CubeListBuilder.create().mirror()
                .texOffs(142, 68).addBox(-4.0F, -2.0F, -5.0F, 8.0F, 10.0F, 10.0F)
                .texOffs(178, 68).addBox(-3.0F, 8.0F, -2.0F, 6.0F, 8.0F, 6.0F)
                .texOffs(108, 80).addBox(-3.5F, 16.0F, -4.0F, 7.0F, 2.0F, 8.0F);
        root.addOrReplaceChild(PartNames.RIGHT_HIND_LEG, hindLeg, PartPose.offset(-5.0F, 6.0F, 14.0F));
        root.addOrReplaceChild(PartNames.LEFT_HIND_LEG, leftHindLeg, PartPose.offset(5.0F, 6.0F, 14.0F));

        // Head: in front of the shoulders, its top a little above the back
        PartDefinition head = root.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create()
                .texOffs(0, 40).addBox(-7.5F, -9.0F, -12.0F, 15.0F, 14.0F, 13.0F), PartPose.offset(0.0F, -5.0F, -19.0F));
        // Muzzle: wide, on the lower half of the face, with the dark nose on its tip
        head.addOrReplaceChild(MUZZLE, CubeListBuilder.create()
                .texOffs(56, 40).addBox(-4.5F, -1.0F, -17.0F, 9.0F, 6.0F, 5.0F), PartPose.ZERO);
        // Jaw: under the muzzle, hinged at the back so it opens to roar, growl and bite
        head.addOrReplaceChild(JAW, CubeListBuilder.create()
                .texOffs(56, 52).addBox(-3.5F, 0.0F, -5.0F, 7.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 5.0F, -12.0F));
        // Ears (lionesses and cubs): wide blocks on the corners of the head, sticking out a little past its sides
        head.addOrReplaceChild(PartNames.RIGHT_EAR, CubeListBuilder.create()
                .texOffs(84, 40).addBox(-3.5F, -4.0F, -1.5F, 5.0F, 4.0F, 3.0F), PartPose.offset(-5.5F, -9.0F, -6.0F));
        head.addOrReplaceChild(PartNames.LEFT_EAR, CubeListBuilder.create()
                .texOffs(84, 40).mirror().addBox(-1.5F, -4.0F, -1.5F, 5.0F, 4.0F, 3.0F), PartPose.offset(5.5F, -9.0F, -6.0F));
        // Mane (males): a big block of fur around the head; only the front of the face and the muzzle stick out
        head.addOrReplaceChild(MANE, CubeListBuilder.create()
                .texOffs(0, 68).addBox(-12.0F, -14.0F, -8.0F, 24.0F, 23.0F, 14.0F), PartPose.ZERO);

        // Eyelids: flat patches of fur just in front of the painted eyes (3x2 on the face), shown while asleep
        head.addOrReplaceChild(RIGHT_EYELID, CubeListBuilder.create()
                .texOffs(84, 48).addBox(0.0F, 0.0F, 0.0F, 3.0F, 2.0F, 0.0F), PartPose.offset(-5.5F, -5.0F, -12.0F - EYELID_GAP));
        head.addOrReplaceChild(LEFT_EYELID, CubeListBuilder.create()
                .texOffs(84, 48).mirror().addBox(0.0F, 0.0F, 0.0F, 3.0F, 2.0F, 0.0F), PartPose.offset(2.5F, -5.0F, -12.0F - EYELID_GAP));

        return mesh;
    }

    public static LayerDefinition createAdultLayer() {
        return LayerDefinition.create(createMesh(), TEXTURE_SIZE, TEXTURE_SIZE).apply(MeshTransformer.scaling(ADULT_SCALE));
    }

    public static LayerDefinition createCubLayer() {
        return LayerDefinition.create(createMesh(), TEXTURE_SIZE, TEXTURE_SIZE).apply(MeshTransformer.scaling(ADULT_SCALE * 0.5F));
    }

    @Override
    public void setupAnim(LionRenderState state) {
        // Resets every part to its default pose: rotations below are relative to it
        super.setupAnim(state);

        boolean maned = state.traits.sex == Sex.MALE && !state.isBaby;
        this.mane.visible = maned;
        this.ruff.visible = maned;
        this.rightEar.visible = !maned;
        this.leftEar.visible = !maned;
        if (state.isBaby) {
            this.head.xScale = CUB_HEAD_SCALE;
            this.head.yScale = CUB_HEAD_SCALE;
            this.head.zScale = CUB_HEAD_SCALE;
        }

        float age = state.ageInTicks;
        float sleep = state.traits.sleepAmount;
        float awake = 1.0F - sleep;

        // Head follows where the lion looks
        this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
        this.head.yRot = Math.clamp(state.yRot, -50.0F, 50.0F) * Mth.DEG_TO_RAD;

        // Supple cat steps: diagonal legs move together, and the head bobs with each step
        float pos = state.walkAnimationPos;
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);
        float gait = pos * 0.6662F;
        float swing = Mth.cos(gait) * 1.1F * speed;
        this.rightHindLeg.xRot = swing;
        this.leftFrontLeg.xRot = swing;
        this.leftHindLeg.xRot = -swing;
        this.rightFrontLeg.xRot = -swing;
        this.head.y += Math.abs(Mth.sin(gait)) * 1.2F * speed;
        // Ears turn a little now and then, each on its own
        this.rightEar.zRot = Mth.sin(age * 0.05F) * Mth.sin(age * 0.013F) * 0.15F * awake;
        this.leftEar.zRot = -Mth.sin(age * 0.05F + 1.3F) * Mth.sin(age * 0.011F) * 0.15F * awake;

        this.animateTail(state, age, gait, speed, awake);
        this.animateCalls(state);
        this.animateSleeping(state, sleep, age);

        // Attack: a swipe, rearing the head with the jaw open and lifting the front paws, then pouncing down
        if (state.attackProgress > 0.0F) {
            float lift = Mth.sin(state.attackProgress * Mth.PI);
            this.head.xRot -= lift * 0.4F;
            this.jaw.xRot += lift * 0.6F;
            this.rightFrontLeg.xRot -= lift * 1.1F;
            this.leftFrontLeg.xRot -= lift * 0.8F;
        }
    }

    /**
     * The tail is never still: at rest it sways slowly in a wave from the base to the tip, and the tip flicks every few
     * seconds. Walking, it swings with the steps and lifts a little; angry (hunting, fighting, growling), it rises
     * and lashes from side to side. Asleep it lies still.
     */
    private void animateTail(LionRenderState state, float age, float gait, float speed, float awake) {
        float sway = 0.12F * awake;
        this.tail.yRot = Mth.sin(age * 0.07F) * sway;
        this.tailMiddle.yRot = Mth.sin(age * 0.07F - 0.8F) * sway * 1.5F;
        this.tailTip.yRot = Mth.sin(age * 0.07F - 1.6F) * sway * 2.2F;

        // A quick flick of the tip about every 4.5 seconds
        float flick = (float) Math.pow(Math.max(0.0F, Mth.sin(age * 0.07F)), 12.0) * awake;
        this.tailTip.xRot += flick * 0.7F;
        this.tuft.xRot = flick * 0.4F;

        // Walking: swings with the gait and lifts with speed
        float step = Mth.cos(gait) * 0.25F * speed;
        this.tail.yRot += step;
        this.tailMiddle.yRot += step * 0.6F;
        this.tail.xRot += speed * 0.35F;

        // Angry: raised and lashing
        float anger = Math.max(state.angerAmount, Math.max(state.growlProgress, state.roarProgress)) * awake;
        if (anger > 0.0F) {
            float lash = Mth.sin(age * 0.45F);
            this.tail.xRot += anger * 0.55F;
            this.tailMiddle.xRot += anger * 0.2F;
            this.tail.yRot += lash * 0.3F * anger;
            this.tailMiddle.yRot += Mth.sin(age * 0.45F - 0.9F) * 0.45F * anger;
            this.tailTip.yRot += Mth.sin(age * 0.45F - 1.8F) * 0.6F * anger;
        }
    }

    /**
     * Roar: the head goes up and the jaw opens wide. Growl: the head goes down with the jaw half open.
     */
    private void animateCalls(LionRenderState state) {
        if (state.roarProgress > 0.0F) {
            // Fast to open, held, then closes
            float roar = Math.clamp(Mth.sin(state.roarProgress * Mth.PI) * 1.6F, 0.0F, 1.0F);
            this.head.xRot -= roar * 0.5F;
            this.jaw.xRot += roar * 0.75F;
        }
        if (state.growlProgress > 0.0F) {
            float growl = Math.clamp(Mth.sin(state.growlProgress * Mth.PI) * 1.5F, 0.0F, 1.0F);
            this.head.xRot += growl * 0.25F;
            this.head.y += growl * 1.5F;
            this.jaw.xRot += growl * 0.35F;
        }
    }

    /**
     * Lions sleep stretched out on their side (the renderer rolls the model over): the legs reach out loosely, the head
     * rests in line with the body, the tail lies along the ground and the eyes close. The flank rises and falls slowly
     * with each breath.
     */
    private void animateSleeping(LionRenderState state, float sleep, float age) {
        this.rightEyelid.visible = state.traits.eyesClosed();
        this.leftEyelid.visible = state.traits.eyesClosed();
        if (sleep <= 0.0F) {
            return;
        }
        this.rightFrontLeg.xRot = Mth.lerp(sleep, this.rightFrontLeg.xRot, -0.5F);
        this.leftFrontLeg.xRot = Mth.lerp(sleep, this.leftFrontLeg.xRot, -0.3F);
        this.rightHindLeg.xRot = Mth.lerp(sleep, this.rightHindLeg.xRot, 0.5F);
        this.leftHindLeg.xRot = Mth.lerp(sleep, this.leftHindLeg.xRot, 0.35F);

        this.head.xRot += sleep * 0.2F;
        // Stretched out behind it, the tail lying flat
        this.tail.xRot = Mth.lerp(sleep, this.tail.xRot, -0.35F);
        this.tailMiddle.xRot = Mth.lerp(sleep, this.tailMiddle.xRot, 0.0F);
        this.tailTip.xRot = Mth.lerp(sleep, this.tailTip.xRot, 0.25F);

        // Lying on its side the width of the body points up: slow breaths
        this.body.xScale = 1.0F + (Mth.sin(age * 0.06F) * 0.5F + 0.5F) * 0.04F * sleep;
    }
}
