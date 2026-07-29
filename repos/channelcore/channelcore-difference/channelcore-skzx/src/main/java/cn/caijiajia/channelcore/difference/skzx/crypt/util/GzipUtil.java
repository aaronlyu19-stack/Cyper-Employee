package cn.caijiajia.channelcore.difference.skzx.crypt.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * gzip压缩工具类
 *
 * @author wangtaotao
 */
public class GzipUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(GzipUtil.class);

    public static String DEFAULT_ENCODE = "UTF-8";

    public static byte[] zip(String str) throws IOException {
        return zip(str, DEFAULT_ENCODE);
    }

    public static byte[] zip(String str, String encode) throws IOException {
        return zip(str.getBytes(encode));
    }

    public static byte[] zip(byte[] bytes) throws IOException {
        return zip(bytes, 0, bytes.length);
    }

    public static byte[] zip(byte[] bytes, int offset, int length) throws IOException {
        ByteArrayOutputStream byteOutputStream = new ByteArrayOutputStream();
        GZIPOutputStream gzipStream = null;
        try {
            gzipStream = new GZIPOutputStream(byteOutputStream);
            gzipStream.write(bytes, offset, length);
        } finally {
            if (gzipStream != null) {
                try {
                    gzipStream.close();
                } catch (Exception e) {
                    LOGGER.warn("gzipStream close error", e);
                }
            }
        }
        return byteOutputStream.toByteArray();
    }

    public static byte[] unzip(byte[] bytes) throws IOException {
        ByteArrayInputStream byteInputStream = new ByteArrayInputStream(bytes);
        GZIPInputStream gzipInputStream = new GZIPInputStream(byteInputStream);
        ByteArrayOutputStream byteOutputStream = new ByteArrayOutputStream();
        IOUtil.copy(gzipInputStream, byteOutputStream);
        return byteOutputStream.toByteArray();
    }

    public static String unzipToStr(byte[] bytes, String encode) throws IOException {
        byte[] response = unzip(bytes);
        return new String(response, encode);
    }

    public static String unzipToStr(byte[] bytes) throws IOException {
        byte[] response = unzip(bytes);
        return new String(response, DEFAULT_ENCODE);
    }
}
