import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Paints the taming amulet, a 16x16 item: a gold pendant with a heart of the sea in the middle, hanging from a cord
 * with two amethyst beads. Run from the project root with the project JDK:
 * <pre>java tools/textures/AmuletTexture.java src/client/resources/assets/mobmod/textures/item</pre>
 */
public class AmuletTexture {
    private static final String[] PIXELS = {
            "................",
            "...cc......cc...",
            "..c..........c..",
            "..c..........c..",
            "..aa........aa..",
            "..aA........aA..",
            "...c........c...",
            "....c..oo..c....",
            ".....ooyyoo.....",
            "....oyyggyyo....",
            "...oygbbbbgdo...",
            "...oygbwbbgdo...",
            "...oygbbbBgdo...",
            "....oygBBgdo....",
            ".....oddddo.....",
            "......oooo......",
    };

    private static final Map<Character, Integer> COLORS = Map.of(
            'c', 0x6B4A2B,
            'a', 0xB98AF0,
            'A', 0x7A4FB5,
            'o', 0x5A3A06,
            'y', 0xFFE46B,
            'g', 0xE8B923,
            'd', 0xA87B10,
            'b', 0x35C9D6,
            'B', 0x1C7FA8,
            'w', 0xE8FFFF);

    public static void main(String[] args) throws IOException {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                Integer color = COLORS.get(PIXELS[y].charAt(x));
                if (color != null) {
                    image.setRGB(x, y, 0xFF000000 | color);
                }
            }
        }
        ImageIO.write(image, "png", new File(args[0], "taming_amulet.png"));
    }
}
