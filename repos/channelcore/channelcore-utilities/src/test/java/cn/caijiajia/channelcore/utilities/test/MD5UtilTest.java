package cn.caijiajia.channelcore.utilities.test;

import cn.caijiajia.channelcore.utilities.encrptor.des.MD5Util;
import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;

@Ignore
public class MD5UtilTest extends PowerMockBaseTest {

    @Test
    public void copyProperties() throws Exception {
        String result = MD5Util.md5Hex("hello");
        System.out.println(result);
    }

    @Test
    public void testMd5Hex() throws Exception {
        // Given
        String text = "Hello, World!";
        String charset = "UTF-8";
        String expectedMd5 = "65a8e27d8879283831b664bd8b7f0ad4";

        // When
        String actualMd5 = MD5Util.md5Hex(text, charset);

        // Then
        assertEquals(expectedMd5, actualMd5);
    }

    @Test
    public void testMd5Hex1() {
        MD5Util md5Util = new MD5Util();
        // Test case 1: empty text
        String result1 = md5Util.md5Hex("");
        Assert.assertEquals(StringUtils.EMPTY, result1);

        // Test case 2: blank text
        String result2 = md5Util.md5Hex("   ");
        Assert.assertEquals(StringUtils.EMPTY, result2);

        // Test case 3: non-empty text
        String result3 = md5Util.md5Hex("Hello World");
        Assert.assertNotEquals(StringUtils.EMPTY, result3);
        Assert.assertEquals("b10a8db164e0754105b7a99be72e3fe5", result3); // Replace with the expected MD5 hash value
    }
}

