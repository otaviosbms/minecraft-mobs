package com.otavi.mobmod.client.mob.sealion;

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
 * Sea lion like the reference: a long, narrow head with a blunt muzzle, a massive chest that tapers through a long rear of
 * the body down to the tail, long dark front flippers and two dark hind flippers that open in a Y.
 * <p>
 * Everything hangs from the waist, in two chains: chest, neck, head and front flippers forward, rear, tail and hind
 * flippers backward. Four poses blend into each other: walking on all four flippers, swimming stretched out (the whole
 * body pitches with the entity), sitting up on the hind flippers to clap, and asleep flat on the belly.
 * <p>
 * Sitting up, the chest stands almost upright, so the flippers, which hang from the chest, point forward out of its
 * belly on their own; rolling them around the long axis of the chest swings them together for the clap. The empty neck
 * levels the head out again, so it keeps turning around the vertical axis.
 * <p>
 * The geometry is built at twice the usual pixel size and scaled down, like the chimpanzee, so the face can be painted
 * in detail. Males are bigger through the scale attribute. UV layout (256x256) is documented in
 * tools/textures/SeaLionTexture.java.
 */
public class SeaLionModel extends EntityModel<SeaLionRenderState> {
    private static final String WAIST = "waist";
    private static final String CHEST = "chest";
    private static final String NECK = "neck";
    private static final String REAR = "rear";
    private static final String RIGHT_FLIPPER = "right_flipper";
    private static final String LEFT_FLIPPER = "left_flipper";
    private static final String PADDLE = "paddle";
    private static final String RIGHT_HIND_FLIPPER = "right_hind_flipper";
    private static final String LEFT_HIND_FLIPPER = "left_hind_flipper";
    private static final String RIGHT_EYELID = "right_eyelid";
    private static final String LEFT_EYELID = "left_eyelid";

    public static final int TEXTURE_SIZE = 256;

    private static final float ADULT_SCALE = 0.45F;
    /**
     * How far the eyelids sit outside the face, so they do not flicker against the painted eyes.
     */
    private static final float EYELID_GAP = 0.05F;

    // The rest of this block is in detailed pixels and radians. A positive xRot lowers the front of a part, so it
    // lifts whatever reaches backward and lowers whatever reaches forward. On a flipper, a positive zRot on the right
    // side (negative on the left) opens it outward.
    private static final float SHOULDER_X = 10.0F;
    private static final float SHOULDER_Y = 5.0F;
    private static final float SHOULDER_Z = -15.0F;
    /**
     * Sitting up, the shoulders move in and towards the belly, so the flippers can meet in front of the chest.
     */
    private static final float SIT_SHOULDER_X = 7.5F;
    private static final float SIT_SHOULDER_Y = 9.0F;
    private static final float SIT_SHOULDER_Z = -9.0F;
    private static final float SIT_DROP = 7.5F;
    private static final float SIT_SHIFT = -10.0F;
    private static final float SIT_CHEST = -1.35F;
    /**
     * Sitting up, the flippers are held level, in front of the chest and under the muzzle.
     */
    private static final float SIT_FLIPPER_RAISE = -0.2F;
    private static final float CLAP_OPEN = 0.3F;
    /**
     * Upper flipper angle at which the paddles touch in the middle; the paddle turns back by as much, so they meet flat.
     */
    private static final float CLAP_CLOSED = -0.62F;
    private static final float SLEEP_DROP = 6.0F;

    private final ModelPart waist;
    private final ModelPart chest;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart rightEyelid;
    private final ModelPart leftEyelid;
    private final ModelPart rightFlipper;
    private final ModelPart leftFlipper;
    private final ModelPart rightPaddle;
    private final ModelPart leftPaddle;
    private final ModelPart rear;
    private final ModelPart tail;
    private final ModelPart rightHindFlipper;
    private final ModelPart leftHindFlipper;

    public SeaLionModel(ModelPart root) {
        super(root);
        this.waist = root.getChild(WAIST);
        this.chest = this.waist.getChild(CHEST);
        this.neck = this.chest.getChild(NECK);
        this.head = this.neck.getChild(PartNames.HEAD);
        this.rightEyelid = this.head.getChild(RIGHT_EYELID);
        this.leftEyelid = this.head.getChild(LEFT_EYELID);
        this.rightFlipper = this.chest.getChild(RIGHT_FLIPPER);
        this.leftFlipper = this.chest.getChild(LEFT_FLIPPER);
        this.rightPaddle = this.rightFlipper.getChild(PADDLE);
        this.leftPaddle = this.leftFlipper.getChild(PADDLE);
        this.rear = this.waist.getChild(REAR);
        this.tail = this.rear.getChild(PartNames.TAIL);
        this.rightHindFlipper = this.tail.getChild(RIGHT_HIND_FLIPPER);
        this.leftHindFlipper = this.tail.getChild(LEFT_HIND_FLIPPER);
    }

    /**
     * Detailed geometry, level and stretched out: the ground is at y=24.
     */
    private static MeshDefinition createMesh() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition waist = mesh.getRoot().addOrReplaceChild(WAIST, CubeListBuilder.create(), PartPose.offset(0.0F, 8.0F, -2.0F));

        // Massive chest, reaching forward from the waist
        PartDefinition chest = waist.addOrReplaceChild(CHEST, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-10.0F, -9.0F, -23.0F, 20.0F, 19.0F, 24.0F), PartPose.ZERO);

        // Long, narrow head with no real neck, the blunt muzzle sticking out of its lower half
        PartDefinition neck = chest.addOrReplaceChild(NECK, CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, -22.0F));
        PartDefinition head = neck.addOrReplaceChild(PartNames.HEAD, CubeListBuilder.create()
                .texOffs(0, 46).addBox(-7.0F, -8.0F, -13.0F, 14.0F, 13.0F, 14.0F)
                .texOffs(58, 46).addBox(-4.0F, -2.0F, -21.0F, 8.0F, 7.0F, 8.0F), PartPose.ZERO);
        // Eyelids: flat patches of fur just outside the painted eyes (3x2 on the sides of the head), shown while asleep
        head.addOrReplaceChild(RIGHT_EYELID, CubeListBuilder.create()
                .texOffs(204, 46).addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 3.0F), PartPose.offset(-7.0F - EYELID_GAP, -4.0F, -11.0F));
        head.addOrReplaceChild(LEFT_EYELID, CubeListBuilder.create()
                .texOffs(204, 46).mirror().addBox(0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 3.0F), PartPose.offset(7.0F + EYELID_GAP, -4.0F, -11.0F));

        // Front flippers: thin blades in two segments, hanging from the shoulders, flat sides facing each other
        CubeListBuilder upper = CubeListBuilder.create().texOffs(92, 46).addBox(-1.5F, 0.0F, -3.5F, 3.0F, 10.0F, 7.0F);
        CubeListBuilder paddle = CubeListBuilder.create().texOffs(114, 46).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 13.0F, 8.0F);
        chest.addOrReplaceChild(RIGHT_FLIPPER, upper, PartPose.offset(-SHOULDER_X, SHOULDER_Y, SHOULDER_Z))
                .addOrReplaceChild(PADDLE, paddle, PartPose.offset(0.0F, 10.0F, 0.0F));
        chest.addOrReplaceChild(LEFT_FLIPPER, CubeListBuilder.create().mirror().texOffs(92, 46).addBox(-1.5F, 0.0F, -3.5F, 3.0F, 10.0F, 7.0F),
                        PartPose.offset(SHOULDER_X, SHOULDER_Y, SHOULDER_Z))
                .addOrReplaceChild(PADDLE, CubeListBuilder.create().mirror().texOffs(114, 46).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 13.0F, 8.0F),
                        PartPose.offset(0.0F, 10.0F, 0.0F));

        // The body tapers backward: rear, then tail
        PartDefinition rear = waist.addOrReplaceChild(REAR, CubeListBuilder.create()
                .texOffs(90, 0).addBox(-8.0F, -7.5F, -1.0F, 16.0F, 15.0F, 23.0F), PartPose.offset(0.0F, 1.0F, 0.0F));
        PartDefinition tail = rear.addOrReplaceChild(PartNames.TAIL, CubeListBuilder.create()
                .texOffs(170, 0).addBox(-5.5F, -4.5F, 0.0F, 11.0F, 9.0F, 11.0F), PartPose.offset(0.0F, 1.0F, 21.0F));

        // Hind flippers: flat, widening into a fan towards the tip
        tail.addOrReplaceChild(RIGHT_HIND_FLIPPER, CubeListBuilder.create()
                .texOffs(138, 46).addBox(-3.0F, -1.5F, 0.0F, 6.0F, 3.0F, 10.0F)
                .texOffs(172, 46).addBox(-4.5F, -1.5F, 10.0F, 9.0F, 3.0F, 6.0F), PartPose.offset(-3.5F, 2.0F, 10.0F));
        tail.addOrReplaceChild(LEFT_HIND_FLIPPER, CubeListBuilder.create().mirror()
                .texOffs(138, 46).addBox(-3.0F, -1.5F, 0.0F, 6.0F, 3.0F, 10.0F)
                .texOffs(172, 46).addBox(-4.5F, -1.5F, 10.0F, 9.0F, 3.0F, 6.0F), PartPose.offset(3.5F, 2.0F, 10.0F));

        return mesh;
    }

    public static LayerDefinition createAdultLayer() {
        return LayerDefinition.create(createMesh(), TEXTURE_SIZE, TEXTURE_SIZE).apply(MeshTransformer.scaling(ADULT_SCALE));
    }

    public static LayerDefinition createBabyLayer() {
        return LayerDefinition.create(createMesh(), TEXTURE_SIZE, TEXTURE_SIZE).apply(MeshTransformer.scaling(ADULT_SCALE * 0.5F));
    }

    @Override
    public void setupAnim(SeaLionRenderState state) {
        // Resets every part to its default pose: everything below is relative to it
        super.setupAnim(state);

        float age = state.ageInTicks;
        float speed = Math.min(state.walkAnimationSpeed, 1.0F);
        float still = 1.0F - speed;
        // Only the top part carries the scale of the layer (adult or baby): its offsets are multiplied by it
        float px = this.waist.yScale;

        float sleep = state.traits.sleepAmount;
        float awake = 1.0F - sleep;
        float swim = state.swimAmount;
        float sit = ease(state.sitAmount);

        // Walking: the body rolls forward like a wave and the flippers take turns, diagonal ones together
        float gait = state.walkAnimationPos * 0.8F;
        float swing = Mth.cos(gait) * speed;
        float roll = Mth.sin(gait * 2.0F) * speed;
        float breath = Mth.sin(age * 0.07F) * still * awake;

        // Swimming: a wave runs from the chest down to the hind flippers, faster the faster it goes
        float swimSpeed = Math.min(speed * 2.0F, 1.0F);
        float stroke = age * (0.2F + 0.3F * swimSpeed);
        float wave = 0.05F + 0.13F * swimSpeed;

        // Clapping: the flippers shut quicker than they open, and the head nods along
        float clapShut = (float) Math.pow(Mth.sin(state.clapPhase * Mth.PI), 3.0);
        float clap = Mth.lerp(clapShut, CLAP_OPEN, CLAP_CLOSED);

        this.waist.xRot = swim * state.xRot * Mth.DEG_TO_RAD;
        this.waist.y += (blend(-Math.abs(roll) * 0.8F + breath * 0.2F, swim, 0.0F, sit, SIT_DROP, sleep, SLEEP_DROP)) * px;
        this.waist.z += SIT_SHIFT * sit * px;

        this.chest.xRot = blend(-0.12F + roll * 0.05F + breath * 0.012F, swim, Mth.sin(stroke) * wave * 0.5F, sit, SIT_CHEST + breath * 0.012F, sleep, 0.0F);
        this.rear.xRot = blend(-0.12F - roll * 0.07F, swim, Mth.sin(stroke - 0.9F) * wave, sit, -0.1F, sleep, -0.05F);
        this.tail.xRot = blend(-0.15F - roll * 0.09F, swim, Mth.sin(stroke - 1.8F) * wave * 1.3F, sit, -0.05F, sleep, -0.04F);

        // The head stays level on land, in line with the body in the water
        this.neck.xRot = blend(-this.chest.xRot, swim, 0.0F, sit, -this.chest.xRot, sleep, 0.0F);
        float lookPitch = (1.0F - swim) * awake * state.xRot * Mth.DEG_TO_RAD;
        this.head.xRot = lookPitch + clapShut * sit * 0.08F;
        this.head.yRot = awake * Math.clamp(state.yRot, -60.0F, 60.0F) * Mth.DEG_TO_RAD;
        // Asleep, the chin rests on the ground
        this.head.y += sleep * 7.5F;

        this.animateFlippers(swing, swim, sit, sleep, stroke, swimSpeed, clap, clapShut);
        this.animateHindFlippers(swing, swim, sit, sleep, stroke, wave);

        this.rightEyelid.visible = state.traits.eyesClosed();
        this.leftEyelid.visible = state.traits.eyesClosed();

        // Attack: a quick lunge, the head snapping forward
        if (state.attackProgress > 0.0F) {
            float lunge = Mth.sin(state.attackProgress * Mth.PI);
            this.head.xRot += lunge * 0.35F;
            this.head.z -= lunge * 3.0F;
            this.chest.xRot += lunge * 0.12F;
        }
    }

    /**
     * Walking, the upper flipper hangs down and the paddle lies flat on the ground, opening outward. Swimming, they
     * spread down and back, beating like wings. Asleep, they lie along the sides of the body.
     */
    private void animateFlippers(float swing, float swim, float sit, float sleep, float stroke, float swimSpeed, float clap, float clapShut) {
        float beat = Mth.sin(stroke) * (0.12F + 0.3F * swimSpeed);
        float sweep = Mth.cos(stroke) * (0.05F + 0.2F * swimSpeed);

        float upperOpen = blend(0.15F, swim, 0.8F + beat, sit, clap, sleep, 1.25F);
        float paddleOpen = blend(1.3F, swim, -0.2F + beat * 0.5F, sit, -clap * clapShut + 0.15F * (1.0F - clapShut), sleep, 0.2F);
        float paddlePitch = blend(0.0F, swim, 0.25F, sit, 0.0F, sleep, 0.0F);

        float shoulderX = Mth.lerp(sit, SHOULDER_X, SIT_SHOULDER_X);
        float shoulderY = Mth.lerp(sit, SHOULDER_Y, SIT_SHOULDER_Y);

        this.rightFlipper.x = -shoulderX;
        this.leftFlipper.x = shoulderX;
        float shoulderZ = Mth.lerp(sit, SHOULDER_Z, SIT_SHOULDER_Z);
        this.rightFlipper.z = shoulderZ;
        this.leftFlipper.z = shoulderZ;
        this.rightFlipper.y = shoulderY;
        this.leftFlipper.y = shoulderY;
        this.rightFlipper.xRot = blend(0.15F + swing * 0.55F, swim, 0.5F + sweep, sit, SIT_FLIPPER_RAISE, sleep, 1.0F);
        this.leftFlipper.xRot = blend(0.15F - swing * 0.55F, swim, 0.5F + sweep, sit, SIT_FLIPPER_RAISE, sleep, 1.0F);
        this.rightFlipper.zRot = upperOpen;
        this.leftFlipper.zRot = -upperOpen;
        this.rightPaddle.zRot = paddleOpen;
        this.leftPaddle.zRot = -paddleOpen;
        this.rightPaddle.xRot = paddlePitch;
        this.leftPaddle.xRot = paddlePitch;
    }

    /**
     * Walking and swimming, they trail behind in a Y. Sitting up, they turn forward (real sea lions can do it, seals
     * cannot) and lie flat on the ground beside the body, carrying its weight.
     */
    private void animateHindFlippers(float swing, float swim, float sit, float sleep, float stroke, float wave) {
        float flap = Mth.sin(stroke - 2.6F) * wave * 1.6F;
        this.rightHindFlipper.xRot = blend(-0.07F - swing * 0.25F, swim, 0.3F + flap, sit, 0.15F, sleep, 0.09F);
        this.leftHindFlipper.xRot = blend(-0.07F + swing * 0.25F, swim, 0.3F + flap, sit, 0.15F, sleep, 0.09F);
        float open = blend(0.35F, swim, 0.3F, sit, 2.25F, sleep, 0.5F);
        this.rightHindFlipper.yRot = -open;
        this.leftHindFlipper.yRot = open;
    }

    /**
     * The value of the current mix of poses: walking, then towards swimming, sitting and sleeping in turn.
     */
    private static float blend(float walk, float swim, float swimming, float sit, float sitting, float sleep, float sleeping) {
        return Mth.lerp(sleep, Mth.lerp(sit, Mth.lerp(swim, walk, swimming), sitting), sleeping);
    }

    private static float ease(float amount) {
        return amount * amount * (3.0F - 2.0F * amount);
    }
}
