package cn.sunline.cls.base.facility.util;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import cn.sunline.yer.dictionary.api.pp.FieldMapping;


@Component
public class ReflectUtils {
	
	/**
	 * copy orig的不为null的同名属性
	 * 覆盖dest同名属性
	 * @param orig
	 * @param dest
	 */
	public void copyPropsNotNull(Object orig,Object dest) throws Exception{
		//遍历orig
		Field[] origFields = orig.getClass().getDeclaredFields();
		Map<String, Object> origMap = new HashMap<String, Object>();
		for (Field field : origFields) {
			field.setAccessible(true);
			//静态属性过滤
			if ((field.getModifiers() & Modifier.STATIC) > 0){
				continue;
			}
			if (field.get(orig) == null) {
				//为null的属性过滤
				continue;
			}
			// 有FieldMapping的将正值改为负值，将负值改为正值
			if (field.getAnnotation(FieldMapping.class) != null) {
				Object value = field.get(orig);
				if (value instanceof BigDecimal) {
					BigDecimal decimalValue = (BigDecimal) value;
					origMap.put(field.getName(), decimalValue.negate());
				}
			}else {
				origMap.put(field.getName(), field.get(orig));
			}
		}
		//遍历dest
		Field[] destFields = dest.getClass().getDeclaredFields();
		for (Field field : destFields) {
			if (origMap.containsKey(field.getName())) {
				field.setAccessible(true);
				field.set(dest, origMap.get(field.getName()));
			}
		}
	}
}
