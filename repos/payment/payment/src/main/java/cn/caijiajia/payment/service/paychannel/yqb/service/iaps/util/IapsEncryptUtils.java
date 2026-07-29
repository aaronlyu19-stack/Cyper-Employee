package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.yqb.bo.YqbBaseConfig;
import cn.caijiajia.payment.service.paychannel.yqb.constant.YqbConstant;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.util.encrypt.StringEncrypt;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;

import java.beans.BeanInfo;
import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.TreeMap;

/**
 * @author liMingLiang
 * @date 2019-01-11
 */
@Slf4j
public class IapsEncryptUtils {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private IapsEncryptUtils() {
    }

    public static Map<String, String> createFormMap(Object req, boolean withEmptyValue) {
        Map<String, String> map;
        try {
            map = convertBean(req, withEmptyValue);
        } catch (Exception e) {
            PAY_LOG.error(e, "平安壹钱包表单创建出错：实体类转Map出错");
            throw new CjjServerException(e);
        }
        return map;
    }

    /**
     * 创建请求文本
     */
    public static String createRequestText(Object req, boolean withEmptyValue) {
        Map<String, String> map = createFormMap(req, withEmptyValue);
        return mapToFormStr(map);
    }

    /**
     * 创建签名
     *
     * @param bean
     * @return
     */
    public static String createSignature(Object bean, YqbBaseConfig yqbConfig) {
        Map<String, String> map = createFormMap(bean, false);
        return createSignature(map, yqbConfig);
    }

    public static String createSignature(Map<String, String> map, YqbBaseConfig yqbConfig) {
        String formStr = mapToFormStr(map);
        String raw = formStr + yqbConfig.getSignMerchantKey();
        try {
            return StringEncrypt.encryptPwd(raw, YqbConstant.IAPS_HASH_FUNC, "UTF-8", null);
        } catch (UnsupportedEncodingException e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.YQB_CAPS_SIGNITURE_CREATE_ERROR, raw);
        }
    }

    private static String mapToFormStr(Map<String, String> map) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            builder.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        return builder.substring(0, builder.length() - 1);
    }

    /**
     * 实体类转Map共通方法 (Bean2Map)
     *
     * @param bean 实体类
     * @return Map
     */
    private static Map<String, String> convertBean(Object bean, boolean withEmptyValue) throws IntrospectionException, InvocationTargetException, IllegalAccessException {
        if (bean instanceof Map) {
            return (Map<String, String>) bean;
        }
        Class type = bean.getClass();
        TreeMap<String, String> map = Maps.newTreeMap();
        BeanInfo beanInfo = Introspector.getBeanInfo(type);
        PropertyDescriptor[] propertyDescriptors = beanInfo.getPropertyDescriptors();
        for (PropertyDescriptor descriptor : propertyDescriptors) {
            String propertyName = descriptor.getName();
            if (!"class".equals(propertyName)) {
                Method readMethod = descriptor.getReadMethod();
                Object result = readMethod.invoke(bean);
                if (result != null) {
                    map.put(propertyName, result.toString());
                } else if (withEmptyValue) {
                    map.put(propertyName, "");
                }
            }
        }
        return map;
    }
}
