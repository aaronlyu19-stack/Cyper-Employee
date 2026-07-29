package cn.caijiajia.customercenter.base.util;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

/**
 * description
 *
 * @author 张能华
 * @date 2025/3/31 16:09
 */
public class ImageBase64Utils {


    private static final float DEFAULT_QUALITY = 0.7f;
    private static final double CENTRAL_RATIO = 0.65;  // 中心区域占比
    private static final double OFFSET_FACTOR = 0.25;  // 中线偏移系数

    /**
     * 给图片添加水印
     *
     * @param base64Image   base64Image
     * @param watermarkText watermarkText
     * @return 返回值
     */
    public static String addWatermarkToBase64Image(String base64Image, String watermarkText) throws Exception {
        byte[] imageData = Base64.getDecoder().decode(base64Image);
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));

        int width = image.getWidth();
        int height = image.getHeight();

        // 创建图形上下文
        Graphics2D g = image.createGraphics();
        try {
            configureGraphics(g, width, height);
            drawDiagonalWatermarks(g, width, height, watermarkText);
        } finally {
            g.dispose();
        }

        return encodeToBase64(image);
    }

    private static void configureGraphics(Graphics2D g, int width, int height) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Font font = new Font("Arial", Font.BOLD, calculateFontSize(width, height));
        g.setFont(font);
        g.setColor(new Color(128, 128, 128, 128));
    }

    private static int calculateFontSize(int width, int height) {
        int minSize = 18;
        int maxSize = 56;
        int baseSize = (int) (Math.min(width, height) * 0.05);
        return Math.min(maxSize, Math.max(minSize, baseSize));
    }

    private static void drawDiagonalWatermarks(Graphics2D g, int width, int height, String text) {
        // 动态计算中心路径
        double[] pathParams = calculateCentralPath(width, height);
        double startX = pathParams[0], startY = pathParams[1];
        double endX = pathParams[2], endY = pathParams[3];

        int watermarkCount = calculateWatermarkDensity(width, height);

        // 沿路径绘制水印
        for (int i = 0; i < watermarkCount; i++) {
            double ratio = (double) i / (watermarkCount - 1);
            Point2D.Double pos = calculatePosition(startX, startY, endX, endY, ratio);
            applyRotation(g, pos.x, pos.y);
            drawWatermarkText(g, text, pos.x, pos.y);
        }
    }

    private static double[] calculateCentralPath(int width, int height) {
        // 计算对角线参数
        double diagonalLength = Math.sqrt(width*width + height*height);
        double effectiveLength = diagonalLength * CENTRAL_RATIO;

        // 中心点偏移
        double centerX = width / 2.0;
        double centerY = height / 2.0;
        double offsetX = effectiveLength * (width / diagonalLength) / 2;
        double offsetY = effectiveLength * (height / diagonalLength) / 2;

        return new double[] {
                centerX + offsetX, centerY - offsetY,  // 起点
                centerX - offsetX, centerY + offsetY   // 终点
        };
    }

    private static int calculateWatermarkDensity(int width, int height) {
        int baseCount = 8;
        double ratio = (double) width / height;
        if (ratio > 1.5) return baseCount - 1;  // 宽图减少数量
        if (ratio < 0.8) return baseCount + 1;  // 竖图增加数量
        return baseCount;
    }

    private static Point2D.Double calculatePosition(double sx, double sy, double ex, double ey, double ratio) {
        // 基础线性插值
        double x = sx + (ex - sx) * ratio;
        double y = sy + (ey - sy) * ratio;

        // 向中心点偏移
        double centerX = (sx + ex) / 2;
        double centerY = (sy + ey) / 2;
        x += (centerX - x) * OFFSET_FACTOR;
        y += (centerY - y) * OFFSET_FACTOR;

        return new Point2D.Double(x, y);
    }

    private static void applyRotation(Graphics2D g, double x, double y) {
        AffineTransform tx = new AffineTransform();
        tx.translate(x, y);
        tx.rotate(Math.toRadians(45));
        tx.translate(-x, -y);
        g.setTransform(tx);
    }

    private static void drawWatermarkText(Graphics2D g, String text, double x, double y) {
        FontMetrics fm = g.getFontMetrics();
        float textWidth = fm.stringWidth(text);
        float textHeight = fm.getHeight();

        // 精确文本定位
        float drawX = (float) x - textWidth * 0.5f;
        float drawY = (float) y + textHeight * 0.3f;
        g.drawString(text, drawX, drawY);
    }

    private static String encodeToBase64(BufferedImage image) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();

        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(DEFAULT_QUALITY);

        writer.setOutput(ImageIO.createImageOutputStream(baos));
        writer.write(null, new IIOImage(image, null, null), param);
        writer.dispose();

        return Base64.getEncoder().encodeToString(baos.toByteArray());
    }

}
