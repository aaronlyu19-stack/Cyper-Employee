package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.alibaba.fastjson.util.IOUtils;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Base64;

/**
 * <pre>
 * 流相关工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/10
 */
@Slf4j
public class IoUtil {

    /**
     * 将inputstream转为Base64
     *
     * @param is 输入流
     * @return Base64
     */
    public static String inputStream2Base64(InputStream is) {
        byte[] data;
        try {
            ByteArrayOutputStream swapStream = new ByteArrayOutputStream();
            byte[] buff = new byte[100];
            int rc;
            while ((rc = is.read(buff, 0, 100)) > 0) {
                swapStream.write(buff, 0, rc);
            }
            data = swapStream.toByteArray();
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "文件流转换异常", e);
        } finally {
            try {
                IOUtils.close(is);
            } catch (Exception e) {
                log.error("Base64Utils inputStream2Base64 输入流关闭异常 error", e);
            }
        }
        return Base64.getEncoder().encodeToString(data);
    }

    /**
     * base64转inputStream
     *
     * @param base64string Base64
     * @return InputStream
     */
    public static InputStream base2InputStream(String base64string) {
        ByteArrayInputStream stream = null;
        try {
            Base64.Decoder decoder = Base64.getDecoder();
            byte[] bytes1 = decoder.decode(base64string);
            stream = new ByteArrayInputStream(bytes1);
        } catch (Exception e) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR.getCode(), "文件流转换异常", e);
        }
        return stream;
    }
}

