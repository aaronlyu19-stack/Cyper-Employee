//package cn.sunline.cls.own.facility.tool;
//
//import java.lang.reflect.Field;
//import java.lang.reflect.Modifier;
//import java.math.BigDecimal;
//import java.util.Calendar;
//import java.util.Date;
//import java.util.GregorianCalendar;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
//import javax.persistence.Column;
//
//import org.hibernate.annotations.GenericGenerator;
//
///**
// * 打印对象工具
// *
// * @author Lisy
// */
//public class ObjectPrintTools {
//
//	/**
//	 * 遍历打印对象的属性
//	 */
//	public static <T> void printObject(Object obj){
//		try{
//			//获取属性
//			for(Field f : obj.getClass().getDeclaredFields()){
//				//强制可访问
//				f.setAccessible(true);
//				//过滤Nova的对象的无关属性
//				if(f.getName().startsWith("P_")){
//					continue;
//				}
//				if(f.get(obj)==null){
//					System.out.println(f.getName()+":null");
//					continue;
//				}
//				//TODO 考虑拓展其他类型
//				if(f.getType().equals(List.class)){
//					System.out.println("列表:"+f.getName()+",开始");
//					List<?> l = (List<?>) f.get(obj);
//					printList(l);
//					System.out.println("列表:"+f.getName()+"结束");
//				}if(f.getType().equals(Map.class)){
//					System.out.println("MAP:"+f.getName()+",开始");
//					Map<?,?> m = (Map<?,?>) f.get(obj);
//					printMap(m);
//				}else if(f.getType().equals(Date.class)){
//					System.out.println(f.getName()+":" + time2String((Date)f.get(obj)));
//				}else{
//					System.out.println(f.getName()+":" + f.get(obj));
//				}
//			}
//		}catch(IllegalArgumentException|IllegalAccessException e){
//			System.out.println("反射异常!");
//			e.printStackTrace();
//		}
//	}
//
//	/**
//	 * 打印列表
//	 * 用printObject递归、嵌套
//	 */
//	public static <T> void printList(List<T> list){
//		for(T obj:list){
//			System.out.println("----------SPLIT----------");
//			printObject(obj);
//			System.out.println("----------SPLIT----------");
//		}
//	}
//
//	/**
//	 * 打印列表
//	 * 用printObject递归、嵌套
//	 */
//	public static void printMap(Map<?,?> map){
//		for(Object key:map.keySet()){
//			System.out.println("----------SPLIT----------");
//			System.out.println("KEYNAME:" + key.toString());
//			Object obj = map.get(key);
//			printObject(obj);
//			System.out.println("----------SPLIT----------");
//		}
//	}
//
//	/**
//	 * 设置表对象非空域, 只适用Nova
//	 * 仅方便设置无用域
//	 * @param type
//	 * @param t
//	 * @throws Exception
//	 */
//	public static <T> void setNotNullField(Class<T> type, T t){
//		Field[] fields = type.getDeclaredFields();
//		for (Field field : fields) {
//			try {
//				field.setAccessible(true);
//				// 以下此处非常依赖Nova实体类结构；
//				if (Modifier.isPublic(field.getModifiers()))
//					continue;
//				if (field.get(t) != null)
//					continue;
//				// 自增属性不赋值
//				if (field.getAnnotation(GenericGenerator.class) != null)
//					continue;
//				Column column = field.getAnnotation(Column.class);
//
//				if (!column.nullable()) {
//					Class<?> fieldType = field.getType();
//					// 字符串用随机串
//					if (fieldType.equals(String.class)) {
//						field.set(
//								t,
//								UUID.randomUUID()
//										.toString()
//										.substring(
//												0,
//												column.length() > 16 ? 15
//														: (column.length() - 1)));
//						// 时间用当前时间
//					} else if (fieldType.equals(Date.class)) {
//						field.set(t, new Date());
//					} else if (fieldType.equals(BigDecimal.class)) {
//						field.set(t, BigDecimal.ZERO);
//					} else if (fieldType.equals(Integer.class)
//							|| fieldType.equals(int.class)) {
//						field.set(t, Integer.valueOf(0));
//					} else if (fieldType.equals(Long.class)
//							|| fieldType.equals(long.class)) {
//						field.set(t, Long.valueOf(0));
//					} else if (fieldType.isEnum()) {
//						field.set(t, fieldType.getEnumConstants()[0]);
//					} else {
//						throw new Exception();
//					}
//				}
//			} catch (Exception e) {
//				System.out.println("出错域:" + field.getName());
//				throw new RuntimeException(e);
//			}
//		}
//	}
//
//	/**
//	 * 对象比较工具
//	 * 暂时不考虑非同类型的对象的比较
//	 * 后续考虑扩展，因为可能比较表对象和历史表对象
//	 */
//	@SuppressWarnings({ "unchecked", "rawtypes" })
//	public static <T> void objectCompare(T obj1,T obj2) throws IllegalArgumentException, IllegalAccessException{
//		if(!obj1.getClass().equals(obj2.getClass())){
//			System.out.println("类型不一致，不比较");
//			return;
//		}
//		Field[] fields = obj1.getClass().getDeclaredFields();
//		for(Field field : fields){
//			//强制可访问
//			field.setAccessible(true);
//			//过滤Nova的对象的无关属性
//			if(field.getName().startsWith("P_")){
//				continue;
//			}
//			System.out.print("["+field.getName()+"]");
//			Object val1 = field.get(obj1);
//			Object val2 = field.get(obj2);
//			//均为空，不打印
//			if(val1==null&&val2==null){
//				System.out.println("相同，null");
//				continue;
//			}
//			//一方为空，打印差异
//			else if(val1==null&&val2!=null){
//				System.out.println("不同，null->"+val2);
//			}
//			else if(val1!=null&&val2==null){
//				System.out.println("不同，null->"+val2);
//			}else{
//				//均不为空，根据类型比较
//				//BigDecimal
//				if(field.getType().equals(BigDecimal.class)){
//					if(((BigDecimal)val1).compareTo((BigDecimal)val2)==0){
//						System.out.println("相同，"+val1.toString());
//					}else{
//						System.out.println("不同，"+val1.toString()+"->"+val2.toString());
//					}
//				}
//				//Number，包括Integer,Long,Float等，直接用byte比较
//				else if(Number.class.isAssignableFrom(field.getType())){
//					if(((Number)val1).byteValue()==((Number)val2).byteValue()){
//						System.out.println("相同，"+val1.toString());
//					}else{
//						System.out.println("不同，"+val1.toString()+"->"+val2.toString());
//					}
//				}
//				//String，直接比较
//				else if(field.getType().equals(String.class)){
//					if(((String)val1).equals((String)val2)){
//						System.out.println("相同，"+val1.toString());
//					}else{
//						System.out.println("不同，"+val1.toString()+"->"+val2.toString());
//					}
//				}
//				//枚举
//				else if(Enum.class.isAssignableFrom(field.getType())){
//					if(((Enum)val1).compareTo((Enum)val2)==0){
//						System.out.println("相同，"+((Enum)val1).name());
//					}else{
//						System.out.println("不同，"+((Enum)val1).name()+"->"+((Enum)val2).name());
//					}
//				}
//				//时间，秒级以下的差异认为无差异
//				else if(field.getType().equals(Date.class)){
//					String val1DateStr = time2String((Date)val1);
//					String val2DateStr = time2String((Date)val2);
//					if(val1DateStr.equals(val2DateStr)){
//						System.out.println("相同，"+ val1DateStr);
//					}else{
//						System.out.println("不同，"+ val1DateStr +"->"+ val2DateStr);
//					}
//				}
//				//其他类型,有待扩展
//				else{
//					System.out.println("未知类型，暂不比较");
//				}
//			}
//		}
//	}
//
//	private static String time2String(Date time){
//		if(time==null) return "null";
//		Calendar c = GregorianCalendar.getInstance();
//		c.setTime(time);
//		return new StringBuilder().append(c.get(Calendar.YEAR))
//				.append("-").append(c.get(Calendar.MONTH)+1)
//				.append("-").append(c.get(Calendar.DAY_OF_MONTH))
//				.append(" ").append(c.get(Calendar.HOUR_OF_DAY))
//				.append(":").append(c.get(Calendar.MINUTE))
//				.append(":").append(c.get(Calendar.SECOND)).toString();
//	}
//}
