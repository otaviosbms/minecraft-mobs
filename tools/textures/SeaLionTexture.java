import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Paints the sea lion textures (normal, albino, melanistic) on the UV layout of SeaLionModel,
 * in the same art style as the other mobs (see {@link MobTexture}): clean areas of color with a soft noise, as in the
 * vanilla animals. Reddish brown fur, darker along the back and lighter on the belly, a pale muzzle with a black nose
 * and flippers close to black.
 * <p>
 * Also writes the spawn egg: a 16x16 front view of the face, hand-drawn below as a pixel map
 * in the style of the other eggs, with a transparent background.
 * <p>
 * Run from the project root with the project JDK:
 * <pre>java tools/textures/SeaLionTexture.java src/client/resources/assets/mobmod/textures</pre>
 *
 * <h2>UV layout (256x256)</h2>
 * <pre>
 * chest        20x19x24  at (0, 0)
 * rear         16x15x23  at (90, 0)
 * tail         11x9x11   at (170, 0)
 * head         14x13x14  at (0, 46)
 * muzzle        8x7x8    at (58, 46)
 * flipper       3x10x7   at (92, 46)   mirrored for the left one
 * paddle        3x13x8   at (114, 46)  mirrored for the left one
 * hind flipper  6x3x10   at (138, 46)  mirrored for the left one
 * hind fan      9x3x6    at (172, 46)  mirrored for the left one
 * eyelid        0x2x3    at (204, 46)  mirrored for the left eye, shown while asleep
 * </pre>
 */
public class SeaLionTexture extends MobTexture {
    private static final int FUR = 1;
    private static final int BACK = 2;
    private static final int BELLY = 3;
    private static final int MUZZLE = 4;
    private static final int FLIPPER = 5;
    private static final int NOSE = 6;
    private static final int EYE = 7;
    private static final int EYE_SHINE = 8;
    private static final int WHISKER = 9;

    /**
     * How much of the shared noise is kept: fur that reads as one color, like the vanilla animals.
     */
    private static final double SOFT = 0.55;

    /**
     * The spawn egg, a front view of the face: O outline, F fur, L light fur, D dark fur, E eye, W eye shine or whisker,
     * M muzzle, N nose, B mouth, . transparent.
     */
    private static final String[] EGG = {
            "................",
            ".....OOOOOO.....",
            "....ODDDDDDO....",
            "...OFFDDDDFFO...",
            "...OFFFFFFFFO...",
            "...OFEWFFWEFO...",
            "...OFEEFFEEFO...",
            "...ODFFFFFFDO...",
            "...OFFMMMMFFO...",
            "..OFMMNNNNMMFO..",
            "..ODMWNNNNWMDO..",
            "..ODMMMNNMMMDO..",
            "...ODMBBBBMDO...",
            "....ODMMMMDO....",
            ".....OOOOOO.....",
            "................"
    };
    private static final Map<Character, Integer> EGG_COLORS = Map.of(
            'O', 0x1c1210,
            'F', 0x5f3c2c,
            'L', 0x7a5039,
            'D', 0x462c21,
            'E', 0x0e0a0a,
            'W', 0xe0d4c0,
            'M', 0x8c664d,
            'N', 0x120d0d,
            'B', 0x2a1a16
    );

    public SeaLionTexture() {
        super(256);
    }

    public static void main(String[] args) throws IOException {
        File texturesDir = new File(args.length > 0 ? args[0] : ".");
        new SeaLionTexture().writeAll(texturesDir);
        writeEgg(texturesDir);
    }

    @Override
    protected String name() {
        return "sea_lion";
    }

    @Override
    protected List<Palette> palettes() {
        return List.of(
                // Reddish brown, darker on the back and lighter on the belly, flippers close to black
                palette("", new Ramp(0x3e261c, 0x5f3c2c, 0x7a5039), new Ramp(0x2f1d16, 0x462c21, 0x5a3a2c), new Ramp(0x6e4a35, 0x8a6248, 0xa37b5e),
                        new Ramp(0x6f4c38, 0x8c664d, 0xa98267), new Ramp(0x15110f, 0x261e1b, 0x3a2f2a), 0x120d0d, 0x050505, 0xe8e4dc, 0xcdbda6),
                // Yellowish, almost ginger: golden fur, cream belly and muzzle, peach flippers and nose, red eyes
                palette("_albino", new Ramp(0xb9713c, 0xd9975a, 0xecbb80), new Ramp(0xa8622f, 0xc6854a, 0xdba56c), new Ramp(0xe3b47e, 0xf2cfa0, 0xfbe6c4),
                        new Ramp(0xe5b988, 0xf3d3a8, 0xfce8c8), new Ramp(0xb87a55, 0xd19a72, 0xe4b896), 0xb86a58, 0xc03a46, 0xffe8ea, 0xfff4de),
                // Near-black all over, with a slightly lighter belly and muzzle
                palette("_melanistic", new Ramp(0x120d0b, 0x201814, 0x33271f), new Ramp(0x0a0706, 0x130e0c, 0x1e1713), new Ramp(0x2a201a, 0x3a2d24, 0x4e3f33),
                        new Ramp(0x2e231c, 0x3f3128, 0x544438), new Ramp(0x060505, 0x0d0b0b, 0x191615), 0x050404, 0x040303, 0xa8a29a, 0x6e665c)
        );
    }

    private static Palette palette(String suffix, Ramp fur, Ramp back, Ramp belly, Ramp muzzle, Ramp flipper, int nose, int eye, int eyeShine, int whisker) {
        return new Palette(suffix, Map.of(
                FUR, fur,
                BACK, back,
                BELLY, belly,
                MUZZLE, muzzle,
                FLIPPER, flipper,
                NOSE, Ramp.around(nose, 0.2),
                EYE, Ramp.flat(eye),
                EYE_SHINE, Ramp.flat(eyeShine),
                WHISKER, Ramp.flat(whisker)
        ));
    }

    @Override
    protected void paint() {
        this.body(0, 0, 20, 19, 24, 5, 11);
        this.body(90, 0, 16, 15, 23, 4, 21);
        this.tail(170, 0, 11, 9, 11);
        this.head(0, 46, 14, 13, 14);
        this.muzzle(58, 46, 8, 7, 8);
        this.upperFlipper(92, 46, 3, 10, 7);
        this.paddle(114, 46, 3, 13, 8);
        this.hindFlipper(138, 46, 6, 3, 10, 97);
        this.hindFlipper(172, 46, 9, 3, 6, 103);
        this.eyelid(204, 46, 0, 2, 3);
    }

    /**
     * A box with the noise of the other mobs turned down.
     */
    private void softBox(int u, int v, int w, int h, int d, int mat, int seed) {
        this.shadedBox(u, v, w, h, d, mat, seed);
        this.forEachBoxPixel(u, v, w, h, d, (x, y) -> this.shade[x][y] *= SOFT);
    }

    /*==========*/
    /*   BODY   */
    /*==========*/

    /**
     * Chest and rear: fur, darker along the back, with the pale belly coming up the lower part of the sides.
     */
    private void body(int u, int v, int w, int h, int d, int bellyRows, int seed) {
        this.softBox(u, v, w, h, d, FUR, seed);
        int y = v + d;
        // Back: the top face and a band along the top of the sides, front and back faces
        this.repaint(u + d, v, w, d, BACK);
        this.sideFaces(u, v, w, h, d, (fx, fy, fw, fh) -> {
            for (int x = fx; x < fx + fw; x++) {
                // The edge wavers by a pixel so it does not look like a ruler line
                this.repaint(x, fy, 1, 3 + (noise(x / 3, 0, seed) > 0.5 ? 1 : 0), BACK);
                int rows = bellyRows - (noise(x / 3, 1, seed) > 0.5 ? 1 : 0);
                this.repaint(x, fy + fh - rows, 1, rows, BELLY);
            }
        });
        // Belly: the whole bottom face, which faces forward when it sits up
        this.repaint(u + d + w, v, w, d, BELLY);
    }

    private void tail(int u, int v, int w, int h, int d) {
        this.softBox(u, v, w, h, d, BACK, 31);
        // Its far half is already the color of the flippers: rows near v on top and bottom, the back ends of the sides,
        // the back face
        this.repaint(u + d, v, 2 * w, d / 2, FLIPPER);
        this.repaint(u, v + d, d / 2, h, FLIPPER);
        this.repaint(u + d + w + d - d / 2, v + d, d / 2, h, FLIPPER);
        this.repaint(u + 2 * d + w, v + d, w, h, FLIPPER);
    }

    /*==========*/
    /*   HEAD   */
    /*==========*/

    private void head(int u, int v, int w, int h, int d) {
        this.softBox(u, v, w, h, d, FUR, 41);
        int y = v + d;
        int fx = u + d;
        // Darker crown, running from the top of the head down the back of it
        this.repaint(fx, v, w, d, BACK);
        this.repaint(u + 2 * d + w, y, w, 5, BACK);
        // Pale throat under the head and on the lower part of the sides
        this.repaint(fx + w, v, w, d, BELLY);
        this.repaint(u, y + h - 3, d, 3, BELLY);
        this.repaint(u + d + w, y + h - 3, d, 3, BELLY);
        // Front: the muzzle color spreads around where the muzzle comes out
        this.repaint(fx + 2, y + 5, w - 4, h - 5, MUZZLE);
        this.fillShade(fx + 1, y + 3, w - 2, 1, -0.2);
        // Eyes on the sides, 2 pixels behind the front of the head, rows 4 and 5, under the eyelids of the model
        this.paintEye(u + d - 4, y + 4, false);
        this.paintEye(u + d + w + 2, y + 4, true);
    }

    private void paintEye(int x, int y, boolean frontAtLeft) {
        this.fill(x, y, 2, 2, EYE);
        this.material[frontAtLeft ? x : x + 1][y] = EYE_SHINE;
        // A darker brow right over it
        this.fillShade(x - 1, y - 1, 4, 1, -0.3);
    }

    /**
     * Closed eye, laid over the painted one while it sleeps: fur with a dark crease where the eye was.
     */
    private void eyelid(int u, int v, int w, int h, int d) {
        this.softBox(u, v, w, h, d, FUR, 61);
        this.fillShade(u, v + d + h - 1, 2 * d + 2 * w, 1, -0.8);
    }

    private void muzzle(int u, int v, int w, int h, int d) {
        this.softBox(u, v, w, h, d, MUZZLE, 51);
        int fx = u + d;
        int fy = v + d;
        // The black nose wraps from the top of the muzzle over its front
        this.fill(fx + 2, v + d - 2, w - 4, 2, NOSE);
        this.fill(fx + 2, fy, w - 4, 2, NOSE);
        // Mouth: a short line down from the nose into a line across the front that runs back along the sides
        this.fill(fx + w / 2 - 1, fy + 2, 2, 2, NOSE);
        this.fill(fx + 1, fy + 4, w - 2, 1, NOSE);
        this.fill(u + d - 5, fy + 4, 5, 1, NOSE);
        this.fill(u + d + w, fy + 4, 5, 1, NOSE);
        // Whiskers: pale single pixels on the sides of the muzzle
        for (int i = 0; i < 3; i++) {
            this.fill(u + d - 2 - i * 2, fy + 1 + i % 2, 1, 1, WHISKER);
            this.fill(u + d + w + 1 + i * 2, fy + 1 + i % 2, 1, 1, WHISKER);
        }
        // Pale chin below the mouth
        this.fillShade(fx, fy + 5, w, 2, 0.25);
    }

    /*==============*/
    /*   FLIPPERS   */
    /*==============*/

    private void upperFlipper(int u, int v, int w, int h, int d) {
        this.softBox(u, v, w, h, d, FLIPPER, 83);
        // The fur of the shoulder covers the top of the flipper, with one pixel of wobble
        this.sideFaces(u, v, w, h, d, (fx, fy, fw, fh) -> {
            for (int x = fx; x < fx + fw; x++) {
                this.repaint(x, fy, 1, 3 + (noise(x / 2, 3, 83) > 0.5 ? 1 : 0), FUR);
            }
        });
    }

    private void paddle(int u, int v, int w, int h, int d) {
        this.softBox(u, v, w, h, d, FLIPPER, 89);
        // A darker line along the middle of the two flat faces, and a paler tip
        int y = v + d;
        this.fillShade(u + d / 2, y, 1, h, -0.3);
        this.fillShade(u + d + w + d / 2, y, 1, h, -0.3);
        this.sideFaces(u, v, w, h, d, (fx, fy, fw, fh) -> this.fillShade(fx, fy + fh - 2, fw, 2, 0.35));
    }

    private void hindFlipper(int u, int v, int w, int h, int d, int seed) {
        this.softBox(u, v, w, h, d, FLIPPER, seed);
        // Lengthwise lines on the top face, like the toes under the skin
        for (int x = 1; x < w; x += 2) {
            this.fillShade(u + d + x, v, 1, d, -0.25);
        }
    }

    /*=========*/
    /*   EGG   */
    /*=========*/

    private static void writeEgg(File texturesDir) throws IOException {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                Integer color = EGG_COLORS.get(EGG[y].charAt(x));
                if (color != null) {
                    image.setRGB(x, y, 0xFF000000 | color);
                }
            }
        }
        File file = new File(texturesDir, "item/sea_lion_spawn_egg.png");
        file.getParentFile().mkdirs();
        ImageIO.write(image, "png", file);
        System.out.println("Wrote " + file);
    }
}
