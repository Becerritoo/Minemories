import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/** 使用最近邻插值把物品纹理缩放为 32×32 的透明通道 PNG。 */
public final class TextureResizer {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException("Uso: TextureResizer <entrada> <salida>");
        }
        BufferedImage source = ImageIO.read(new File(args[0]));
        BufferedImage target = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = target.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_OFF);
            graphics.drawImage(source, 0, 0, 32, 32, null);
        } finally {
            graphics.dispose();
        }
        File output = new File(args[1]);
        File parent = output.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IllegalStateException("No se pudo crear " + parent);
        }
        ImageIO.write(target, "png", output);
    }
}
