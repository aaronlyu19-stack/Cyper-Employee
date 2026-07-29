package cn.caijiajia.payment.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Created by qmac on 17/4/7.
 * 签名工具类
 */
@Component
@Slf4j
public class SignUtil {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static String env;

    public static boolean checkSign(String data, String signKey) {
        JSONObject jsonObject = XmlUtils.convertToJsonObject(data).getJSONObject("xml");
        if (jsonObject == null) {
            PAY_LOG.warn(null, LogPayLoad.of("json字符串未能成功解析，无xml节点", data));
            return false;
        }
        Object signObj = jsonObject.remove("sign");
        if (signObj == null) {
            PAY_LOG.warn(null, LogPayLoad.of("json字符串未能成功解析，无sign节点", data));
            return false;
        }
        String rawSign = signObj.toString();
        String preSignStr = calcPreSignStr(jsonObject, signKey);
        PAY_LOG.info(LogPayLoad.of("原始签名字符串", preSignStr));
        String resultSign = DigestUtils.md5Hex(preSignStr).toUpperCase();
        PAY_LOG.info(LogPayLoad.of("生成签名字符串", "raw: " + rawSign + " ,calc: " + resultSign));
        return StringUtils.equals(rawSign, resultSign);
    }

    private static String calcPreSignStr(JSONObject data, String signKey) {
        TreeMap<String, String> treeMap = Maps.newTreeMap();
        data.forEach((key, value) -> {
            if (value == null || StringUtils.isBlank(value.toString())) {
                return;
            }
            treeMap.put(key, value.toString());
        });
        StringBuilder builder = new StringBuilder();
        treeMap.forEach((key, value) -> {
            builder.append(key).append("=").append(value).append("&");
        });
        builder.append("key=").append(signKey);
        return builder.toString();
    }

    public static <T> String getWeChatSign(T data, String key){
        try {
            String tempStr = buildSignatureStr(data) + "&key=" + key;
            log.info("raw sign string is {}", tempStr);
            String signStr =  MD5.md5Common(tempStr, null).toUpperCase();
            log.info("sign string is {}" , signStr);
            return signStr;
        }catch (Exception e){
            log.error("get wechat sign error",e);
            throw new CjjClientException(ErrorResponseConstants.BUILD_SIGN_ERROR_CODE, ErrorResponseConstants.BUILD_SIGN_ERROR_MSG);
        }
    }


    public static <T> String buildSignatureStr(T data){
        try {
            Class clz = data.getClass();
            List<Field> fieldList = Lists.newArrayList(clz.getDeclaredFields());

            if (!StringUtils.isBlank(SignUtil.env)
                    && "sit".equals(SignUtil.env)) {
                log.info("SignUtil buildSignatureStr env={}", env);
                if (!CollectionUtils.isEmpty(fieldList)) {
                    fieldList = fieldList.stream()
                            .filter(field -> !field.isSynthetic())
                            .collect(Collectors.toList());
                }
            }

            Collections.sort(fieldList, new Comparator<Field>() {
                @Override
                public int compare(Field o1, Field o2) {
                    XStreamAlias annotation1 = o1.getAnnotation(XStreamAlias.class);
                    XStreamAlias annotation2 = o2.getAnnotation(XStreamAlias.class);

                    return annotation1.value().compareTo(annotation2.value());
                }
            });
            List<String> fieldNameValues = Lists.newArrayList();
            for (Field field : fieldList) {
                field.setAccessible(true);
                if(field.getName().equals("sign")){
                    continue;
                }
                if (field.get(data) != null && StringUtils.isNotEmpty(String.valueOf(field.get(data)))) {
                    XStreamAlias annotation = field.getAnnotation(XStreamAlias.class);
                    fieldNameValues.add(annotation.value() + "=" + String.valueOf(field.get(data)));
                }
            }
            return Joiner.on("&").join(fieldNameValues);
        } catch (Exception e){
            log.warn("SignUtil buildSignatureStr data={}", JSONObject.toJSONString(data), e);
            throw new CjjClientException(ErrorResponseConstants.BUILD_SIGN_ERROR_CODE, ErrorResponseConstants.BUILD_SIGN_ERROR_MSG);
        }
    }

    /**
     * 计算文件摘要MD5
     * @param is 文件流
     * @return MD5值
     */
    public static String generateMD5(InputStream is) {
        MessageDigest md5 = null;
        try {
            md5 = MessageDigest.getInstance("md5");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("计算文件md5摘要", e);
        }
        DigestInputStream dis = new DigestInputStream(new BufferedInputStream(is), md5);
        try {
            while (dis.read() != -1) {
                ;
            }
            dis.close();
        } catch (IOException e) {
            throw new RuntimeException("计算文件sha256摘要", e);
        }
        return org.apache.commons.codec.binary.Hex.encodeHexString(md5.digest());
    }



    @Value("${spring.profiles.active}")
    public void setEnv(String env) {
        SignUtil.env = env;
    }
}
