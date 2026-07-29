package cn.sunline.infextension;

import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

import cn.sunline.cls.param.enums.MulctFeeMethod;
import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 生成枚举国际化配置文件
 * 
 * @author
 *
 */
public class GenPropertiesFile {

	/**
	 * 生成枚举国际化配置文件(可重复执行application刷新properties配置文件,然后配置i18-context.xml配置其枚举)
	 * 
	 * @param args
	 */
	public static void main(String[] args) {
		GenPropertiesFile.genEnumProperties(MulctFeeMethod.class);
	}

	/**
	 * 生成枚举国际化配置文件
	 * 
	 * @param t
	 */
	public static <T> void genEnumProperties(T t) {
		try {
			if (!((Class<?>) t).isEnum()) {
				System.out.println("传入参数非枚举类：" + t);
				return;
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		BufferedWriter out = null;
		BufferedWriter out2 = null;
		try {
			URL adressUrl = Thread.currentThread().getContextClassLoader().getResource("config/i18n-context.xml");
			String fullPathName = adressUrl.getPath().substring(1, adressUrl.getPath().indexOf("target"))
					+ "src/main/resources/i18n/enum/";
			System.out.println(fullPathName);
			Map<String, String> map = new LinkedHashMap<>();
			// 通过反射获取到类，填入类名
			Class<?> classzz = ((Class<?>) t);
			String className = classzz.getSimpleName();
			String classFullName = classzz.getName();
			// 获取RequestMapping注解
			EnumInfo anno = (EnumInfo) classzz.getAnnotation(EnumInfo.class);
			// 获取类注解的value值
			String[] value = anno.value();
			// 将字符串数组转成字符串
			for (String ele : value) {
				map.put(ele.substring(0, ele.indexOf("|")), ele.substring(ele.indexOf("|") + 1, ele.length()));
			}
			out = new BufferedWriter(new OutputStreamWriter(
					new FileOutputStream(fullPathName + className + "_en_US.properties", false)));
			out2 = new BufferedWriter(new OutputStreamWriter(
					new FileOutputStream(fullPathName + className + "_zh_CN.properties", false)));
			for (String key : map.keySet()) {
				out.write(classFullName + "." + key + "=" + key);
				out.write("\n");
				out2.write(classFullName + "." + key + "=" + map.get(key));
				out2.write("\n");
			}
			out.flush();
			out2.flush();
		} catch (Exception e) {
		} finally {
			try {
				out.close();
				out2.close();
			} catch (Exception e) {
			}
		}
	}

}
