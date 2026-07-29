package cn.caijiajia.channelcore.utilities.encrptor.des;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;

public class MD5Util {
	private static Logger log = LoggerFactory.getLogger(MD5Util.class);
	
    public static String md5Hex(String text, String charset) throws Exception {
        return DigestUtils.md5Hex(text.getBytes(charset));
    }
    public static String md5Hex(String text){
        String result = StringUtils.EMPTY;
        if (StringUtils.isBlank(text)) return result;
        try {
            result = md5Hex(text, StandardCharsets.UTF_8.name());
        }catch (Exception e){
        	log.error("md5异常" , e);
        }
        return result;
    }
}
