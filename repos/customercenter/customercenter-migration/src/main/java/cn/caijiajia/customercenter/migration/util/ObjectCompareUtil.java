package cn.caijiajia.customercenter.migration.util;

import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.po.CustomerEducationInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerTotalInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.math3.util.Pair;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Objects;
import java.util.Set;

/**
 * 对象比较工具类
 *
 * @author 付晓飞
 * @date 2024/8/30 上午10:48
 */
@Slf4j
public class ObjectCompareUtil {

    /**
     * 比较两个对象是否相等
     *
     * @param obj1  对象1
     * @param obj2  对象2
     * @return  对比结果
     */
    public static String fieldsEquals(Object obj1, Object obj2) {
        return fieldsEquals(obj1, obj2, null);
    }

    /**
     * 比较两个对象是否相等
     *
     * @param obj1  对象1
     * @param obj2  对象2
     * @param excludeFields  排除的字段
     * @return  对比结果
     */
    public static String fieldsEquals(Object obj1, Object obj2, Set<String> excludeFields) {
        if (obj1 == obj2) {
            return null;
        }
        if (obj2 == null) {
            return "对象2为空";
        }
        if (obj1 == null) {
            return "对象1为空";
        }
        Class<?> clazz = obj1.getClass();
        if (!clazz.equals(obj2.getClass())) {
            return "对象类不一致";
        }

        Field[] fields = clazz.getDeclaredFields();
        boolean excludeFieldFlag = CollectionUtils.isNotEmpty(excludeFields);
        StringBuilder result = new StringBuilder();
        for (Field field : fields) {
            if (excludeFieldFlag && excludeFields.contains(field.getName())) {
                continue;
            }
            if (field.isAnnotationPresent(Deprecated.class)) {
                continue;
            }
            field.setAccessible(true); // 使得私有字段也可以访问
            Object value1;
            Object value2;
            try {
                value1 = field.get(obj1);
                value2 = field.get(obj2);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (value1 instanceof CharSequence) {
                if (StringUtils.isBlank((CharSequence) value1) != StringUtils.isBlank((CharSequence) value2)) {
                    result.append(field.getName());
                    result.append(",");
                } else if (StringUtils.isNotBlank((CharSequence) value1)) {
                    if (!Objects.equals(value1, value2)) {
                        result.append(field.getName());
                        result.append(",");
                    }
                }
            } else if (value1 instanceof Date) {
                if (((Date) value1).compareTo((Date) value2) != 0) {
                    result.append(field.getName());
                    result.append(",");
                }
            }  else {
                if (!Objects.equals(value1, value2)) {
                    result.append(field.getName());
                    result.append(",");
                }
            }
        }
        return result.toString();
    }

    /**
     * 比较两个对象是否相等
     *
     * @param obj1  对象1
     * @param obj2  对象2
     * @return  对比结果
     */
    public static Pair<CustomerTotalInfo, CustomerTotalInfo> objectDiff(CustomerTotalInfo obj1, CustomerTotalInfo obj2) {
        CustomerTotalInfo diff1 = new CustomerTotalInfo();
        CustomerTotalInfo diff2 = new CustomerTotalInfo();
        if (obj1 == obj2) {
            return new Pair<>(diff1, diff2);
        }
        if (obj2 == null) {
            diff1 = obj1;
            return new Pair<>(diff1, diff2);
        }
        if (obj1 == null) {
            diff2 = obj2;
            return new Pair<>(diff1, diff2);
        }
        Pair<CustomerMainInfo, CustomerMainInfo> mainDiff = objectDiff(obj1.getCustomerMainInfo(), obj2.getCustomerMainInfo(), CustomerMainInfo.class);
        if (mainDiff != null) {
            diff1.setCustomerMainInfo(mainDiff.getKey());
            diff2.setCustomerMainInfo(mainDiff.getValue());
        }
        Pair<CustomerChannelInfo, CustomerChannelInfo> channelDiff = objectDiff(obj1.getCustomerChannelInfo(), obj2.getCustomerChannelInfo(), CustomerChannelInfo.class);
        if (channelDiff != null) {
            diff1.setCustomerChannelInfo(channelDiff.getKey());
            diff2.setCustomerChannelInfo(channelDiff.getValue());
        }
        Pair<CustomerEducationInfo, CustomerEducationInfo> educationDiff = objectDiff(obj1.getCustomerEducationInfo(), obj2.getCustomerEducationInfo(), CustomerEducationInfo.class);
        if (educationDiff != null) {
            diff1.setCustomerEducationInfo(educationDiff.getKey());
            diff2.setCustomerEducationInfo(educationDiff.getValue());
        }
        return new Pair<>(diff1, diff2);
    }

    private static <T> Pair<T, T> objectDiff(T obj1, T obj2, Class<T> cls) {
        if (obj1 == obj2) {
            return null;
        }
        if (obj2 == null) {
            return new Pair<>(obj1, null);
        }
        if (obj1 == null) {
            return new Pair<>(null, obj2);
        }
        Field[] fields = cls.getDeclaredFields();
        for (Field field : fields) {
            // 使得私有字段也可以访问
            field.setAccessible(true);
            Object value1;
            Object value2;
            try {
                value1 = field.get(obj1);
                value2 = field.get(obj2);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (Objects.equals(value1, value2)) {
                try {
                    field.set(obj1, null);
                    field.set(obj2, null);
                } catch (IllegalAccessException e) {
                    log.warn("数据类型:{}，设置字段为null失败", obj1.getClass().getName(), e);
                }
            }
        }
        return new Pair<>(obj1, obj2);
    }

}
