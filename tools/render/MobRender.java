import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Draws the picture of a mob's variants for its doc page (docs/imagens/&lt;nome&gt;-variantes.png), from the real model
 * of the mod: each shot bakes the model, poses it with its own setupAnim and renders it with the texture, side by side
 * on a white background with a floor grid and a label, like the pictures of the other mobs.
 * <p>
 * This class is the shared renderer (a small software rasterizer: perspective, depth buffer, nearest texture sampling
 * and the two-light shading of the game). Each mob has a script next to it that lists its shots, e.g.
 * {@code KangarooRender.java}. Run with the mod and the game on the classpath, from the project root:
 * <pre>./gradlew renderMob -Pmob=Kangaroo</pre>
 */
public final class MobRender {
    private static final int PANEL_WIDTH = 520;
    private static final int PANEL_HEIGHT = 420;
    /**
     * Rendered this many times bigger, then scaled down, to smooth the edges.
     */
    private static final int SUPERSAMPLE = 2;
    private static final int LABEL_SPACE = 70;
    private static final int MARGIN = 30;

    /**
     * The camera looks at the mob from the front and one side, a little from above: the head of a model points to -z.
     */
    private static final double CAMERA_YAW = Math.toRadians(-55.0);
    private static final double CAMERA_PITCH = Math.toRadians(22.0);
    private static final double CAMERA_DISTANCE = 6.0;
    private static final double[] LIGHT_0 = normalize(0.2, 1.0, -0.7);
    private static final double[] LIGHT_1 = normalize(-0.2, 1.0, 0.7);

    /**
     * One corner of a face, in blocks (y up, the ground at 0), with its texture coordinates (0 to 1).
     */
    private record Vertex(double x, double y, double z, double u, double v) {
    }

    private record Quad(Vertex[] corners, double brightness) {
    }

    /**
     * One mob in the picture, already posed: its faces and its texture.
     */
    public record Shot(String label, List<Quad> quads, BufferedImage texture) {
    }

    private MobRender() {
    }

    /**
     * Collects the faces of a posed model like the renderer of the game draws it: scaled by the entity scale (males are
     * bigger), flipped upright and standing on the ground.
     */
    public static Shot shot(String label, ModelPart root, BufferedImage texture, float entityScale) {
        var poseStack = new PoseStack();
        poseStack.scale(entityScale, entityScale, entityScale);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        var collector = new Collector();
        root.render(poseStack, collector, 0xF000F0, 0);
        return new Shot(label, collector.quads, texture);
    }

    /**
     * The texture of a mob of the mod: textures/entity/&lt;mob&gt;/&lt;mob&gt;&lt;suffix&gt;.png.
     */
    public static BufferedImage texture(String mob, String suffix) throws IOException {
        return ImageIO.read(new File("src/client/resources/assets/mobmod/textures/entity/" + mob + "/" + mob + suffix + ".png"));
    }

    /**
     * Writes the shots side by side, all at the same scale so sizes compare (a calf looks small next to its parents).
     */
    public static void writeSheet(List<Shot> shots, File file) throws IOException {
        var camera = new Camera();
        // One zoom for every shot: the biggest one fills its panel
        double maxWidth = 0.0;
        double maxHeight = 0.0;
        for (Shot shot : shots) {
            double[] box = camera.bounds(shot);
            maxWidth = Math.max(maxWidth, box[2] - box[0]);
            maxHeight = Math.max(maxHeight, box[3] - box[1]);
        }
        double zoom = Math.min((PANEL_WIDTH - 2 * MARGIN) / maxWidth, (PANEL_HEIGHT - LABEL_SPACE - MARGIN) / maxHeight) * SUPERSAMPLE;

        var sheet = new BufferedImage(PANEL_WIDTH * shots.size(), PANEL_HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (int i = 0; i < shots.size(); i++) {
            Shot shot = shots.get(i);
            BufferedImage panel = renderPanel(shot, camera, zoom);
            g.drawImage(panel, i * PANEL_WIDTH, 0, PANEL_WIDTH, PANEL_HEIGHT, null);
            g.setColor(new Color(0x222222));
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
            int width = g.getFontMetrics().stringWidth(shot.label());
            g.drawString(shot.label(), i * PANEL_WIDTH + (PANEL_WIDTH - width) / 2, PANEL_HEIGHT - 26);
        }
        g.dispose();
        file.getAbsoluteFile().getParentFile().mkdirs();
        ImageIO.write(sheet, "png", file);
        System.out.println("Wrote " + file);
    }

    /*===============*/
    /*   RENDERING   */
    /*===============*/

    private static BufferedImage renderPanel(Shot shot, Camera camera, double zoom) {
        int width = PANEL_WIDTH * SUPERSAMPLE;
        int height = PANEL_HEIGHT * SUPERSAMPLE;
        var image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        double[] depth = new double[width * height];
        Arrays.fill(depth, Double.POSITIVE_INFINITY);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        // The mob is centered in the space above the label
        double[] box = camera.bounds(shot);
        double offsetX = width / 2.0 - (box[0] + box[2]) / 2.0 * zoom;
        double offsetY = (height - LABEL_SPACE * SUPERSAMPLE) / 2.0 + MARGIN * SUPERSAMPLE / 2.0 - (box[1] + box[3]) / 2.0 * zoom;
        Projector project = (x, y, z) -> {
            double[] p = camera.project(x, y, z);
            return new double[]{p[0] * zoom + offsetX, p[1] * zoom + offsetY, p[2]};
        };

        drawGrid(g, project);
        g.dispose();
        for (Quad quad : shot.quads()) {
            double[][] points = new double[4][];
            for (int i = 0; i < 4; i++) {
                Vertex c = quad.corners()[i];
                points[i] = project.apply(c.x(), c.y(), c.z());
            }
            fillTriangle(image, depth, shot.texture(), quad, points, 0, 1, 2);
            fillTriangle(image, depth, shot.texture(), quad, points, 0, 2, 3);
        }
        return image;
    }

    /**
     * The floor: thin grey lines every block around the mob, fading towards the edges.
     */
    private static void drawGrid(Graphics2D g, Projector project) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new java.awt.BasicStroke(SUPERSAMPLE * 1.2F));
        int extent = 4;
        for (int i = -extent; i <= extent; i++) {
            int shade = 200 + Math.abs(i) * 10;
            g.setColor(new Color(shade, shade, shade));
            double[] a = project.apply(i, 0.0, -extent);
            double[] b = project.apply(i, 0.0, extent);
            g.drawLine((int) a[0], (int) a[1], (int) b[0], (int) b[1]);
            a = project.apply(-extent, 0.0, i);
            b = project.apply(extent, 0.0, i);
            g.drawLine((int) a[0], (int) a[1], (int) b[0], (int) b[1]);
        }
    }

    /**
     * Fills one triangle with perspective-correct texture coordinates and the depth test; transparent texels are cut
     * out, like the entity rendering of the game.
     */
    private static void fillTriangle(BufferedImage image, double[] depth, BufferedImage texture, Quad quad, double[][] p, int i0, int i1, int i2) {
        double[] a = p[i0];
        double[] b = p[i1];
        double[] c = p[i2];
        double area = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
        if (Math.abs(area) < 1e-9) {
            return;
        }
        Vertex va = quad.corners()[i0];
        Vertex vb = quad.corners()[i1];
        Vertex vc = quad.corners()[i2];
        int minX = Math.max(0, (int) Math.floor(Math.min(a[0], Math.min(b[0], c[0]))));
        int maxX = Math.min(image.getWidth() - 1, (int) Math.ceil(Math.max(a[0], Math.max(b[0], c[0]))));
        int minY = Math.max(0, (int) Math.floor(Math.min(a[1], Math.min(b[1], c[1]))));
        int maxY = Math.min(image.getHeight() - 1, (int) Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
        int tw = texture.getWidth();
        int th = texture.getHeight();
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                double px = x + 0.5;
                double py = y + 0.5;
                double w0 = ((b[0] - px) * (c[1] - py) - (b[1] - py) * (c[0] - px)) / area;
                double w1 = ((c[0] - px) * (a[1] - py) - (c[1] - py) * (a[0] - px)) / area;
                double w2 = 1.0 - w0 - w1;
                if (w0 < 0 || w1 < 0 || w2 < 0) {
                    continue;
                }
                // Perspective-correct: interpolate 1/depth and attributes over depth
                double inv = w0 / a[2] + w1 / b[2] + w2 / c[2];
                double z = 1.0 / inv;
                int index = y * image.getWidth() + x;
                if (z >= depth[index]) {
                    continue;
                }
                double u = (w0 * va.u() / a[2] + w1 * vb.u() / b[2] + w2 * vc.u() / c[2]) * z;
                double v = (w0 * va.v() / a[2] + w1 * vb.v() / b[2] + w2 * vc.v() / c[2]) * z;
                int tx = Math.clamp((int) Math.floor(u * tw), 0, tw - 1);
                int ty = Math.clamp((int) Math.floor(v * th), 0, th - 1);
                int texel = texture.getRGB(tx, ty);
                if ((texel >>> 24) < 26) {
                    continue;
                }
                depth[index] = z;
                image.setRGB(x, y, shade(texel, quad.brightness()));
            }
        }
    }

    private static int shade(int color, double brightness) {
        int r = (int) Math.min(255, ((color >> 16) & 0xFF) * brightness);
        int g = (int) Math.min(255, ((color >> 8) & 0xFF) * brightness);
        int b = (int) Math.min(255, (color & 0xFF) * brightness);
        return (r << 16) | (g << 8) | b;
    }

    /**
     * The entity lighting of the game: two lights from above, plus ambient light.
     */
    private static double brightness(double nx, double ny, double nz) {
        double light = Math.max(0.0, nx * LIGHT_0[0] + ny * LIGHT_0[1] + nz * LIGHT_0[2])
                + Math.max(0.0, nx * LIGHT_1[0] + ny * LIGHT_1[1] + nz * LIGHT_1[2]);
        return Math.min(1.0, 0.4 + 0.6 * light);
    }

    private static double[] normalize(double x, double y, double z) {
        double length = Math.sqrt(x * x + y * y + z * z);
        return new double[]{x / length, y / length, z / length};
    }

    private interface Projector {
        double[] apply(double x, double y, double z);
    }

    /**
     * Perspective camera on a sphere around the mob, looking at a point a little above the ground.
     */
    private static final class Camera {
        private final double[] eye;
        private final double[] forward;
        private final double[] right;
        private final double[] up;

        Camera() {
            double[] target = {0.0, 0.6, 0.0};
            this.eye = new double[]{
                    target[0] + CAMERA_DISTANCE * Math.cos(CAMERA_PITCH) * Math.sin(CAMERA_YAW),
                    target[1] + CAMERA_DISTANCE * Math.sin(CAMERA_PITCH),
                    target[2] - CAMERA_DISTANCE * Math.cos(CAMERA_PITCH) * Math.cos(CAMERA_YAW)};
            this.forward = normalize(target[0] - this.eye[0], target[1] - this.eye[1], target[2] - this.eye[2]);
            this.right = normalize(-this.forward[2], 0.0, this.forward[0]);
            this.up = new double[]{
                    this.right[1] * this.forward[2] - this.right[2] * this.forward[1],
                    this.right[2] * this.forward[0] - this.right[0] * this.forward[2],
                    this.right[0] * this.forward[1] - this.right[1] * this.forward[0]};
        }

        /**
         * Screen x and y (down) at a zoom of 1, and the depth.
         */
        double[] project(double x, double y, double z) {
            double dx = x - this.eye[0];
            double dy = y - this.eye[1];
            double dz = z - this.eye[2];
            double depth = dx * this.forward[0] + dy * this.forward[1] + dz * this.forward[2];
            double sx = (dx * this.right[0] + dy * this.right[1] + dz * this.right[2]) / depth;
            double sy = -(dx * this.up[0] + dy * this.up[1] + dz * this.up[2]) / depth;
            return new double[]{sx, sy, depth};
        }

        /**
         * Screen bounds of a shot at a zoom of 1: min x, min y, max x, max y.
         */
        double[] bounds(Shot shot) {
            double[] box = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
            for (Quad quad : shot.quads()) {
                for (Vertex c : quad.corners()) {
                    double[] p = this.project(c.x(), c.y(), c.z());
                    box[0] = Math.min(box[0], p[0]);
                    box[1] = Math.min(box[1], p[1]);
                    box[2] = Math.max(box[2], p[0]);
                    box[3] = Math.max(box[3], p[1]);
                }
            }
            return box;
        }
    }

    /**
     * Receives the vertices the model sends to the game, already moved by the pose of each part, four per face.
     */
    private static final class Collector implements VertexConsumer {
        final List<Quad> quads = new ArrayList<>();
        private final List<double[]> pending = new ArrayList<>();
        private double[] current;

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.current = new double[]{x, y, z, 0.0, 0.0, 0.0, 0.0, 0.0};
            this.pending.add(this.current);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.current[3] = u;
            this.current[4] = v;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.current[5] = x;
            this.current[6] = y;
            this.current[7] = z;
            if (this.pending.size() == 4) {
                var corners = new Vertex[4];
                for (int i = 0; i < 4; i++) {
                    double[] p = this.pending.get(i);
                    corners[i] = new Vertex(p[0], p[1], p[2], p[3], p[4]);
                }
                this.quads.add(new Quad(corners, brightness(this.current[5], this.current[6], this.current[7])));
                this.pending.clear();
            }
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }
    }
}
