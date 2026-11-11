import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Paints the lion textures (normal, albino, melanistic) on the UV layout of LionModel,
 * in the same art style as the other mobs (see {@link MobTexture}), with the colors of the reference:
 * <ul>
 *     <li>tawny fur with fine grain, a darker line along the spine and lighter shoulders and haunches;</li>
 *     <li>a cream throat, belly and inner legs, coming up the sides with a wavy edge;</li>
 *     <li>a face painted in detail: amber eyes with a dark pupil, a shine and white fur under them, dark tear marks down
 *     to the muzzle, a lighter bridge, a wide T-shaped nose, the line of the mouth, whisker spots on the cheeks, and a
 *     dark mouth with white teeth and fangs that shows when the jaw opens;</li>
 *     <li>ears with a dark brown inside and a black back;</li>
 *     <li>a mane in long strands, golden around the face and darker towards its edges, back and chin;</li>
 *     <li>paws with toes and dark pads, and a dark tuft on the tail.</li>
 * </ul>
 * Also writes the spawn egg: a 16x16 front view of a male's face framed by the mane, hand-drawn below as a pixel map
 * in the style of the other eggs, with a transparent background.
 * <p>
 * Run from the project root with the project JDK:
 * <pre>java tools/textures/LionTexture.java src/client/resources/assets/mobmod/textures</pre>
 *
 * <h2>UV layout (256x256), in detailed pixels (the model is scaled down by half)</h2>
 * <pre>
 * chest       18x17x22  at (0, 0)
 * rear        16x15x21  at (80, 0)
 * ruff        21x20x16  at (154, 0)   males only
 * head        15x14x13  at (0, 40)
 * muzzle       9x6x5    at (56, 40)
 * jaw          7x2x5    at (56, 52)
 * ear          5x4x3    at (84, 40)   mirrored for the left ear, lionesses and cubs only
 * eyelid       3x2x0    at (84, 48)   mirrored for the left eye, shown while asleep
 * mane        24x23x14  at (0, 68)    males only
 * front leg    7x13x7   at (80, 68)   mirrored for the left legs
 * front paw    8x2x9    at (108, 68)
 * hind paw     7x2x8    at (108, 80)
 * haunch       8x10x10  at (142, 68)
 * shank        6x8x6    at (178, 68)
 * tail base    2x2x10   at (0, 106)
 * tail middle  2x2x10   at (24, 106)
 * tail tip     2x2x8    at (48, 106)
 * tuft         4x4x5    at (68, 106)
 * </pre>
 */
public class LionTexture extends MobTexture {
    private static final int FUR = 1;
    private static final int BELLY = 2;
    private static final int MANE = 3;
    private static final int NOSE = 4;
    private static final int EYE = 5;
    private static final int IRIS = 6;
    private static final int EYE_SHINE = 7;
    private static final int TUFT = 8;
    private static final int MOUTH = 9;
    private static final int TEETH = 10;
    private static final int PAD = 11;
    private static final int EAR_INNER = 12;

    /**
     * How much of the shared noise is kept on the short fur: tawny that reads as one color, like the reference.
     */
    private static final double SOFT = 0.7;

    /**
     * The spawn egg, a front view of a male's face: O outline, M mane, D dark mane, F fur, E eye, Y iris,
     * W white fur under the eyes, C muzzle, N nose, . transparent.
     */
    private static final String[] EGG = {
            "................",
            ".....OOOOOO.....",
            "...OOMMDMMMOO...",
            "..OMMDMMMMDMMO..",
            "..OMDFFFFFFDMO..",
            ".OMMFFFFFFFFMMO.",
            ".ODMFEYFFYEFMDO.",
            ".OMMFWWFFWWFMMO.",
            ".OMDFFCCCCFFDMO.",
            ".OMMFCNNNNCFMMO.",
            "..OMDCCNNCCDMO..",
            "..OMMDCCCCDMMO..",
            "...OMMDDDDMMO...",
            "....OOMMMMOO....",
            "......OOOO......",
            "................"
    };
    private static final Map<Character, Integer> EGG_COLORS = Map.of(
            'O', 0x3d2410,
            'M', 0x8f5d2c,
            'D', 0x6b4420,
            'F', 0xd1aa6c,
            'E', 0x24160c,
            'Y', 0xc68f2c,
            'W', 0xf2e2bb,
            'C', 0xe6cf9c,
            'N', 0x3b2418
    );

    public LionTexture() {
        super(256);
    }

    public static void main(String[] args) throws IOException {
        File texturesDir = new File(args.length > 0 ? args[0] : ".");
        new LionTexture().writeAll(texturesDir);
        writeEgg(texturesDir);
    }

    @Override
    protected String name() {
        return "lion";
    }

    @Override
    protected List<Palette> palettes() {
        return List.of(
                // Tawny fur, cream muzzle and belly, brown mane, dark nose, ear backs and tuft, amber eyes
                palette("", new Ramp(0xa47c47, 0xc9a46a, 0xe4c892), new Ramp(0xcdb07c, 0xe6cf9c, 0xf8ecca),
                        new Ramp(0x4e2f12, 0x86572a, 0xc0904f), 0x3b2418, 0x1a0f08, 0xc68f2c, 0xf4efe4,
                        new Ramp(0x24140a, 0x3e2412, 0x5c3a1c), 0x5a2024, 0xefe6d2, 0x2e1c12, new Ramp(0x5e3b1e, 0x7a5030, 0x9a6c46)),
                // White lion: cream-white fur, a creamier mane, pink nose, mouth and pads and red eyes
                palette("_albino", new Ramp(0xd9cfbe, 0xf0e8da, 0xfcf8f0), new Ramp(0xe6ddcc, 0xf8f2e6, 0xfffdf8),
                        new Ramp(0xc4b090, 0xe2d4bc, 0xf6eee0), 0xd49a98, 0x9c2a34, 0xd84a56, 0xffe8ea,
                        new Ramp(0xbca88a, 0xd6c6aa, 0xe8dcc6), 0xc8707a, 0xfffaf2, 0xd8a4a0, new Ramp(0xd8aea8, 0xe8c4be, 0xf4dad6)),
                // Near-black brown fur with a black mane; the muzzle and belly barely lighter
                palette("_melanistic", new Ramp(0x21180f, 0x3a2c20, 0x574332), new Ramp(0x3a2c22, 0x55443a, 0x6e5a4c),
                        new Ramp(0x060403, 0x130c08, 0x2a1d14), 0x0a0606, 0x050303, 0x8a6a2a, 0xa8a29a,
                        new Ramp(0x040302, 0x0a0705, 0x15100c), 0x1e0a0c, 0xa8a090, 0x0a0706, new Ramp(0x120c08, 0x1e1510, 0x2c2018))
        );
    }

    private static Palette palette(String suffix, Ramp fur, Ramp belly, Ramp mane, int nose, int eye, int iris, int eyeShine,
                                   Ramp tuft, int mouth, int teeth, int pad, Ramp earInner) {
        return new Palette(suffix, Map.ofEntries(
                Map.entry(FUR, fur),
                Map.entry(BELLY, belly),
                Map.entry(MANE, mane),
                Map.entry(NOSE, Ramp.around(nose, 0.25)),
                Map.entry(EYE, Ramp.flat(eye)),
                Map.entry(IRIS, Ramp.around(iris, 0.2)),
                Map.entry(EYE_SHINE, Ramp.flat(eyeShine)),
                Map.entry(TUFT, tuft),
                Map.entry(MOUTH, Ramp.around(mouth, 0.3)),
                Map.entry(TEETH, Ramp.around(teeth, 0.1)),
                Map.entry(PAD, Ramp.around(pad, 0.2)),
                Map.entry(EAR_INNER, earInner)
        ));
    }

    @Override
    protected void paint() {
        this.chest(0, 0, 18, 17, 22);
        this.rear(80, 0, 16, 15, 21);
        this.mane(154, 0, 21, 20, 16, 21, false);
        this.head(0, 40, 15, 14, 13);
        this.muzzle(56, 40, 9, 6, 5);
        this.jaw(56, 52, 7, 2, 5);
        this.ear(84, 40, 5, 4, 3);
        this.eyelid(84, 48, 3, 2, 0);
        this.mane(0, 68, 24, 23, 14, 31, true);
        this.frontLeg(80, 68, 7, 13, 7);
        this.paw(108, 68, 8, 2, 9, 107);
        this.paw(108, 80, 7, 2, 8, 109);
        this.haunch(142, 68, 8, 10, 10);
        this.shank(178, 68, 6, 8, 6);
        this.tail(0, 106, 2, 2, 10, 0);
        this.tail(24, 106, 2, 2, 10, 1);
        this.tail(48, 106, 2, 2, 8, 2);
        this.tuft(68, 106, 4, 4, 5);
    }

    /*============*/
    /*   STYLES   */
    /*============*/

    /**
     * Short fur: the shared noise turned down a little, plus a fine grain of hairs along each column.
     */
    private void furBox(int u, int v, int w, int h, int d, int mat, int seed) {
        this.shadedBox(u, v, w, h, d, mat, seed);
        this.forEachBoxPixel(u, v, w, h, d, (x, y) ->
                this.shade[x][y] = this.shade[x][y] * SOFT + (noise(x, y / 2, seed + 7) - 0.5) * 0.12);
    }

    /**
     * Long hair: light and dark strands running down each column, a few pixels long.
     */
    private void strands(int u, int v, int w, int h, int d, double strength, int seed) {
        this.forEachBoxPixel(u, v, w, h, d, (x, y) -> {
            double strand = noise(x, (y + (int) (noise(x, 0, seed) * 4)) / 4, seed);
            this.shade[x][y] += (strand - 0.5) * strength;
        });
    }

    /**
     * Cream fur up the lower rows of a side face, with a wavy edge and a softer band just above it.
     */
    private void bellyEdge(int x0, int y0, int width, int height, int rows, int seed) {
        for (int x = x0; x < x0 + width; x++) {
            int r = rows + (noise(x / 3, 1, seed) > 0.55 ? 1 : 0) - (noise(x / 4, 2, seed) > 0.8 ? 1 : 0);
            this.repaint(x, y0 + height - r, 1, r, BELLY);
            this.fillShade(x, y0 + height - r - 1, 1, 1, 0.12);
        }
    }

    /**
     * A soft light (positive) or dark (negative) oval blob, for muscles under the fur.
     */
    private void blob(int cx, int cy, double rx, double ry, double amount) {
        for (int x = (int) (cx - rx); x <= cx + rx; x++) {
            for (int y = (int) (cy - ry); y <= cy + ry; y++) {
                double dx = (x - cx) / rx;
                double dy = (y - cy) / ry;
                double r = dx * dx + dy * dy;
                if (r < 1.0) {
                    this.shade[x][y] += amount * (1.0 - r);
                }
            }
        }
    }

    /*==========*/
    /*   BODY   */
    /*==========*/

    private void chest(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 11);
        int y = v + d;
        // Top: a darker line along the spine, lighter shoulder blades near the front
        this.fillShade(u + d + w / 2 - 1, v, 2, d, -0.14);
        this.blob(u + d + 4, v + d - 6, 3, 4, 0.18);
        this.blob(u + d + w - 5, v + d - 6, 3, 4, 0.18);
        // Belly and the cream underside
        this.repaint(u + d + w, v, w, d, BELLY);
        this.bellyEdge(u, y, d, h, 4, 13);
        this.bellyEdge(u + d + w, y, d, h, 4, 17);
        // Sides: the shoulder muscle, lighter, with a shadow under it. The front is the right end of the right side
        // and the left end of the left side
        this.blob(u + d - 5, y + 5, 4, 5, 0.18);
        this.blob(u + d + w + 4, y + 5, 4, 5, 0.18);
        this.fillShade(u + d - 9, y + 10, 7, 1, -0.12);
        this.fillShade(u + d + w + 2, y + 10, 7, 1, -0.12);
        // Front: cream throat and chest, coming down from under the chin
        int fx = u + d;
        for (int x = 0; x < w; x++) {
            int top = 7 + (int) (Math.abs(x - (w - 1) / 2.0) * 0.5) + (noise(x / 2, 3, 19) > 0.6 ? 1 : 0);
            this.repaint(fx + x, y + top, 1, h - top, BELLY);
        }
    }

    private void rear(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 21);
        int y = v + d;
        this.fillShade(u + d + w / 2 - 1, v, 2, d, -0.14);
        this.repaint(u + d + w, v, w, d, BELLY);
        this.bellyEdge(u, y, d, h, 3, 23);
        this.bellyEdge(u + d + w, y, d, h, 3, 27);
        // Flank a little darker between the ribs and the haunch
        this.fillShade(u + 4, y + 3, d - 8, 5, -0.06);
        this.fillShade(u + d + w + 4, y + 3, d - 8, 5, -0.06);
        // Rump: a darker base of the tail at the top, pale fur between the legs at the bottom
        int bx = u + 2 * d + w;
        this.fillShade(bx + w / 2 - 2, y, 4, 3, -0.15);
        this.repaint(bx + w / 2 - 3, y + h - 6, 6, 6, BELLY);
    }

    /*==========*/
    /*   MANE   */
    /*==========*/

    /**
     * The mane around the head (with the face coming out of its front) or the ruff over the neck and chest: long strands,
     * golden around the face and on top, darker towards the edges, the back and the bottom.
     */
    private void mane(int u, int v, int w, int h, int d, int seed, boolean aroundFace) {
        this.shadedBox(u, v, w, h, d, MANE, seed);
        this.forEachBoxPixel(u, v, w, h, d, (x, y) -> this.shade[x][y] *= 0.6);
        this.strands(u, v, w, h, d, 0.55, seed + 2);
        int y = v + d;
        // Top lighter, bottom (the beard under the chin) darker
        this.fillShade(u + d, v, w, d, 0.15);
        this.fillShade(u + d + w, v, w, d, -0.25);
        // Sides: lighter at the front, darker towards the back; the front is the right end of the right side
        for (int i = 0; i < d; i++) {
            double t = i / (double) (d - 1);
            this.fillShade(u + d - 1 - i, y, 1, h, 0.15 - 0.4 * t);
            this.fillShade(u + d + w + i, y, 1, h, 0.15 - 0.4 * t);
        }
        // Every side gets darker towards its lower edge
        this.sideFaces(u, v, w, h, d, (fx, fy, fw, fh) -> {
            for (int r = 0; r < 5; r++) {
                this.fillShade(fx, fy + fh - 1 - r, fw, 1, -0.06 * (5 - r));
            }
        });
        // Back face darker
        this.fillShade(u + 2 * d + w, y, w, h, -0.2);
        if (aroundFace) {
            // Front: a golden ring right around the face, darkening towards the outer edge of the mane
            int fx = u + d;
            double cx = (w - 1) / 2.0;
            double cy = 12.0;
            for (int x = 0; x < w; x++) {
                for (int r = 0; r < h; r++) {
                    double dx = (x - cx) / (w / 2.0);
                    double dy = (r - cy) / (h / 2.0);
                    double dist = Math.sqrt(dx * dx + dy * dy);
                    this.shade[fx + x][y + r] += 0.3 - dist * 0.45;
                }
            }
        }
    }

    /*==========*/
    /*   HEAD   */
    /*==========*/

    private void head(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 41);
        int fx = u + d;
        int fy = v + d;
        // Top: a darker crown, the back of the head a bit darker too
        this.fillShade(fx + 4, v + 2, w - 8, d - 4, -0.08);
        this.fillShade(u + 2 * d + w, fy, w, h, -0.06);
        // Front, forehead: a soft furrow down the middle, a brow ridge over the eyes and a lighter bridge between them
        this.fillShade(fx + w / 2, fy + 1, 1, 2, -0.15);
        this.fillShade(fx + 1, fy + 3, 5, 1, -0.22);
        this.fillShade(fx + w - 6, fy + 3, 5, 1, -0.22);
        this.fillShade(fx + 6, fy + 3, 3, 5, 0.14);
        // Eyes on rows 4 and 5, three pixels wide, under the eyelids of the model
        this.paintEye(fx + 2, fy + 4, false);
        this.paintEye(fx + w - 5, fy + 4, true);
        // Cheeks: cream around where the muzzle comes out, with whisker spots
        this.repaint(fx, fy + 8, 3, h - 8, BELLY);
        this.repaint(fx + w - 3, fy + 8, 3, h - 8, BELLY);
        this.repaint(fx + 3, fy + 7, w - 6, 1, BELLY);
        this.fillShade(fx, fy + 8, 3, 1, -0.08);
        this.fillShade(fx + w - 3, fy + 8, 3, 1, -0.08);
        for (int i = 0; i < 3; i++) {
            this.fillShade(fx + 1 + i % 2, fy + 9 + i, 1, 1, -0.35);
            this.fillShade(fx + w - 2 - i % 2, fy + 9 + i, 1, 1, -0.35);
        }
        // Sides: cream cheeks low at the front, a dark line marking the back of the jaw
        this.sideCheek(u, fy, d, h, false);
        this.sideCheek(u + d + w, fy, d, h, true);
        // Cream chin and throat under the head
        this.repaint(fx + w, v, w, d, BELLY);
    }

    /**
     * One side of the head: front edge at the right end of the right side, at the left end of the left side.
     */
    private void sideCheek(int x0, int y, int d, int h, boolean frontAtLeft) {
        for (int i = 0; i < 6; i++) {
            int x = frontAtLeft ? x0 + i : x0 + d - 1 - i;
            int rows = 6 - i / 2;
            this.repaint(x, y + h - rows, 1, rows, BELLY);
        }
        int back = frontAtLeft ? x0 + 6 : x0 + d - 7;
        this.fillShade(back, y + h - 7, 1, 6, -0.25);
        // The corner of the eye shows a little from the side, under a darker brow
        int eye = frontAtLeft ? x0 : x0 + d - 1;
        this.fillShade(eye, y + 3, 1, 1, -0.2);
        this.fill(eye, y + 4, 1, 1, IRIS);
        this.fill(eye, y + 5, 1, 1, EYE);
    }

    /**
     * A 3x2 eye: a white shine on the outer top corner, a dark pupil, amber iris below it, a dark inner corner; white
     * fur under the eye, and a dark tear mark running from the inner corner down towards the muzzle.
     */
    private void paintEye(int x, int y, boolean mirrored) {
        int outer = mirrored ? x + 2 : x;
        int middle = x + 1;
        int inner = mirrored ? x : x + 2;
        this.fill(outer, y, 1, 1, EYE_SHINE);
        this.fill(middle, y, 1, 1, EYE);
        this.fill(inner, y, 1, 1, EYE);
        this.fill(outer, y + 1, 1, 1, IRIS);
        this.fill(middle, y + 1, 1, 1, IRIS);
        this.fill(inner, y + 1, 1, 1, EYE);
        this.shade[outer][y + 1] -= 0.25;
        // White fur under the eye
        this.repaint(x, y + 2, 3, 1, BELLY);
        this.fillShade(x, y + 2, 3, 1, 0.55);
        // Tear mark
        int tear = mirrored ? x - 1 : x + 3;
        this.fillShade(inner, y + 2, 1, 1, -0.5);
        this.fillShade(tear, y + 3, 1, 1, -0.35);
        this.shade[mirrored ? x : x + 2][y + 2] -= 0.05;
    }

    /**
     * Closed eye, laid over the painted one while it sleeps: fur with the dark line of the lashes at the bottom.
     */
    private void eyelid(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 61);
        this.fillShade(u, v + d, 2 * d + 2 * w, 1, -0.15);
        this.fillShade(u, v + d + h - 1, 2 * d + 2 * w, 1, -0.75);
    }

    private void muzzle(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, BELLY, 51);
        int fx = u + d;
        int fy = v + d;
        // Top: the bridge of the nose in fur, ending in the dark nose at the front
        this.repaint(fx, v, w, d - 1, FUR);
        this.fillShade(fx, v, w, d - 1, 0.1);
        this.fill(fx + 2, v + d - 2, w - 4, 1, NOSE);
        this.fill(fx + 1, v + d - 1, w - 2, 1, NOSE);
        // Front: the wide T of the nose with two nostrils, the line down to the mouth and the lips curving to the sides
        this.fill(fx + 1, fy, w - 2, 1, NOSE);
        this.fill(fx + 2, fy + 1, w - 4, 1, NOSE);
        this.fillShade(fx + 2, fy + 1, 1, 1, -0.5);
        this.fillShade(fx + w - 3, fy + 1, 1, 1, -0.5);
        this.fillShade(fx + 3, fy, 3, 1, 0.25);
        this.fill(fx + w / 2, fy + 2, 1, 2, NOSE);
        this.fill(fx + 1, fy + 4, 3, 1, NOSE);
        this.fill(fx + w - 4, fy + 4, 3, 1, NOSE);
        this.fill(fx, fy + 3, 1, 1, NOSE);
        this.fill(fx + w - 1, fy + 3, 1, 1, NOSE);
        this.fillShade(fx + 1, fy + 5, w - 2, 1, 0.2);
        // Sides: rows of whisker spots and the line of the mouth along the bottom
        for (int row = 0; row < 3; row++) {
            for (int i = 0; i < 3; i++) {
                int x = 1 + i + (row % 2);
                // Near the front: the right end of the right side, the left end of the left side
                this.fillShade(u + d - 1 - x, fy + 1 + row, 1, 1, -0.35);
                this.fillShade(u + d + w + x, fy + 1 + row, 1, 1, -0.35);
            }
        }
        this.fill(u, fy + 4, d, 1, NOSE);
        this.fill(u + d + w, fy + 4, d, 1, NOSE);
        // Bottom: the roof of the mouth, dark, with the upper teeth along the front and two fangs
        int bx = u + d + w;
        this.fill(bx, v, w, d, MOUTH);
        this.fill(bx, v + d - 1, w, 1, TEETH);
        this.fill(bx + 1, v + d - 2, 1, 1, TEETH);
        this.fill(bx + w - 2, v + d - 2, 1, 1, TEETH);
        this.fillShade(bx + 2, v, w - 4, d - 2, -0.2);
    }

    private void jaw(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, BELLY, 55);
        // Top: the tongue in the mouth, with the lower teeth and two fangs along the front
        int tx = u + d;
        this.fill(tx, v, w, d, MOUTH);
        this.fillShade(tx + 1, v, w - 2, d - 1, 0.35);
        this.fill(tx, v + d - 1, w, 1, TEETH);
        this.fill(tx, v + d - 2, 1, 1, TEETH);
        this.fill(tx + w - 1, v + d - 2, 1, 1, TEETH);
        // A slightly darker line of the lip along the top of the front and sides
        this.sideFaces(u, v, w, h, d, (fx, fy, fw, fh) -> this.fillShade(fx, fy, fw, 1, -0.2));
        // Under the chin a little darker
        this.fillShade(u + d + w, v, w, d, -0.1);
    }

    private void ear(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 71);
        // Front (the inside of the ear): dark brown, framed by a rim of fur, darkest in the middle
        int fx = u + d;
        int fy = v + d;
        this.repaint(fx + 1, fy + 1, w - 2, h - 1, EAR_INNER);
        this.fillShade(fx + 2, fy + 2, w - 4, h - 2, -0.3);
        this.fillShade(fx, fy, w, 1, 0.2);
        // Back: black, like real lions
        this.repaint(u + 2 * d + w, fy, w, h, TUFT);
        this.fillShade(u + 2 * d + w, fy, w, 1, 0.15);
        // Top: a light rim
        this.fillShade(fx, v, w, d, 0.15);
    }

    /*==========*/
    /*   LEGS   */
    /*==========*/

    private void frontLeg(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 101);
        int y = v + d;
        // Inner side cream (the left side of the right leg; mirrored for the left one), front a little lighter
        this.repaint(u + d + w, y + 3, d, h - 3, BELLY);
        this.fillShade(u + d, y, w, h, 0.06);
        // The elbow: a darker patch at the back of the top
        this.fillShade(u + 2 * d + w + 1, y + 1, w - 2, 3, -0.15);
        // Lighter towards the wrist
        this.sideFaces(u, v, w, h, d, (fx, fy, fw, fh) -> this.fillShade(fx, fy + fh - 3, fw, 3, 0.1));
    }

    private void haunch(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 113);
        int y = v + d;
        // The big thigh muscle, lighter on the outer side with a shadow line under it
        this.blob(u + d / 2, y + 4, 4, 4, 0.18);
        this.fillShade(u + 1, y + h - 2, d - 2, 1, -0.15);
        this.repaint(u + d + w, y + 2, d, h - 2, BELLY);
        this.fillShade(u + d + w, y + 2, d, 1, -0.05);
        // Darker back of the thigh
        this.fillShade(u + 2 * d + w, y, w, h, -0.08);
    }

    private void shank(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 121);
        this.repaint(u + d + w, v + d, d, h, BELLY);
        // A darker heel at the back
        this.fillShade(u + 2 * d + w + 1, v + d + 1, w - 2, 3, -0.15);
    }

    /**
     * A wide paw: pale toes on the front with dark lines between them, dark pads underneath.
     */
    private void paw(int u, int v, int w, int h, int d, int seed) {
        this.furBox(u, v, w, h, d, FUR, seed);
        this.forEachBoxPixel(u, v, w, h, d, (x, y) -> this.shade[x][y] += 0.08);
        int fx = u + d;
        int fy = v + d;
        // Toes on the front face, the top face showing the knuckles at the front
        for (int x = 2; x < w - 1; x += 2) {
            this.fillShade(fx + x, fy, 1, h, -0.35);
            this.fillShade(fx + x, v + d - 3, 1, 3, -0.2);
        }
        // Pads: a big one in the middle and the toe pads at the front
        int bx = u + d + w;
        this.fill(bx, v, w, d, PAD);
        this.fillShade(bx, v, w, d, 0.1);
        this.repaint(bx, v, 1, d, FUR);
        this.repaint(bx + w - 1, v, 1, d, FUR);
        for (int x = 1; x < w - 1; x += 2) {
            this.repaint(bx + x, v + d - 2, 1, 1, FUR);
        }
    }

    /*==========*/
    /*   TAIL   */
    /*==========*/

    /**
     * Tail segments: fur, darker on top, each one darker than the last towards the tuft.
     */
    private void tail(int u, int v, int w, int h, int d, int segment) {
        this.furBox(u, v, w, h, d, FUR, 91 + segment);
        this.fillShade(u + d, v, w, d, -0.08);
        this.forEachBoxPixel(u, v, w, h, d, (x, y) -> this.shade[x][y] -= 0.06 * segment);
        if (segment == 2) {
            // The far end is towards +z: rows near v on top and bottom, the left end of the right side, the right
            // end of the left side
            this.fillShade(u + d, v, 2 * w, 3, -0.2);
            this.fillShade(u, v + d, 3, h, -0.2);
            this.fillShade(u + d + w + d - 3, v + d, 3, h, -0.2);
        }
    }

    private void tuft(int u, int v, int w, int h, int d) {
        this.shadedBox(u, v, w, h, d, TUFT, 81);
        this.strands(u, v, w, h, d, 0.5, 83);
        // Its base, where the tail goes in, shows a little fur
        this.fillShade(u + d, v + d - 1, 2 * w, 1, 0.2);
    }

    /*=========*/
    /*   EGG   */
    /*=========*/

    private static void writeEgg(File texturesDir) throws IOException {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            if (EGG[y].length() != 16) {
                throw new IllegalStateException("Egg row " + y + " is not 16 pixels wide");
            }
            for (int x = 0; x < 16; x++) {
                Integer color = EGG_COLORS.get(EGG[y].charAt(x));
                if (color != null) {
                    image.setRGB(x, y, 0xFF000000 | color);
                }
            }
        }
        File file = new File(texturesDir, "item/lion_spawn_egg.png");
        file.getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
        System.out.println("Wrote " + file);
    }
}
