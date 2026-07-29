package cn.sunline.cls.param.facility;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


import cn.sunline.common.StringUtils;

public class JudgeUtil {

	private static Set<String> sets = new HashSet<String>();

	private  static JudgeUtil instance = new JudgeUtil();

	private  Set<String> judgeObjecr(Object oneobj, Object twoobj)
			throws IllegalArgumentException, IllegalAccessException {
		if (null != oneobj && null != twoobj) {
			Class<?> oneClazz = oneobj.getClass();
			Field[] oneFields = oneClazz.getDeclaredFields();
			for (Field field : oneFields) {
				field.setAccessible(true);
				if ("serialVersionUID".equals(field.getName())) {
					continue;
				}
				Class<?> fieldType = field.getType();
				Class<?> twoClazz = twoobj.getClass();
				Field[] twoFields = twoClazz.getDeclaredFields();
				int num = 0;
				for (Field field2 : twoFields) {
					field2.setAccessible(true);
					if ("serialVersionUID".equals(field2.getName())) {
						continue;
					}
					if (null != field2) {
						if (field.getName().equals(field2.getName())) {
							if (null != field) {
								if (fieldType == String.class) {
									String str1 = (String) field.get(oneobj);
									String str2 = (String) field2.get(twoobj);
									if (StringUtils.isNotBlank(str1) && StringUtils.isNotBlank(str2)) {
										String trim1 = str1.trim();
										String trim2 = str2.trim();
										if (!trim1.equals(trim2)) {
											sets.add(field.getName());
										}
									} else {
										if (StringUtils.isNotBlank(str1) || StringUtils.isNotBlank(str2)) {
											sets.add(field.getName());
										}
									}
								} else if (fieldType == Integer.class) {
									Integer int1 = (Integer) field.get(oneobj);
									Integer int2 = (Integer) field2.get(twoobj);
									if (null != int1 && null != int2) {
										if (!int1.equals(int2)) {
											sets.add(field.getName());
										}
									} else {
										if (null != int1 || null != int2) {
											sets.add(field.getName());
										}
									}
								} else if (fieldType == BigDecimal.class) {
									BigDecimal big1 = (BigDecimal) field.get(oneobj);
									BigDecimal big2 = (BigDecimal) field2.get(twoobj);
									if (null != big1 && null != big2) {
										if (!big1.equals(big2)) {
											sets.add(field.getName());
										}
									} else {
										if (null != big1 || null != big2) {
											sets.add(field.getName());
										}
									}

								} else if (fieldType == Date.class) {
									Date date1 = (Date) field.get(oneobj);
									Date date2 = (Date) field2.get(twoobj);
									if (null != date1 && null != date2) {
										if (!date1.equals(date2)) {
											sets.add(field.getName());
										}
									} else {
										if (null != date1 || null == date2) {
											sets.add(field.getName());
										}
									}
								} else if (fieldType == List.class) {
									List<?> list1 = (List<?>) field.get(oneobj);
									List<?> list2 = (List<?>) field2.get(twoobj);
									boolean flag = true;
									if (list1 != null && list2 != null) {
										if (list1.size() != list2.size()) {
											flag = false;
										}
										for (Object o : list1) {
											if (!list2.contains(o))
												flag = false;
										}
										for (Object o : list2) {
											if (!list1.contains(o))
												flag = false;
										}
									} else {
										if (list1 != null || list2 != null) {
											flag = false;
										}
									}
									if (flag == false) {
										sets.add(field.getName());
									}
								} else if (fieldType == Map.class) {
									Map<Object, ?> map1 = (Map<Object, ?>) field.get(oneobj);
									Map<Object, ?> map2 = (Map<Object, ?>) field2.get(twoobj);
									boolean flag = true;
									if (map1 != null && map2 != null) {
										if (map1.size() != map2.size()) {
											flag = false;
											continue;
										}
										Object tmp1;
										Object tmp2;
										for (Object key : map1.keySet()) {
											if (map2.containsKey(key)) {
												tmp1 = (Object) map1.get(key);
												tmp2 = (Object) map2.get(key);
												if (null != tmp1 && null != tmp2) {
													if (tmp1.equals(tmp2)) {
														flag = true;
														continue;
													} else {
														flag = false;
														break;
													}
												} else if (null == tmp1 && null == tmp2) {
													flag = true;
													continue;
												} else {
													flag = false;
													break;
												}
											} else {
												flag = false;
												break;
											}
										}

									} else {
										if (map1 != null || map2 != null) {
											flag = false;
										}
									}
									if (flag == false) {
										sets.add(field.getName());
									}
								} else {
									Object object = (Object) field.get(oneobj);
									Object object2 = (Object) field2.get(twoobj);
									if (null != object && null != object2) {
										if (object instanceof Enum && object2 instanceof Enum) {
											if (!object.equals(object2)) {
												sets.add(field.getName());
											}
										} else {
											this.judgeObjecr(object, object2);
										}
									} else {
										if (null != object || null != object2) {
											sets.add(field.getName());
										}
									}
								}
							}else{
								sets.add(field.getName());
							}
						}
					} else {
						num += 1;
					}
				}
				if (num == twoFields.length) {
					if (null != field) {
						sets.add(field.getName());
					}
				}
			}
		} else {
			if (null != oneobj || null != twoobj) {
				Class<?> clazz = null;
				if (null != oneobj) {
					clazz = oneobj.getClass();
				} else {
					clazz = twoobj.getClass();
				}
				Field[] fields = clazz.getDeclaredFields();
				for (Field f : fields) {
					if ("serialVersionUID".equals(f.getName())) {
						continue;
					}
					sets.add(f.getName());
				}
			}
		}

		return sets;
	}


	public static Set<String> process (Object oneobj, Object twoobj) throws IllegalAccessException {
		sets.clear();
	    return instance.judgeObjecr(oneobj,twoobj);
    }
	
	
}