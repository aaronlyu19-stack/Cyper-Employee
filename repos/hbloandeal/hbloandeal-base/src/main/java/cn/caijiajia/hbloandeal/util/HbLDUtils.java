package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Array;
import java.util.*;

public class HbLDUtils {

    public static <T> T nvl(T t1, T t2) {
        if (t1 instanceof String)
            return (T) StringUtils.defaultIfEmpty((String) t1, (String) t2);
        else
            return t1 != null ? t1 : t2;
    }


    /**
     * 拼接传入第四步的参数  （临时做法）
     * @param assetBank
     * @param assetProductId
     * @param comUseType
     * @return
     */
    public static String joinAssetBank(String assetBank,String assetProductId,String comUseType){
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(StringUtils.defaultString(assetBank," "))
                .append(",")
                .append(StringUtils.defaultString(assetProductId," "))
                .append(",")
                .append(StringUtils.defaultString(comUseType," "));
        String selectBankToken =  stringBuilder.toString();
        return selectBankToken;
    }

    public static <K, V> V mapGet(K key, Map<K, V> map) {
        if (map == null)
            return null;
        return map.get(key);
    }

    public static boolean contains(Collection col, Object obj) {
        if (col == null)
            return false;
        return col.contains(obj);
    }

    public static boolean containsKey(Map map, Object key) {
        if (map == null)
            return false;
        return map.containsKey(key);
    }

    /**
     * 检查参数不是null，若是null将抛出异常。
     *
     * @param argument     参数。
     * @param argumentName 参数名。
     * @throws IllegalArgumentException 当参数argument为null时抛出。
     */
    public static void notNull(Object argument, String argumentName)
            throws IllegalArgumentException {
        if (argument == null) {
            throw new CjjClientException(ErrorRspCode.REQUEST_ERROR.getCode(), argumentName + "不能为空");
        }
    }


    /**
     * 检查集合类的参数不能为空，如果为空将抛出异常
     *
     * @param argument
     * @param argumentName
     */
    public static void notEmpty(Object argument, String argumentName) {
        if (argument == null) {
            throw new CjjClientException(ErrorRspCode.REQUEST_ERROR.getCode(), argumentName + "不能为空");
        }
        if (argument instanceof Collection && ((Collection) argument).isEmpty()) {
            throw new CjjClientException(ErrorRspCode.REQUEST_ERROR.getCode(), argumentName + "不能为空");
        }

        if (argument instanceof Map && ((Map) argument).isEmpty()) {
            throw new CjjClientException(ErrorRspCode.REQUEST_ERROR.getCode(), argumentName + "不能为空");
        }
        if (argument.getClass().isArray() && Array.getLength(argument) == 0) {
            throw new CjjClientException(ErrorRspCode.REQUEST_ERROR.getCode(), argumentName + "不能为空");
        }
    }

    /**
     * 将数字1转为true，其它均为false
     * @param value
     * @return
     */
    public static boolean transferOneToTrue(Integer value) {
        if (value == null)
            return false;
        return value.intValue() == 1;
    }

    public static <T> List copyList(List<T> list,Class clz) {
        if (CollectionUtils.isEmpty(list)) {
            return new ArrayList();
        }
        return JSON.parseArray(JSON.toJSONString(list), clz);
    }

    /**
     * 是否允许mock
     */
    public static boolean canMock() {
        return false;
//        return Env.sit.equals(Env.getCurrentEnv()) || Env.dev.equals(Env.getCurrentEnv());
    }

    /**
     * 获取三代埋点唯一标识
     * <p>
     *  @return 三代埋点唯一标识
     */
    public static String getTrackId() {
        return StringUtil.isNullOrEmpty(ParameterThreadLocal.getRequestId())
                ? UUID.randomUUID().toString() : ParameterThreadLocal.getRequestId();
    }
}
