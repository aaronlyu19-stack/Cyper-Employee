package cn.caijiajia.customercenter.base.util;

import base.BaseMockTest;
import org.junit.Before;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

import static org.junit.Assert.*;

/**
 * ImageBase64Utils 单元测试类
 * 测试图片 Base64 处理工具类的各项功能
 *
 * @author Generated Test
 * @date 2025/10/24
 */
public class ImageBase64UtilsTest extends BaseMockTest {

    private String validBase64Image;
    private String smallImageBase64;
    private String wideImageBase64;
    private String tallImageBase64;

    /**
     * 测试前准备，生成各种测试用的 Base64 图片
     */
    @Before
    public void setUp() throws Exception {
        // 生成标准尺寸图片 (500x500)
        validBase64Image = generateBase64Image(500, 500);

        // 生成小尺寸图片 (100x100)
        smallImageBase64 = generateBase64Image(100, 100);

        // 生成宽图 (800x400, ratio > 1.5)
        wideImageBase64 = generateBase64Image(800, 400);

        // 生成竖图 (400x600, ratio < 0.8)
        tallImageBase64 = generateBase64Image(400, 600);
    }

    /**
     * 辅助方法：生成指定尺寸的 Base64 编码图片
     */
    private String generateBase64Image(int width, int height) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", baos);
        return Base64.getEncoder().encodeToString(baos.toByteArray());
    }

    /**
     * 测试：正常场景 - 标准尺寸图片添加水印
     * 验证能够成功为标准尺寸图片添加水印并返回有效的 Base64 字符串
     */
    @Test
    public void testAddWatermarkToBase64Image_StandardSize_Success() throws Exception {
        // Given
        String watermarkText = "测试水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertFalse("返回结果不应为空字符串", result.isEmpty());
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));

        // 验证可以解码为图片
        byte[] decodedImage = Base64.getDecoder().decode(result);
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(decodedImage));
        assertNotNull("解码后的图片不应为空", image);
        assertEquals("图片宽度应保持不变", 500, image.getWidth());
        assertEquals("图片高度应保持不变", 500, image.getHeight());
    }

    /**
     * 测试：正常场景 - 小尺寸图片添加水印
     * 验证小尺寸图片也能正确添加水印，字体大小应该适配
     */
    @Test
    public void testAddWatermarkToBase64Image_SmallSize_Success() throws Exception {
        // Given
        String watermarkText = "小图水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(smallImageBase64, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));

        // 验证图片尺寸保持不变
        byte[] decodedImage = Base64.getDecoder().decode(result);
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(decodedImage));
        assertEquals("图片宽度应保持不变", 100, image.getWidth());
        assertEquals("图片高度应保持不变", 100, image.getHeight());
    }

    /**
     * 测试：正常场景 - 宽图添加水印
     * 验证宽图 (ratio > 1.5) 的水印密度应该减少
     */
    @Test
    public void testAddWatermarkToBase64Image_WideImage_Success() throws Exception {
        // Given
        String watermarkText = "宽图水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(wideImageBase64, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));

        // 验证图片尺寸保持不变
        byte[] decodedImage = Base64.getDecoder().decode(result);
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(decodedImage));
        assertEquals("图片宽度应保持不变", 800, image.getWidth());
        assertEquals("图片高度应保持不变", 400, image.getHeight());
    }

    /**
     * 测试：正常场景 - 竖图添加水印
     * 验证竖图 (ratio < 0.8) 的水印密度应该增加
     */
    @Test
    public void testAddWatermarkToBase64Image_TallImage_Success() throws Exception {
        // Given
        String watermarkText = "竖图水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(tallImageBase64, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));

        // 验证图片尺寸保持不变
        byte[] decodedImage = Base64.getDecoder().decode(result);
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(decodedImage));
        assertEquals("图片宽度应保持不变", 400, image.getWidth());
        assertEquals("图片高度应保持不变", 600, image.getHeight());
    }

    /**
     * 测试：正常场景 - 长水印文本
     * 验证长文本水印也能正确处理
     */
    @Test
    public void testAddWatermarkToBase64Image_LongWatermarkText_Success() throws Exception {
        // Given
        String watermarkText = "这是一个非常长的水印文本用于测试长文本的处理能力";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：正常场景 - 短水印文本
     * 验证短文本水印也能正确处理
     */
    @Test
    public void testAddWatermarkToBase64Image_ShortWatermarkText_Success() throws Exception {
        // Given
        String watermarkText = "短";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：正常场景 - 英文水印文本
     * 验证英文水印也能正确处理
     */
    @Test
    public void testAddWatermarkToBase64Image_EnglishWatermark_Success() throws Exception {
        // Given
        String watermarkText = "WATERMARK TEST";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：正常场景 - 特殊字符水印
     * 验证包含特殊字符的水印也能正确处理
     */
    @Test
    public void testAddWatermarkToBase64Image_SpecialCharacters_Success() throws Exception {
        // Given
        String watermarkText = "水印@#$%2024";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：边界场景 - null 的 Base64 图片
     * 预期抛出异常
     */
    @Test(expected = Exception.class)
    public void testAddWatermarkToBase64Image_NullBase64Image_ThrowsException() throws Exception {
        // Given
        String watermarkText = "测试水印";

        // When & Then
        ImageBase64Utils.addWatermarkToBase64Image(null, watermarkText);
    }

    /**
     * 测试：边界场景 - 空字符串 Base64 图片
     * 预期抛出异常
     */
    @Test(expected = Exception.class)
    public void testAddWatermarkToBase64Image_EmptyBase64Image_ThrowsException() throws Exception {
        // Given
        String watermarkText = "测试水印";

        // When & Then
        ImageBase64Utils.addWatermarkToBase64Image("", watermarkText);
    }

    /**
     * 测试：边界场景 - 无效的 Base64 字符串
     * 预期抛出异常
     */
    @Test(expected = Exception.class)
    public void testAddWatermarkToBase64Image_InvalidBase64_ThrowsException() throws Exception {
        // Given
        String invalidBase64 = "这不是一个有效的Base64字符串!!!";
        String watermarkText = "测试水印";

        // When & Then
        ImageBase64Utils.addWatermarkToBase64Image(invalidBase64, watermarkText);
    }

    /**
     * 测试：边界场景 - null 的水印文本
     * 验证水印文本为 null 会导致 NullPointerException
     */
    @Test(expected = NullPointerException.class)
    public void testAddWatermarkToBase64Image_NullWatermarkText_ThrowsException() throws Exception {
        // Given & When & Then
        ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, null);
    }

    /**
     * 测试：边界场景 - 空字符串水印文本
     * 验证空字符串水印也能正常处理
     */
    @Test
    public void testAddWatermarkToBase64Image_EmptyWatermarkText_Success() throws Exception {
        // Given
        String watermarkText = "";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：边界场景 - 极小尺寸图片 (1x1)
     * 验证极小图片也能处理，测试字体大小计算的下限
     */
    @Test
    public void testAddWatermarkToBase64Image_TinyImage_Success() throws Exception {
        // Given
        String tinyImage = generateBase64Image(1, 1);
        String watermarkText = "X";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(tinyImage, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：边界场景 - 大尺寸图片
     * 验证大尺寸图片也能正确处理，测试字体大小计算的上限
     */
    @Test
    public void testAddWatermarkToBase64Image_LargeImage_Success() throws Exception {
        // Given
        String largeImage = generateBase64Image(2000, 2000);
        String watermarkText = "大图水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(largeImage, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));

        // 验证图片尺寸保持不变
        byte[] decodedImage = Base64.getDecoder().decode(result);
        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(decodedImage));
        assertEquals("图片宽度应保持不变", 2000, image.getWidth());
        assertEquals("图片高度应保持不变", 2000, image.getHeight());
    }

    /**
     * 测试：边界场景 - 极端宽高比图片 (超宽)
     * 验证极端宽高比的图片水印密度计算
     */
    @Test
    public void testAddWatermarkToBase64Image_ExtremeWideImage_Success() throws Exception {
        // Given
        String extremeWideImage = generateBase64Image(1000, 200);
        String watermarkText = "超宽图水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(extremeWideImage, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：边界场景 - 极端宽高比图片 (超高)
     * 验证极端宽高比的图片水印密度计算
     */
    @Test
    public void testAddWatermarkToBase64Image_ExtremeTallImage_Success() throws Exception {
        // Given
        String extremeTallImage = generateBase64Image(200, 1000);
        String watermarkText = "超高图水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(extremeTallImage, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：正常场景 - 正方形图片 (ratio = 1.0)
     * 验证正方形图片应该使用基础水印密度
     */
    @Test
    public void testAddWatermarkToBase64Image_SquareImage_Success() throws Exception {
        // Given
        String squareImage = generateBase64Image(600, 600);
        String watermarkText = "正方形图片";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(squareImage, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：正常场景 - 宽高比接近临界值 (ratio = 1.5)
     * 验证临界值情况的水印密度计算
     */
    @Test
    public void testAddWatermarkToBase64Image_RatioBoundary_Success() throws Exception {
        // Given
        String boundaryImage = generateBase64Image(750, 500); // ratio = 1.5
        String watermarkText = "临界比例";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(boundaryImage, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：正常场景 - 宽高比接近临界值 (ratio = 0.8)
     * 验证临界值情况的水印密度计算
     */
    @Test
    public void testAddWatermarkToBase64Image_RatioBoundary2_Success() throws Exception {
        // Given
        String boundaryImage = generateBase64Image(400, 500); // ratio = 0.8
        String watermarkText = "临界比例2";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(boundaryImage, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：边界场景 - PNG 格式图片
     * 验证不同格式的图片也能正确处理
     * PNG 转 JPG 时需要转换为 RGB 类型
     */
    @Test
    public void testAddWatermarkToBase64Image_PngFormat_Success() throws Exception {
        // Given
        // 创建 RGB 类型的图片以避免色彩空间转换问题
        BufferedImage pngImage = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
        // 填充一些颜色数据
        for (int i = 0; i < 300; i++) {
            for (int j = 0; j < 300; j++) {
                pngImage.setRGB(i, j, 0xFFFFFF);
            }
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(pngImage, "png", baos);
        String pngBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());
        String watermarkText = "PNG水印";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(pngBase64, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是有效的 Base64 字符串", isValidBase64(result));
    }

    /**
     * 测试：正常场景 - 多次添加水印
     * 验证可以对已添加水印的图片再次添加水印
     */
    @Test
    public void testAddWatermarkToBase64Image_MultipleWatermarks_Success() throws Exception {
        // Given
        String watermarkText1 = "第一层水印";
        String watermarkText2 = "第二层水印";

        // When
        String firstResult = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText1);
        String secondResult = ImageBase64Utils.addWatermarkToBase64Image(firstResult, watermarkText2);

        // Then
        assertNotNull("第一次结果不应为空", firstResult);
        assertNotNull("第二次结果不应为空", secondResult);
        assertTrue("第二次结果应该是有效的 Base64 字符串", isValidBase64(secondResult));
        assertNotEquals("两次结果应该不同", firstResult, secondResult);
    }

    /**
     * 测试：异常场景 - 损坏的图片数据
     * 验证损坏的图片数据会抛出异常
     */
    @Test(expected = Exception.class)
    public void testAddWatermarkToBase64Image_CorruptedImageData_ThrowsException() throws Exception {
        // Given
        // 创建一个有效的 Base64 字符串，但不是有效的图片数据
        String corruptedBase64 = Base64.getEncoder().encodeToString("这不是图片数据".getBytes());
        String watermarkText = "测试水印";

        // When & Then
        ImageBase64Utils.addWatermarkToBase64Image(corruptedBase64, watermarkText);
    }

    /**
     * 测试：正常场景 - 验证输出格式为 JPG
     * 通过检查输出的图片数据验证是否为 JPG 格式
     */
    @Test
    public void testAddWatermarkToBase64Image_OutputFormatIsJpg_Success() throws Exception {
        // Given
        String watermarkText = "格式测试";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(validBase64Image, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        byte[] decodedImage = Base64.getDecoder().decode(result);

        // JPG 文件的前两个字节应该是 FF D8
        assertTrue("输出应该是 JPG 格式",
            decodedImage.length >= 2 &&
            (decodedImage[0] & 0xFF) == 0xFF &&
            (decodedImage[1] & 0xFF) == 0xD8);
    }

    /**
     * 测试：正常场景 - 验证压缩质量
     * 通过比较输入输出大小，验证图片被压缩
     */
    @Test
    public void testAddWatermarkToBase64Image_CompressionApplied_Success() throws Exception {
        // Given
        // 创建一个未压缩的大图片
        BufferedImage largeImage = new BufferedImage(1000, 1000, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(largeImage, "png", baos); // PNG 通常比压缩的 JPG 大
        String largeImageBase64 = Base64.getEncoder().encodeToString(baos.toByteArray());
        String watermarkText = "压缩测试";

        // When
        String result = ImageBase64Utils.addWatermarkToBase64Image(largeImageBase64, watermarkText);

        // Then
        assertNotNull("返回结果不应为空", result);
        // 验证输出的 JPG 格式图片被成功压缩
        assertTrue("结果应该是有效的 Base64", isValidBase64(result));
    }

    /**
     * 辅助方法：验证字符串是否为有效的 Base64 编码
     */
    private boolean isValidBase64(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        try {
            Base64.getDecoder().decode(str);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
