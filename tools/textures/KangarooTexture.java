import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Paints the kangaroo textures (normal, albino, melanistic) on the UV layout of KangarooModel,
 * in the same art style as the other mobs (see {@link MobTexture}), with the colors of the reference:
 * <ul>
 *     <li>sandy tan fur with fine grain, a darker line along the spine and lighter thighs;</li>
 *     <li>a cream throat, chest, belly and pouch, coming up the sides with a wavy edge, and cream shanks and feet;</li>
 *     <li>a small head with black eyes on the sides, a light ring under them, a long muzzle and a dark nose;</li>
 *     <li>tall ears with a dark reddish inside framed by a rim of fur;</li>
 *     <li>dark grey toes and claws on the long feet and on the hands, and a tail getting darker towards the tip.</li>
 * </ul>
 * Also writes the spawn egg: a 16x16 front view of the face with its tall ears, hand-drawn below as a pixel map in the
 * style of the other eggs, with a transparent background.
 * <p>
 * Run from the project root with the project JDK:
 * <pre>java tools/textures/KangarooTexture.java src/client/resources/assets/mobmod/textures</pre>
 *
 * <h2>UV layout (128x128), in detailed pixels (the model is scaled down by half)</h2>
 * <pre>
 * hips        16x18x20  at (0, 0)
 * chest       12x15x16  at (72, 0)
 * tail base    7x7x16   at (0, 38)
 * tail tip     5x5x18   at (46, 38)
 * neck         8x15x8   at (92, 38)
 * foot         5x4x18   at (0, 61)    mirrored for the left leg
 * thigh        5x14x12  at (46, 61)   mirrored for the left leg
 * head         9x8x10   at (80, 61)
 * pouch       11x5x12   at (0, 87)    adult females only
 * arm          4x13x4   at (46, 87)   mirrored for the left arm
 * shank        4x10x4   at (62, 87)   mirrored for the left leg
 * muzzle       6x4x6    at (80, 80)
 * ear          3x9x2    at (104, 80)  mirrored for the left ear
 * eyelid       0x2x3    at (114, 80)  mirrored for the left eye, shown while asleep
 * </pre>
 */
public class KangarooTexture extends MobTexture {
    private static final int FUR = 1;
    private static final int BELLY = 2;
    private static final int DARK = 3;
    private static final int NOSE = 4;
    private static final int EYE = 5;
    private static final int EYE_SHINE = 6;
    private static final int EAR_INNER = 7;

    /**
     * How much of the shared noise is kept on the short fur: a tan that reads as one color, like the reference.
     */
    private static final double SOFT = 0.75;

    /**
     * The spawn egg, a front view of the face with its tall ears: O outline, F fur, R inside of the ears, E eye,
     * W eye shine, C muzzle, N nose, . transparent.
     */
    private static final String[] EGG = {
            "..OO........OO..",
            ".OFRO......ORFO.",
            ".OFRO......ORFO.",
            ".OFRRO....ORRFO.",
            "..OFRO....ORFO..",
            "..OFFOOOOOOFFO..",
            "...OFFFFFFFFO...",
            "..OFFFFFFFFFFO..",
            "..OFEWFFFFWEFO..",
            "..OFFFFFFFFFFO..",
            "...OFFCCCCFFO...",
            "...OFCCCCCCFO...",
            "...OFCNNNNCFO...",
            "....OCCNNCCO....",
            ".....OCCCCO.....",
            "......OOOO......"
    };
    private static final Map<Character, Integer> EGG_COLORS = Map.of(
            'O', 0x3a2614,
            'F', 0xc4925a,
            'R', 0x76402a,
            'E', 0x120e0c,
            'W', 0xe8e4dc,
            'C', 0xdcceae,
            'N', 0x2b2320
    );

    public KangarooTexture() {
        super(128);
    }

    public static void main(String[] args) throws IOException {
        File texturesDir = new File(args.length > 0 ? args[0] : ".");
        new KangarooTexture().writeAll(texturesDir);
        writeEgg(texturesDir);
    }

    @Override
    protected String name() {
        return "kangaroo";
    }

    @Override
    protected List<Palette> palettes() {
        return List.of(
                // Sandy tan fur, cream belly and feet, dark grey toes and claws, black nose and eyes, reddish ears
                palette("", new Ramp(0x9a6f42, 0xc4925a, 0xdcae78), new Ramp(0xa89880, 0xcfc0a0, 0xebe0c4),
                        new Ramp(0x2c2622, 0x4a423c, 0x6a605a), 0x2b2320, 0x120e0c, 0xe8e4dc, new Ramp(0x4a2214, 0x723c26, 0x925438)),
                // White fur, pink skin, nose and ears, and red eyes
                palette("_albino", new Ramp(0xd6ccbc, 0xeee6da, 0xfcf8f2), new Ramp(0xe2d8c8, 0xf6f0e6, 0xfffdf8),
                        new Ramp(0xc8a49c, 0xdcbab2, 0xecd2cc), 0xd49a98, 0xb83a44, 0xffe8ea, new Ramp(0xd8a4a0, 0xe8bcb6, 0xf4d4ce)),
                // Near-black brown fur with a slightly lighter belly
                palette("_melanistic", new Ramp(0x1a120e, 0x2e221a, 0x463428), new Ramp(0x3a2c22, 0x524032, 0x6c5644),
                        new Ramp(0x080605, 0x120d0b, 0x1e1713), 0x0a0706, 0x050303, 0xa8a29a, new Ramp(0x0c0806, 0x1a110c, 0x281a12))
        );
    }

    private static Palette palette(String suffix, Ramp fur, Ramp belly, Ramp dark, int nose, int eye, int eyeShine, Ramp earInner) {
        return new Palette(suffix, Map.ofEntries(
                Map.entry(FUR, fur),
                Map.entry(BELLY, belly),
                Map.entry(DARK, dark),
                Map.entry(NOSE, Ramp.around(nose, 0.25)),
                Map.entry(EYE, Ramp.flat(eye)),
                Map.entry(EYE_SHINE, Ramp.flat(eyeShine)),
                Map.entry(EAR_INNER, earInner)
        ));
    }

    @Override
    protected void paint() {
        this.hips(0, 0, 16, 18, 20);
        this.chest(72, 0, 12, 15, 16);
        this.tail(0, 38, 7, 7, 16, false);
        this.tail(46, 38, 5, 5, 18, true);
        this.neck(92, 38, 8, 15, 8);
        this.foot(0, 61, 5, 4, 18);
        this.thigh(46, 61, 5, 14, 12);
        this.head(80, 61, 9, 8, 10);
        this.pouch(0, 87, 11, 5, 12);
        this.arm(46, 87, 4, 13, 4);
        this.shank(62, 87, 4, 10, 4);
        this.muzzle(80, 80, 6, 4, 6);
        this.ear(104, 80, 3, 9, 2);
        this.eyelid(114, 80, 0, 2, 3);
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
     * Cream fur up the lower rows of a side face, with a wavy edge and a softer band just above it.
     */
    private void bellyEdge(int x0, int y0, int width, int height, int rows, int seed) {
        for (int x = x0; x < x0 + width; x++) {
            int r = rows + (noise(x / 3, 1, seed) > 0.55 ? 1 : 0) - (noise(x / 4, 2, seed) > 0.8 ? 1 : 0);
            this.repaint(x, y0 + height - r, 1, r, BELLY);
            this.fillShade(x, y0 + height - r - 1, 1, 1, 0.1);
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

    private void hips(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 11);
        int y = v + d;
        // Top: a darker line along the spine, the top of the rump a bit lighter
        this.fillShade(u + d + w / 2 - 1, v, 2, d, -0.14);
        this.blob(u + d + w / 2, v + 5, 6, 4, 0.12);
        // Cream belly and lower sides
        this.repaint(u + d + w, v, w, d, BELLY);
        this.bellyEdge(u, y, d, h, 5, 13);
        this.bellyEdge(u + d + w, y, d, h, 5, 17);
        // Sides: the rounded haunch, lighter, with a shadow along its front edge; the front is the right end of the
        // right side and the left end of the left side
        this.blob(u + d / 2 - 2, y + 7, 6, 5, 0.12);
        this.blob(u + d + w + d / 2 + 2, y + 7, 6, 5, 0.12);
        this.fillShade(u + d - 4, y + 2, 1, h - 7, -0.1);
        this.fillShade(u + d + w + 3, y + 2, 1, h - 7, -0.1);
        // Rump: darker where the tail goes in, cream between the legs below it
        int bx = u + 2 * d + w;
        this.fillShade(bx + w / 2 - 3, y + 5, 6, 4, -0.12);
        this.repaint(bx + w / 2 - 4, y + h - 6, 8, 6, BELLY);
    }

    private void chest(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 21);
        int y = v + d;
        this.fillShade(u + d + w / 2 - 1, v, 2, d, -0.14);
        this.repaint(u + d + w, v, w, d, BELLY);
        this.bellyEdge(u, y, d, h, 6, 23);
        this.bellyEdge(u + d + w, y, d, h, 6, 27);
        // Shoulders a little lighter, near the front
        this.blob(u + d - 4, y + 4, 3, 3, 0.14);
        this.blob(u + d + w + 3, y + 4, 3, 3, 0.14);
        // Front: the cream chest, coming down from the throat
        int fx = u + d;
        for (int x = 0; x < w; x++) {
            int top = 2 + (int) (Math.abs(x - (w - 1) / 2.0) * 0.6) + (noise(x / 2, 3, 29) > 0.6 ? 1 : 0);
            this.repaint(fx + x, y + top, 1, h - top, BELLY);
        }
    }

    /**
     * The tall throat under the head: cream in front, fur on the back and the upper sides.
     */
    private void neck(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 31);
        int y = v + d;
        this.repaint(u + d, y, w, h, BELLY);
        this.fillShade(u + d, y, w, 2, -0.08);
        this.repaint(u + d + w, v, w, d, BELLY);
        // Sides: cream near the front, the edge following the throat; the front is the right end of the right side
        for (int i = 0; i < 3; i++) {
            int rows = h - 3 - i * 3;
            this.repaint(u + d - 1 - i, y + h - rows, 1, rows, BELLY);
            this.repaint(u + d + w + i, y + h - rows, 1, rows, BELLY);
        }
        this.fillShade(u + 2 * d + w + w / 2 - 1, y, 2, h, -0.12);
    }

    /**
     * The pouch: a cream bulge on the belly, with the slit of its opening across the front.
     */
    private void pouch(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, BELLY, 41);
        int fx = u + d;
        int fy = v + d;
        this.fillShade(fx + 1, fy, w - 2, 1, -0.45);
        this.fillShade(fx, fy + 1, w, 1, 0.12);
        // Rounder at the bottom: every side darkens towards its lower edge
        this.sideFaces(u, v, w, h, d, (x, y, fw, fh) -> this.fillShade(x, y + fh - 1, fw, 1, -0.15));
        this.fillShade(u + d + w, v, w, d, -0.12);
    }

    /*==========*/
    /*   HEAD   */
    /*==========*/

    private void head(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 51);
        int fx = u + d;
        int fy = v + d;
        // Top: a slightly darker crown; the back of the head darker too
        this.fillShade(fx + 2, v + 2, w - 4, d - 4, -0.08);
        this.fillShade(u + 2 * d + w, fy, w, h, -0.06);
        // Front: a lighter brow over a cream face around the muzzle
        this.fillShade(fx, fy + 1, w, 1, 0.12);
        this.repaint(fx + 1, fy + 3, w - 2, h - 3, BELLY);
        this.fillShade(fx + w / 2, fy, 1, 3, 0.1);
        // Sides: the eye three pixels behind the front, cream cheeks under it
        this.sideHead(u, fy, d, h, false);
        this.sideHead(u + d + w, fy, d, h, true);
        // Cream chin
        this.repaint(fx + w, v, w, d, BELLY);
    }

    /**
     * One side of the head: front edge at the right end of the right side, at the left end of the left side. The eye
     * is painted on rows 2 and 3, from the third to the fifth pixel from the front, under the eyelid of the model.
     */
    private void sideHead(int x0, int y, int d, int h, boolean frontAtLeft) {
        for (int i = 0; i < d; i++) {
            int x = frontAtLeft ? x0 + i : x0 + d - 1 - i;
            // Cream cheeks, low at the front and fading out towards the back
            int rows = Math.max(0, 3 - i / 3);
            this.repaint(x, y + h - rows, 1, rows, BELLY);
            if (i >= 2 && i <= 4) {
                boolean shine = i == 3;
                this.fill(x, y + 2, 1, 1, shine ? EYE_SHINE : EYE);
                this.fill(x, y + 3, 1, 1, EYE);
                // A dark brow above and a light ring under the eye
                this.fillShade(x, y + 1, 1, 1, -0.2);
                this.repaint(x, y + 4, 1, 1, BELLY);
                this.fillShade(x, y + 4, 1, 1, 0.3);
            }
        }
        // A darker line behind the jaw
        int back = frontAtLeft ? x0 + 6 : x0 + d - 7;
        this.fillShade(back, y + h - 4, 1, 4, -0.2);
    }

    /**
     * Closed eye, laid over the painted one while it sleeps: fur with the dark line of the lashes at the bottom.
     */
    private void eyelid(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 61);
        this.fillShade(u, v + d, 2 * d + 2 * w, 1, -0.1);
        this.fillShade(u, v + d + h - 1, 2 * d + 2 * w, 1, -0.75);
    }

    /**
     * The long muzzle: fur on top, cream on the lower sides and under the chin, the dark nose on its tip and the line of
     * the mouth along the sides.
     */
    private void muzzle(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 71);
        int fx = u + d;
        int fy = v + d;
        // Sides: cream on the lower half
        this.repaint(u, fy + 2, d, h - 2, BELLY);
        this.repaint(u + d + w, fy + 2, d, h - 2, BELLY);
        // Top: a lighter bridge, ending in the nose at the front rows
        this.fillShade(fx + 1, v, w - 2, d - 2, 0.1);
        this.fill(fx, v + d - 2, w, 2, NOSE);
        this.fillShade(fx + 1, v + d - 2, w - 2, 1, 0.2);
        // Front: the wide nose on top with two nostrils, the line down to the mouth, a cream lip below
        this.fill(fx, fy, w, 2, NOSE);
        this.fillShade(fx + 1, fy + 1, 1, 1, -0.6);
        this.fillShade(fx + w - 2, fy + 1, 1, 1, -0.6);
        this.repaint(fx, fy + 2, w, 2, BELLY);
        this.fill(fx + w / 2 - 1, fy + 2, 2, 1, NOSE);
        this.fill(fx + 1, fy + 3, w - 2, 1, NOSE);
        this.fillShade(fx + 1, fy + 3, w - 2, 1, 0.25);
        // Sides: the nose wrapping around the front corner and the mouth line
        this.fill(u + d - 2, fy, 2, 2, NOSE);
        this.fill(u + d + w, fy, 2, 2, NOSE);
        this.fill(u + 1, fy + 2, d - 1, 1, NOSE);
        this.fill(u + d + w, fy + 2, d - 1, 1, NOSE);
        this.fillShade(u + 1, fy + 2, d - 1, 1, 0.35);
        this.fillShade(u + d + w, fy + 2, d - 1, 1, 0.35);
        // Bottom: cream chin
        this.repaint(u + d + w, v, w, d, BELLY);
    }

    private void ear(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 81);
        // Front (the inside of the ear): dark reddish, framed by a rim of fur, darkest at the base
        int fx = u + d;
        int fy = v + d;
        this.repaint(fx + 1, fy + 1, w - 1, h - 2, EAR_INNER);
        this.fillShade(fx + 1, fy + h - 4, w - 1, 3, -0.25);
        this.fillShade(fx, fy, w, 1, 0.2);
        // Back a bit darker, the tip darker still
        this.fillShade(u + 2 * d + w, fy, w, h, -0.08);
        this.sideFaces(u, v, w, h, d, (x, y, fw, fh) -> this.fillShade(x, y, fw, 2, -0.15));
        this.fillShade(fx, v, w, d, -0.15);
    }

    /*==========*/
    /*   LEGS   */
    /*==========*/

    private void thigh(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 91);
        int y = v + d;
        // The big thigh muscle, lighter on the outer side, with a shadow along its lower edge
        this.blob(u + d / 2, y + 6, 5, 6, 0.18);
        this.fillShade(u + 1, y + h - 2, d - 2, 1, -0.15);
        // Inner side cream at the bottom, the front a little lighter
        this.repaint(u + d + w, y + h / 2, d, h - h / 2, BELLY);
        this.fillShade(u + d, y, w, h, 0.05);
        this.repaint(u + d + w, v, w, d, BELLY);
    }

    /**
     * The shank, down to the heel: pale and greyish like the reference, a darker heel at the back.
     */
    private void shank(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, BELLY, 101);
        this.forEachBoxPixel(u, v, w, h, d, (x, y) -> this.shade[x][y] -= 0.12);
        // Fur on the outer side near the knee
        this.repaint(u, v + d, d, 3, FUR);
        this.fillShade(u + 2 * d + w, v + d + h - 3, w, 3, -0.15);
    }

    /**
     * The long foot: pale on top and on the sides, with dark grey toes and claws at the front and a dark sole.
     */
    private void foot(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, BELLY, 111);
        int fx = u + d;
        int fy = v + d;
        // Top: fur near the heel (rows near v are the back), lighter towards the toes
        this.repaint(fx, v, w, 4, FUR);
        this.fillShade(fx, v + 4, w, d - 8, 0.08);
        // Toes: the front four rows of the top, the front end of each side and the whole front, with lines between
        // them and the claws lighter at the tip
        this.repaint(fx, v + d - 4, w, 4, DARK);
        this.repaint(u + d - 4, fy, 4, h, DARK);
        this.repaint(u + d + w, fy, 4, h, DARK);
        this.repaint(fx, fy, w, h, DARK);
        this.fillShade(fx + 2, v + d - 4, 1, 4, -0.35);
        this.fillShade(fx + 2, fy, 1, h, -0.35);
        this.fillShade(fx, fy + h - 1, w, 1, 0.3);
        this.fillShade(fx, v + d - 4, w, 1, 0.12);
        // Sides: a greyish shadow along the bottom; the sole dark
        this.fillShade(u, fy + h - 1, d - 4, 1, -0.15);
        this.fillShade(u + d + w + 4, fy + h - 1, d - 4, 1, -0.15);
        this.repaint(u + d + w, v, w, d, DARK);
        this.fillShade(u + d + w, v, w, d, 0.15);
    }

    private void arm(int u, int v, int w, int h, int d) {
        this.furBox(u, v, w, h, d, FUR, 121);
        int y = v + d;
        // Inner side and front a little paler
        this.repaint(u + d + w, y + 3, d, h - 5, BELLY);
        this.fillShade(u + d, y, w, h, 0.06);
        // The hand: dark fingers and claws on the last two rows, a darker palm underneath
        this.sideFaces(u, v, w, h, d, (x, fy, fw, fh) -> this.repaint(x, fy + fh - 2, fw, 2, DARK));
        this.sideFaces(u, v, w, h, d, (x, fy, fw, fh) -> this.fillShade(x, fy + fh - 1, fw, 1, 0.2));
        this.repaint(u + d + w, v, w, d, DARK);
    }

    /*==========*/
    /*   TAIL   */
    /*==========*/

    /**
     * Tail segments: fur, darker on top, cream underneath; the tip gets darker towards its end.
     */
    private void tail(int u, int v, int w, int h, int d, boolean tip) {
        this.furBox(u, v, w, h, d, FUR, tip ? 133 : 131);
        int y = v + d;
        this.fillShade(u + d + w / 2, v, 1, d, -0.12);
        // Underside cream, coming up the lower row of the sides
        this.repaint(u + d + w, v, w, d, BELLY);
        this.repaint(u, y + h - 2, d, 2, BELLY);
        this.repaint(u + d + w, y + h - 2, d, 2, BELLY);
        if (tip) {
            this.forEachBoxPixel(u, v, w, h, d, (x, py) -> this.shade[x][py] -= 0.06);
            // The far end is towards +z: rows near v on top and bottom, the left end of the right side, the right end
            // of the left side
            for (int i = 0; i < 6; i++) {
                double dark = -0.07 * (6 - i);
                this.fillShade(u + d, v + i, 2 * w, 1, dark);
                this.fillShade(u + i, y, 1, h, dark);
                this.fillShade(u + d + w + d - 1 - i, y, 1, h, dark);
            }
            this.fillShade(u + 2 * d + w, y, w, h, -0.35);
        }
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
        File file = new File(texturesDir, "item/kangaroo_spawn_egg.png");
        file.getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
        System.out.println("Wrote " + file);
    }
}
