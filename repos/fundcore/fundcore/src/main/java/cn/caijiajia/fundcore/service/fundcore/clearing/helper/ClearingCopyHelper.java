package cn.caijiajia.fundcore.service.fundcore.clearing.helper;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.util.StringConvertUtils;
import cn.hutool.core.exceptions.UtilException;
import cn.hutool.core.util.ReflectUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author MJC
 * @create 2021/12/15
 * @desc 二清复制助手，用以查看版本变更
 **/
@Slf4j
public class ClearingCopyHelper {

    /**
     * 根据target的字段，获取对应source中的字段，只将source不为空的值赋值给target
     * @param target
     * @param source
     */
    public static void copy(Object target,Object source) {
        try {
            if (target == null || source == null) {
                return;
            }
            Field[] fields = target.getClass().getDeclaredFields();


            for (Field field : fields) {
                String fieldName = field.getName();

                // 通过反射获取对应字段值 并设置到目标对象target
                setValue(target, source, fieldName);

            }
        } catch (Exception e) {
            log.warn("设置字段值异常,target:{},source:{}", JSON.toJSONString(target), JSON.toJSONString(source), e);
        }
    }

    private static void setValue(Object target, Object source, String fieldName) {
        try {
            Object sourceValue = ReflectUtil.getFieldValue(source, fieldName);
            if (sourceValue == null) {
                return;
            }
            ReflectUtil.invoke(target, new StringBuilder("set").append(StringConvertUtils.firstUpper(fieldName)).toString(), sourceValue);
        } catch (Exception e) {
            log.warn("二清复制异常,{},{}",e,source.getClass(),fieldName);
        }
    }

}
