package cn.caijiajia.accountingoperation.excel;

import cn.caijiajia.accountingoperation.util.Checker;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.ArrayUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author yuyizhao
 */

public class ExClassHolder {
    private static final Map<Class<? extends ExData>, ExSheetClass> EX_CLASS_HOLDER = Maps.newConcurrentMap();

    public static void register(Class<? extends ExData> clazz) {
        ExSheet exSheet = getExSheet(clazz);
        List<ExColumnField> exFields = getExFields(clazz);
        ExSheetClass sheetClass = new ExSheetClass();
        sheetClass.setClazz(clazz);
        sheetClass.setSheet(exSheet);
        sheetClass.setColumnFields(exFields);
        EX_CLASS_HOLDER.putIfAbsent(clazz, sheetClass);
    }

    public static ExSheetClass getExSheetClass(Class<? extends ExData> clazz) {
        if(!EX_CLASS_HOLDER.containsKey(clazz)){
            register(clazz);
        }
        return EX_CLASS_HOLDER.get(clazz);
    }

    private static ExSheet getExSheet(Class<? extends ExData> clazz) {
        Checker.checkArgument(clazz.isAnnotationPresent(ExSheet.class), "ExSheet不存在");
        return clazz.getAnnotation(ExSheet.class);
    }

    private static List<ExColumnField> getExFields(Class<? extends ExData> clazz) {
        Field[] fields = clazz.getDeclaredFields();
        if (ArrayUtils.isEmpty(fields)) {
            return Lists.newArrayList();
        }
        return Arrays.stream(fields)
                .filter(field -> field.isAnnotationPresent(ExClolumn.class))
                .map(field -> {
                    field.setAccessible(true);
                    return new ExColumnField(field.getAnnotation(ExClolumn.class), field);
                }).collect(Collectors.toList());

    }
}
